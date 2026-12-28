"use client";

import type { ServerEntry } from "@/lib/types";
import { useEffect, useId, useState } from "react";
import { zodResolver } from "@hookform/resolvers/zod";
import { Controller, useForm } from "react-hook-form";
import { z } from "zod";
import { toast } from "sonner";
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
import { Field, FieldDescription, FieldError, FieldLabel } from "@/components/ui/field";
import { Input } from "@/components/ui/input";
import { PasswordInput } from "@/components/password-input";
import { sendPatchRequest, sendPostRequest } from "@/lib/api";
import { $ } from "@/lib/i18n";
import { normalizeServerUrl } from "@/lib/servers";

const formSchema = z.object({
  name: z.string().trim().nonempty($("server-edit.name.empty")),
  url: z.string().trim().nonempty($("server-edit.url.empty")).refine((value) => normalizeServerUrl(value) !== null, $("server-edit.url.invalid")),
  accessKey: z.string()
});

export function ServerEditDialog({
  open,
  onOpenChange,
  server,
  onSaved
}: {
  open: boolean
  onOpenChange: (open: boolean) => void
  server: ServerEntry | null
  onSaved: () => void
}) {
  const formId = useId();
  const [saving, setSaving] = useState(false);
  const isEdit = server !== null;
  const form = useForm<z.infer<typeof formSchema>>({
    resolver: zodResolver(formSchema),
    mode: "onChange",
    defaultValues: {
      name: "",
      url: "",
      accessKey: ""
    }
  });

  useEffect(() => {
    if(!open) return;

    form.reset({
      name: server?.name ?? "",
      url: server?.url ?? "",
      accessKey: ""
    });
  // oxlint-disable-next-line react/exhaustive-deps
  }, [open, server?.id]);

  const handleSubmit = async (values: z.infer<typeof formSchema>) => {
    if(!isEdit && values.accessKey.length === 0) {
      form.setError("accessKey", { message: $("server-edit.access-key.empty") });
      return;
    }

    const url = normalizeServerUrl(values.url);
    if(url === null) {
      form.setError("url", { message: $("server-edit.url.invalid") });
      return;
    }

    setSaving(true);
    try {
      if(isEdit && server) {
        await sendPatchRequest(`/api/servers/${encodeURIComponent(server.id)}`, {
          name: values.name,
          url,
          accessKey: values.accessKey
        });
        toast.success($("server-edit.success-edit"));
      } else {
        await sendPostRequest("/api/servers", {
          name: values.name,
          url,
          accessKey: values.accessKey
        });
        toast.success($("server-edit.success-add"));
      }
      onSaved();
      onOpenChange(false);
    } catch(e: any) {
      toast.error($("server-edit.error"), {
        description: e?.response?.data?.error ?? e?.message
      });
    } finally {
      setSaving(false);
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-h-[calc(100dvh-2rem)] overflow-y-auto">
        <form className="flex flex-col gap-4" onSubmit={form.handleSubmit(handleSubmit)}>
          <DialogHeader>
            <DialogTitle>
              {isEdit ? $("server-edit.title-edit") : $("server-edit.title-add")}
            </DialogTitle>
            <DialogDescription>{$("server-edit.description")}</DialogDescription>
          </DialogHeader>
          <Controller
            control={form.control}
            name="name"
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor={`${formId}-${field.name}`}>{$("server-edit.name.label")}</FieldLabel>
                <Input
                  id={`${formId}-${field.name}`}
                  aria-invalid={fieldState.invalid}
                  aria-describedby={fieldState.invalid ? `${formId}-${field.name}-error` : undefined}
                  placeholder={$("server-edit.name.placeholder")}
                  {...field}/>
                {fieldState.invalid && (
                  <FieldError id={`${formId}-${field.name}-error`} errors={[fieldState.error]}/>
                )}
              </Field>
            )}/>
          <Controller
            control={form.control}
            name="url"
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor={`${formId}-${field.name}`}>{$("server-edit.url.label")}</FieldLabel>
                <Input
                  id={`${formId}-${field.name}`}
                  aria-invalid={fieldState.invalid}
                  aria-describedby={fieldState.invalid ? `${formId}-${field.name}-error` : undefined}
                  placeholder={$("server-edit.url.placeholder")}
                  autoComplete="off"
                  {...field}/>
                {fieldState.invalid && (
                  <FieldError id={`${formId}-${field.name}-error`} errors={[fieldState.error]}/>
                )}
              </Field>
            )}/>
          <Controller
            control={form.control}
            name="accessKey"
            render={({ field, fieldState }) => (
              <Field data-invalid={fieldState.invalid}>
                <FieldLabel htmlFor={`${formId}-${field.name}`}>{$("server-edit.access-key.label")}</FieldLabel>
                <PasswordInput
                  id={`${formId}-${field.name}`}
                  aria-invalid={fieldState.invalid}
                  aria-describedby={fieldState.invalid ? `${formId}-${field.name}-error` : undefined}
                  placeholder={$("server-edit.access-key.placeholder")}
                  {...field}/>
                {isEdit && fieldState.invalid === false && (
                  <FieldDescription>{$("server-edit.access-key.keep")}</FieldDescription>
                )}
                {fieldState.invalid && (
                  <FieldError id={`${formId}-${field.name}-error`} errors={[fieldState.error]}/>
                )}
              </Field>
            )}/>
          <DialogFooter>
            <DialogClose asChild>
              <Button type="button" variant="outline">{$("dialog.cancel")}</Button>
            </DialogClose>
            <Button type="submit" disabled={saving}>
              {saving ? $("server-edit.saving") : $("dialog.save")}
            </Button>
          </DialogFooter>
        </form>
      </DialogContent>
    </Dialog>
  );
}
