package com.truelockmc.streambert

import android.content.Context
import android.util.Log
import android.webkit.JavascriptInterface

/**
 * window.AndroidBridge — versioned JS bridge API.
 *
 * Version history:
 *   1 = Stage 1: app version, platform, basic key/value storage, log.
 *       (Stage 2 adds: full settings/watchlist/history storage, open
 *       external link, share, clipboard, haptics, network status.)
 *
 * Storage format: plain string values in app-private SharedPreferences.
 * Stage 2 keeps the upstream data format so desktop export/import works.
 */
class AndroidBridge(private val context: Context) {

    @JavascriptInterface
    fun getApiVersion(): Int = API_VERSION

    @JavascriptInterface
    fun getAppVersion(): String = BuildConfig.VERSION_NAME

    @JavascriptInterface
    fun getPlatform(): String = "android"

    @JavascriptInterface
    fun getSetting(key: String): String? =
        prefs.getString(key, null)

    @JavascriptInterface
    fun setSetting(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }

    @JavascriptInterface
    fun log(message: String) {
        Log.i(TAG, message ?: "")
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    companion object {
        const val API_VERSION = 1
        private const val PREFS_NAME = "streambert"
        private const val TAG = "StreambertJS"
    }
}
