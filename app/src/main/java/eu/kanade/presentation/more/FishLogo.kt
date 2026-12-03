package eu.kanade.presentation.more

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.PathParser

/**
 * The app's fish, drawn as a shape so it stays sharp at any size and takes the colors of the current theme.
 * The same outline is in the vector drawables `ic_fish` and `ic_splash_fish`.
 */
@Composable
fun FishLogo(
    modifier: Modifier = Modifier,
    bodyColor: Color = MaterialTheme.colorScheme.primary,
    markColor: Color = MaterialTheme.colorScheme.onPrimary,
    showMark: Boolean = true,
    stripeColor: Color? = null,
) {
    val body = remember { PathParser().parsePathString(BODY).toPath() }
    val mark = remember { PathParser().parsePathString(MARK).toPath() }

    Canvas(modifier = modifier.aspectRatio(WIDTH / HEIGHT)) {
        val factor = size.width / WIDTH
        scale(factor, factor, pivot = Offset.Zero) {
            drawPath(body, bodyColor)
            if (stripeColor != null) {
                clipPath(body) {
                    STRIPES.forEach { (left, width) ->
                        drawRect(stripeColor, topLeft = Offset(left, 0f), size = Size(width, HEIGHT))
                    }
                }
            }
            drawCircle(markColor, radius = EYE_RADIUS, center = Offset(EYE_X, EYE_Y))
            if (showMark) {
                translate(MARK_LEFT, MARK_TOP) {
                    scale(MARK_SCALE, MARK_SCALE, pivot = Offset.Zero) {
                        drawPath(mark, markColor)
                    }
                }
            }
        }
    }
}

private const val WIDTH = 120f
private const val HEIGHT = 80f
private const val EYE_X = 24f
private const val EYE_Y = 36f
private const val EYE_RADIUS = 3f
private const val MARK_LEFT = 35.3f
private const val MARK_TOP = 20.3f
private const val MARK_SCALE = 0.28f

/** Left edge and width of the bands on a clownfish. */
private val STRIPES = listOf(44f to 9f, 72f to 7f)

private const val BODY =
    "M10,40 C22,16 50,8 74,14 C88,18 98,30 102,40 L116,24 C112,32 110,36 110,40 C110,44 112,48 116,56 L10" +
        "2,40 C98,50 88,62 74,66 C50,72 22,64 10,40 Z"

/** The hiragana み, from the Mihon logo, in its own 148 by 141 box. */
private const val MARK =
    "M20.3,27.59L19.22,2.63C22.47,3.25 26.35,3.41 35.18,3.41C45.87,3.41 59.97,2.79 67.26,1.86C70.36,1.55 " +
        "71.6,1.08 73.61,0L90.35,14.26C88.8,16.43 88.34,17.36 86.63,21.7C85.24,25.11 78.88,44.79 76.4,53.16C8" +
        "7.87,55.48 94.22,57.19 102.9,60.75C103.99,53.16 104.14,49.13 104.14,35.33C104.14,31.77 103.99,29.75 " +
        "103.52,26.5L130.49,27.43C129.71,31.15 129.56,32.7 129.4,38.74C128.78,53.31 128.16,60.28 126.61,70.82" +
        "C137.31,76.25 137.31,76.25 142.73,79.19C145.52,80.74 146.14,81.05 148,81.67L139.01,110.65C134.67,106" +
        ".78 128.63,102.59 119.79,97.63C112.05,116.07 99.18,129.56 79.66,140.25C73.15,131.57 68.19,126.3 60.2" +
        "8,120.11C71.75,114.68 77.02,111.27 83.07,105.54C88.96,99.8 92.83,94.22 96.55,85.86C86.63,81.36 80.28" +
        ",79.35 69.27,77.02C62.92,95.93 57.81,108.02 53.31,115.3C47.27,125.06 39.05,130.18 29.6,130.18C22.32," +
        "130.18 14.88,126.92 9.45,121.35C3.25,114.99 0,106.16 0,95.93C0,80.74 7.28,67.57 19.99,59.35C28.21,54" +
        ".09 36.88,51.76 50.68,50.99C53.47,41.84 55.79,33.94 57.96,25.11C51.14,25.73 42.62,26.19 32.23,26.66C" +
        "26.66,26.81 24.8,26.97 20.3,27.59ZM43.86,74.7C36.57,75.94 32.23,78.26 28.36,83.22C25.42,86.63 24.02," +
        "90.66 24.02,95C24.02,99.8 26.35,103.37 29.29,103.37C32.85,103.37 36.88,95.31 43.86,74.7Z"
