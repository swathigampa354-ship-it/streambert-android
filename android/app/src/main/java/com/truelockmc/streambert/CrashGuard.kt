package com.truelockmc.streambert

import android.content.Context
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Startup crash guard: uncaught exceptions are written to a local log file
 * (filesDir/crash.log) the owner can share. Contains no secrets — stack
 * traces only. Writing a crash log must never itself throw.
 */
object CrashGuard {
    fun install(context: Context) {
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val ts = SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US).format(Date())
                val text = buildString {
                    appendLine("time: $ts")
                    appendLine("thread: ${thread.name}")
                    appendLine("app: ${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})")
                    appendLine(throwable.toString())
                    throwable.stackTrace.take(60).forEach { appendLine("\tat $it") }
                }
                File(context.filesDir, "crash.log").appendText(text + "\n\n")
                Log.e("StreambertCrash", text)
            } catch (_: Exception) {
                // never crash while recording a crash
            }
            previous?.uncaughtException(thread, throwable)
        }
    }
}
