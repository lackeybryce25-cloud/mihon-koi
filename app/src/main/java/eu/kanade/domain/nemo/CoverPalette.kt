package eu.kanade.domain.nemo

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** The two colors a cover gives its fish, as ARGB. */
data class CoverPalette(val body: Int, val stripes: Int)

/**
 * The strongest color of a cover for the body and the next strongest, far enough round the color wheel, for the
 * stripes. A lighter body stands in for the stripes when there is no second color. Null for covers with too little
 * color, such as black and white ones, so the fish keeps the theme's colors.
 */
fun coverPalette(pixels: IntArray): CoverPalette? {
    val weights = DoubleArray(HUE_BUCKETS)
    val reds = DoubleArray(HUE_BUCKETS)
    val greens = DoubleArray(HUE_BUCKETS)
    val blues = DoubleArray(HUE_BUCKETS)

    pixels.forEach { pixel ->
        if ((pixel ushr ALPHA_SHIFT) < MIN_ALPHA) return@forEach
        val red = (pixel shr RED_SHIFT) and CHANNEL
        val green = (pixel shr GREEN_SHIFT) and CHANNEL
        val blue = pixel and CHANNEL
        val highest = max(red, max(green, blue))
        val lowest = min(red, min(green, blue))
        val value = highest / CHANNEL_MAX
        val saturation = if (highest == 0) 0.0 else (highest - lowest) / highest.toDouble()
        if (saturation < MIN_SATURATION || value < MIN_VALUE) return@forEach

        val degrees = hue(red, green, blue, highest, lowest)
        val bucket = (degrees / DEGREES * HUE_BUCKETS).toInt().coerceIn(0, HUE_BUCKETS - 1)
        val weight = saturation * value
        weights[bucket] += weight
        reds[bucket] += red * weight
        greens[bucket] += green * weight
        blues[bucket] += blue * weight
    }

    val totalWeight = weights.sum()
    if (totalWeight == 0.0 || totalWeight < pixels.size * MIN_COLORFUL_SHARE) return null

    fun average(bucket: Int): Int {
        val weight = weights[bucket]
        return argb(
            red = (reds[bucket] / weight).roundToInt(),
            green = (greens[bucket] / weight).roundToInt(),
            blue = (blues[bucket] / weight).roundToInt(),
        )
    }

    val strongest = weights.indices.maxBy { weights[it] }
    val second = weights.indices
        .filter { bucket -> wheelDistance(bucket, strongest) >= MIN_BUCKET_DISTANCE }
        .filter { bucket -> weights[bucket] >= weights[strongest] * MIN_SECOND_SHARE }
        .maxByOrNull { weights[it] }

    val body = average(strongest)
    return CoverPalette(body = body, stripes = second?.let(::average) ?: lighten(body))
}

private fun hue(red: Int, green: Int, blue: Int, highest: Int, lowest: Int): Double {
    val range = (highest - lowest).toDouble()
    val hue = when (highest) {
        red -> ((green - blue) / range) % SIX
        green -> (blue - red) / range + 2
        else -> (red - green) / range + 4
    } * SIXTY
    return if (hue < 0) hue + DEGREES else hue
}

private fun wheelDistance(first: Int, second: Int): Int {
    val apart = abs(first - second)
    return min(apart, HUE_BUCKETS - apart)
}

private fun lighten(color: Int): Int {
    fun mix(channel: Int) = (channel + (CHANNEL - channel) * LIGHTEN_SHARE).toInt()
    return argb(
        red = mix((color shr RED_SHIFT) and CHANNEL),
        green = mix((color shr GREEN_SHIFT) and CHANNEL),
        blue = mix(color and CHANNEL),
    )
}

private fun argb(red: Int, green: Int, blue: Int): Int =
    (CHANNEL shl ALPHA_SHIFT) or (red shl RED_SHIFT) or (green shl GREEN_SHIFT) or blue

private const val HUE_BUCKETS = 12
private const val MIN_BUCKET_DISTANCE = 2
private const val MIN_SECOND_SHARE = 0.15
private const val MIN_SATURATION = 0.25
private const val MIN_VALUE = 0.2
private const val MIN_COLORFUL_SHARE = 0.03
private const val MIN_ALPHA = 128
private const val LIGHTEN_SHARE = 0.55
private const val CHANNEL = 0xFF
private const val CHANNEL_MAX = 255.0
private const val ALPHA_SHIFT = 24
private const val RED_SHIFT = 16
private const val GREEN_SHIFT = 8
private const val DEGREES = 360.0
private const val SIXTY = 60.0
private const val SIX = 6.0
