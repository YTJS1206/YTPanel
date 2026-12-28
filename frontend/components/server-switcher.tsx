"use client";

import { useContext, useState } from "react";
import { Check, ChevronsUpDown, Server, Settings2 } from "lucide-react";
import { ServerManagerDialog } from "@/components/server-manager-dialog";
import { ServersContext } from "@/contexts/api-context";
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger
} from "@/components/ui/dropdown-menu";
import {
  SidebarGroup,
  SidebarMenu,
  SidebarMenuButton,
  SidebarMenuItem
} from "@/components/ui/sidebar";
import { $ } from "@/lib/i18n";
import { setSelectedServerId } from "@/lib/servers";
import { cn } from "@/lib/utils";

export function ServerSwitcher() {
  const { supported, servers, currentId } = useContext(ServersContext);
  const [managerOpen, setManagerOpen] = useState(false);

  if(!supported || servers.length === 0) return null;

  const current = servers.find((entry) => entry.id === currentId) ?? servers[0];
  const handleSelect = (id: string) => {
    if(id === currentId) return;

    setSelectedServerId(id);
    window.location.reload();
  };

  return (
    <>
      <SidebarGroup className="p-2 group-data-[state=collapsed]:p-1">
        <SidebarMenu>
          <SidebarMenuItem>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <SidebarMenuButton
                  size="lg"
                  className="data-[state=open]:bg-sidebar-accent data-[state=open]:text-sidebar-accent-foreground">
                  <div className="size-8 aspect-square rounded-lg flex justify-center items-center bg-sidebar-primary text-sidebar-primary-foreground">
                    <Server className="size-4"/>
                  </div>
                  <div className="flex-1 grid text-left text-sm leading-tight group-data-[state=collapsed]:hidden">
                    <span className="font-semibold truncate">{current.name}</span>
                    <span className="text-xs text-muted-foreground truncate">
                      {
                        current.local
                        ? $("server-switcher.local")
                        : current.online
                        ? $("server-switcher.online")
                        : $("server-switcher.offline")
                      }
                    </span>
                  </div>
                  <ChevronsUpDown className="size-4 ml-auto group-data-[state=collapsed]:hidden"/>
                </SidebarMenuButton>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="start" className="w-64">
                {servers.map((entry) => (
                  <DropdownMenuItem
                    key={entry.id}
                    onSelect={() => handleSelect(entry.id)}>
                    <span className={cn(
                      "size-2 shrink-0 rounded-full",
                      entry.online ? "bg-emerald-500" : "bg-red-500"
                    )}/>
                    <span className="flex-1 min-w-0 flex flex-col">
                      <span className="truncate">{entry.name}</span>
                      <span className="text-xs text-muted-foreground truncate">
                        {
                          entry.local
                          ? $("server-switcher.local")
                          : entry.online
                          ? $("server-switcher.online")
                          : $("server-switcher.offline")
                        }
                      </span>
                    </span>
                    {entry.id === currentId && <Check className="size-4"/>}
                  </DropdownMenuItem>
                ))}
                <DropdownMenuSeparator />
                <DropdownMenuItem onSelect={() => setManagerOpen(true)}>
                  <Settings2 />
                  {$("server-switcher.manage")}
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </SidebarMenuItem>
        </SidebarMenu>
      </SidebarGroup>
      <ServerManagerDialog open={managerOpen} onOpenChange={setManagerOpen}/>
    </>
  );
}
