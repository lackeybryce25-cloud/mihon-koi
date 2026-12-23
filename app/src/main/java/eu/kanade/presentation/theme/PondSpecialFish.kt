package eu.kanade.presentation.theme

/** The fish only a nod can give, in the same 120 by 80 units as the others. */
internal object PondSpecialFish {
    val apefish = PondSpeciesArt(
        body = "M10,40 C8,26 15,13 28,10 C37,8 43,14 50,16 C68,15 88,27 102,38 L102,43 C88,54 68,64 46,64 C26,64 " +
            "12,56 10,40 Z",
        fins = listOf(
            PondFinArt("M56,18 C62,11 74,12 82,25 Z", pivot = PondAnchor(68f, 18f), front = false),
            PondFinArt(
                "M42,44 C52,42 62,48 62,57 C64,67 57,75 48,75 C39,75 36,68 41,64 C46,60 45,52 42,44 Z",
                pivot = PondAnchor(46f, 48f),
                front = true,
            ),
        ),
        eye = PondAnchor(24f, 37f),
        eyeRadius = 2.5f,
        stripes = emptyList(),
        headTop = PondAnchor(28f, 11f),
        back = PondAnchor(70f, 13f),
        spine = PondAnchor(66f, 18f),
        tailRoot = PondAnchor(100f, 40f),
        mouth = PondAnchor(10f, 46f),
        tailScale = 0.85f,
        details = listOf(
            PondDetailArt("M46,16 C62,13 80,21 91,31 C78,35 58,33 46,26 Z", PondDetailTone.STEEL, line = null),
            PondDetailArt(
                "M9,43 C8,33 14,28 22,28 C32,28 36,35 35,43 C34,53 26,58 19,57 C12,56 9,51 9,43 Z",
                PondDetailTone.LIGHT,
                line = null,
            ),
            PondDetailArt("M11,31 C16,26 28,26 35,32", PondDetailTone.INK, line = 3.2f),
            PondDetailArt("M13.5,44 L13.6,44", PondDetailTone.INK, line = 2.4f),
            PondDetailArt("M18.5,44.5 L18.6,44.5", PondDetailTone.INK, line = 2.4f),
            PondDetailArt("M12,51 Q20,55 28,50", PondDetailTone.INK, line = 1.5f),
            PondDetailArt("M44,64 L44,69 M49,65 L49,70 M54,64 L54,69", PondDetailTone.INK, line = 1.1f),
        ),
    )

    val sawfish = PondSpeciesArt(
        body = "M34,40 C36,26 54,20 72,22 C88,24 98,33 106,38 L106,43 C96,50 86,57 68,58 C50,59 36,53 34,40 Z",
        fins = listOf(
            PondFinArt("M66,24 C70,14 76,7 84,3 C85,12 86,19 90,29 Z", pivot = PondAnchor(78f, 24f), front = false),
            PondFinArt("M54,50 C58,58 64,66 73,72 C73,63 70,55 66,49 Z", pivot = PondAnchor(60f, 50f), front = true),
        ),
        eye = PondAnchor(47f, 35f),
        eyeRadius = 2.8f,
        stripes = emptyList(),
        headTop = PondAnchor(48f, 25f),
        back = PondAnchor(83f, 4f),
        spine = PondAnchor(76f, 22f),
        tailRoot = PondAnchor(104f, 40f),
        mouth = PondAnchor(4f, 40f),
        tailScale = 0.95f,
        details = listOf(
            PondDetailArt(
                "M8,31 L11,27 L14,31 L17,27 L20,31 L23,27 L26,31 L29,27 L32,31 L35,27.5 L37,32 L37,49 " +
                    "L35,53.5 L32,50 L29,54 L26,50 L23,54 L20,50 L17,54 L14,50 L11,54 L8,50 L3,51 L4,46 L-1,43 " +
                    "L4,40.5 L-1,37 L4,35 L3,30 Z",
                PondDetailTone.INK,
                line = null,
            ),
            PondDetailArt("M40,34 L10,34 C4,34 4,47 10,47 L40,47 Z", PondDetailTone.STEEL, line = null),
            PondDetailArt("M13,37.5 L36,37.5", PondDetailTone.TOOTH, line = 1.4f),
            PondDetailArt("M34,30 C40,28 44,31 44,40 C44,50 40,53 34,51 Z", PondDetailTone.RED, line = null),
            PondDetailArt("M56,33 Q53,39 56,46 M61,33 Q58,39 61,46", PondDetailTone.INK, line = 1.3f),
        ),
    )

    val cowfish = PondSpeciesArt(
        body = "M14,45 C12,30 22,20 38,18 L78,20 C90,22 98,32 104,38 L104,43 C96,50 88,58 76,60 L34,61 C22,60 15,55 " +
            "14,45 Z",
        fins = listOf(
            PondFinArt("M66,20 C70,10 80,9 86,24 Z", pivot = PondAnchor(76f, 20f), front = false),
            PondFinArt("M56,44 C66,42 72,48 72,56 C64,58 57,52 56,44 Z", pivot = PondAnchor(58f, 47f), front = true),
        ),
        eye = PondAnchor(28f, 36f),
        eyeRadius = 3.2f,
        stripes = emptyList(),
        headTop = PondAnchor(38f, 18f),
        back = PondAnchor(76f, 11f),
        spine = PondAnchor(64f, 19f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(14f, 47f),
        tailScale = 0.8f,
        details = listOf(
            PondDetailArt("M42,20 C38,10 40,0 50,-8 C50,2 52,10 54,19 Z", PondDetailTone.STEEL, line = null),
            PondDetailArt("M20,29 C8,26 -2,16 -4,0 C6,10 20,12 32,20 Z", PondDetailTone.BONE, line = null),
            PondDetailArt("M2,10 L7,6 M9,16 L14,11 M17,21 L22,15", PondDetailTone.STEEL, line = 2f),
            PondDetailArt(
                "M44,19 L40,40 L46,60 M66,20 L70,34 M70,34 L88,34 M40,40 L54,40",
                PondDetailTone.SHADE,
                line = 1.7f,
            ),
            PondDetailArt("M48,26 L48.1,26", PondDetailTone.STEEL, line = 2.6f),
            PondDetailArt("M48,54 L48.1,54", PondDetailTone.STEEL, line = 2.6f),
            PondDetailArt("M74,27 L74.1,27", PondDetailTone.STEEL, line = 2.6f),
            PondDetailArt("M80,51 L80.1,51", PondDetailTone.STEEL, line = 2.6f),
            PondDetailArt("M16,50 L27,50", PondDetailTone.INK, line = 1.6f),
        ),
    )

    val batfish = PondSpeciesArt(
        body = "M14,41 C16,27 30,20 46,21 C66,22 84,31 100,38 L100,43 C84,54 66,60 46,60 C30,60 16,54 14,41 Z",
        fins = listOf(
            PondFinArt("M20,31 L17,8 L35,22 Z", pivot = PondAnchor(26f, 26f), front = false),
            PondFinArt("M35,23 L42,4 L50,22 Z", pivot = PondAnchor(43f, 22f), front = false),
            PondFinArt(
                "M50,58 C54,66 60,72 70,76 C70,71 73,69 77,69 C74,65 74,60 76,55 Z",
                pivot = PondAnchor(62f, 57f),
                front = false,
            ),
            PondFinArt(
                "M46,40 C52,22 68,6 92,0 C89,7 92,12 98,15 C90,17 87,22 89,29 C82,26 77,30 77,37 C70,33 64,37 " +
                    "62,45 Z",
                pivot = PondAnchor(48f, 40f),
                front = true,
            ),
        ),
        eye = PondAnchor(27f, 38f),
        eyeRadius = 3.2f,
        stripes = emptyList(),
        headTop = PondAnchor(38f, 16f),
        back = PondAnchor(80f, 4f),
        spine = PondAnchor(60f, 24f),
        tailRoot = PondAnchor(98f, 40f),
        mouth = PondAnchor(14f, 46f),
        tailScale = 0.8f,
        details = listOf(
            PondDetailArt("M14.5,42 L14.6,42", PondDetailTone.INK, line = 4f),
            PondDetailArt("M16,49 Q24,54 33,50", PondDetailTone.INK, line = 1.3f),
            PondDetailArt(
                "M20,50.5 L21.5,55.5 L23.5,51.8 Z M28,51.8 L29.6,56 L31.2,51 Z",
                PondDetailTone.TOOTH,
                line = null,
            ),
        ),
    )

    val flyingFish = PondSpeciesArt(
        body = "M10,40 C20,30 38,27 58,29 C78,31 94,36 106,39 L106,42 C94,47 78,52 56,52 C36,53 20,50 10,40 Z",
        fins = listOf(
            PondFinArt("M46,33 C50,18 60,6 78,-1 C78,10 74,21 68,33 Z", pivot = PondAnchor(54f, 32f), front = false),
            PondFinArt("M68,51 C74,60 82,65 92,66 C89,58 84,52 78,48 Z", pivot = PondAnchor(74f, 50f), front = false),
            PondFinArt(
                "M40,43 C48,30 70,18 100,16 C94,24 92,28 94,33 C78,36 66,42 56,49 Z",
                pivot = PondAnchor(44f, 43f),
                front = true,
            ),
        ),
        eye = PondAnchor(26f, 37f),
        eyeRadius = 3f,
        stripes = emptyList(),
        headTop = PondAnchor(34f, 28f),
        back = PondAnchor(72f, 2f),
        spine = PondAnchor(58f, 28f),
        tailRoot = PondAnchor(104f, 40f),
        mouth = PondAnchor(8f, 41f),
        tailScale = 1f,
        details = listOf(
            PondDetailArt(
                "M7,24 C3,30 4,36 8,40 C12,36 11,30 7,24 Z M8,40 C4,44 4,51 9,57 C12,51 12,45 8,40 Z",
                PondDetailTone.STEEL,
                line = null,
            ),
            PondDetailArt("M8.5,40 L8.6,40", PondDetailTone.RED, line = 6f),
            PondDetailArt("M36,32 Q33,39 37,47", PondDetailTone.INK, line = 1.3f),
        ),
    )

    val apartment = PondSpeciesArt(
        body = "M10,30 C10,22 16,18 24,18 L84,18 C94,20 100,30 104,38 L104,43 C100,52 94,60 84,63 L24,63 C16,63 " +
            "10,58 10,50 Z",
        fins = listOf(
            PondFinArt("M56,20 L56,7 L74,7 L74,20 Z", pivot = PondAnchor(65f, 19f), front = false),
            PondFinArt("M80,20 L80,12 L88,14 L89,22 Z", pivot = PondAnchor(84f, 20f), front = false),
            PondFinArt("M50,60 C52,68 58,74 66,75 C66,68 64,62 62,58 Z", pivot = PondAnchor(56f, 60f), front = true),
        ),
        eye = PondAnchor(25f, 30f),
        eyeRadius = 3.2f,
        stripes = emptyList(),
        headTop = PondAnchor(32f, 11f),
        back = PondAnchor(66f, 7f),
        spine = PondAnchor(48f, 18f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(10f, 44f),
        tailScale = 0.85f,
        details = listOf(
            PondDetailArt(
                "M42,25 L51,25 L51,35 L42,35 Z M56,25 L65,25 L65,35 L56,35 Z M42,42 L51,42 L51,52 L42,52 Z " +
                    "M70,42 L79,42 L79,52 L70,52 Z",
                PondDetailTone.LIT,
                line = null,
            ),
            PondDetailArt(
                "M70,25 L79,25 L79,35 L70,35 Z M56,42 L65,42 L65,52 L56,52 Z",
                PondDetailTone.INK,
                line = null,
            ),
            PondDetailArt("M40,38.5 L83,38.5 M40,55.5 L83,55.5", PondDetailTone.SHADE, line = 2f),
            PondDetailArt(
                "M46.5,25 L46.5,35 M60.5,25 L60.5,35 M46.5,42 L46.5,52 M74.5,42 L74.5,52",
                PondDetailTone.SHADE,
                line = 1f,
            ),
            PondDetailArt("M9,42 L34,42 L34,56 L10,56 Z", PondDetailTone.INK, line = null),
            PondDetailArt(
                "M10,42 L13,47.5 L16.5,42 L20,47.5 L23.5,42 L27,47.5 L30.5,42 L33,46 L34,42 Z M10,56 L14,51 " +
                    "L18,56 L22,51 L26,56 L30,51 L34,56 Z",
                PondDetailTone.TOOTH,
                line = null,
            ),
        ),
    )

    val gar = PondSpeciesArt(
        body = "M0,37 C6,33 20,33 33,30 C46,21 74,22 106,37 L106,43 C78,56 50,60 36,54 C26,53 12,52 3,48 L6,45 " +
            "L30,45 L4,41 Z",
        fins = listOf(
            PondFinArt(
                "M40,29 L45,17 L53,24 L60,11 L68,22 L76,13 L82,26 L89,20 L94,33 L44,34 Z",
                pivot = PondAnchor(66f, 27f),
                front = false,
            ),
            PondFinArt(
                "M44,50 C46,58 44,64 40,68 L46,67 L49,71 L52,67 L57,68 C60,62 59,54 56,49 Z",
                pivot = PondAnchor(50f, 51f),
                front = true,
            ),
        ),
        eye = PondAnchor(37f, 33f),
        eyeRadius = 3f,
        stripes = emptyList(),
        headTop = PondAnchor(38f, 27f),
        back = PondAnchor(60f, 12f),
        spine = PondAnchor(62f, 24f),
        tailRoot = PondAnchor(104f, 40f),
        mouth = PondAnchor(0f, 40f),
        tailScale = 0.95f,
        details = listOf(
            PondDetailArt(
                "M4,41 L7,46 L10,41.8 L13,46 L16,42.6 L19,46 L22,43.4 L25,46 L28,44.4 L30,45.2 Z",
                PondDetailTone.TOOTH,
                line = null,
            ),
            PondDetailArt("M30,28.5 C34,24.5 41,25 44,28", PondDetailTone.SHADE, line = 3f),
            PondDetailArt("M4,36.4 L4.1,36.4", PondDetailTone.INK, line = 2f),
            PondDetailArt(
                "M56,33 L60,37 L64,33 M68,34 L72,38 L76,34 M80,36 L84,40 L88,36 M62,44 L66,48 L70,44 M75,44 " +
                    "L79,48 L83,44",
                PondDetailTone.SHADE,
                line = 1.6f,
            ),
        ),
    )

    val moray = PondSpeciesArt(
        body = "M4,33 C8,20 26,16 37,25 C47,33 51,43 62,41 C76,38 86,24 106,33 L106,42 C90,37 81,54 63,57 C45,59 " +
            "39,47 31,43 C22,47 8,45 4,33 Z",
        fins = listOf(
            PondFinArt(
                "M30,22 C44,20 51,34 62,33 C74,31 84,16 105,33 L105,38 C88,32 78,48 62,48 C48,48 42,34 30,28 Z",
                pivot = PondAnchor(62f, 42f),
                front = false,
            ),
        ),
        eye = PondAnchor(19f, 28f),
        eyeRadius = 3f,
        stripes = emptyList(),
        headTop = PondAnchor(26f, 15f),
        back = PondAnchor(84f, 20f),
        spine = PondAnchor(62f, 36f),
        tailRoot = PondAnchor(104f, 38f),
        mouth = PondAnchor(4f, 36f),
        tailScale = 0.6f,
        details = listOf(
            PondDetailArt("M5,37 L-4,39 M-4,39 L-8,36.5 M-4,39 L-8,42", PondDetailTone.RED, line = 1.5f),
            PondDetailArt("M5,36 Q14,41 25,37", PondDetailTone.INK, line = 1.3f),
            PondDetailArt("M9,37.4 L10.5,42 L12.5,38.4 Z", PondDetailTone.TOOTH, line = null),
            PondDetailArt(
                "M36,28 C39,33 38,39 35,43 M46,38 C49,43 48,50 44,54 M58,44 C61,49 60,54 57,57 M73,38 C77,42 " +
                    "77,49 74,53 M86,30 C90,33 91,37 89,41",
                PondDetailTone.SHADE,
                line = 2.4f,
            ),
        ),
    )

    val bumphead = PondSpeciesArt(
        body = "M15,51 C2,46 0,24 14,15 C27,7 38,15 43,22 C66,18 88,30 102,38 L102,43 C86,56 60,65 40,63 C28,62 " +
            "20,58 15,51 Z",
        fins = listOf(
            PondFinArt("M66,24 C70,13 82,14 90,31 Z", pivot = PondAnchor(78f, 25f), front = false),
            PondFinArt("M44,46 C40,54 36,58 38,66 C46,68 54,60 54,50 Z", pivot = PondAnchor(48f, 49f), front = true),
        ),
        eye = PondAnchor(29f, 41f),
        eyeRadius = 2.9f,
        stripes = emptyList(),
        headTop = PondAnchor(25f, 11f),
        back = PondAnchor(80f, 17f),
        spine = PondAnchor(56f, 20f),
        tailRoot = PondAnchor(100f, 40f),
        mouth = PondAnchor(16f, 52f),
        tailScale = 0.95f,
        details = listOf(
            PondDetailArt("M7,24 C9,19 13,16 18,15", PondDetailTone.LIGHT, line = 3f),
            PondDetailArt("M20,20 L28,28 M28,19 L21,29", PondDetailTone.SHADE, line = 2f),
            PondDetailArt("M23,35 L34,37", PondDetailTone.INK, line = 2.8f),
            PondDetailArt(
                "M60,20.6 C64,20.8 68,21.6 72,23 L72,59.5 C68,61 64,62.2 60,63 Z",
                PondDetailTone.RED,
                line = null,
            ),
            PondDetailArt("M54,41 C54,31 78,31 78,41 C78,51 54,51 54,41 Z", PondDetailTone.GOLD, line = null),
            PondDetailArt(
                "M66,34.5 L68,39 L73,39.3 L69.2,42.4 L70.4,47 L66,44.4 L61.6,47 L62.8,42.4 L59,39.3 L64,39 Z",
                PondDetailTone.INK,
                line = null,
            ),
            PondDetailArt("M16,53 Q23,51 30,54", PondDetailTone.INK, line = 1.6f),
        ),
    )

    val pineapplefish = PondSpeciesArt(
        body = "M11,41 C13,22 34,12 56,13 C78,14 94,28 100,38 L100,43 C94,54 78,67 56,67 C34,67 13,60 11,41 Z",
        fins = listOf(
            PondFinArt("M50,14 L55,5 L61,13 L67,5 L72,15 L79,9 L83,22 Z", pivot = PondAnchor(66f, 16f), front = false),
            PondFinArt("M52,46 C62,46 68,54 70,62 C60,62 53,56 52,46 Z", pivot = PondAnchor(54f, 48f), front = true),
        ),
        eye = PondAnchor(26f, 36f),
        eyeRadius = 3.1f,
        stripes = emptyList(),
        headTop = PondAnchor(36f, 16f),
        back = PondAnchor(66f, 6f),
        spine = PondAnchor(60f, 14f),
        tailRoot = PondAnchor(98f, 40f),
        mouth = PondAnchor(11f, 45f),
        tailScale = 0.9f,
        details = listOf(
            PondDetailArt(
                "M40,17 L84,58 M54,13.5 L92,48 M70,16 L97,40 M36,27 L74,63.5 M35,40 L61,66.5 M36,54 L47,65.5 " +
                    "M86,24 L46,65.5 M95,33 L62,66.5 M74,17 L37,53 M60,13.5 L36,37 M98,45 L80,60",
                PondDetailTone.SHADE,
                line = 1.5f,
            ),
            PondDetailArt("M14,46 Q20,49 26,47", PondDetailTone.INK, line = 1.4f),
        ),
    )

    val gemfish = PondSpeciesArt(
        body = "M10,40 L25,21 L50,12 L82,22 L104,37 L104,43 L82,58 L52,68 L26,60 Z",
        fins = listOf(
            PondFinArt("M50,15 L52,-1 L60,-5 L67,3 L68,20 Z", pivot = PondAnchor(60f, 16f), front = false),
            PondFinArt("M68,20 L73,6 L79,4 L85,11 L84,25 Z", pivot = PondAnchor(77f, 22f), front = false),
            PondFinArt("M46,50 L60,50 L70,64 L56,70 Z", pivot = PondAnchor(50f, 52f), front = true),
        ),
        eye = PondAnchor(26f, 38f),
        eyeRadius = 3f,
        stripes = emptyList(),
        headTop = PondAnchor(32f, 19f),
        back = PondAnchor(62f, -2f),
        spine = PondAnchor(66f, 17f),
        tailRoot = PondAnchor(102f, 40f),
        mouth = PondAnchor(10f, 43f),
        tailScale = 0.95f,
        details = listOf(
            PondDetailArt("M25,21 L50,12 L48,31 L36,33 Z", PondDetailTone.GLINT, line = null),
            PondDetailArt("M50,12 L82,22 L68,33 L48,31 Z", PondDetailTone.LIGHT, line = null),
            PondDetailArt("M82,22 L104,37 L104,40 L68,33 Z", PondDetailTone.GLINT, line = null),
            PondDetailArt("M36,33 L48,31 L68,33 L104,40 L70,48 L42,48 Z", PondDetailTone.LIGHT, line = null),
            PondDetailArt("M42,48 L70,48 L52,68 L26,60 Z", PondDetailTone.SHADE, line = null),
            PondDetailArt("M70,48 L104,40 L104,43 L82,58 Z", PondDetailTone.SHADE, line = null),
            PondDetailArt("M53,1 L58,16 M75,7 L77,20", PondDetailTone.GLINT, line = 1.6f),
            PondDetailArt("M12,44 L20,46", PondDetailTone.INK, line = 1.4f),
        ),
    )
}
