/**
 * Platform detection shared by the frontend (Stage 1).
 *
 * Android shell: window.AndroidBridge (versioned native bridge, API v1).
 * Desktop: Electron's window.electron.
 * Fallback: plain web (no shell) — features degrade, nothing throws.
 */

export function getPlatform() {
  if (window.AndroidBridge) return "android";
  if (window.electron) return "electron";
  return "web";
}

export function isAndroid() {
  return getPlatform() === "android";
}

/** Native bridge API version; 0 when running outside the Android shell. */
export function getBridgeApiVersion() {
  if (window.AndroidBridge && typeof window.AndroidBridge.getApiVersion === "function") {
    return window.AndroidBridge.getApiVersion();
  }
  return 0;
}
