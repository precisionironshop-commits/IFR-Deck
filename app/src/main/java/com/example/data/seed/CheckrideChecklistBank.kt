package com.example.data.seed

data class CheckrideChecklistItem(
    val id: String,
    val area: String,
    val acsRef: String,
    val title: String,
    val detail: String,
)

data class CheatSheetEntry(
    val id: String,
    val tag: String,
    val title: String,
    val citation: String,
    val lines: List<String>,
)

object CheckrideChecklistBank {
    val areas: List<String> = listOf(
        "I · Preflight Prep",
        "II · Preflight Procedures",
        "III · ATC & Holds",
        "IV · Basic Instrument",
        "V · Navigation Systems",
        "VI · Approaches",
        "VII · Emergency Ops",
    )

    val items: List<CheckrideChecklistItem> = listOf(
        // Area I
        CheckrideChecklistItem(
            id = "acs_i_a1",
            area = "I · Preflight Prep",
            acsRef = "IR.I.A",
            title = "61.57(c) IFR currency & IPC rules",
            detail = "6 approaches, holding, intercepting & tracking in 6 calendar months; 6-mo grace w/ safety pilot; IPC thereafter.",
        ),
        CheckrideChecklistItem(
            id = "acs_i_a2",
            area = "I · Preflight Prep",
            acsRef = "IR.I.A",
            title = "Required documents & medical currency",
            detail = "Pilot cert, medical/BasicMed, gov photo ID, ARROW docs, logbook endorsements, 91.103 preflight action.",
        ),
        CheckrideChecklistItem(
            id = "acs_i_b1",
            area = "I · Preflight Prep",
            acsRef = "IR.I.B",
            title = "Weather products & icing hazards",
            detail = "Decode METAR/TAF, PIREPs, G-AIRMET/SIGMET (AK/HI text AIRMET), Prog charts, icing types (rime/clear/mixed), freezing level.",
        ),
        CheckrideChecklistItem(
            id = "acs_i_c1",
            area = "I · Preflight Prep",
            acsRef = "IR.I.C",
            title = "91.169 alternate & 91.167 fuel planning",
            detail = "1-2-3 rule (±1 hr, 2,000 ft, 3 SM); 600-2 / 800-2 standard alternate mins; dest + alt + 45 min reserve.",
        ),
        CheckrideChecklistItem(
            id = "acs_i_c2",
            area = "I · Preflight Prep",
            acsRef = "IR.I.C",
            title = "Route, NOTAMs, terrain & W&B",
            detail = "MEA/MOCA check, TFRs, approach/runway NOTAMs, cold-temp airports, CG & climb gradient performance.",
        ),
        // Area II
        CheckrideChecklistItem(
            id = "acs_ii_a1",
            area = "II · Preflight Procedures",
            acsRef = "IR.II.A",
            title = "Pitot-static, gyro/AHRS & anti-ice",
            detail = "Know failure indications for blocked pitot vs drain hole vs static port, plus alternate static & vacuum/electrical backup.",
        ),
        CheckrideChecklistItem(
            id = "acs_ii_b1",
            area = "II · Preflight Procedures",
            acsRef = "IR.II.B",
            title = "91.205(d) IFR equipment & 91.171 VOR check",
            detail = "GRABCARD + 91.205(b)/(c); VOR check within 30 days (VOT ±4°, ground ±4°, air ±6°, dual ±4°) logged.",
        ),
        CheckrideChecklistItem(
            id = "acs_ii_b2",
            area = "II · Preflight Procedures",
            acsRef = "IR.II.B",
            title = "GPS/WAAS DB currency & RAIM check",
            detail = "Verify nav database currency for IFR approaches, TSO-C129/196 vs C145/146 alternate rules, RAIM prediction if non-WAAS.",
        ),
        CheckrideChecklistItem(
            id = "acs_ii_c1",
            area = "II · Preflight Procedures",
            acsRef = "IR.II.C",
            title = "Instrument taxi check",
            detail = "Altimeter within ±75 ft of field elevation; compass, heading indicator, AI, turn coordinator & ball respond correctly.",
        ),
        // Area III
        CheckrideChecklistItem(
            id = "acs_iii_a1",
            area = "III · ATC & Holds",
            acsRef = "IR.III.A",
            title = "Copy & read back IFR clearance (CRAFT)",
            detail = "Clearance limit, Route, Altitude, Frequency, Transponder. Verify amendments & read back hold-short/altitudes.",
        ),
        CheckrideChecklistItem(
            id = "acs_iii_a2",
            area = "III · ATC & Holds",
            acsRef = "IR.III.A",
            title = "Mandatory non-radar position reports",
            detail = "Report ETA changes >2 min (non-radar), vacating altitude, leaving hold, unforecast weather, missed approach, unable 500 fpm (all IFR).",
        ),
        CheckrideChecklistItem(
            id = "acs_iii_b1",
            area = "III · ATC & Holds",
            acsRef = "IR.III.B",
            title = "Holding entries, speeds & timing",
            detail = "Direct / Parallel / Teardrop sectors; max 200/230/265 KIAS; 1 min inbound ≤14,000 ft, 1.5 min >14,000 ft.",
        ),
        // Area IV
        CheckrideChecklistItem(
            id = "acs_iv_a1",
            area = "IV · Basic Instrument",
            acsRef = "IR.IV.A",
            title = "Basic instrument scan & tolerances",
            detail = "Hold altitude ±100 ft, heading ±10°, airspeed ±10 kt using pitch/power + radial/bank cross-check.",
        ),
        CheckrideChecklistItem(
            id = "acs_iv_b1",
            area = "IV · Basic Instrument",
            acsRef = "IR.IV.B",
            title = "Unusual attitude recovery",
            detail = "Nose-high: power, pitch down, level wings. Nose-low: reduce power, level wings, pull smoothly out of dive.",
        ),
        // Area V
        CheckrideChecklistItem(
            id = "acs_v_a1",
            area = "V · Navigation Systems",
            acsRef = "IR.V.A",
            title = "Intercept/track VOR, LOC & DME arcs",
            detail = "Maintain within ¾-scale deflection; lead turns onto arcs (~0.5–1% of GS) and twist-10/turn-10 technique.",
        ),
        CheckrideChecklistItem(
            id = "acs_v_b1",
            area = "V · Navigation Systems",
            acsRef = "IR.V.B",
            title = "ODP, SID, STAR & en route altitudes",
            detail = "Know MEA vs MOCA (22 NM nav), MCA, MRA, MORA/OROCA, MAA, and climb-via / descend-via rules.",
        ),
        // Area VI
        CheckrideChecklistItem(
            id = "acs_vi_a1",
            area = "VI · Approaches",
            acsRef = "IR.VI.A",
            title = "Nonprecision approach & stepdowns",
            detail = "MDA +100/−0 ft, identify VDP & MAP (timing/fix), track within ¾-scale, stabilize before leaving MDA.",
        ),
        CheckrideChecklistItem(
            id = "acs_vi_b1",
            area = "VI · Approaches",
            acsRef = "IR.VI.B",
            title = "Precision (ILS) & APV w/ DA (LPV)",
            detail = "Brief glideslope intercept altitude & DA, maintain within ¾-scale localizer & glideslope, go missed cleanly at DA.",
        ),
        CheckrideChecklistItem(
            id = "acs_vi_c1",
            area = "VI · Approaches",
            acsRef = "IR.VI.C",
            title = "Missed approach execution",
            detail = "Cram/Climb/Clean/Course/Call — pitch for climb immediately, don't turn early before MAP, follow published instructions.",
        ),
        CheckrideChecklistItem(
            id = "acs_vi_d1",
            area = "VI · Approaches",
            acsRef = "IR.VI.D",
            title = "Circling approach & protected radius",
            detail = "Expanded [C] radii at ≤1,000' MSL (AIM 5-4-20): Cat A 1.3, B 1.7, C 2.7, D 3.6 NM (larger above 1,000'); lose sight → climb toward runway & missed.",
        ),
        CheckrideChecklistItem(
            id = "acs_vi_e1",
            area = "VI · Approaches",
            acsRef = "IR.VI.E",
            title = "91.175(c) descent below DA/MDA",
            detail = "Normal maneuvering position, prescribed flight visibility, and at least 1 required visual reference (ALS red bars limit 100 ft).",
        ),
        // Area VII
        CheckrideChecklistItem(
            id = "acs_vii_a1",
            area = "VII · Emergency Ops",
            acsRef = "IR.VII.A",
            title = "91.185 lost comms (AVE F / MEA)",
            detail = "VMC → stay VMC & land. IMC → Squawk 7600, Route AVE F, Altitude highest MEA/Expected/Assigned, depart at EFC/ETA.",
        ),
        CheckrideChecklistItem(
            id = "acs_vii_c1",
            area = "VII · Emergency Ops",
            acsRef = "IR.VII.D",
            title = "Partial-panel approach & timed turns",
            detail = "Use mag compass/turn coordinator + airspeed/VSI/altimeter; 3°/sec standard rate turns; no-gyro vectors if available.",
        ),
    )

    val cheatSheet: List<CheatSheetEntry> = listOf(
        CheatSheetEntry(
            id = "cs_grabcard",
            tag = "EQUIPMENT",
            title = "GRABCARD (IFR Instruments)",
            citation = "14 CFR 91.205(d)",
            lines = listOf(
                "G · Generator / Alternator of adequate capacity",
                "R · Radios & nav equipment appropriate for route",
                "A · Altimeter — sensitive, adjustable for baro pressure",
                "B · Ball — slip-skid indicator",
                "C · Clock w/ sweep-second pointer or digital display",
                "A · Attitude indicator",
                "R · Rate-of-turn indicator",
                "D · Directional gyro / heading indicator",
                "Note: Plus VFR day (91.205(b)), and VFR night (91.205(c)) when operating IFR at night.",
            ),
        ),
        CheatSheetEntry(
            id = "cs_lost_comms",
            tag = "EMERGENCY",
            title = "Lost Comms — AVE F / MEA",
            citation = "14 CFR 91.185",
            lines = listOf(
                "If VMC or encounter VMC: continue VFR and land ASAP.",
                "If IMC — Squawk 7600 and fly:",
                "Route: Assigned → Vectored → Expected → Filed (AVE F)",
                "Altitude (highest): Minimum IFR · Expected · Assigned (MEA)",
                "Leave clearance limit: At EFC if issued; else at ETA (if IAF) or immediately proceed to an IAF for approach at ETA (if not IAF).",
            ),
        ),
        CheatSheetEntry(
            id = "cs_alternate",
            tag = "PLANNING",
            title = "1-2-3 Alternate & Fuel Rules",
            citation = "14 CFR 91.169 & 91.167",
            lines = listOf(
                "Alternate required unless ±1 hr ETA: ceiling ≥ 2,000 ft AGL & vis ≥ 3 SM.",
                "Standard alternate mins: 600-2 (precision) · 800-2 (nonprecision).",
                "No published IAP at alternate: ceiling/vis allowing VFR descent from MEA.",
                "Fuel: Destination + Alternate (if req.) + 45 min at normal cruise.",
            ),
        ),
        CheatSheetEntry(
            id = "cs_6hits",
            tag = "CURRENCY",
            title = "6-HITS Instrument Currency",
            citation = "14 CFR 61.57(c)",
            lines = listOf(
                "Preceding 6 calendar months (actual, simulated, or approved FTD):",
                "· 6 instrument approaches",
                "· Holding procedures and tasks",
                "· Intercepting and tracking courses via nav systems",
                "Lapsed ≤ 6 mo: safety pilot grace period. Lapsed > 6 mo: IPC required.",
            ),
        ),
        CheatSheetEntry(
            id = "cs_holds",
            tag = "HOLDING",
            title = "Max Holding Speeds & Timing",
            citation = "AIM 5-3-8",
            lines = listOf(
                "MHA – 6,000 ft MSL: 200 KIAS max",
                "6,001 – 14,000 ft MSL: 230 KIAS max",
                "Above 14,000 ft MSL: 265 KIAS max",
                "Inbound leg: 1 min (≤ 14,000 ft) · 1.5 min (> 14,000 ft)",
                "Report reaching holding fix (time & altitude) and leaving it.",
            ),
        ),
        CheatSheetEntry(
            id = "cs_91175",
            tag = "APPROACH",
            title = "Below DA / MDA Visual Rules",
            citation = "14 CFR 91.175(c)",
            lines = listOf(
                "1. Continuously in position to descend to land via normal maneuvers",
                "2. Flight visibility ≥ prescribed minimum for the approach",
                "3. At least 1 required visual reference distinctly visible:",
                "   ALS (only to 100 ft above TDZE unless red bars visible),",
                "   threshold, REIL, VASI/PAPI, TDZ, or runway/markings/lights.",
            ),
        ),
        CheatSheetEntry(
            id = "cs_vor_checks",
            tag = "NAV CHECK",
            title = "VOR Check Tolerances (30 Days)",
            citation = "14 CFR 91.171",
            lines = listOf(
                "VOT: ±4° (0° FROM or 180° TO)",
                "Ground checkpoint: ±4°",
                "Airborne checkpoint: ±6°",
                "Dual VOR cross-check: within 4° of each other",
                "Log date, place, bearing error, and signature.",
            ),
        ),
        CheatSheetEntry(
            id = "cs_reports",
            tag = "COMMS",
            title = "Non-Radar Reports (MARVELOUS VFR C500)",
            citation = "AIM 5-3-3 & 14 CFR 91.183",
            lines = listOf(
                "M Missed approach · A Airspeed change >5% or 10 kt (greater)",
                "R Reaching holding fix · V VFR-on-top altitude change",
                "E ETA change >2 min (≥3 min NAT non-radar) · L Leaving hold",
                "O Outer marker / FAF inbound (non-radar) · U Unforecast wx",
                "S Safety of flight · V Vacating altitude · F Final approach fix (non-radar, if no OM)",
                "R Radio/nav failure · C Compulsory pts · 500 Unable 500 fpm (all IFR)",
            ),
        ),
        CheatSheetEntry(
            id = "cs_craft",
            tag = "CLEARANCE",
            title = "IFR Clearance Copy — CRAFT",
            citation = "AIM 4-4-3",
            lines = listOf(
                "C · Clearance limit (destination airport or fix)",
                "R · Route (SID, airways, direct fixes)",
                "A · Altitude (initial, expect higher in X min)",
                "F · Frequency (departure control)",
                "T · Transponder (discrete squawk code)",
            ),
        ),
    )
}
