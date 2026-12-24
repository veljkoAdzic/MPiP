package com.example.mpipcomunication.call.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.graphics.vector.group
import androidx.compose.ui.unit.dp

/** Линиските икони од дизајнот (24 × 24, линија 2). */
internal object CallIcons {
    private const val PHONE =
        "M22 16.92v3a2 2 0 0 1-2.18 2 19.79 19.79 0 0 1-8.63-3.07 19.5 19.5 0 0 1-6-6 " +
            "19.79 19.79 0 0 1-3.07-8.67A2 2 0 0 1 4.11 2h3a2 2 0 0 1 2 1.72 12.84 12.84 0 0 0 .7 2.81 " +
            "2 2 0 0 1-.45 2.11L8.09 9.91a16 16 0 0 0 6 6l1.27-1.27a2 2 0 0 1 2.11-.45 " +
            "12.84 12.84 0 0 0 2.81.7A2 2 0 0 1 22 16.92z"
    private const val MIC =
        "M12 2a3 3 0 0 0-3 3v7a3 3 0 0 0 6 0V5a3 3 0 0 0-3-3z M19 10v2a7 7 0 0 1-14 0v-2 M12 19v3"

    val Phone = icon("Phone", PHONE)
    val HangUp = icon("HangUp", PHONE, rotation = 135f)
    val Mic = icon("Mic", MIC)
    val MicOff = icon("MicOff", "$MIC M3 3L21 21")
    val Speaker = icon(
        "Speaker",
        "M11 5L6 9H2v6h4l5 4V5z M15.54 8.46a5 5 0 0 1 0 7.07 M19.07 4.93a10 10 0 0 1 0 14.14",
    )
    val Video = icon(
        "Video",
        "M4 6h10a2 2 0 0 1 2 2v8a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2z M16 11l6-4v10l-6-4",
    )
    val WifiOff = icon(
        "WifiOff",
        "M2 2l20 20 M8.5 16.4a5 5 0 0 1 7 0 M5 12.9a10 10 0 0 1 5.2-2.7 M19 12.9a10 10 0 0 0-2-1.5 " +
            "M12 20h.01 M2 8.8a15 15 0 0 1 4.2-2.6 M22 8.8a15 15 0 0 0-11.3-3.8",
    )
    val Message = icon("Message", "M7.9 20A9 9 0 1 0 4 16.1L2 22Z")
    val Home = icon("Home", "M3 10.5L12 3l9 7.5 M5 9v11a1 1 0 0 0 1 1h12a1 1 0 0 0 1-1V9")

    private fun icon(name: String, path: String, rotation: Float = 0f): ImageVector =
        ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f).apply {
            group(rotate = rotation, pivotX = 12f, pivotY = 12f) {
                addPath(
                    pathData = addPathNodes(path),
                    stroke = SolidColor(Color.Black),
                    strokeLineWidth = 2f,
                    strokeLineCap = StrokeCap.Round,
                    strokeLineJoin = StrokeJoin.Round,
                )
            }
        }.build()
}
