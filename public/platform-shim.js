/**
 * Stage 1 platform shim — loaded BEFORE the app bundle (see index.html).
 *
 * On Android: window.AndroidBridge exists (native @JavascriptInterface).
 * We expose a defensive window.electron stand-in so upstream code paths
 * that guard with `if (!window.electron?.x)` behave, and any unguarded
 * call resolves to a harmless null instead of throwing.
 *
 * On desktop/Electron: window.electron is the real one — this file is a
 * no-op (it returns immediately when AndroidBridge is absent).
 *
 * Stage 2 replaces the stand-in with the real mapping from
 * docs/UPSTREAM_INVENTORY.md.
 */
(function () {
  "use strict";
  if (!window.AndroidBridge || window.electron) return;

  function asyncNull() {
    return Promise.resolve(null);
  }

  var target = {
    getPlatform: function () {
      return Promise.resolve("android");
    },
    getAppVersion: function () {
      return Promise.resolve(window.AndroidBridge.getAppVersion());
    },
    secureGet: asyncNull,
    secureSet: function () {
      return Promise.resolve(true);
    },
    getBlockStats: function () {
      return Promise.resolve({ blocked: 0 });
    },
  };

  window.electron = new Proxy(target, {
    get: function (t, prop) {
      if (prop in t) return t[prop];
      // Every unknown method (openExternal, showNotification, on*/off* …):
      // callable, resolves to null, never throws.
      return asyncNull;
    },
  });

  window.__streambertPlatform = "android";
})();
