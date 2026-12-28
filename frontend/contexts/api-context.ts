import type { APIResponse, ExtensionPage, MonitorData, InfoResponse, ServerEntry, VersionResponse } from "@/lib/types";
import React from "react";
import { LOCAL_SERVER_ID } from "@/lib/servers";

function getAPIContext<R>() {
  const ctx = React.createContext<APIResponse<R> | undefined>(undefined);
  ctx.displayName = "APIContext";
  return ctx;
}

export const VersionContext = getAPIContext<VersionResponse>();
export const InfoContext = getAPIContext<InfoResponse>();

export const ExtensionsContext = React.createContext<ExtensionPage[]>([]);
ExtensionsContext.displayName = "ExtensionsContext";

export const MonitorContext = React.createContext<MonitorData[]>(undefined!);
MonitorContext.displayName = "APIContext";

export type ServersContextValue = {
  supported: boolean
  servers: ServerEntry[]
  currentId: string
  refresh: () => Promise<void>
};

export const ServersContext = React.createContext<ServersContextValue>({
  supported: false,
  servers: [],
  currentId: LOCAL_SERVER_ID,
  refresh: () => Promise.resolve()
});
ServersContext.displayName = "ServersContext";
