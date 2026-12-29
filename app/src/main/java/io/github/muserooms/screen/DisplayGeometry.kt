package io.github.muserooms.screen

import android.content.Context
import android.os.Build
import android.util.DisplayMetrics
import android.view.WindowManager

/**
 * Reads this device's screen into [ScreenGeometry.current] and returns it. The app runs full
 * screen with no system bars, so the largest window is the whole screen. If the screen cannot
 * be read, the geometry stays as it was (the Echo Show 5's at first).
 */
fun readScreenGeometry(context: Context): ScreenGeometry {
    val read = runCatching {
        val windowManager = context.getSystemService(WindowManager::class.java)
        val size = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            windowManager?.maximumWindowMetrics?.bounds?.let { it.width() to it.height() }
        } else {
            val display = windowManager?.defaultDisplay
            if (display == null) null else {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                display.getRealMetrics(metrics)
                metrics.widthPixels to metrics.heightPixels
            }
        }
        size?.takeIf { (width, height) -> width > 0 && height > 0 }?.let { (width, height) ->
            ScreenGeometry.landscape(width, height, context.resources.displayMetrics.density)
        }
    }.getOrNull()
    if (read != null) ScreenGeometry.current = read
    return ScreenGeometry.current
}
