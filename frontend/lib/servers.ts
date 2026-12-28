export const SERVER_COOKIE = "ytpanel-server";
export const LOCAL_SERVER_ID = "local";
const COOKIE_MAX_AGE = 60 * 60 * 24 * 365;

export function getSelectedServerId(): string {
  if(typeof document === "undefined") return LOCAL_SERVER_ID;

  for(const entry of document.cookie.split(";")) {
    const trimmed = entry.trim();
    if(!trimmed.startsWith(`${SERVER_COOKIE}=`)) continue;

    try {
      const value = decodeURIComponent(trimmed.substring(SERVER_COOKIE.length + 1));
      return value || LOCAL_SERVER_ID;
    } catch {
      return LOCAL_SERVER_ID;
    }
  }
  return LOCAL_SERVER_ID;
}

export function setSelectedServerId(id: string) {
  const secure = window.location.protocol === "https:" ? "; secure" : "";
  document.cookie = `${SERVER_COOKIE}=${encodeURIComponent(id)}; path=/; max-age=${COOKIE_MAX_AGE}; samesite=lax${secure}`;
}

/**
 * Matches the backend URL normalization so the form can reject invalid input before saving.
 */
export function normalizeServerUrl(input: string): string | null {
  const trimmed = input.trim();
  if(!trimmed) return null;

  let withScheme: string;
  if(/^https?:\/\//i.test(trimmed)) {
    withScheme = trimmed;
  } else {
    if(trimmed.includes("://")) return null;
    withScheme = `http://${trimmed}`;
  }
  let url: URL;
  try {
    url = new URL(withScheme);
  } catch {
    return null;
  }

  if(url.protocol !== "http:" && url.protocol !== "https:") return null;
  if(!url.hostname || url.username || url.password) return null;
  if(url.search || url.hash) return null;

  return `${url.protocol}//${url.host}${url.pathname.replace(/\/+$/, "")}`;
}
