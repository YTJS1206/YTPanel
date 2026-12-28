"use client";

import type { ServerEntry, ServerExportResponse, ServerImportResponse } from "@/lib/types";
import { useContext, useEffect, useRef, useState } from "react";
import { toast } from "sonner";
import { Download, Pencil, Plus, Server, Trash2, Upload } from "lucide-react";
import { Alert } from "@/components/alert";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle
} from "@/components/ui/dialog";
import { ServersContext } from "@/contexts/api-context";
import { sendDeleteRequest, sendGetRequest, sendPostRequest } from "@/lib/api";
import { $ } from "@/lib/i18n";
import { cn } from "@/lib/utils";
import { ServerEditDialog } from "./server-edit-dialog";

export function ServerManagerDialog({
  open,
  onOpenChange
}: {
  open: boolean
  onOpenChange: (open: boolean) => void
}) {
  const { servers, refresh } = useContext(ServersContext);
  const importInput = useRef<HTMLInputElement>(null);
  const [editOpen, setEditOpen] = useState(false);
  const [editingServer, setEditingServer] = useState<ServerEntry | null>(null);
  const [importing, setImporting] = useState(false);

  useEffect(() => {
    if(open) void refresh();
  }, [open, refresh]);

  const handleDelete = async (entry: ServerEntry) => {
    try {
      await sendDeleteRequest(`/api/servers/${encodeURIComponent(entry.id)}`);
      toast.success($("server-manager.delete.success"));
      await refresh();
    } catch(e: any) {
      toast.error($("server-manager.delete.error"), {
        description: e?.response?.data?.error ?? e?.message
      });
    }
  };

  const handleImport = async (file: File) => {
    setImporting(true);
    try {
      const parsed = JSON.parse(await file.text());
      let entries: unknown = null;
      if(Array.isArray(parsed)) {
        entries = parsed;
      } else if(Array.isArray(parsed?.servers)) {
        entries = parsed.servers;
      } else if(parsed?.url && parsed?.accessKey) {
        entries = [parsed];
      }
      if(!Array.isArray(entries)) throw new Error("Invalid server configuration file.");

      const res = await sendPostRequest<ServerImportResponse>("/api/servers/import", { servers: entries });
      const errors = res.errors ?? [];
      if(res.imported > 0) {
        toast.success($("server-manager.import.result", res.imported, res.skipped), {
          description: errors.length > 0 ? errors.slice(0, 3).join("\n") : undefined
        });
      } else {
        toast.error($("server-manager.import.error"), {
          description: errors.length > 0 ? errors.slice(0, 3).join("\n") : undefined
        });
      }
      await refresh();
    } catch(e: any) {
      toast.error($("server-manager.import.error"), {
        description: e?.response?.data?.error ?? e?.message
      });
    } finally {
      setImporting(false);
    }
  };

  const handleExport = async () => {
    try {
      const res = await sendGetRequest<ServerExportResponse>("/api/servers/export");
      const blob = new Blob([JSON.stringify({ servers: res.servers ?? [] }, null, 2)], { type: "application/json" });
      const url = URL.createObjectURL(blob);
      const link = document.createElement("a");
      link.href = url;
      link.download = "ytpanel-servers.json";
      document.body.appendChild(link);
      link.click();
      link.remove();
      setTimeout(() => URL.revokeObjectURL(url), 0);
      toast.success($("server-manager.export.success"));
    } catch(e: any) {
      toast.error($("server-manager.export.error"), {
        description: e?.response?.data?.error ?? e?.message
      });
    }
  };

  return (
    <>
      <Dialog open={open} onOpenChange={onOpenChange}>
        <DialogContent className="sm:max-w-xl max-h-[calc(100dvh-2rem)] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>{$("server-manager.title")}</DialogTitle>
            <DialogDescription>{$("server-manager.description")}</DialogDescription>
          </DialogHeader>
          <div className="flex flex-wrap gap-2">
            <Button
              size="sm"
              onClick={() => {
                setEditingServer(null);
                setEditOpen(true);
              }}>
              <Plus />
              {$("server-manager.add")}
            </Button>
            <Button
              size="sm"
              variant="outline"
              disabled={importing}
              onClick={() => importInput.current?.click()}>
              <Upload />
              {$("server-manager.import")}
            </Button>
            <Alert
              asChild
              title={$("server-manager.export.title")}
              description={$("server-manager.export.description")}
              onAction={() => void handleExport()}>
              <Button size="sm" variant="outline">
                <Download />
                {$("server-manager.export")}
              </Button>
            </Alert>
            <input
              ref={importInput}
              className="hidden"
              type="file"
              accept=".json,application/json"
              onChange={(e) => {
                const file = e.target.files?.[0];
                e.target.value = "";
                if(file) void handleImport(file);
              }}/>
          </div>
          <div className="max-h-[45dvh] pr-1 flex flex-col gap-2 overflow-y-auto o-scrollbar">
            {servers.map((entry) => (
              <div key={entry.id} className="p-3 rounded-md flex items-center border gap-3">
                <Server className="size-5 shrink-0 text-muted-foreground"/>
                <div className="flex-1 min-w-0 flex flex-col gap-1">
                  <div className="flex items-center gap-2">
                    <span className="text-sm font-medium truncate">{entry.name}</span>
                    {entry.local && (
                      <Badge variant="secondary" className="text-[10px]">{$("server-manager.local")}</Badge>
                    )}
                  </div>
                  {entry.url && (
                    <span className="text-xs text-muted-foreground truncate">{entry.url}</span>
                  )}
                  <div className="min-w-0 flex items-center gap-1.5 text-xs text-muted-foreground">
                    <span className={cn(
                      "size-1.5 shrink-0 rounded-full",
                      entry.online ? "bg-emerald-500" : "bg-red-500"
                    )}/>
                    <span className="shrink-0">
                      {entry.online ? $("server-switcher.online") : $("server-switcher.offline")}
                    </span>
                    {!entry.online && entry.error && (
                      <span className="truncate" title={entry.error}>· {entry.error}</span>
                    )}
                  </div>
                </div>
                {!entry.local && (
                  <div className="flex shrink-0 items-center gap-1">
                    <Button
                      variant="ghost"
                      size="icon"
                      aria-label={$("server-manager.edit")}
                      onClick={() => {
                        setEditingServer(entry);
                        setEditOpen(true);
                      }}>
                      <Pencil />
                    </Button>
                    <Alert
                      asChild
                      title={$("server-manager.delete.title")}
                      description={$("server-manager.delete.description", entry.name)}
                      onAction={() => void handleDelete(entry)}>
                      <Button
                        variant="ghost"
                        size="icon"
                        aria-label={$("server-manager.delete")}>
                        <Trash2 />
                      </Button>
                    </Alert>
                  </div>
                )}
              </div>
            ))}
            {servers.length === 0 && (
              <div className="p-6 border border-dashed rounded-md text-center text-sm text-muted-foreground">
                {$("server-manager.empty")}
              </div>
            )}
          </div>
          <DialogFooter>
            <DialogClose asChild>
              <Button variant="outline">{$("dialog.close")}</Button>
            </DialogClose>
          </DialogFooter>
        </DialogContent>
      </Dialog>
      <ServerEditDialog
        open={editOpen}
        onOpenChange={setEditOpen}
        server={editingServer}
        onSaved={() => void refresh()}/>
    </>
  );
}
