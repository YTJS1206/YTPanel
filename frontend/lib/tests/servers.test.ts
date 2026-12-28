import { afterEach, describe, expect, it } from "vitest";
import {
  getSelectedServerId,
  LOCAL_SERVER_ID,
  normalizeServerUrl,
  setSelectedServerId
} from "@/lib/servers";

afterEach(() => {
  document.cookie = "ytpanel-server=; path=/; max-age=0";
});

describe("normalizeServerUrl", () => {
  it("adds the http scheme and removes trailing slashes", () => {
    expect(normalizeServerUrl("127.0.0.1:3000/")).toBe("http://127.0.0.1:3000");
  });

  it("keeps an explicit https address and path prefix", () => {
    expect(normalizeServerUrl("https://panel.example.com/ytpanel/"))
      .toBe("https://panel.example.com/ytpanel");
  });

  it("rejects unsupported schemes, credentials, queries, and fragments", () => {
    expect(normalizeServerUrl("ftp://example.com")).toBeNull();
    expect(normalizeServerUrl("http://user:pass@example.com")).toBeNull();
    expect(normalizeServerUrl("http://example.com?x=1")).toBeNull();
    expect(normalizeServerUrl("http://example.com/#hash")).toBeNull();
  });
});

describe("server selection cookie", () => {
  it("defaults to local and persists the selected server id", () => {
    expect(getSelectedServerId()).toBe(LOCAL_SERVER_ID);

    setSelectedServerId("ab12cd34");
    expect(getSelectedServerId()).toBe("ab12cd34");
  });
});
