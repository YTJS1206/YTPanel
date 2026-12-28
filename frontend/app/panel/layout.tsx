"use client";

import type { APIResponse, ExtensionPage, ExtensionPagesResponse, ServerEntry, ServersResponse, VersionResponse } from "@/lib/types";
import { useCallback, useEffect, useState } from "react";
import { AppSidebar } from "@/components/app-sidebar";
import { Bulletin } from "@/components/bulletin";
import {
  SidebarInset,
  SidebarProvider
} from "@/components/ui/sidebar";
import { ExtensionsContext, ServersContext, VersionContext } from "@/contexts/api-context";
import { sendGetRequest } from "@/lib/api";
import { useKeydown } from "@/hooks/use-keydown";
import { useCheckAuth } from "@/hooks/use-check-auth";
import { changeSettings, getSettings } from "@/lib/settings";
import { getSelectedServerId, LOCAL_SERVER_ID, setSelectedServerId } from "@/lib/servers";

export default function PanelLayout({
  children,
}: Readonly<{
  children: React.ReactNode
}>) {
  const [mounted, setMounted] = useState(false);
  const [authenticated, setAuthenticated] = useState(false);
  const [sidebarOpen, setSidebarOpen] = useState(true);
  const [versionInfo, setVersionInfo] = useState<APIResponse<VersionResponse>>();
  const [extensionPages, setExtensionPages] = useState<ExtensionPage[]>([]);
  const [serversSupported, setServersSupported] = useState(false);
  const [servers, setServers] = useState<ServerEntry[]>([]);
  const [currentServerId, setCurrentServerId] = useState(LOCAL_SERVER_ID);

  const fetchServers = useCallback(async () => {
    try {
      const res = await sendGetRequest<ServersResponse>("/api/servers");
      const list = res.servers ?? [];
      setServers(list);
      setServersSupported(true);

      const selected = getSelectedServerId();
      setCurrentServerId(selected);
      if(
        selected !== LOCAL_SERVER_ID
        && !list.some((entry) => entry.id === selected)
      ) {
        setSelectedServerId(LOCAL_SERVER_ID);
        window.location.reload();
      }
    } catch(e: any) {
      if((e?.response?.status ?? e?.status) === 404) {
        setServersSupported(false);
      }
    }
  }, []);

  const fetchVersionInfo = async () => {
    try {
      const res = await sendGetRequest<VersionResponse>("/api/version");
      if(res.version.split(".").length === 2) {
        res.version += ".0";
      }
      setVersionInfo(res);
    } catch (error) {
      console.error("Error fetching version info:", error);
    }
  };

  const fetchExtensionPages = async () => {
    try {
      const res = await sendGetRequest<ExtensionPagesResponse>("/api/extension-res");
      setExtensionPages(res.pages);
    } catch (error) {
      console.error("Error fetching extension pages:", error);
    }
  };

  useEffect(() => {
    setMounted(true);
    setSidebarOpen(getSettings("state.sidebar.open"));
    setCurrentServerId(getSelectedServerId());
  }, []);

  useEffect(() => {
    changeSettings("state.sidebar.open", sidebarOpen);
  }, [sidebarOpen]);

  useCheckAuth(() => {
    setAuthenticated(true);
    fetchVersionInfo();
    fetchExtensionPages();
    fetchServers();
  });

  useEffect(() => {
    if(!authenticated || !serversSupported) return;

    const timer = setInterval(fetchServers, 30000);
    return () => clearInterval(timer);
  }, [authenticated, serversSupported, fetchServers]);

  useEffect(() => {
    const handleFocus = () => {
      if(!mounted) return;
      if(document.visibilityState === "hidden") return;
      if(getSelectedServerId() !== currentServerId) window.location.reload();
    };
    window.addEventListener("focus", handleFocus);
    document.addEventListener("visibilitychange", handleFocus);
    return () => {
      window.removeEventListener("focus", handleFocus);
      document.removeEventListener("visibilitychange", handleFocus);
    };
  }, [mounted, currentServerId]);

  useKeydown("a", { ctrl: true }, (e) => {
    if(
      e.target instanceof HTMLElement
      && (e.target.matches("input, textarea") || e.target.isContentEditable)
    ) return;
    e.preventDefault();
  });
  useKeydown("p", { ctrl: true }, (e) => e.preventDefault());
  useKeydown("s", { ctrl: true }, (e) => e.preventDefault());

  return (
    <SidebarProvider
      open={sidebarOpen}
      onOpenChange={setSidebarOpen}
      className="h-[100dvh] min-h-0 overflow-hidden">
      <ServersContext value={{
        supported: serversSupported,
        servers,
        currentId: currentServerId,
        refresh: fetchServers
      }}>
        <VersionContext value={versionInfo}>
          <ExtensionsContext value={extensionPages}>
            <AppSidebar />
            <SidebarInset className="min-w-0" suppressHydrationWarning>
              {mounted ? children : <></>}
            </SidebarInset>
            <Bulletin enabled={authenticated}/>
          </ExtensionsContext>
        </VersionContext>
      </ServersContext>
    </SidebarProvider>
  );
}
