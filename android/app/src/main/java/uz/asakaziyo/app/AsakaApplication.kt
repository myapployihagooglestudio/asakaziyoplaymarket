package uz.asakaziyo.app

import android.app.Application
import android.content.Context
import android.util.Log
import java.io.PrintWriter
import java.io.StringWriter

/**
 * ASAKA ZIYO Native Android Application Entrypoint (v8.1.0).
 *
 * Installs lightweight local crash diagnostics persistence so unexpected runtime
 * exceptions can be inspected in the Performance & Diagnostics Center without
 * leaking sensitive user tokens or blocking Android's default crash handler.
 */
class AsakaApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        installCrashRecorder()
    }

    private fun installCrashRecorder() {
        val previousHandler = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, throwable ->
            try {
                val sw = StringWriter()
                throwable.printStackTrace(PrintWriter(sw))
                val snippet = sw.toString().take(1500)
                getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_LAST_CRASH_TIME, System.currentTimeMillis())
                    .putString(KEY_LAST_CRASH_THREAD, thread.name)
                    .putString(KEY_LAST_CRASH_SUMMARY, "${throwable.javaClass.simpleName}: ${throwable.message ?: ""}")
                    .putString(KEY_LAST_CRASH_TRACE, snippet)
                    .commit()
                Log.e("ASAKA_CRASH", "Uncaught exception recorded on ${thread.name}", throwable)
            } catch (_: Throwable) {
                // Never mask original exception
            } finally {
                previousHandler?.uncaughtException(thread, throwable)
            }
        }
    }

    companion object {
        const val CRASH_PREFS = "asaka_ziyo_crash_diagnostics"
        const val KEY_LAST_CRASH_TIME = "last_crash_time_ms"
        const val KEY_LAST_CRASH_THREAD = "last_crash_thread"
        const val KEY_LAST_CRASH_SUMMARY = "last_crash_summary"
        const val KEY_LAST_CRASH_TRACE = "last_crash_trace"

        fun getLastCrashSummary(context: Context): String? {
            return context.getSharedPreferences(CRASH_PREFS, Context.MODE_PRIVATE)
                .getString(KEY_LAST_CRASH_SUMMARY, null)
        }
    }
}
