import { platformIdToServerType } from "./server-type";

/**
 * Version of YTPanel
 */
export const version = import.meta.env.VITE_YTPANEL_VERSION;
/**
 * Copyright Info of YTPanel Project
 */
export const copyrightInfo = "Copyright © YTPanel Project 2026";
/**
 * Server platform type resolved from env variable
 */
export const serverType = platformIdToServerType(
  import.meta.env.VITE_YTPANEL_TARGET.split("-")[0]
);
/**
 * Default base URL of YTPanel bulletin service
 */
export const defaultBulletinBaseUrl = "https://data.opanel.cn/v2";
