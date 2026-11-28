# Add project specific ProGuard rules here.
# JavascriptInterface methods must be kept (called from the WebView JS bridge).
-keepclassmembers class com.truelockmc.streambert.AndroidBridge {
    @android.webkit.JavascriptInterface <methods>;
}
