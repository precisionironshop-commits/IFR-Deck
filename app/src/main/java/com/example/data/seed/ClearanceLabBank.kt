package com.example.data.seed

enum class ClearanceType(val label: String) {
    ALL("All"),
    CRAFT("CRAFT"),
    AMENDED("Amended"),
    HOLD("Holding"),
}

data class ClearanceField(
    val key: String,
    val label: String,
    val placeholder: String,
    val expected: String,
    val matchTokens: List<List<String>>, // Every inner list needs at least one token hit (case-insensitive, alphanumeric)
    val note: String,
)

data class ClearanceScenario(
    val id: String,
    val type: ClearanceType,
    val title: String,
    val facility: String,
    val callsign: String,
    val context: String,
    val atcTransmission: String,
    val fields: List<ClearanceField>,
    val properReadback: String,
    val trapTip: String,
    val reference: String,
)

object ClearanceLabBank {
    val scenarios: List<ClearanceScenario> = listOf(
        ClearanceScenario(
            id = "clr_craft_1",
            type = ClearanceType.CRAFT,
            title = "Class C Departure w/ Expect Higher",
            facility = "Reno Clearance Delivery",
            callsign = "Skyhawk 412SP",
            context = "On the ramp at KRNO, filed 9,000 ft to KSMF.",
            atcTransmission = "Skyhawk 412SP, cleared to the Sacramento airport, " +
                "as filed. Climb and maintain 7,000, expect 9,000 one zero minutes after departure. " +
                "Departure frequency 126.3, squawk 4217.",
            fields = listOf(
                ClearanceField(
                    key = "C",
                    label = "C · Clearance Limit",
                    placeholder = "Airport or fix",
                    expected = "KSMF (Sacramento)",
                    matchTokens = listOf(listOf("smf", "ksmf", "sacramento")),
                    note = "Always copy the exact clearance limit.",
                ),
                ClearanceField(
                    key = "R",
                    label = "R · Route",
                    placeholder = "e.g., as filed",
                    expected = "As filed",
                    matchTokens = listOf(listOf("af", "filed", "asfiled")),
                    note = "Shorthand 'AF' means as filed.",
                ),
                ClearanceField(
                    key = "A",
                    label = "A · Altitude",
                    placeholder = "Initial & expect",
                    expected = "Maintain 7,000 · Expect 9,000 in 10 min",
                    matchTokens = listOf(listOf("7000", "7"), listOf("9000", "9"), listOf("10")),
                    note = "Copy initial altitude AND expect time (critical for 91.185 lost comms!).",
                ),
                ClearanceField(
                    key = "F",
                    label = "F · Frequency",
                    placeholder = "Departure freq",
                    expected = "126.3",
                    matchTokens = listOf(listOf("1263", "126.3")),
                    note = "Set Departure in standby before taxiing.",
                ),
                ClearanceField(
                    key = "T",
                    label = "T · Transponder",
                    placeholder = "4-digit squawk",
                    expected = "4217",
                    matchTokens = listOf(listOf("4217")),
                    note = "Always verify and read back discrete beacon codes.",
                ),
            ),
            properReadback = "Cleared to Sacramento as filed, climb and maintain 7,000, expect 9,000 in 10 minutes, departure 126.3, squawk 4217, Skyhawk 412SP.",
            trapTip = "Never drop the 'expect 9,000 in 10 minutes' — under 14 CFR 91.185 lost comms you climb to 9,000 after 10 minutes.",
            reference = "AIM 4-4-3 & 4-4-7",
        ),
        ClearanceScenario(
            id = "clr_craft_2",
            type = ClearanceType.CRAFT,
            title = "Non-Towered Release w/ Void Time",
            facility = "Seattle Center (via FSS / RCO)",
            callsign = "Cherokee 738ER",
            context = "Holding short Runway 34 at a non-towered field, time is 1412Z.",
            atcTransmission = "Cherokee 738ER, cleared to the Yakima airport, direct OLY, Victor 204, " +
                "direct. Maintain 8,000. Departure frequency 124.2, squawk 3154. " +
                "Clearance void if not off by 1425 Zulu. If not off by 1425, advise Seattle Center no later than 1435.",
            fields = listOf(
                ClearanceField(
                    key = "C",
                    label = "C · Clearance Limit",
                    placeholder = "Airport or fix",
                    expected = "KYKM (Yakima)",
                    matchTokens = listOf(listOf("ykm", "kykm", "yakima")),
                    note = "Destination airport.",
                ),
                ClearanceField(
                    key = "R",
                    label = "R · Route",
                    placeholder = "Fixes & airways",
                    expected = "Direct OLY · V204 · Direct",
                    matchTokens = listOf(listOf("oly"), listOf("204", "v204")),
                    note = "Double-check full route amendment from what you filed.",
                ),
                ClearanceField(
                    key = "A",
                    label = "A · Altitude",
                    placeholder = "Maintain altitude",
                    expected = "8,000",
                    matchTokens = listOf(listOf("8000", "8")),
                    note = "Read back exact assigned altitude.",
                ),
                ClearanceField(
                    key = "F",
                    label = "F · Frequency",
                    placeholder = "Departure freq",
                    expected = "124.2",
                    matchTokens = listOf(listOf("1242", "124.2")),
                    note = "Contact Seattle Center after airborne.",
                ),
                ClearanceField(
                    key = "T",
                    label = "T · Squawk & Void Time",
                    placeholder = "Squawk + void/report times",
                    expected = "3154 · Void 1425Z · Report NLT 1435Z",
                    matchTokens = listOf(listOf("3154"), listOf("1425"), listOf("1435")),
                    note = "Always note both void time and 'no later than' check-in time.",
                ),
            ),
            properReadback = "Cleared to Yakima, direct OLY, Victor 204, direct, maintain 8,000, departure 124.2, squawk 3154, void if not off by 1425 Zulu, advise by 1435, Cherokee 738ER.",
            trapTip = "If you miss your 1425Z void time, you may NOT depart on that clearance — advise ATC by 1435Z so the protected airspace can be released.",
            reference = "AIM 5-2-7",
        ),
        ClearanceScenario(
            id = "clr_craft_3",
            type = ClearanceType.CRAFT,
            title = "SID w/ 'Climb Via' & Top Altitude",
            facility = "Denver Clearance Delivery",
            callsign = "Bonanza 905KM",
            context = "Filed DENVER NINE departure, cruise 12,000 ft.",
            atcTransmission = "Bonanza 905KM, cleared to the Aspen airport, DENVER NINE departure, " +
                "then as filed. Climb via SID except maintain 10,000. " +
                "Departure frequency 120.35, squawk 5301.",
            fields = listOf(
                ClearanceField(
                    key = "C",
                    label = "C · Clearance Limit",
                    placeholder = "Airport",
                    expected = "KASE (Aspen)",
                    matchTokens = listOf(listOf("ase", "kase", "aspen")),
                    note = "Destination airport.",
                ),
                ClearanceField(
                    key = "R",
                    label = "R · Route",
                    placeholder = "SID + route",
                    expected = "DENVER 9 SID, then as filed",
                    matchTokens = listOf(listOf("denver", "den"), listOf("9", "nine")),
                    note = "Verify you have the current departure chart loaded.",
                ),
                ClearanceField(
                    key = "A",
                    label = "A · Altitude",
                    placeholder = "SID / exception",
                    expected = "Climb via SID except maintain 10,000",
                    matchTokens = listOf(listOf("sid", "climb"), listOf("10000", "10")),
                    note = "You MUST comply with all published SID crossing restrictions up to 10,000.",
                ),
                ClearanceField(
                    key = "F",
                    label = "F · Frequency",
                    placeholder = "Departure freq",
                    expected = "120.35",
                    matchTokens = listOf(listOf("12035", "120.35")),
                    note = "Exact three-decimal frequency.",
                ),
                ClearanceField(
                    key = "T",
                    label = "T · Transponder",
                    placeholder = "4-digit squawk",
                    expected = "5301",
                    matchTokens = listOf(listOf("5301")),
                    note = "Set before taxi.",
                ),
            ),
            properReadback = "Cleared to Aspen, DENVER NINE departure then as filed, climb via SID except maintain 10,000, departure 120.35, squawk 5301, Bonanza 905KM.",
            trapTip = "'Climb via SID except maintain 10,000' replaces the top altitude — it does NOT cancel published intermediate restrictions.",
            reference = "AIM 5-2-9",
        ),
        ClearanceScenario(
            id = "clr_amend_1",
            type = ClearanceType.AMENDED,
            title = "In-Flight Route & Altitude Amendment",
            facility = "Salt Lake Center",
            callsign = "Skylane 244JP",
            context = "En route on V21 at 11,000 ft, convective cell ahead.",
            atcTransmission = "Skylane 244JP, amended clearance: cleared to the Boise airport, " +
                "direct REO, Victor 4, direct. Cross REO at or above 9,000, maintain 10,000.",
            fields = listOf(
                ClearanceField(
                    key = "R",
                    label = "New Route",
                    placeholder = "Direct fix & airway",
                    expected = "Direct REO · V4 · Direct BOI",
                    matchTokens = listOf(listOf("reo"), listOf("4", "v4")),
                    note = "Load and verify new waypoints before turning.",
                ),
                ClearanceField(
                    key = "X",
                    label = "Crossing Restriction",
                    placeholder = "Fix & altitude",
                    expected = "Cross REO at or above 9,000",
                    matchTokens = listOf(listOf("reo"), listOf("9000", "9")),
                    note = "Read back exact fix and altitude constraint.",
                ),
                ClearanceField(
                    key = "A",
                    label = "Assigned Altitude",
                    placeholder = "Maintain altitude",
                    expected = "Maintain 10,000",
                    matchTokens = listOf(listOf("10000", "10")),
                    note = "You are cleared to descend now from 11,000 to 10,000.",
                ),
            ),
            properReadback = "Cleared to Boise direct REO, Victor 4, direct, cross REO at or above 9,000, maintain 10,000, Skylane 244JP.",
            trapTip = "Always read back the entire amended route when ATC says 'amended clearance' — not just 'roger' or 'direct REO'.",
            reference = "AIM 4-4-7",
        ),
        ClearanceScenario(
            id = "clr_amend_2",
            type = ClearanceType.AMENDED,
            title = "PTAC Approach Clearance",
            facility = "Phoenix Approach",
            callsign = "Arrow 619LC",
            context = "Being vectored for the ILS Runway 26.",
            atcTransmission = "Arrow 619LC, 5 miles from WIKED, turn right heading 230, " +
                "maintain 4,000 until established on the localizer, cleared ILS Runway 26 approach. " +
                "Maintain 120 knots until WIKED.",
            fields = listOf(
                ClearanceField(
                    key = "H",
                    label = "Heading",
                    placeholder = "Turn & heading",
                    expected = "Right heading 230",
                    matchTokens = listOf(listOf("230")),
                    note = "Read back heading immediately.",
                ),
                ClearanceField(
                    key = "A",
                    label = "Altitude Until Established",
                    placeholder = "Altitude",
                    expected = "Maintain 4,000 until established",
                    matchTokens = listOf(listOf("4000", "4")),
                    note = "Do NOT descend below 4,000 until established on a published segment.",
                ),
                ClearanceField(
                    key = "C",
                    label = "Approach Clearance",
                    placeholder = "Approach & runway",
                    expected = "Cleared ILS Runway 26",
                    matchTokens = listOf(listOf("ils"), listOf("26")),
                    note = "Confirm exact approach type and runway number.",
                ),
                ClearanceField(
                    key = "S",
                    label = "Speed Restriction",
                    placeholder = "Speed & fix",
                    expected = "120 kt until WIKED",
                    matchTokens = listOf(listOf("120"), listOf("wiked")),
                    note = "Approach clearance cancels prior speeds unless restated; here ATC restated 'until WIKED' (AIM 4-4-12).",
                ),
            ),
            properReadback = "Right heading 230, maintain 4,000 until established, cleared ILS Runway 26 approach, 120 knots until WIKED, Arrow 619LC.",
            trapTip = "Classic checkride trap: receiving 'cleared approach' does NOT mean you can descend early before intercepting and establishing on the localizer.",
            reference = "AIM 5-4-7",
        ),
        ClearanceScenario(
            id = "clr_amend_3",
            type = ClearanceType.AMENDED,
            title = "Descend Via STAR Restriction",
            facility = "Seattle Center",
            callsign = "Cirrus 882TX",
            context = "Entering the arrival at FL180.",
            atcTransmission = "Cirrus 882TX, descend via the HAWKZ SEVEN arrival, " +
                "Seattle altimeter 29.94, cross HAWKZ at 11,000.",
            fields = listOf(
                ClearanceField(
                    key = "A",
                    label = "STAR / Vertical Clearance",
                    placeholder = "STAR name",
                    expected = "Descend via HAWKZ 7",
                    matchTokens = listOf(listOf("hawkz"), listOf("7", "seven")),
                    note = "Follow all published altitude & speed restrictions on the STAR.",
                ),
                ClearanceField(
                    key = "X",
                    label = "Explicit Crossing",
                    placeholder = "Fix & altitude",
                    expected = "Cross HAWKZ at 11,000",
                    matchTokens = listOf(listOf("hawkz"), listOf("11000", "11")),
                    note = "Cross HAWKZ precisely at 11,000 ft.",
                ),
                ClearanceField(
                    key = "B",
                    label = "Altimeter Setting",
                    placeholder = "Inches Hg",
                    expected = "29.94",
                    matchTokens = listOf(listOf("2994", "29.94")),
                    note = "Set local altimeter when descending below FL180.",
                ),
            ),
            properReadback = "Descend via the HAWKZ SEVEN arrival, cross HAWKZ at 11,000, altimeter 29.94, Cirrus 882TX.",
            trapTip = "Always double-check altimeter below FL180 — an incorrect setting shifts every crossing altitude by ~100 ft per 0.10 inHg.",
            reference = "AIM 5-4-1 & 4-4-7",
        ),
        ClearanceScenario(
            id = "clr_hold_1",
            type = ClearanceType.HOLD,
            title = "Published Hold w/ EFC",
            facility = "Oakland Center",
            callsign = "Mooney 516DR",
            context = "Approaching SUNOL intersection at 6,000 ft.",
            atcTransmission = "Mooney 516DR, hold east of SUNOL intersection as published, " +
                "maintain 6,000, expect further clearance at 1845 Zulu.",
            fields = listOf(
                ClearanceField(
                    key = "FIX",
                    label = "Holding Fix & Direction",
                    placeholder = "Fix & cardinal dir",
                    expected = "East of SUNOL",
                    matchTokens = listOf(listOf("sunol"), listOf("east", "e")),
                    note = "Always verify direction from the fix even on published holds.",
                ),
                ClearanceField(
                    key = "PUB",
                    label = "Turns / Leg",
                    placeholder = "As published",
                    expected = "As published",
                    matchTokens = listOf(listOf("pub", "published")),
                    note = "Fly the charted inbound course, turn direction, and leg length.",
                ),
                ClearanceField(
                    key = "ALT",
                    label = "Altitude",
                    placeholder = "Holding altitude",
                    expected = "6,000",
                    matchTokens = listOf(listOf("6000", "6")),
                    note = "Max holding speed at 6,000 ft MSL is 200 KIAS.",
                ),
                ClearanceField(
                    key = "EFC",
                    label = "EFC Time",
                    placeholder = "Zulu time",
                    expected = "1845Z",
                    matchTokens = listOf(listOf("1845")),
                    note = "Write down EFC — under 91.185 lost comms, depart the hold at EFC.",
                ),
            ),
            properReadback = "Hold east of SUNOL as published, maintain 6,000, expect further clearance 1845 Zulu, Mooney 516DR.",
            trapTip = "Don't forget to report reaching the holding fix (time & altitude) and leaving it.",
            reference = "AIM 5-3-8",
        ),
        ClearanceScenario(
            id = "clr_hold_2",
            type = ClearanceType.HOLD,
            title = "Unpublished Hold (Left Turns, 10 NM)",
            facility = "Albuquerque Center",
            callsign = "Warrior 309BV",
            context = "Tracking inbound toward ABQ VOR at 9,000 ft.",
            atcTransmission = "Warrior 309BV, hold southwest of the Albuquerque VORTAC on the 220 radial, " +
                "left turns, 10-mile legs, maintain 9,000, expect further clearance at 2115 Zulu.",
            fields = listOf(
                ClearanceField(
                    key = "FIX",
                    label = "Fix · Dir · Radial",
                    placeholder = "Fix, direction, radial",
                    expected = "SW of ABQ · 220° radial",
                    matchTokens = listOf(listOf("abq", "albuquerque"), listOf("sw", "southwest"), listOf("220")),
                    note = "Holding SW on 220 radial means inbound course is 040°.",
                ),
                ClearanceField(
                    key = "TRN",
                    label = "Turn Direction",
                    placeholder = "Left or Right",
                    expected = "Left turns",
                    matchTokens = listOf(listOf("left", "l")),
                    note = "Standard holds are right turns — NEVER miss a non-standard left turn instruction.",
                ),
                ClearanceField(
                    key = "LEG",
                    label = "Leg Length",
                    placeholder = "Minutes or NM",
                    expected = "10 NM legs",
                    matchTokens = listOf(listOf("10")),
                    note = "DME/GPS legs replace timing when specified.",
                ),
                ClearanceField(
                    key = "ALT",
                    label = "Altitude & EFC",
                    placeholder = "Altitude + EFC",
                    expected = "9,000 · EFC 2115Z",
                    matchTokens = listOf(listOf("9000", "9"), listOf("2115")),
                    note = "Max holding speed at 9,000 ft MSL is 230 KIAS.",
                ),
            ),
            properReadback = "Hold southwest of Albuquerque on the 220 radial, left turns, 10-mile legs, maintain 9,000, expect further clearance 2115 Zulu, Warrior 309BV.",
            trapTip = "Mental check: holding SW on R-220 → inbound course is reciprocal (040°). Draw the quick holding fix sketch before arriving.",
            reference = "AIM 5-3-8",
        ),
    )

    fun isFieldMatch(field: ClearanceField, rawInput: String): Boolean {
        val cleaned = rawInput.lowercase().replace(Regex("[^a-z0-9.]"), " ")
        val compact = rawInput.lowercase().replace(Regex("[^a-z0-9]"), "")
        if (compact.isBlank()) return false
        return field.matchTokens.all { alternatives ->
            alternatives.any { token ->
                val t = token.lowercase()
                val tCompact = t.replace(Regex("[^a-z0-9]"), "")
                cleaned.split(Regex("\\s+")).contains(t) ||
                    (tCompact.length >= 2 && compact.contains(tCompact))
            }
        }
    }
}
