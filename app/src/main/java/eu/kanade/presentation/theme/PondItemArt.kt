package eu.kanade.presentation.theme

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import eu.kanade.domain.nemo.PondAccessory

/**
 * One shape of an easter egg: a line [line] thick, or filled in when that is null. A null [color] is the color of the
 * fish. A dot is a very short line as thick as the dot is wide.
 */
internal class EggPart(val path: String, val color: Color?, val line: Float? = null) {
    val shape by lazy { parsePath(path) }
    val style = line?.let { Stroke(width = it, cap = StrokeCap.Round, join = StrokeJoin.Round) } ?: Fill
    val outline = Stroke(width = (line ?: 0f) + OUTLINE, cap = StrokeCap.Round, join = StrokeJoin.Round)

    /** Glass and light have no outline, so what is behind them stays clear. */
    val outlined = color == null || color.alpha == 1f
}

/** What a fish wears: its [parts], and the spot on the fish that [anchor] names, which they were drawn around. */
internal class EggItemArt(val anchor: PondAnchorPoint, val parts: List<EggPart>)

/** Draws [parts] with one dark outline around them all, so they read on any fish and any water. */
internal fun DrawScope.drawParts(parts: List<EggPart>, bodyColor: Color = Color.Unspecified) {
    parts.forEach { part -> if (part.outlined) drawPath(part.shape, EggColors.Outline, style = part.outline) }
    parts.forEach { part -> drawPath(part.shape, part.color ?: bodyColor, style = part.style) }
}

/** The spots the items below were drawn around, which were the first koi's. */
internal fun authoredAnchor(point: PondAnchorPoint): Offset = when (point) {
    PondAnchorPoint.HEAD_TOP -> Offset(30f, 19f)
    PondAnchorPoint.EYE -> Offset(24f, 36f)
    PondAnchorPoint.BACK -> Offset(60f, 12f)
    PondAnchorPoint.SPINE -> Offset(62f, 15f)
    PondAnchorPoint.MOUTH -> Offset(10f, 40f)
}

private const val OUTLINE = 2.2f

internal object EggColors {
    val Outline = Color(0xFF1B1D2A)
    val Ink = Color(0xFF222222)
    val White = Color(0xFFFFFFFF)
    val Gold = Color(0xFFF4C430)
    val GoldDark = Color(0xFFC9921A)
    val GoldLight = Color(0xFFFFF0A8)
    val Straw = Color(0xFFE8C26A)
    val StrawLight = Color(0xFFF6DE98)
    val StrawDark = Color(0xFFC79A42)
    val Red = Color(0xFFD23B34)
    val RedDark = Color(0xFF96221F)
    val Navy = Color(0xFF2E4A9E)
    val NavyDark = Color(0xFF1D2F6B)
    val Silver = Color(0xFFD3D9E1)
    val Steel = Color(0xFF8A93A1)
    val SteelDark = Color(0xFF545C69)
    val Brown = Color(0xFF8A5630)
    val BrownDark = Color(0xFF5A3519)
    val Pink = Color(0xFFF7B6C8)
    val HotPink = Color(0xFFFF5C8A)
    val HotPinkDark = Color(0xFFC93463)
    val Purple = Color(0xFF5B3A8C)
    val PurpleDark = Color(0xFF3A2260)
    val Sky = Color(0xFF4FB0F5)
    val SkyDark = Color(0xFF2C7FC0)
    val Cream = Color(0xFFF3E9D0)
    val CreamDark = Color(0xFFCDBE97)
    val Green = Color(0xFF4C9A3C)
    val GreenDark = Color(0xFF2D6325)
    val Lime = Color(0xFFA6DB4E)
    val Teal = Color(0xFF57B3AA)
    val TealDark = Color(0xFF2F7A73)
    val Orange = Color(0xFFF28A2C)
    val OrangeDark = Color(0xFFB85A14)
    val Black = Color(0xFF15151A)
    val Grey = Color(0xFF6B7078)
    val GreyDark = Color(0xFF43474E)
    val Mint = Color(0xFF8FEBDC)
    val MintDark = Color(0xFF4CB3A6)
    val Glass = Color(0xFFBFE6F5)
    val Skin = Color(0xFFF1C9A0)
    val Storm = Color(0xFF7C8594)
    val StormDark = Color(0xFF5B6371)
    val Wine = Color(0xFF7E1F3C)
}

/** Maps each item to its drawing, facing left like the fish. */
internal val PondItemArt: Map<PondAccessory, EggItemArt> = mapOf(
    PondAccessory.STRAW_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M9,18 C8,12 50,7 52,13 C54,19 12,26 9,18 Z", EggColors.Straw),
            EggPart("M11,19.5 C18,23 46,18.5 51.5,14 C50,20 14,25 11,19.5 Z", EggColors.StrawDark),
            EggPart("M18,15 C16,-1 41,-5 43,12 C36,16 25,17 18,15 Z", EggColors.StrawLight),
            EggPart("M17.9,14.8 L18.2,8.5 C26,11 35,9.5 42,6 L43,12 C36,16 25,17 17.9,14.8 Z", EggColors.Red),
            EggPart("M23,3 Q27,-1 33,-1", EggColors.White, line = 1.2f),
        ),
    ),
    PondAccessory.EYEPATCH to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M8,31 L46,20", EggColors.Ink, line = 2f),
            EggPart("M17,32 C20,29 28,28 31,31 C32,38 28,43 24,43 C19,43 16,38 17,32 Z", EggColors.Ink),
            EggPart("M20,34 Q23,32 27,32", EggColors.Grey, line = 1.1f),
        ),
    ),
    PondAccessory.HEADBAND to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M43,14 C50,8 55,8 60,3 C60,9 56,14 46,18 Z", EggColors.Navy),
            EggPart("M43,17 C51,16 57,19 63,17 C60,23 52,24 44,20 Z", EggColors.NavyDark),
            EggPart("M14,29 Q28,19 45,16.5", EggColors.Navy, line = 6.5f),
            EggPart("M21,19.5 L33,14 L35.5,20 L23.5,26 Z", EggColors.Silver),
            EggPart("M25.5,21.5 L31.5,18.5", EggColors.Steel, line = 1.3f),
        ),
    ),
    PondAccessory.SWORD to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M41,20 L66,-7", EggColors.Silver, line = 4.6f),
            EggPart("M43,17 L66,-8", EggColors.White, line = 1.3f),
            EggPart("M36,14.5 L47,24.5", EggColors.Gold, line = 3.4f),
            EggPart("M38,24 L33,29.5", EggColors.Brown, line = 4f),
            EggPart("M32,30.6 L32.1,30.6", EggColors.Gold, line = 4.8f),
        ),
    ),
    PondAccessory.CAT_EARS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,23 C16,14 18,8 21,4 C26,8 30,13 31,19 Z", null),
            EggPart("M32,18 C33,10 36,4 40,1 C43,6 45,12 44,18 Z", null),
            EggPart("M20.5,19.5 C20,15 20.5,12 22,9.5 C24.5,12 26.5,15 27.5,18.4 Z", EggColors.Pink),
            EggPart("M35.5,16 C36,12 37.5,9 39.4,6.5 C41,9.5 41.5,12.5 41,16 Z", EggColors.Pink),
        ),
    ),
    PondAccessory.BUNNY_EARS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,18 C14,4 15,-10 20,-13 C27,-10 29,4 29,17 Z", EggColors.White),
            EggPart("M32,16 C32,2 38,-12 44,-13 C48,-7 43,6 39,16 Z", EggColors.White),
            EggPart("M23.5,13 C19,3 19,-5 21,-8 C25,-4 26,5 26,13 Z", EggColors.Pink),
            EggPart("M34.8,12 C35.5,3 39,-6 42,-8 C43,-3 41,5 37.6,12 Z", EggColors.Pink),
        ),
    ),
    PondAccessory.CROWN to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M16,19 L14,4 L22,11 L29,-2 L35,9.5 L44,0 L43,15 C34,19 25,20 16,19 Z", EggColors.Gold),
            EggPart("M16,19 L15.4,14.6 C25,16 34,14.6 43.3,10.6 L43,15 C34,19 25,20 16,19 Z", EggColors.GoldDark),
            EggPart("M29,-2.5 L29.1,-2.5", EggColors.Red, line = 4f),
            EggPart("M14,3.5 L14.1,3.5", EggColors.Sky, line = 3.4f),
            EggPart("M44,-0.5 L44.1,-0.5", EggColors.Sky, line = 3.4f),
            EggPart("M29.5,11 L29.6,11", EggColors.Red, line = 4.2f),
        ),
    ),
    PondAccessory.MAGNIFIER to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M19,41 L30,53", EggColors.Brown, line = 4.4f),
            EggPart("M4,34 C4,22 22,22 22,34 C22,46 4,46 4,34 Z", EggColors.Glass),
            EggPart("M4,34 C4,22 22,22 22,34 C22,46 4,46 4,34 Z", EggColors.Gold, line = 2.4f),
            EggPart("M8,32 Q10,28 14,28", EggColors.White, line = 1.6f),
        ),
    ),
    PondAccessory.CHEF_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart(
                "M20,17 L18,6 C10,4 13,-7 21,-5 C23,-13 36,-14 38,-6 C46,-8 49,2 42,5 L42,14 C35,18 27,19 20,17 Z",
                EggColors.White,
            ),
            EggPart("M20,17 L19.3,13 C27,15 35,14 42,10 L42,14 C35,18 27,19 20,17 Z", EggColors.CreamDark),
            EggPart("M25,9 L24,2 M32,8.5 L32,1 M37.5,6.5 L38.5,1", EggColors.CreamDark, line = 1.1f),
        ),
    ),
    PondAccessory.GRAD_CAP to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M20,19 L20,10 L41,7 L41,16 C34,19 27,20 20,19 Z", EggColors.NavyDark),
            EggPart("M8,7 L29,-3 L54,3 L33,13 Z", EggColors.Navy),
            EggPart("M31,5 L49,6 L50,17", EggColors.Gold, line = 1.5f),
            EggPart("M48,16 L52,16 L53,24 L47,24 Z", EggColors.Gold),
        ),
    ),
    PondAccessory.WITCH_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M8,19 C10,12 48,5 53,11 C54,17 14,26 8,19 Z", EggColors.PurpleDark),
            EggPart(
                "M19,16.5 C21,4 26,-8 40,-17 C39,-11 45,-10 47,-6 C41,-7 38,-3 42,11 C35,16 26,18 19,16.5 Z",
                EggColors.Purple,
            ),
            EggPart("M19,16.5 L20.3,10.5 C28,12 35,10 40.6,6 L42,11 C35,16 26,18 19,16.5 Z", EggColors.Gold),
            EggPart("M26,3 Q29,-4 34,-9", EggColors.White, line = 1.1f),
            EggPart("M28,9.5 L35,7.2 L36.2,12.2 L29.5,14.6 Z", EggColors.GoldDark),
        ),
    ),
    PondAccessory.HORNS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M20,23 C12,18 8,8 13,-3 C15,6 21,11 29,17 Z", EggColors.Red),
            EggPart("M33,17 C36,10 42,8 47,-5 C52,6 48,14 42,19 Z", EggColors.Red),
            EggPart("M12.6,8 Q15,14 21,18 M47.5,5 Q46,11 40,16", EggColors.RedDark, line = 1.8f),
        ),
    ),
    PondAccessory.HALO to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M12,1 C12,-6 48,-8 48,-1 C48,6 12,8 12,1 Z", EggColors.Gold, line = 3.4f),
            EggPart("M15,-1 C20,-4.5 38,-5.5 45,-2.5", EggColors.GoldLight, line = 1.2f),
        ),
    ),
    PondAccessory.SUNGLASSES to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M31,33 L48,27", EggColors.Ink, line = 2.2f),
            EggPart("M12,31 L34,28.5 C35,36 31,42 25,42 C18,43 13,38 12,31 Z", EggColors.Ink),
            EggPart("M8,32 L13,31.4 C13.4,36 14.5,38 16,40 C11,40.6 8.4,37 8,32 Z", EggColors.Ink),
            EggPart("M17,34 L23,33.2", EggColors.White, line = 1.4f),
        ),
    ),
    PondAccessory.ANTENNA to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,19 C22,11 38,9 39,16 C34,19 28,20 22,19 Z", EggColors.Steel),
            EggPart("M30,12 L34,-6", EggColors.Silver, line = 2.2f),
            EggPart("M27,2 L38,0", EggColors.Silver, line = 1.6f),
            EggPart("M34.4,-8 L34.5,-8", EggColors.Red, line = 7.2f),
            EggPart("M33.4,-9 L33.5,-9", EggColors.Pink, line = 2f),
        ),
    ),
    PondAccessory.BOW to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M34,11 C27,1 15,1 14,8 C13,17 20,23 34,15 Z", EggColors.HotPink),
            EggPart("M36,10 C40,-1 53,-3 55,4 C56,13 48,18 37,15 Z", EggColors.HotPink),
            EggPart("M31,11.5 L22,9 M40,10 L49,6", EggColors.HotPinkDark, line = 1.6f),
            EggPart("M30,9 L39,6.5 L41,15 L32,17.5 Z", EggColors.Pink),
        ),
    ),
    PondAccessory.PARTY_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,20 L33,-11 L43,15 C35,20 26,21.5 17,20 Z", EggColors.Sky),
            EggPart("M23,9 L37.5,2 M20,15.5 L41,8.5", EggColors.GoldLight, line = 2.2f),
            EggPart("M33,-12 L33.1,-12", EggColors.HotPink, line = 7.2f),
            EggPart("M30,12.5 L30.1,12.5", EggColors.White, line = 2.6f),
        ),
    ),
    PondAccessory.SANTA_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,17 C19,-2 38,-9 55,4 L51,9 C46,4 43,6 43,14 Z", EggColors.Red),
            EggPart("M27,3 Q34,-2 43,.5", EggColors.RedDark, line = 1.6f),
            EggPart("M16,19.5 Q30,20 43,14", EggColors.White, line = 6.4f),
            EggPart("M54,8 L54.1,8", EggColors.White, line = 8.8f),
        ),
    ),
    PondAccessory.SLEEP_CAP to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M18,17 C20,0 42,-7 57,8 L52,12 C47,7 43,8 42,14 Z", EggColors.Sky),
            EggPart("M25,8 L31,14 M33,2 L38,10", EggColors.White, line = 2f),
            EggPart("M17,19 Q30,20 43,14.5", EggColors.White, line = 5f),
            EggPart("M55,12 L55.1,12", EggColors.White, line = 7.2f),
            EggPart("M58,-6 L65,-7 L59,1 L66,0", EggColors.White, line = 1.9f),
            EggPart("M68,-14 L73,-14.6 L69,-9 L74,-9.6", EggColors.White, line = 1.6f),
        ),
    ),
    PondAccessory.RAIN_CLOUD to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M18,10 C9,9 11,-3 20,-1 C22,-11 38,-12 40,-3 C50,-5 52,8 42,9 Z", EggColors.Storm),
            EggPart("M18,10 C13.5,9.6 12,6 13,3 C20,6 40,7 47.6,2 C48,6 46,8.6 42,9 Z", EggColors.StormDark),
            EggPart("M22,14 L20,20 M31,14 L29,21 M40,13 L38,19", EggColors.Sky, line = 2f),
        ),
    ),
    PondAccessory.CROSSED_SWORDS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,-10 L40,13", EggColors.Silver, line = 3.8f),
            EggPart("M45,-12 L22,13", EggColors.Silver, line = 3.8f),
            EggPart("M18,-10 L38,10 M44,-12 L25,9", EggColors.White, line = 1f),
            EggPart("M34,14.5 L43,6 M27.5,15 L18.5,7", EggColors.Gold, line = 3f),
            EggPart("M41,14 L45,18 M21,14 L17,18", EggColors.Brown, line = 3.8f),
        ),
    ),
    PondAccessory.SHACKLE to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M12,24 C12,18 27,15 27,20 C27,26 12,29 12,24 Z", EggColors.Steel, line = 3.6f),
            EggPart("M33,18 C33,12 48,10 48,15 C48,21 33,23 33,18 Z", EggColors.Steel, line = 3.6f),
            EggPart("M27,21 C28,26 32,25 33,19", EggColors.Silver, line = 2.6f),
            EggPart("M48,15 L54,8 M56,6 L61,2", EggColors.Silver, line = 2.6f),
        ),
    ),
    PondAccessory.LAUREL to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M14,24 Q28,12 47,14", EggColors.GoldDark, line = 1.6f),
            EggPart(
                "M14,24 C10,20 10,16 12,13 C16,16 17,20 14,24 Z M19,20.5 C16,16 17,11 20,8.5 C23,12 23,17 " +
                    "19,20.5 Z M26,17 C24,12 26,7 29.5,5 C32,9 30.5,14 26,17 Z M34,14.8 C33,10 36,5.5 40,4 " +
                    "C41.5,8.5 39,13 34,14.8 Z M42,14 C42.5,9.5 46,6.5 50,6 C50.5,10.5 47,13.8 42,14 Z",
                EggColors.Gold,
            ),
            EggPart(
                "M18,23 C22,24 26,23 28,20 C24,18.5 20,19.5 18,23 Z M27,19.5 C31,21 36,20 38,17 C34,15 30,16 " +
                    "27,19.5 Z M37,16.8 C41,18.6 46,18 48.5,15.4 C45,13.4 40,14 37,16.8 Z",
                EggColors.GoldDark,
            ),
        ),
    ),
    PondAccessory.SKULL_HELM to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M15,20 C10,4 22,-8 34,-6 C46,-4 50,8 43,16 L41,22 L22,26 Z", EggColors.Cream),
            EggPart(
                "M20,11 C20,6 28,6 28,12 C27,17 21,17 20,11 Z M33,9 C33,4 41,4 41,9 C41,14 34,15 33,9 Z",
                EggColors.Ink,
            ),
            EggPart("M29.5,14 L32,18.5 L28.5,19 Z", EggColors.Ink),
            EggPart("M26,20.5 L27,25 M31,19.5 L32,24 M36,18.4 L37,23", EggColors.CreamDark, line = 1.4f),
            EggPart("M20,1 Q26,-4 32,-3.6", EggColors.White, line = 1.4f),
        ),
    ),
    PondAccessory.HARD_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,17 C16,0 42,-5 44,12 Z", EggColors.Gold),
            EggPart("M26,-1.5 L34,-3 L35,8 L27,10 Z", EggColors.GoldLight),
            EggPart("M12,20 Q30,20 48,12", EggColors.GoldDark, line = 4.2f),
            EggPart("M20,10 Q21,4 24,1", EggColors.White, line = 1.5f),
        ),
    ),
    PondAccessory.GAS_MASK to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M34,31 L48,24 M34,40 L47,42", EggColors.Ink, line = 2.4f),
            EggPart("M6,36 C6,26 32,22 36,32 C37,44 26,50 16,48 C8,47 6,42 6,36 Z", EggColors.GreyDark),
            EggPart("M24,35 L24.1,35", EggColors.Ink, line = 13.2f),
            EggPart("M24,35 L24.1,35", EggColors.Glass, line = 10f),
            EggPart("M21.5,33.5 Q23,31.6 25.5,31.8", EggColors.White, line = 1.3f),
            EggPart("M10,43 L10.1,43", EggColors.Steel, line = 11.2f),
            EggPart("M7.5,43 L12.5,43 M8,45.4 L12,45.4 M8,40.6 L12,40.6", EggColors.SteelDark, line = 1.1f),
        ),
    ),
    PondAccessory.MUSHROOM to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M25,18 L26,7 L35,6 L37,15 Z", EggColors.Cream),
            EggPart("M12,9 C12,-9 46,-14 49,4 C38,10 22,12 12,9 Z", EggColors.Red),
            EggPart("M12,9 C22,8 38,5.5 48.8,1 C49,2 49,3 49,4 C38,10 22,12 12,9 Z", EggColors.RedDark),
            EggPart("M22,1 L22.1,1", EggColors.White, line = 5.4f),
            EggPart("M32,-3 L32.1,-3", EggColors.White, line = 6f),
            EggPart("M41,1 L41.1,1", EggColors.White, line = 4.4f),
            EggPart("M44,16 L44.5,11 L48.5,10.4 L49.5,14.6 Z", EggColors.Cream),
            EggPart("M39.5,12 C39.5,4 52,2 54,9 C50,12 44,13 39.5,12 Z", EggColors.Orange),
        ),
    ),
    PondAccessory.BLACK_ORB to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M31,3 L31.1,3", EggColors.Black, line = 24.8f),
            EggPart("M22.5,-1 Q26,-7 33,-7", EggColors.White, line = 2.2f),
            EggPart("M23,8 Q30,14 39,9", EggColors.GreyDark, line = 1.6f),
            EggPart("M25,3 L37,1.4 M25.4,6 L34,4.8", EggColors.Lime, line = 1.3f),
        ),
    ),
    PondAccessory.GOLD_NUGGET to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,17 L15,8 L22,0 L31,1 L37,-3 L45,3 L45,12 L38,16 Z", EggColors.Gold),
            EggPart("M22,0 L31,1 L28,8 L18,9 Z", EggColors.GoldLight),
            EggPart("M37,-3 L45,3 L45,12 L36,8 Z", EggColors.GoldDark),
            EggPart("M49,-8 L49,0 M45,-4 L53,-4", EggColors.White, line = 1.6f),
        ),
    ),
    PondAccessory.CRYSTALS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M16,20 L13,6 L19,0 L25,6 L26,18 Z", EggColors.MintDark),
            EggPart("M24,18 L24,-6 L31,-15 L38,-6 L37,15 Z", EggColors.Mint),
            EggPart("M37,16 L39,2 L45,-3 L50,4 L45,14 Z", EggColors.MintDark),
            EggPart("M31,-15 L31,16.5 L24,18 L24,-6 Z", EggColors.White),
            EggPart("M19,2 L20,18 M44.6,0 L42,14", EggColors.Mint, line = 1.4f),
        ),
    ),
    PondAccessory.BLADE_RING to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart(
                "M62,-14 L66,-9 L72,-11 L73,-5 L79,-3 L76,2 L80,7 L74,9 L74,15 L68,14 L62,18 L56,14 L50,15 " +
                    "L50,9 L44,7 L48,2 L45,-3 L51,-5 L52,-11 L58,-9 Z",
                EggColors.Silver,
            ),
            EggPart("M62,2 L62.1,2", EggColors.Steel, line = 20f),
            EggPart("M62,2 L62.1,2", EggColors.Orange, line = 9.2f),
            EggPart("M62,2 L62.1,2", EggColors.Ink, line = 3.4f),
        ),
    ),
    PondAccessory.NOTEBOOK to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M20,14 L17,-10 L39,-14 L43,10 Z", EggColors.Black),
            EggPart("M40.6,-13.6 L42.4,-12 L46,9 L43,10 Z", EggColors.Cream),
            EggPart("M22,-4.5 L36,-7 M23,0 L34,-2 M23.6,4.6 L37,2.2", EggColors.White, line = 1.4f),
            EggPart("M50,12 L58,-12", EggColors.Silver, line = 2.6f),
            EggPart("M50,12 L49,16", EggColors.Ink, line = 1.8f),
        ),
    ),
    PondAccessory.FOOTBALL_HELMET to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M12,25 C8,4 26,-8 40,-2 C50,2 52,14 46,22 L36,22 L34,16 L20,20 L20,27 Z", EggColors.Navy),
            EggPart("M12.4,16 C20,15 28,13 35,9.6 L36.6,16.6 C28,20 21,22 13,23.6 Z", EggColors.Lime),
            EggPart("M9,28 L20,31 L21,24", EggColors.White, line = 2.4f),
            EggPart("M30,-4.4 Q41,0 44,16", EggColors.White, line = 3f),
            EggPart("M17,8 Q20,1 26,-2", EggColors.Sky, line = 1.6f),
        ),
    ),
    PondAccessory.OPEN_BOOK to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M30,13 L11,11 L11,-7 L30,-3 L49,-7 L49,11 Z", EggColors.Brown),
            EggPart("M30,10.5 C25,6 18,6 13.5,8 L13.5,-8 C19,-10 25,-8 30,-3.5 Z", EggColors.Cream),
            EggPart("M30,10.5 C35,6 42,6 46.5,8 L46.5,-8 C41,-10 35,-8 30,-3.5 Z", EggColors.White),
            EggPart("M17,-3 L26,-.6 M17,1.4 L26,3.6 M34,-.6 L43,-3 M34,3.6 L40,2", EggColors.Brown, line = 1.2f),
            EggPart("M42,8 L45,7.6 L45,15 L43.4,13 L42,15 Z", EggColors.Red),
        ),
    ),
    PondAccessory.BLOOD_WINGS to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart(
                "M66,15 C64,-2 76,-16 96,-18 C92,-12 93,-8 97,-5 C91,-4 90,0 92,4 C85,4 82,10 78,16 Z",
                EggColors.Wine,
            ),
            EggPart(
                "M54,15 C48,-6 58,-22 80,-26 C76,-19 77,-14 82,-12 C75,-10 74,-5 77,-1 C70,-1 69,5 71,9 C65,8 " +
                    "64,12 64,16 Z",
                EggColors.Red,
            ),
            EggPart("M58,11 C56,-3 62,-13 72,-18 M60,4 L72,-1.5 M59.6,-3 L75,-11", EggColors.RedDark, line = 1.5f),
        ),
    ),
    PondAccessory.HARPOON to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M19,23 L64,-11", EggColors.Brown, line = 3.6f),
            EggPart("M60,-8 L76,-20", EggColors.Silver, line = 3f),
            EggPart("M80,-23 L66,-20 L72,-15 L74,-9 Z", EggColors.Silver),
            EggPart("M32,12 C40,20 52,11 46,2", EggColors.StrawLight, line = 2f),
            EggPart("M34,8 L38.4,13.6 M37,5.6 L41.6,11.4 M40,3.4 L44.6,9.2", EggColors.StrawLight, line = 2f),
        ),
    ),
    PondAccessory.SURGEON_CAP to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M15,20 C11,-1 43,-7 46,15 Z", EggColors.Teal),
            EggPart("M14,21 Q30,20 46,15", EggColors.TealDark, line = 4.4f),
            EggPart("M45,15 L56,8 L57,14 Z M45,17 L57,19 L53,24 Z", EggColors.TealDark),
            EggPart("M30,0 L31,10 M25.4,6 L35.8,4", EggColors.White, line = 2.8f),
        ),
    ),
    PondAccessory.BUGLE to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M50,1 C60,-7 60,15 40,12 L24,10", EggColors.GoldDark, line = 3.2f),
            EggPart("M50,1 L20,4", EggColors.Gold, line = 4f),
            EggPart("M23,0 C14,-1 8,-6 4,-12 L4,20 C8,14 14,9 23,8.6 Z", EggColors.Gold),
            EggPart("M4,-12 L4,20", EggColors.GoldLight, line = 2.6f),
            EggPart("M32,2 L32,-4 M38,1.4 L38,-5 M44,.8 L44,-5", EggColors.Silver, line = 2.6f),
            EggPart("M12,1 Q17,3.4 22,3", EggColors.White, line = 1.4f),
        ),
    ),
    PondAccessory.PHONE to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M7,-7 L47,-13.4 L50.6,8 L10.4,14.4 Z", EggColors.Ink),
            EggPart("M11.6,-5.4 L45.4,-10.8 L48,5.8 L14.4,11.2 Z", EggColors.Sky),
            EggPart("M13.7,7 L23,-1 L30,4 L37,-5 L46.8,-1.6 L48,5.8 L14.4,11.2 Z", EggColors.SkyDark),
            EggPart(
                "M16.5,1 L15.9,-2.6 L19.5,-3.2 M38,-6.4 L41.6,-7 L42.2,-3.4 M43.2,.4 L43.8,4 L40.2,4.6 " +
                    "M21.7,7.5 L18.1,8.1 L17.5,4.5",
                EggColors.White,
                line = 1.4f,
            ),
            EggPart("M21.5,-2.2 L21.6,-2.2", EggColors.Red, line = 4f),
        ),
    ),
    PondAccessory.PENCIL to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M36,17 L62,-4.6", EggColors.Gold, line = 7f),
            EggPart("M34.6,15.2 L60.6,-6.4", EggColors.GoldLight, line = 1.8f),
            EggPart("M38,19 L64,-2.6", EggColors.GoldDark, line = 1.8f),
            EggPart("M61.6,-4.4 L64,-6.4", EggColors.Silver, line = 7.4f),
            EggPart("M66,-8 L67.4,-9.2", EggColors.HotPink, line = 7.2f),
            EggPart("M24,27 L32.6,12.8 L39.6,21.2 Z", EggColors.Cream),
            EggPart("M24,27 L27.4,21.4 L30.2,24.8 Z", EggColors.Ink),
        ),
    ),
    PondAccessory.SHINOBI_SCARF to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M34,24 L70,-8", EggColors.Ink, line = 4.2f),
            EggPart("M37,20 L69,-8.4", EggColors.Steel, line = 1.2f),
            EggPart("M34,24 L42,17", EggColors.OrangeDark, line = 4.6f),
            EggPart("M44,21 L38,13.6", EggColors.Gold, line = 3f),
            EggPart("M42,19 C54,12 60,22 76,11 C74,20 62,28 48,25 Z", EggColors.RedDark),
            EggPart("M43,21 C54,20 62,32 80,24 C75,34 58,37 44,28 Z", EggColors.OrangeDark),
            EggPart("M38,14 C47,18 49,26 46,33 C41,33 37,28 35,21 Z", EggColors.Orange),
        ),
    ),
    PondAccessory.ALIEN_ANTENNAE to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M23,17 C18,6 22,-4 12,-9", EggColors.Green, line = 3f),
            EggPart("M33,15 C32,3 40,-4 40,-13", EggColors.Green, line = 3f),
            EggPart("M11,-10 L11.1,-10", EggColors.Lime, line = 8.8f),
            EggPart("M40.4,-14.6 L40.5,-14.6", EggColors.Lime, line = 8.8f),
            EggPart("M9.6,-11.4 L9.7,-11.4", EggColors.White, line = 2.6f),
            EggPart("M39,-16 L39.1,-16", EggColors.White, line = 2.6f),
        ),
    ),
    PondAccessory.ROSE to EggItemArt(
        PondAnchorPoint.MOUTH,
        listOf(
            EggPart("M20,47 Q8,49 -4,40", EggColors.Green, line = 2.2f),
            EggPart("M6,47 C6,53 11,56 16,54 C15,49 11,46 6,47 Z", EggColors.GreenDark),
            EggPart("M-13,38 C-14,29 -5,26 0,30 C6,32 5,42 -2,44 C-8,45 -12,43 -13,38 Z", EggColors.Red),
            EggPart("M-8,36 C-8,31 -1,31 -1,35 C-1,39 -6,39 -6,36.4", EggColors.RedDark, line = 1.7f),
            EggPart("M-10.4,33 Q-8,30 -5,29.8", EggColors.Pink, line = 1.3f),
        ),
    ),
    PondAccessory.ONI_MASK to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart(
                "M22,5 C16,-1 15,-8 19,-14 C21,-8 25,-5 29,-1 Z M39,-2 C39,-8 43,-12 49,-14 C49,-7 47,0 43,4 Z",
                EggColors.Cream,
            ),
            EggPart(
                "M20,12 C18,-2 28,-6 35,-6 C45,-6 50,2 48,11 C46,21 36,25 31,24 C25,23 21,19 20,12 Z",
                EggColors.Red,
            ),
            EggPart("M24,5 L31,8 M45,3 L38,7.4", EggColors.Ink, line = 2.6f),
            EggPart("M28.4,10.6 L28.5,10.6", EggColors.Gold, line = 4f),
            EggPart("M41,9.4 L41.1,9.4", EggColors.Gold, line = 4f),
            EggPart("M26,16 Q35,20 44,14 Q42,22 34,22 Q28,22 26,16 Z", EggColors.Ink),
            EggPart("M28.5,17.4 L30,12.6 L32,18.4 Z M38,18 L40.6,12.2 L41.6,16.2 Z", EggColors.White),
            EggPart("M19,14 L12,20 M48,10 L56,8", EggColors.Wine, line = 1.8f),
        ),
    ),
    PondAccessory.BUTTERFLY_BOW to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M33,9 C26,-8 8,-10 8,1 C8,9 20,13 33,12 Z", EggColors.Sky),
            EggPart("M33,12 C20,13 12,18 16,24 C21,28 31,22 34,14 Z", EggColors.SkyDark),
            EggPart("M36,8 C37,-10 54,-15 58,-5 C60,4 49,11 37,11 Z", EggColors.Sky),
            EggPart("M37,11 C50,9 59,12 57,19 C52,24 41,20 37,14 Z", EggColors.SkyDark),
            EggPart("M17,1 L17.1,1", EggColors.White, line = 5.2f),
            EggPart("M50,-3 L50.1,-3", EggColors.White, line = 5.2f),
            EggPart("M34,6 L36.6,16", EggColors.Ink, line = 4f),
            EggPart("M34,5 L29,-6 M35.4,5 L38,-7", EggColors.Ink, line = 1.3f),
        ),
    ),
    PondAccessory.PULL_CORD to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M62,15 C58,5 70,3 66,-6", EggColors.Ink, line = 2f),
            EggPart("M56,-7 L76,-9", EggColors.Orange, line = 6f),
            EggPart("M57,-8.6 L75,-10.4", EggColors.White, line = 1.3f),
            EggPart("M62,15 L62.1,15", EggColors.SteelDark, line = 6.8f),
        ),
    ),
    PondAccessory.GLASSES to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M31,32 L50,25", EggColors.SteelDark, line = 2f),
            EggPart("M15.4,36 C15.4,25 32.6,25 32.6,36 C32.6,47 15.4,47 15.4,36 Z", EggColors.SteelDark, line = 2.4f),
            EggPart("M15.4,35 C12,33 9,34 7,36", EggColors.SteelDark, line = 2f),
            EggPart("M19,32.4 Q20.6,30 23.6,29.6", EggColors.White, line = 1.4f),
            EggPart("M14,24 Q22,18 32,21", EggColors.Silver, line = 3.4f),
        ),
    ),
    PondAccessory.KEYS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M18,8 C18,-6 42,-8 42,6 C42,18 18,20 18,8 Z", EggColors.Gold, line = 3f),
            EggPart("M34,16 L38,30 M38,26 L42.6,24.6 M39,30 L43,29", EggColors.Gold, line = 2.8f),
            EggPart("M40,12 L50,23 M46,19 L49.6,16 M49.6,22.6 L53,19.6", EggColors.Silver, line = 2.8f),
            EggPart("M20,14 L27,17 L20,31 L13,28 Z", EggColors.Red),
            EggPart("M22.4,17.4 L22.5,17.4", EggColors.White, line = 2.4f),
        ),
    ),
    PondAccessory.SHOCK_SPEAR to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,26 L62,-10", EggColors.SteelDark, line = 3.8f),
            EggPart("M38,8 L46,18 M44,2.6 L52,12.6", EggColors.Brown, line = 3.4f),
            EggPart("M58,-10 L63,-5 L82,-22 Z", EggColors.Silver),
            EggPart("M58,-22 L63,-15 L59,-13 L66,-3 M76,-12 L79,-5 L75,-4 L79,4", EggColors.Gold, line = 2.2f),
        ),
    ),
    PondAccessory.SWORD_CAMERA to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M28,22 L52,-6", EggColors.Silver, line = 5f),
            EggPart("M29.6,19 L52,-7", EggColors.White, line = 1.5f),
            EggPart("M23,16 L35,27", EggColors.Gold, line = 3.8f),
            EggPart("M25,25 L20,31", EggColors.Navy, line = 4.4f),
            EggPart("M44,-10 L64,-18 L70,-3 L50,5 Z", EggColors.Ink),
            EggPart("M47,-8 L62.4,-14.2 L66.4,-4 L51,2 Z", EggColors.Sky),
            EggPart("M56.8,-6.2 L56.9,-6.2", EggColors.White, line = 6.4f),
            EggPart("M56.8,-6.2 L56.9,-6.2", EggColors.Red, line = 3.2f),
        ),
    ),
    PondAccessory.POMPADOUR to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M42,19 C52,19 58,11 55,3 C50,-3 42,-2 38,4 Z", EggColors.GoldDark),
            EggPart(
                "M46,15 C40,21 28,20 20,17 C18,13 15,12 10,12 C-3,11 -6,-6 4,-14 C16,-22 38,-15 45,-4 C50,4 " +
                    "51,11 46,15 Z",
                EggColors.Gold,
            ),
            EggPart(
                "M4,-5 C6,-13 20,-15 32,-7 M6,3 C10,-7 24,-7 36,2 M17,9 C22,2 32,4 41,11",
                EggColors.GoldDark,
                line = 1.9f,
            ),
            EggPart("M6,-11 Q12,-17 22,-15.4", EggColors.GoldLight, line = 2f),
        ),
    ),
    PondAccessory.KATANA to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M46,21 C58,12 68,2 76,-12", EggColors.Silver, line = 3.8f),
            EggPart("M48,18 C58,10 67,1 75,-11.6", EggColors.White, line = 1.1f),
            EggPart("M41.6,16.8 L50,25", EggColors.Gold, line = 3.4f),
            EggPart("M45,22 L33,32", EggColors.Navy, line = 4.6f),
            EggPart("M41,27.6 L39,23.6 M37.6,30.4 L35.6,26.4", EggColors.White, line = 1.2f),
        ),
    ),
    PondAccessory.GUITAR to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M66,10 L96,-18", EggColors.BrownDark, line = 4.6f),
            EggPart("M94,-16 L102,-22", EggColors.Ink, line = 6f),
            EggPart(
                "M44,16 C40,6 50,2 55,6 C57,-1 67,-3 71,3 C75,10 69,14 68,18 C69,26 60,31 54,28 C46,27 45,22 44,16 Z",
                EggColors.Red,
            ),
            EggPart("M52,14 C54,8 62,6 65,10 C66,16 60,22 55,22 C52,20 51,17 52,14 Z", EggColors.White),
            EggPart("M57,17 L97,-19", EggColors.Silver, line = 1.2f),
            EggPart("M54,21 L59,26", EggColors.Ink, line = 2.4f),
        ),
    ),
    PondAccessory.PAPER_MASK to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M36,28 L52,20 M36,38 L50,40", EggColors.CreamDark, line = 2f),
            EggPart("M9,26 C16,19 32,17 38,22 C41,32 39,44 33,49 C24,54 12,51 9,45 C7,38 7,32 9,26 Z", EggColors.Cream),
            EggPart("M20,34 C20,30 28,29.6 28.4,34 C28,38 20.4,38 20,34 Z", EggColors.Ink),
            EggPart("M13,35 L13.1,35", EggColors.Ink, line = 3.6f),
            EggPart("M14,24.6 Q24,20.4 35,23.4 M12,46 Q22,50 33,45.6", EggColors.CreamDark, line = 1.6f),
        ),
    ),
    PondAccessory.FEDORA to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M6,20 C10,14 48,6 56,11 C56,17 16,28 6,20 Z", EggColors.BrownDark),
            EggPart(
                "M17,17 C15,4 22,-7 28,-4 C31,-2 34,-8 39,-7 C45,-5 46,4 46,11 C36,17 26,19 17,17 Z",
                EggColors.Brown,
            ),
            EggPart("M17,17 L16.6,11.4 C27,13 37,10 45.8,5 L46,11 C36,17 26,19 17,17 Z", EggColors.Ink),
            EggPart("M22,3 Q24,-1 27,-1", EggColors.Straw, line = 1.4f),
        ),
    ),
    PondAccessory.AMPHORA to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M24,19 C14,8 17,-5 26,-7 L26,-13 L38,-14 L38,-8 C47,-6 50,7 39,17 Z", EggColors.Orange),
            EggPart("M26,-11 C16,-12 14,-2 19,1 M38,-12 C48,-13 51,-3 46.4,-.6", EggColors.OrangeDark, line = 2.8f),
            EggPart("M18.8,2 Q32,5 46.6,.4 M20,8 Q32,11 45.4,6.4", EggColors.Ink, line = 1.8f),
            EggPart("M22,5.4 L26,3.6 L29,6.6 L33,4 L36.6,6 L40,3 L44,4.2", EggColors.Cream, line = 1.3f),
            EggPart("M25,-14 L39,-15", EggColors.OrangeDark, line = 3f),
        ),
    ),
    PondAccessory.JUDO_BELT to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M42,21 C50,11 74,11 82,21", EggColors.Ink, line = 7.6f),
            EggPart("M44,18.4 C52,9.4 72,9.4 80,18.4", EggColors.Grey, line = 1.3f),
            EggPart("M57,14 C54,24 50,32 46,38 L54,42 C59,35 63,26 65,16 Z", EggColors.Ink),
            EggPart("M61,15 C64,25 69,33 74,39 L81,34 C76,28 72,21 70,13 Z", EggColors.Ink),
            EggPart("M48.6,33.4 L56,37.4 M71.6,34.2 L78,29.6", EggColors.Gold, line = 2.6f),
            EggPart("M55,6 L69,5.4 L71,17 L56,18 Z", EggColors.Ink),
            EggPart("M58,9.4 L67,9", EggColors.Grey, line = 1.4f),
        ),
    ),
    PondAccessory.TENNIS_RACKET to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M34,21 L50,4", EggColors.Red, line = 4.4f),
            EggPart("M44,2 C40,-10 54,-26 66,-20 C76,-13 66,4 52,8 C48,8 45,6 44,2 Z", EggColors.White),
            EggPart(
                "M49,-6 L62,4 M54,-13 L67,-3 M60,-18 L70,-9 M47,2 L63,-20 M53,6 L70,-14",
                EggColors.Steel,
                line = 1f,
            ),
            EggPart("M44,2 C40,-10 54,-26 66,-20 C76,-13 66,4 52,8 C48,8 45,6 44,2 Z", EggColors.Navy, line = 3f),
        ),
    ),
    PondAccessory.LEAF_CROWN to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart(
                "M26,17 C14,14 8,6 7,-2 C16,0 24,6 29,14 Z M34,15 C36,4 44,-2 54,-3 C53,6 46,14 38,16 Z",
                EggColors.GreenDark,
            ),
            EggPart(
                "M27,16 C19,6 19,-6 24,-14 C31,-7 33,4 31,15 Z M31,15 C32,4 37,-6 44,-12 C47,-3 43,9 36,16 Z",
                EggColors.Green,
            ),
            EggPart("M25,-6 L28,10 M42,-5 L35,11", EggColors.Lime, line = 1.4f),
            EggPart("M12,16 C10,24 20,26 20,19 C20,14 13,12 12,16 Z", EggColors.Silver, line = 2.2f),
            EggPart("M20,18 L28,16", EggColors.SteelDark, line = 3f),
        ),
    ),
    PondAccessory.GOGGLES to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart("M30,33 L52,24", EggColors.Brown, line = 4.6f),
            EggPart("M8,30 C14,24 30,22 34,28 C36,36 32,43 26,44 C18,45 9,42 8,36 Z", EggColors.Brown),
            EggPart("M24,35.4 L24.1,35.4", EggColors.Gold, line = 14f),
            EggPart("M24,35.4 L24.1,35.4", EggColors.Glass, line = 10f),
            EggPart("M20.6,34.4 Q22,31.4 25.4,31.4", EggColors.White, line = 1.6f),
            EggPart("M8.4,32 C11,30.6 14,30.6 15.6,32 L15.6,39.4 C12,40 9.4,39 8.4,37 Z", EggColors.Glass),
        ),
    ),
    PondAccessory.BERET to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M12,16 C4,8 12,-4 28,-7 C44,-9 56,-2 54,6 C52,13 40,12 36,13 C28,16 20,19 12,16 Z", EggColors.Red),
            EggPart(
                "M12,16 C9,13.4 8.4,10 9.4,7 C20,11 42,8 53.6,3 C54.6,8 51,11.6 44,12.2 C32,13 22,19.6 12,16 Z",
                EggColors.RedDark,
            ),
            EggPart("M31,-7 L33,-12", EggColors.RedDark, line = 2.6f),
            EggPart("M18,1 Q24,-3.4 31,-3.6", EggColors.Pink, line = 1.4f),
        ),
    ),
    PondAccessory.PEN_NIB to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M42,8 L66,-14", EggColors.Ink, line = 6f),
            EggPart("M41,6 L64,-15", EggColors.Grey, line = 1.4f),
            EggPart("M20,28 C22,18 28,8 40,1 L48,10 C42,20 32,26 20,28 Z", EggColors.Silver),
            EggPart("M40,1 L48,10 L44,14.6 L35.6,4.6 Z", EggColors.Gold),
            EggPart("M20,28 L33,15", EggColors.SteelDark, line = 1.4f),
            EggPart("M33.6,14.2 L33.7,14.2", EggColors.SteelDark, line = 4f),
            EggPart("M15,31 C13,35 15,39 18,39 C21,39 22,35 20,31 L18,28 Z", EggColors.Ink),
        ),
    ),
    PondAccessory.ASTRONAUT_HELMET to EggItemArt(
        PondAnchorPoint.EYE,
        listOf(
            EggPart(
                "M4,36 C2,14 22,8 34,12 C46,16 50,30 44,42 C38,54 20,56 12,50 C6,46 4,42 4,36 Z",
                EggColors.Glass.copy(alpha = 0.28f),
            ),
            EggPart(
                "M4,36 C2,14 22,8 34,12 C46,16 50,30 44,42 C38,54 20,56 12,50 C6,46 4,42 4,36 Z",
                EggColors.White,
                line = 3.6f,
            ),
            EggPart("M10,30 C11,22 17,17 24,16", EggColors.White, line = 2.6f),
            EggPart("M38,14 L45,9 L48,14 L43,19 Z", EggColors.Silver),
            EggPart("M47,9 L47.1,9", EggColors.Red, line = 3.6f),
        ),
    ),
    PondAccessory.TISSUES to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,9 C24,-2 28,-6 26,-12 C34,-8 38,-10 42,-14 C42,-4 38,0 39,7 Z", EggColors.White),
            EggPart("M14,19 L13,7 L45,2 L47,14 Z", EggColors.Sky),
            EggPart("M22,8 C27,4 36,3 40,5 C36,9 27,10 22,8 Z", EggColors.NavyDark),
            EggPart("M19,15.4 L41,11.6", EggColors.White, line = 2.2f),
        ),
    ),
    PondAccessory.POLICE_CAP to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M9,8 C12,-6 46,-13 54,0 C52,6 48,9 46,11 L18,16 Z", EggColors.Navy),
            EggPart("M18,16 L17,10.6 C27,11 38,8.6 46.4,5 L46,11 C38,15 28,17.4 18,16 Z", EggColors.White),
            EggPart("M20,16.4 C12,17 7,20 6,24 C14,24 26,21 32,15.4 Z", EggColors.Ink),
            EggPart(
                "M28,-5 L31.4,-1.6 L36,-3.4 L34.6,1.6 L37.4,5.4 L32.6,5.8 L30,10 L28,5.6 L23.4,4.8 L26.8,1.2 Z",
                EggColors.Gold,
            ),
        ),
    ),
    PondAccessory.NOODLES to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M12,4 L50,-2 C50,12 40,19 32,19 C22,20 13,14 12,4 Z", EggColors.Red),
            EggPart("M15,8.6 Q31,14 49.4,3.6", EggColors.White, line = 1.8f),
            EggPart("M12,4 C14,-3 46,-8 50,-2 C48,4 16,9 12,4 Z", EggColors.GoldLight),
            EggPart("M17,3 Q21,-.6 25,2.4 Q29,-1.6 33,1.2 Q37,-3 41,0", EggColors.GoldDark, line = 1.5f),
            EggPart("M36,0 L52,-19 M41,-1 L58,-17", EggColors.Brown, line = 2f),
            EggPart("M20,-6 Q17,-10 20,-13 Q23,-16 20,-20", EggColors.White, line = 1.8f),
        ),
    ),
    PondAccessory.GREATSWORD to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M56,20 L48,12 L86,-28 L98,-30 L97,-18 Z", EggColors.Steel),
            EggPart("M52,16 L92,-24 L98,-30 L97,-18 L56,20 Z", EggColors.SteelDark),
            EggPart("M50.4,12.4 L86.4,-26", EggColors.White, line = 1.5f),
            EggPart("M43,9 L60,25", EggColors.Ink, line = 4.6f),
            EggPart("M50,19 L40,29", EggColors.Brown, line = 4.6f),
            EggPart("M39,30 L39.1,30", EggColors.Steel, line = 6f),
        ),
    ),
    PondAccessory.MEDICINE_BOX to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M46,16 L46,-14 L78,-18 L80,12 Z", EggColors.Brown),
            EggPart("M46,-14 L52,-19 L83,-22 L78,-18 Z", EggColors.Straw),
            EggPart("M78,-18 L83,-22 L85,8 L80,12 Z", EggColors.BrownDark),
            EggPart("M47,-5 L78,-9 M47,5 L79,1 M62,-15 L63,14", EggColors.BrownDark, line = 1.5f),
            EggPart("M55,-9.6 L55.1,-9.6", EggColors.Gold, line = 2.8f),
            EggPart("M70,-11.4 L70.1,-11.4", EggColors.Gold, line = 2.8f),
            EggPart("M55,0.4 L55.1,0.4", EggColors.Gold, line = 2.8f),
            EggPart("M71,-1.6 L71.1,-1.6", EggColors.Gold, line = 2.8f),
            EggPart("M55,10 L55.1,10", EggColors.Gold, line = 2.8f),
            EggPart("M71,8 L71.1,8", EggColors.Gold, line = 2.8f),
        ),
    ),
    PondAccessory.SPROUT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M30,19 C28,10 31,2 31,-6", EggColors.Green, line = 3f),
            EggPart(
                "M29.6,8 C20,9 14,4 13,-3 C22,-4 28,1 29.6,8 Z M30.6,3 C32,-5 39,-10 47,-9 C46,-1 40,4 30.6,3 Z",
                EggColors.Green,
            ),
            EggPart(
                "M31,-6 C22,-6 20,-13 25,-15 C24,-22 34,-23 35,-17 C42,-18 43,-9 37,-8 C36,-4 33,-4 31,-6 Z",
                EggColors.Pink,
            ),
            EggPart("M31.4,-12 L31.5,-12", EggColors.Gold, line = 5.6f),
        ),
    ),
    PondAccessory.CABLES to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M34,17 C36,4 52,6 56,-6", EggColors.Ink, line = 3f),
            EggPart("M39,17 C46,10 58,14 66,2", EggColors.Red, line = 2.6f),
            EggPart("M43,18 C52,18 62,22 72,14", EggColors.Sky, line = 2.6f),
            EggPart("M24,18 L30,11 L48,14 L46,22 Z", EggColors.Steel),
            EggPart("M31.4,16.6 L31.5,16.6", EggColors.Lime, line = 3f),
            EggPart("M37,17.2 L37.1,17.2", EggColors.Lime, line = 3f),
            EggPart("M42.4,18 L42.5,18", EggColors.Lime, line = 3f),
            EggPart("M56,-6 L57,-11 M66,2 L69,-2 M72,14 L77,11", EggColors.Silver, line = 3.4f),
        ),
    ),
    PondAccessory.MAGE_STAFF to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M30,28 L60,-10", EggColors.Brown, line = 3.6f),
            EggPart("M57,-6 C52,-18 62,-28 71,-22 C80,-14 74,-3 64,-3", EggColors.GoldDark, line = 3.2f),
            EggPart("M65,-14 L65.1,-14", EggColors.Red, line = 10.4f),
            EggPart("M63.2,-16 L63.3,-16", EggColors.White, line = 2.8f),
            EggPart("M35,18 L41,23", EggColors.Gold, line = 2.4f),
        ),
    ),
    PondAccessory.SPRAY_CAN to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,18 L19,-4 L37,-7 L41,14 Z", EggColors.Silver),
            EggPart("M20.6,8 L19.6,1 L38,-2 L39.4,5 Z", EggColors.HotPink),
            EggPart("M22,-4.4 C22,-10 33,-12 34.4,-6.6 Z", EggColors.Steel),
            EggPart("M27,-11 L30,-11.6", EggColors.Ink, line = 5f),
            EggPart("M22,-14 L13,-17 M21,-11.4 L10,-11 M22,-8.6 L13,-5", EggColors.Lime, line = 2.4f),
            EggPart("M23.4,-1.4 L25.6,14", EggColors.White, line = 1.6f),
        ),
    ),
    PondAccessory.TOP_HAT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M8,19 C12,13 46,7 53,11 C53,17 14,26 8,19 Z", EggColors.Ink),
            EggPart("M19,16 L15,-13 C22,-19 38,-22 45,-18 L43,11 C36,15 27,18 19,16 Z", EggColors.Black),
            EggPart("M18.2,10 L17.4,4 C26,5.6 36,3 43.8,-1 L43.4,5.6 C35,10 26,12 18.2,10 Z", EggColors.Wine),
            EggPart("M20.4,0 L18.4,-11", EggColors.Grey, line = 1.8f),
            EggPart("M15,-13 C22,-9 38,-12 45,-18", EggColors.Grey, line = 1.1f),
        ),
    ),
    PondAccessory.HERO_CAPE to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart(
                "M44,16 C58,8 74,10 88,2 C100,-4 108,-14 118,-14 C114,-4 118,4 112,12 C116,18 110,26 102,28 " +
                    "C90,32 66,26 46,28 Z",
                EggColors.Red,
            ),
            EggPart("M46,28 C66,26 90,32 102,28 C110,26 116,18 112,12 C100,20 70,18 45,22 Z", EggColors.RedDark),
            EggPart("M56,15 C72,14 90,10 104,-2", EggColors.Pink, line = 1.5f),
            EggPart("M46,21 L46.1,21", EggColors.Gold, line = 8f),
        ),
    ),
    PondAccessory.CHECKLIST to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,15 L14,-14 L40,-18 L44,11 Z", EggColors.Brown),
            EggPart("M19.4,12 L17,-10.6 L38.4,-14 L41.4,8.4 Z", EggColors.White),
            EggPart("M21,-17 L31.6,-18.6", EggColors.Silver, line = 5f),
            EggPart("M20.6,-5 L22.4,-2.6 L25.6,-7.4 M21.4,1.4 L23.2,3.8 L26.4,-1", EggColors.Green, line = 1.8f),
            EggPart("M29,-6 L36,-7 M29.6,.6 L36.6,-.4 M24,8 L37,6", EggColors.Steel, line = 1.6f),
        ),
    ),
    PondAccessory.BELLHOP_CAP to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M17,17 L18,1 C26,-3 37,-5 43,-3 L44,12 C36,17 26,18.6 17,17 Z", EggColors.Red),
            EggPart("M18,1 C26,-3 37,-5 43,-3 C40,2 24,5 18,1 Z", EggColors.RedDark),
            EggPart("M17.2,14.4 Q31,15.6 44,9.2", EggColors.Gold, line = 3.2f),
            EggPart("M31,-2 L34,-14", EggColors.Silver, line = 2f),
            EggPart("M34.4,-15.4 L34.5,-15.4", EggColors.Sky, line = 6f),
            EggPart("M30.6,6.4 L30.7,6.4", EggColors.Gold, line = 3.6f),
        ),
    ),
    PondAccessory.BAMBOO to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M31,20 L36,-20", EggColors.Green, line = 8.4f),
            EggPart("M29,17 L34,-20", EggColors.Lime, line = 2f),
            EggPart("M27.4,8 L37,9.2 M29.2,-5.4 L38.8,-4.2", EggColors.GreenDark, line = 2f),
            EggPart(
                "M37,-9 C44,-18 54,-19 60,-15 C54,-9 45,-7 37,-9 Z M36,6 C44,1 53,2 58,7 C51,11 43,11 36,6 Z",
                EggColors.GreenDark,
            ),
            EggPart("M33.2,1.6 L33.3,1.6", EggColors.GoldLight, line = 6.8f),
        ),
    ),
    PondAccessory.RED_SCARF to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M50,24 C60,18 66,26 80,16 C80,26 70,34 56,32 Z", EggColors.RedDark),
            EggPart("M26,17 C34,26 40,38 38,52 L48,56 C54,44 52,26 44,13 Z", EggColors.Red),
            EggPart("M32,20 C40,30 44,42 43,53 M39,16 C46,26 49,40 47.6,53", EggColors.RedDark, line = 1.7f),
            EggPart("M46,26 C54,30 60,38 74,38 C68,46 54,44 47,36 Z", EggColors.Red),
        ),
    ),
    PondAccessory.POCKET_WATCH to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M42,-2 C50,-14 58,-6 66,-14", EggColors.Silver, line = 2.2f),
            EggPart("M37,-8 L40,-12", EggColors.Silver, line = 4f),
            EggPart("M31,4 L31.1,4", EggColors.Silver, line = 25.2f),
            EggPart("M31,4 L31.1,4", EggColors.Cream, line = 19.2f),
            EggPart("M31,4 L31,-2.4 M31,4 L36,6.4", EggColors.Ink, line = 2f),
            EggPart("M31,-4.4 L31,-4 M39.4,4 L39,4 M31,12.4 L31,12 M22.6,4 L23,4", EggColors.SteelDark, line = 1.8f),
        ),
    ),
    PondAccessory.CAPSULE to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,10 L30,4", EggColors.Red, line = 14f),
            EggPart("M30,4 L38,-2", EggColors.White, line = 14f),
            EggPart("M18,7 L24,2.4", EggColors.Pink, line = 2f),
            EggPart("M26.4,-1.6 L34,8.8", EggColors.RedDark, line = 1.5f),
            EggPart("M44,-14 L48,-18 M50,-5 L56,-7 M36,-16 L36,-22", EggColors.GoldLight, line = 2.2f),
        ),
    ),
    PondAccessory.RED_TENDRILS to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M56,18 C44,2 52,-14 38,-26 C58,-22 62,-4 66,16 Z", EggColors.RedDark),
            EggPart("M60,18 C60,0 76,-10 72,-32 C88,-18 82,2 70,17 Z", EggColors.Red),
            EggPart("M66,18 C74,6 92,4 102,-12 C104,6 90,18 74,22 Z", EggColors.RedDark),
            EggPart("M63,12 C64,0 76,-6 75,-22", EggColors.Pink, line = 1.4f),
            EggPart("M55,8 C52,-2 54,-12 48,-19", EggColors.Red, line = 1.4f),
        ),
    ),
    PondAccessory.EYE_STALKS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M24,18 C16,8 14,0 10,-6", EggColors.Skin, line = 4.6f),
            EggPart("M36,16 C38,6 34,-2 36,-12", EggColors.Skin, line = 4.6f),
            EggPart("M9.4,-7 L9.5,-7", EggColors.White, line = 11.2f),
            EggPart("M8,-7.4 L8.1,-7.4", EggColors.Ink, line = 5.2f),
            EggPart("M36,-14 L36.1,-14", EggColors.White, line = 11.2f),
            EggPart("M34.6,-14.6 L34.7,-14.6", EggColors.Ink, line = 5.2f),
            EggPart("M40,17 C52,12 58,0 70,-6 C70,8 60,20 44,22 Z", EggColors.Silver),
            EggPart("M44,17 C55,12 61,3 68,-2", EggColors.White, line = 1.4f),
        ),
    ),
    PondAccessory.SNAIL_SHELL to EggItemArt(
        PondAnchorPoint.SPINE,
        listOf(
            EggPart("M40,17 C36,-6 50,-24 68,-22 C86,-20 92,-2 84,12 C78,20 50,22 40,17 Z", EggColors.StrawLight),
            EggPart(
                "M40,17 C39,12 39,8 40,4 C50,14 74,14 87,2 C87,6 86,9 84,12 C78,20 50,22 40,17 Z",
                EggColors.StrawDark,
            ),
            EggPart(
                "M52,14 C44,2 52,-14 66,-14 C78,-14 82,-2 75,5 C68,11 57,6 59,-2 C61,-8 70,-6 69,-1",
                EggColors.BrownDark,
                line = 2.6f,
            ),
        ),
    ),
    PondAccessory.FISHING_ROD to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M36,22 C48,4 40,-16 14,-26", EggColors.Brown, line = 3f),
            EggPart("M36,22 L40,15", EggColors.Ink, line = 5f),
            EggPart("M44,13 L44.1,13", EggColors.Silver, line = 7.2f),
            EggPart("M14,-26 C4,-14 -6,-4 -8,12", EggColors.White, line = 1.2f),
            EggPart("M-8,14 L-7.9,14", EggColors.Red, line = 8.8f),
            EggPart("M-12.4,14 C-12,20 -4,20 -3.6,14 Z", EggColors.White),
            EggPart("M-8,19 C-8,26 -14,26 -14,22", EggColors.Silver, line = 1.8f),
        ),
    ),
    PondAccessory.COOK_POT to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M14,13 L12,-5 L47,-10 L49,8 C40,15 24,18 14,13 Z", EggColors.SteelDark),
            EggPart("M12,-5 C16,-11 42,-15 47,-10 C44,-4 18,0 12,-5 Z", EggColors.OrangeDark),
            EggPart("M23,-6.4 L23.1,-6.4", EggColors.Orange, line = 5.2f),
            EggPart("M33,-8.6 L33.1,-8.6", EggColors.Red, line = 6f),
            EggPart("M40,-9 L40.1,-9", EggColors.Lime, line = 3.6f),
            EggPart("M10,3 L5,1 L5,7 M49,-2 L54,-5 L55,1", EggColors.Steel, line = 2.8f),
            EggPart("M24,-14 Q21,-18 24,-22 M34,-16 Q31,-20 34,-24", EggColors.White, line = 2f),
            EggPart("M17,3 L18,10", EggColors.Silver, line = 2f),
        ),
    ),
    PondAccessory.DAGGERS to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M22,17 L16,12 L4,-14 Z M38,15 L45,11 L56,-16 Z", EggColors.Silver),
            EggPart("M20,14 L6,-11 M40.6,12 L54,-12", EggColors.White, line = 1.1f),
            EggPart("M13,17 L25,11.6 M35,9.4 L48,14", EggColors.Gold, line = 3.2f),
            EggPart("M21,16 L26,24 M41,14 L36,22", EggColors.BrownDark, line = 4.4f),
        ),
    ),
    PondAccessory.LAMP_HELMET to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M16,17 C13,-2 42,-8 46,12 Z", EggColors.Steel),
            EggPart("M12,20 Q30,20 49,11.6", EggColors.SteelDark, line = 4f),
            EggPart("M12,5 L-14,-6 L-14,20 L12,13 Z", EggColors.GoldLight.copy(alpha = 0.4f)),
            EggPart("M11,4 L20,1 L22,11 L12,14 Z", EggColors.SteelDark),
            EggPart("M13.6,9 L13.7,9", EggColors.GoldLight, line = 8.8f),
            EggPart("M27,-3.4 Q36,-3 40,5", EggColors.White, line = 1.5f),
        ),
    ),
    PondAccessory.RADIO to EggItemArt(
        PondAnchorPoint.HEAD_TOP,
        listOf(
            EggPart("M43,-2 L52,-20", EggColors.Silver, line = 2f),
            EggPart("M16,18 L13,1 L45,-4 L48,12 Z", EggColors.GreenDark),
            EggPart("M16,18 L15.4,14.4 L47.4,8.6 L48,12 Z", EggColors.Ink),
            EggPart("M23,8 L23.1,8", EggColors.Steel, line = 10f),
            EggPart("M23,8 L23.1,8", EggColors.Ink, line = 5.2f),
            EggPart("M31,2.4 L42.4,0.6 L43,4.4 L31.6,6.2 Z", EggColors.GoldLight),
            EggPart("M36,1.8 L37,5.2", EggColors.Red, line = 1.4f),
            EggPart("M34,10 L34.1,10", EggColors.Red, line = 3.2f),
            EggPart("M40,9 L40.1,9", EggColors.Silver, line = 3.2f),
        ),
    ),
    PondAccessory.MEAT to EggItemArt(
        PondAnchorPoint.MOUTH,
        listOf(
            EggPart("M8,44 L-16,50", EggColors.Cream, line = 4.4f),
            EggPart("M-16,47.4 L-15.9,47.4", EggColors.Cream, line = 6f),
            EggPart("M-15,53 L-14.9,53", EggColors.Cream, line = 6f),
            EggPart("M13,38 C6,33 -6,35 -9,42 C-12,50 -5,57 4,55 C12,53 17,45 13,38 Z", EggColors.OrangeDark),
            EggPart("M10,39 C5,36 -3,37 -5.6,42 C-2,40 6,40 10,43 Z", EggColors.Orange),
            EggPart("M-4,49 Q0,52 5,50", EggColors.BrownDark, line = 1.6f),
        ),
    ),
)
