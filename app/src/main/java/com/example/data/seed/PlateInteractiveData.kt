package com.example.data.seed

enum class PlateSection(val label: String) {
    BRIEFING("Strip"),
    PLAN("Plan"),
    PROFILE("Profile"),
    MINIMUMS("Mins"),
}

data class NormalizedRect(
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float,
) {
    fun contains(nx: Float, ny: Float, pad: Float = 0.03f): Boolean =
        nx in (left - pad)..(right + pad) && ny in (top - pad)..(bottom + pad)

    val centerX: Float get() = (left + right) / 2f
    val centerY: Float get() = (top + bottom) / 2f
}

data class PlateExploreItem(
    val id: String,
    val section: PlateSection,
    val title: String,
    val detail: String,
    val faaTip: String,
    val rect: NormalizedRect,
)

data class TapFindTask(
    val id: String,
    val prompt: String,
    val targetRect: NormalizedRect,
    val successTitle: String,
    val explanation: String,
    val referenceTag: String,
)

data class BriefStep(
    val id: String,
    val label: String,
    val questionPrompt: String,
    val readbackValue: String,
    val note: String,
    val section: PlateSection,
    val rect: NormalizedRect,
)

object PlateInteractiveData {

    fun sectionRect(section: PlateSection): NormalizedRect = when (section) {
        PlateSection.BRIEFING -> NormalizedRect(0.04f, 0.06f, 0.96f, 0.22f)
        PlateSection.PLAN -> NormalizedRect(0.04f, 0.22f, 0.96f, 0.63f)
        PlateSection.PROFILE -> NormalizedRect(0.04f, 0.63f, 0.96f, 0.84f)
        PlateSection.MINIMUMS -> NormalizedRect(0.04f, 0.83f, 0.96f, 0.94f)
    }

    fun sectionAt(nx: Float, ny: Float): PlateSection = when {
        ny < 0.22f -> PlateSection.BRIEFING
        ny < 0.63f -> PlateSection.PLAN
        ny < 0.83f -> PlateSection.PROFILE
        else -> PlateSection.MINIMUMS
    }

    fun exploreItems(plate: ProcedurePlate): List<PlateExploreItem> {
        return when (plate.id) {
            "plate_ils_27r" -> listOf(
                PlateExploreItem("ex_ils_strip", PlateSection.BRIEFING, "Briefing Strip & Dual-DME", plate.frequencyLine + " · " + plate.courseLine, "DME comes from GSU (116.9) — simultaneous reception of I-AFA and GSU DME is required.", NormalizedRect(0.04f, 0.06f, 0.44f, 0.115f)),
                PlateExploreItem("ex_ils_notes", PlateSection.BRIEFING, "Notes & ▼T Flag", "DME and RADAR required. Simultaneous approach authorized. Inop table does not apply to S-ILS 27R all Cats.", "Inverted 'T' means check Takeoff Minimums/ODP in the TPP front section.", NormalizedRect(0.04f, 0.115f, 0.51f, 0.18f)),
                PlateExploreItem("ex_ils_missed", PlateSection.BRIEFING, "Missed Approach Box", plate.missedLine, "Brief the climb-first altitude (1,500') and left turn to 265° before crossing OSTRR.", NormalizedRect(0.66f, 0.11f, 0.95f, 0.18f)),
                PlateExploreItem("ex_ils_hold", PlateSection.PLAN, "DUTIE Missed Hold Inset", "Holding on RMG VORTAC R-165 (115.4, Chan 101) at DUTIE (RMG 31.3 DME/RADAR) at 4,000'.", "Insets keep the Plan View clean while still showing the complete missed routing.", NormalizedRect(0.04f, 0.22f, 0.29f, 0.38f)),
                PlateExploreItem("ex_ils_msa", PlateSection.PLAN, "MSA ATL 25 NM", "3,100' MSL all-around Minimum Safe Altitude centered on ATL within 25 NM.", "MSA guarantees 1,000 ft obstacle clearance in an emergency, not normal nav clearance.", NormalizedRect(0.75f, 0.23f, 0.94f, 0.355f)),
                PlateExploreItem("ex_ils_prof", PlateSection.PROFILE, "Profile Descent & Step-Downs", "YOUYU 7000 → MMCAP 6000 → MAASN (IF) 5000 → MRCER 4000 → OSTRR (GSU 5.4, FAF) 2700 → 3.00° GS / TCH 56'.", "Note non-coincident VGSI (3.00° / TCH 72') printed directly above the profile.", NormalizedRect(0.33f, 0.63f, 0.95f, 0.83f)),
                PlateExploreItem("ex_ils_time", PlateSection.MINIMUMS, "FAF→MAP 5.2 NM Timing", "60 kt: 5:12 · 90 kt: 3:28 · 120 kt: 2:36 · 150 kt: 2:05 · 180 kt: 1:44.", "Back up your glide slope/DME with a timer at OSTRR in case of failure.", NormalizedRect(0.04f, 0.87f, 0.34f, 0.935f)),
                PlateExploreItem("ex_ils_mins", PlateSection.MINIMUMS, "Minimums & Sidestep 27L", plate.minimumsLine + " · SIDESTEP 27L A–C: 1420/55 · D: 1420-1½.", "If glide slope fails, transition immediately to S-LOC 27R (1420/40 A/B, 1420/50 C/D).", NormalizedRect(0.34f, 0.83f, 0.95f, 0.935f)),
            )
            "plate_rnav_18" -> listOf(
                PlateExploreItem("ex_rnav_strip", PlateSection.BRIEFING, "WAAS Channel & Course", plate.frequencyLine + " · " + plate.courseLine, "Confirm WAAS channel 40006 (W18A) and final course 176° before activating.", NormalizedRect(0.04f, 0.065f, 0.39f, 0.115f)),
                PlateExploreItem("ex_rnav_notes", PlateSection.BRIEFING, "Inop ALS & Baro-VNAV Notes", "Uncompensated Baro-VNAV NA below -16°C or above 52°C. *RVR 1800 authorized with FD, AP, or HUD to DA.", "Black inverted 'T' and 'A' require checking Takeoff and Alternate minimums.", NormalizedRect(0.04f, 0.115f, 0.71f, 0.18f)),
                PlateExploreItem("ex_rnav_taa", PlateSection.PLAN, "30 NM TAA Sectors (NoPT)", "IBORE (left, 3500), MULEE (center, 3500 / 4200 north arc), ZUMPI (right, 3500) let GPS flights join NoPT.", "Watch sector step-downs: only the outer 15–30 NM MULEE north arc requires 4200'.", NormalizedRect(0.65f, 0.22f, 0.94f, 0.34f)),
                PlateExploreItem("ex_rnav_hold", PlateSection.PLAN, "KOBME Missed Hold Inset", "Climb to 3,500' direct KOBME and hold (8 NM legs, inbound 356°/176°).", "Verify GPS switches out of terminal/approach mode cleanly when going missed.", NormalizedRect(0.04f, 0.54f, 0.22f, 0.65f)),
                PlateExploreItem("ex_rnav_cinux", PlateSection.PROFILE, "Profile & CINUX Step-Down", "MULEE 3500 → ROTOE (FAF) 2600 → CINUX (1.3 NM to RW18) 1360' step-down → RW18 (GP 3.00° / TCH 51').", "On LNAV-only, never descend below 1,360' until clearly past CINUX.", NormalizedRect(0.04f, 0.645f, 0.66f, 0.805f)),
                PlateExploreItem("ex_rnav_mins", PlateSection.MINIMUMS, "LPV / LNAV/VNAV / LNAV", "LPV DA* 1100/24 (200-½) · LNAV/VNAV DA 1260/30 · LNAV MDA A/B 1260/24, C 1260/30, D/E 1260/50.", "If WAAS drops out and downgrades to LNAV, raise your floor immediately to 1,260' MDA.", NormalizedRect(0.04f, 0.805f, 0.66f, 0.935f)),
            )
            "plate_vor_36" -> listOf(
                PlateExploreItem("ex_vor_strip", PlateSection.BRIEFING, "VORTAC Freq & Course", plate.frequencyLine + " · " + plate.courseLine, "Tune and positively IDENT DRK 114.1 (Chan 88) before joining the 10 DME arc.", NormalizedRect(0.04f, 0.065f, 0.38f, 0.115f)),
                PlateExploreItem("ex_vor_missed", PlateSection.BRIEFING, "Missed Approach Box", plate.missedLine, "Climbing LEFT turn first to 9,000' via R-305, then right turn direct DRK.", NormalizedRect(0.54f, 0.11f, 0.95f, 0.16f)),
                PlateExploreItem("ex_vor_arc", PlateSection.PLAN, "DRK 10 DME Arc (9000 NoPT)", "SCTCH (IAF) and BORBN (IAF) join the DRK 10 DME arc at 9,000' NoPT to DILLY (IF).", "Use 'Twist 10°, Turn 10°' and remember arcs are NoPT.", NormalizedRect(0.18f, 0.23f, 0.60f, 0.48f)),
                PlateExploreItem("ex_vor_msa", PlateSection.PLAN, "MSA DRK 25 NM", "9,100' MSL Minimum Safe Altitude within 25 NM of DRK VORTAC — mountainous terrain.", "Prescott TDZE is 5,027' MSL — expect noticeably higher TAS than IAS.", NormalizedRect(0.05f, 0.58f, 0.23f, 0.70f)),
                PlateExploreItem("ex_vor_prof", PlateSection.PROFILE, "3.63° Descent & Step-Downs", "PT 8500 → DRK VORTAC (FAF) 6600 → 3.63° descent (VGSI is steeper at 4.24°!) → DRK 3 → DRK 4 (MAP).", "At 120 kt GS on 3.63°, target ~770 fpm instead of the usual 600 fpm.", NormalizedRect(0.04f, 0.705f, 0.66f, 0.86f)),
                PlateExploreItem("ex_vor_mins", PlateSection.MINIMUMS, "Minimums (Cat D NA)", plate.minimumsLine, "Circling Rwy 3L and 30 NA at night (listed in briefing notes).", NormalizedRect(0.04f, 0.86f, 0.66f, 0.935f)),
                PlateExploreItem("ex_vor_time", PlateSection.MINIMUMS, "FAF→MAP 4 NM Timing", "60 kt: 4:00 · 90 kt: 2:40 · 120 kt: 2:00 · 150 kt: 1:36 · 180 kt: 1:20.", "Start your timer passing DRK overhead as backup to DME.", NormalizedRect(0.66f, 0.885f, 0.95f, 0.935f)),
            )
            "plate_loc_bc_09" -> listOf(
                PlateExploreItem("ex_bc_strip", PlateSection.BRIEFING, "I-RDD Freq & DME Req.", plate.frequencyLine + " · DME required.", "Tune I-RDD 108.7 (Chan 24). Note: Use I-RDD DME when on the localizer course.", NormalizedRect(0.04f, 0.065f, 0.39f, 0.115f)),
                PlateExploreItem("ex_bc_arc", PlateSection.PLAN, "RDD 17 DME Arc & Lead Radials", "FOLDS and GARSA (IAFs) join the RDD 17 DME arc at 5,900' to WYSKI (I-RDD 15.9). Lead radials LR-334 & LR-349.", "Roll onto the 166° inbound course smoothly when crossing the lead radial.", NormalizedRect(0.18f, 0.20f, 0.92f, 0.38f)),
                PlateExploreItem("ex_bc_msa", PlateSection.PLAN, "4-Sector MSA (RDD 25 NM)", "6600' N · 8100' E · 4800' S · 8200' W — reflects surrounding Sierra/Cascade terrain.", "Always verify which quadrant you're in relative to RDD VORTAC.", NormalizedRect(0.05f, 0.48f, 0.22f, 0.60f)),
                PlateExploreItem("ex_bc_alt", PlateSection.PLAN, "Alternate Missed Apch Fix", "REDDING VORTAC (114.35, Chan 90Y) on R-175 serves as the alternate missed holding fix.", "Primary missed climbs to 2000, left turn to 5000 hdg 015° to ITMOR (RDD 12 DME).", NormalizedRect(0.76f, 0.56f, 0.95f, 0.685f)),
                PlateExploreItem("ex_bc_prof", PlateSection.PROFILE, "BACK COURSE Warnings", "'Disregard glideslope indications.' and 'Localizer back course unusable inside 2.0 DME above 2000.'", "Standard CDI reverses sensing inbound — fly AWAY from the deflected needle.", NormalizedRect(0.33f, 0.685f, 0.95f, 0.86f)),
                PlateExploreItem("ex_bc_mins", PlateSection.MINIMUMS, "Minimums Table", plate.minimumsLine, "Circling Rwy 13 is NA at night per the briefing notes.", NormalizedRect(0.33f, 0.86f, 0.95f, 0.935f)),
            )
            "plate_rnav_cold_32" -> listOf(
                PlateExploreItem("ex_cold_flag", PlateSection.BRIEFING, "Cold-Temp Snowflake (❄ -11°C)", "When Missoula surface temp is -11°C or colder, apply AIM 7-3-1 / 7-3-4 ICAO cold-temp altitude corrections and advise ATC (all corrected segments except final).", "'High to Low, Look Out Below' — true altitude is lower than indicated.", NormalizedRect(0.04f, 0.145f, 0.13f, 0.18f)),
                PlateExploreItem("ex_cold_missed", PlateSection.BRIEFING, "200K Cap & 325'/NM Climb", "(Do not exceed 200K until CINON) Climb to 12000 via CINON→TUSEE→JENKI. Requires 325 ft/NM to 7,700'!", "If unable to meet 325'/NM, you MUST use the higher † LPV DA (4229-4).", NormalizedRect(0.58f, 0.11f, 0.95f, 0.18f)),
                PlateExploreItem("ex_cold_msa", PlateSection.PLAN, "Mountain MSA: 11,000'", "25 NM MSA centered on RW12 is 11,000' MSL — surrounded by rugged Montana peaks (shaded contours).", "Also note 'Procedure NA' arrival restrictions at CHARL, RIVAL, and JENKI.", NormalizedRect(0.78f, 0.33f, 0.94f, 0.44f)),
                PlateExploreItem("ex_cold_prof", PlateSection.PROFILE, "Profile & BEGPE Step-Down", "ODIRE 9400 → CALIP 7000 → SUPPY (FAF) 6200 → BEGPE (5 NM to RW12) *4840 → *1.2 NM → RW12.", "Check density altitude and true airspeed — Missoula TDZE is 3,200' MSL.", NormalizedRect(0.33f, 0.635f, 0.95f, 0.795f)),
                PlateExploreItem("ex_cold_mins", PlateSection.MINIMUMS, "Dual LPV DA Lines (3400 vs 4229)", "LPV DA## (325'/NM climb): 3400/24 (200-½). LPV DA† (standard climb): 4229-4 (1100-4) — 829 ft higher!", "Always verify which climb-gradient line your aircraft actually meets.", NormalizedRect(0.33f, 0.795f, 0.95f, 0.935f)),
            )
            "plate_vor_a_circle" -> listOf(
                PlateExploreItem("ex_cira_title", PlateSection.BRIEFING, "VOR-A (Circling Only)", "Letter suffix means NO straight-in minimums are authorized; Rwy Ldg and TDZE read N/A.", "Brief your visual circling side and direction before passing the FAF.", NormalizedRect(0.65f, 0.06f, 0.95f, 0.115f)),
                PlateExploreItem("ex_cira_msa", PlateSection.PLAN, "Coastal vs Mountain MSA", "25 NM MSA around OCN VORTAC: 2,100' west over the Pacific vs 7,000' east inland.", "Always brief terrain sectors before executing an approach near coastlines.", NormalizedRect(0.05f, 0.20f, 0.23f, 0.33f)),
                PlateExploreItem("ex_cira_hold", PlateSection.PLAN, "OCN VORTAC & 1-Min Hold", "OCEANSIDE (115.3, Chan 100) serves as IAF/FAF with a 1-min holding-in-lieu (090°/270°) unless arriving on R-301.", "NoPT applies for arrival on OCN VORTAC airway radial 301.", NormalizedRect(0.34f, 0.26f, 0.71f, 0.385f)),
                PlateExploreItem("ex_cira_alt", PlateSection.PLAN, "Alternate Missed Fix (REDIN)", "REDIN (OCN 17.4 DME) serves as the alternate missed holding fix if MZB is unavailable.", "Primary missed climbs to 3,000' hdg 180° and MZB R-326 to MZB VORTAC.", NormalizedRect(0.04f, 0.49f, 0.29f, 0.68f)),
                PlateExploreItem("ex_cira_mins", PlateSection.MINIMUMS, "ZEBNU Fix Minimums", "Standard Circling: A 1300-1¼ · B 1300-1½. Identifying ZEBNU (OCN 7 DME) drops Cat A to 920-1 & B to 1020-1!", "If sight of the runway is lost while circling, climb TOWARD the landing runway.", NormalizedRect(0.04f, 0.845f, 0.66f, 0.935f)),
                PlateExploreItem("ex_cira_time", PlateSection.MINIMUMS, "9.4 NM Timing Table", "60 kt: 9:24 · 90 kt: 6:16 · 120 kt: 4:42 · 150 kt: 3:46 · 180 kt: 3:08.", "Longer FAF-to-MAP leg makes wind-drift timing checks especially important.", NormalizedRect(0.66f, 0.885f, 0.95f, 0.935f)),
            )
            "plate_sid_valley2" -> listOf(
                PlateExploreItem("ex_sid_top", PlateSection.BRIEFING, "Top Altitude: 16,000'", "Climb to 16,000' MSL or lower assigned altitude unless ATC clears higher.", "Verify sectorized Departure Control frequencies on the upper-right block.", NormalizedRect(0.04f, 0.075f, 0.28f, 0.13f)),
                PlateExploreItem("ex_sid_sua", PlateSection.PLAN, "Restricted Area R-3203", "R-3203 sits directly south of BOI VORTAC — avoid entering unless active clearance received.", "Always scan SID graphics for nearby SUA/MOAs before takeoff.", NormalizedRect(0.49f, 0.43f, 0.78f, 0.64f)),
                PlateExploreItem("ex_sid_grad", PlateSection.PROFILE, "240'/NM Climb (Rwys 10L/R)", "Rwys 28L/R: Standard (200'/NM). Rwys 10L/R: Minimum climb of 240' per NM to 5,700' MSL.", "At 120 kt GS, 240'/NM requires 480 fpm climb (higher TAS at Boise elevation!).", NormalizedRect(0.06f, 0.64f, 0.65f, 0.70f)),
                PlateExploreItem("ex_sid_lost", PlateSection.MINIMUMS, "Lost Communications", "If not in contact with Boise Departure at 10,000' (or lower assigned alt), continue climb to assigned altitude & route.", "Route description also notes: expect filed altitude 10 minutes after departure.", NormalizedRect(0.05f, 0.87f, 0.94f, 0.92f)),
            )
            "plate_star_metro3" -> listOf(
                PlateExploreItem("ex_star_gassi", PlateSection.PLAN, "GASSI Transition (FL190)", "From GASSI via FMG R-007 (187° inbound, 40 NM, MEA FL190) toward ANAHO INT/DME.", "Check chart note: 'RADAR required.' and 'Chart not to scale.'", NormalizedRect(0.46f, 0.09f, 0.65f, 0.38f)),
                PlateExploreItem("ex_star_llc", PlateSection.PLAN, "LOVELOCK Transition (15,000')", "From LOVELOCK (116.5 LLC, Chan 112) via R-240 (40 NM, MEA 15,000') to ANAHO.", "Confirm exact transition fix on your clearance before descent.", NormalizedRect(0.66f, 0.20f, 0.94f, 0.37f)),
                PlateExploreItem("ex_star_anaho", PlateSection.PLAN, "ANAHO — Expect 16000̲", "Under Turbojet Vertical Navigation Planning Info, underline means expect to cross AT OR ABOVE 16,000'.", "Line UNDER = floor (at or above); line OVER = ceiling (at or below).", NormalizedRect(0.41f, 0.41f, 0.74f, 0.49f)),
                PlateExploreItem("ex_star_glider", PlateSection.PROFILE, "Intense Glider Activity", "Sierra wave soaring creates intense glider traffic up to FL180 near Reno/Tahoe.", "Maintain vigilant scan and query ATC for wave-soaring advisories.", NormalizedRect(0.55f, 0.70f, 0.95f, 0.735f)),
                PlateExploreItem("ex_star_desc", PlateSection.MINIMUMS, "After ANAHO — Heading 240°", "Depart ANAHO INT/DME heading 240° for radar vectors to final approach course (I-RNO 110.9).", "Do not proceed direct to KRNO unless cleared by NorCal Approach.", NormalizedRect(0.05f, 0.77f, 0.95f, 0.92f)),
            )
            "plate_enroute_l14" -> listOf(
                PlateExploreItem("ex_enr_oroca", PlateSection.PLAN, "Grid OROCA 7200'", "Large '72' inside the lat/lon block guarantees obstacle clearance only — NO nav or comms guarantee.", "Confirm GPS/radio coverage independently when flying direct off-airway.", NormalizedRect(0.09f, 0.44f, 0.28f, 0.58f)),
                PlateExploreItem("ex_enr_mea", PlateSection.PLAN, "MEA 6000 / *MOCA 4500", "MEA (6,000') covers obstacle + full nav signal. Asterisk *MOCA (4,500') guarantees nav signal only ≤22 NM from VOR.", "Obstacle clearance is already built in (2,000 ft mountainous, 1,000 ft non-mountainous).", NormalizedRect(0.24f, 0.32f, 0.46f, 0.46f)),
                PlateExploreItem("ex_enr_cop", PlateSection.PLAN, "Changeover Point (COP 22 | 18)", "Switch from WEST VOR to EAST VOR at 22 NM eastbound (18 NM from EAST). Midpoint applies if unprinted.", "Offset COPs are commonly caused by terrain blocking line-of-sight from one station.", NormalizedRect(0.47f, 0.31f, 0.61f, 0.44f)),
                PlateExploreItem("ex_enr_knots", PlateSection.PLAN, "KNOTS (Compulsory ▲ + MRA)", "Solid black triangle = mandatory report in non-radar without request. 'R 6500' = Minimum Reception Altitude.", "Open/hollow triangles (△) are on-request reporting points only.", NormalizedRect(0.64f, 0.32f, 0.80f, 0.47f)),
                PlateExploreItem("ex_enr_troute", PlateSection.PLAN, "T270 RNAV Tango Route", "Blue T-routes are GPS/RNAV low-altitude airways published independently of VOR reception.", "T-routes are especially valuable where ground VORs are decommissioned or shadowed.", NormalizedRect(0.32f, 0.47f, 0.72f, 0.55f)),
            )
            else -> PlateInteractiveAdvData.exploreItems(plate)
        }
    }

    fun tapFindTasks(plate: ProcedurePlate): List<TapFindTask> = when (plate.id) {
        "plate_ils_27r" -> listOf(
            TapFindTask("tf_ils_1", "Tap the dual-DME & simultaneous approach notes box.", NormalizedRect(0.04f, 0.11f, 0.51f, 0.18f), "Notes Box", "Requires simultaneous reception of I-AFA and GSU DME; inverted 'T' flags takeoff minimums.", "Briefing Strip"),
            TapFindTask("tf_ils_2", "Tap the missed approach holding fix inset (DUTIE / RMG 31.3).", NormalizedRect(0.04f, 0.22f, 0.29f, 0.38f), "DUTIE Hold Inset", "Left turn to 4,000' hdg 265° and RMG R-165 to DUTIE/RMG 31.3 DME/RADAR and hold.", "Missed Approach"),
            TapFindTask("tf_ils_3", "Tap the ATL 25 NM MSA circle.", NormalizedRect(0.75f, 0.23f, 0.94f, 0.355f), "MSA 3100'", "3,100' MSL all-around obstacle clearance within 25 NM of ATL.", "MSA Circle"),
            TapFindTask("tf_ils_4", "Tap the S-LOC 27R non-precision minimums row.", NormalizedRect(0.34f, 0.865f, 0.95f, 0.905f), "S-LOC 27R", "If glideslope fails: A/B 1420/40 · C/D 1420/50.", "Minimums Table"),
            TapFindTask("tf_ils_5", "Tap the FAF→MAP 5.2 NM timing table.", NormalizedRect(0.04f, 0.87f, 0.34f, 0.935f), "Timing Table", "60: 5:12 · 90: 3:28 · 120: 2:36 · 150: 2:05 · 180: 1:44.", "Profile / Timing"),
        )
        "plate_rnav_18" -> listOf(
            TapFindTask("tf_rnav_1", "Tap the MULEE 30 NM TAA sector (upper right of Plan View).", NormalizedRect(0.65f, 0.22f, 0.94f, 0.34f), "MULEE TAA", "Outer north arc requires 4,200'; inner 15 NM drops to 3,500' NoPT.", "AIM 5-4-5"),
            TapFindTask("tf_rnav_2", "Tap the KOBME missed approach holding inset.", NormalizedRect(0.04f, 0.54f, 0.22f, 0.65f), "KOBME 3500'", "Climb to 3,500' direct KOBME and hold (8 NM legs).", "Missed Approach"),
            TapFindTask("tf_rnav_3", "Tap the CINUX step-down fix (1360') on the Profile View.", NormalizedRect(0.41f, 0.70f, 0.56f, 0.795f), "CINUX 1360'", "On LNAV-only, remain at or above 1,360' until 1.3 NM to RW18.", "Profile View"),
            TapFindTask("tf_rnav_4", "Tap the LPV DA* (1100/24) minimums row.", NormalizedRect(0.04f, 0.818f, 0.66f, 0.855f), "LPV DA* 1100/24", "Asterisk authorizes RVR 1800 with FD, AP, or HUD to DA.", "Minimums Table"),
        )
        "plate_vor_36" -> listOf(
            TapFindTask("tf_vor_1", "Tap the DRK 10 DME arc on the Plan View.", NormalizedRect(0.18f, 0.23f, 0.56f, 0.43f), "DRK 10 DME Arc", "SCTCH and BORBN feed the 10 DME arc at 9,000' NoPT to DILLY.", "DME Arc"),
            TapFindTask("tf_vor_2", "Tap the MSA DRK 25 NM circle.", NormalizedRect(0.05f, 0.58f, 0.23f, 0.70f), "MSA 9100'", "High surrounding terrain requires 9,100' MSL within 25 NM.", "MSA Circle"),
            TapFindTask("tf_vor_3", "Tap the FAF→MAP 4 NM timing table.", NormalizedRect(0.66f, 0.885f, 0.95f, 0.935f), "Timing Table", "120 kt = 2:00 · 90 kt = 2:40 from DRK overhead to the 4 NM MAP.", "Timing Table"),
            TapFindTask("tf_vor_4", "Tap the missed approach instructions box.", NormalizedRect(0.54f, 0.11f, 0.95f, 0.16f), "Missed Approach", "Climbing left turn to 9,000' via R-305, then right turn direct DRK.", "Missed Approach"),
        )
        "plate_loc_bc_09" -> listOf(
            TapFindTask("tf_bc_1", "Tap the 4-sector MSA circle (RDD 25 NM).", NormalizedRect(0.05f, 0.48f, 0.22f, 0.60f), "4-Sector MSA", "6600 N · 8100 E · 4800 S · 8200 W around RDD VORTAC.", "MSA Circle"),
            TapFindTask("tf_bc_2", "Tap the 'Disregard glideslope indications.' warning.", NormalizedRect(0.33f, 0.73f, 0.53f, 0.785f), "No Glideslope", "Back course approaches never provide usable vertical glideslope guidance.", "Profile Note"),
            TapFindTask("tf_bc_3", "Tap the Alternate Missed Approach Fix box (REDDING RDD).", NormalizedRect(0.76f, 0.56f, 0.95f, 0.685f), "Alternate Missed Fix", "REDDING VORTAC (114.35, Chan 90Y) on R-175.", "Missed Approach"),
            TapFindTask("tf_bc_4", "Tap the RDD 17 DME arc on the Plan View.", NormalizedRect(0.18f, 0.20f, 0.92f, 0.38f), "RDD 17 DME Arc", "5,900' arc feeding WYSKI (I-RDD 15.9); remember to use I-RDD DME inbound.", "DME Arc"),
        )
        "plate_rnav_cold_32" -> listOf(
            TapFindTask("tf_cold_1", "Tap the Cold-Temp Snowflake icon (-11°C).", NormalizedRect(0.04f, 0.145f, 0.13f, 0.18f), "❄ -11°C Snowflake", "Below -11°C, apply AIM 7-3-1 / 7-3-4 corrections and advise ATC (all corrected segments except final).", "AIM 7-3-4"),
            TapFindTask("tf_cold_2", "Tap the missed approach box showing the 200K cap & 325'/NM climb.", NormalizedRect(0.58f, 0.11f, 0.95f, 0.18f), "325'/NM · 200K Cap", "Missing this climb gradient forces use of the much higher † LPV DA (4229-4).", "Missed Approach"),
            TapFindTask("tf_cold_3", "Tap the 11,000' mountain MSA circle.", NormalizedRect(0.78f, 0.33f, 0.94f, 0.44f), "MSA 11000'", "High surrounding Montana peaks drive the 25 NM MSA to 11,000' MSL.", "MSA Circle"),
            TapFindTask("tf_cold_4", "Tap the dual LPV DA rows (3400/24 vs 4229-4).", NormalizedRect(0.33f, 0.812f, 0.95f, 0.868f), "Dual LPV DA", "829-foot jump if unable to meet the 325 ft/NM missed approach climb gradient!", "Minimums Table"),
        )
        "plate_vor_a_circle" -> listOf(
            TapFindTask("tf_cir_1", "Tap the 25 NM MSA circle comparing ocean vs mountain sectors.", NormalizedRect(0.05f, 0.20f, 0.23f, 0.33f), "MSA 2100' / 7000'", "2,100' west over the ocean vs 7,000' east inland over rising terrain.", "MSA Circle"),
            TapFindTask("tf_cir_2", "Tap the ZEBNU FIX MINIMUMS row at the bottom.", NormalizedRect(0.04f, 0.892f, 0.66f, 0.935f), "ZEBNU Fix Mins", "Identifying OCN 7 DME drops Cat A from 1300-1¼ to 920-1!", "Minimums Table"),
            TapFindTask("tf_cir_3", "Tap the Alternate Missed Approach Fix box (REDIN).", NormalizedRect(0.04f, 0.49f, 0.29f, 0.68f), "REDIN OCN 17.4", "Provides an alternate holding fix if MZB VORTAC is out of service.", "Missed Approach"),
        )
        "plate_sid_valley2" -> listOf(
            TapFindTask("tf_sid_1", "Tap the Top Altitude box.", NormalizedRect(0.04f, 0.075f, 0.28f, 0.13f), "Top Altitude: 16000", "Climb to 16,000' MSL or lower assigned altitude unless cleared higher.", "SID Header"),
            TapFindTask("tf_sid_2", "Tap Restricted Area R-3203 south of Boise.", NormalizedRect(0.49f, 0.43f, 0.78f, 0.64f), "R-3203", "Avoid active restricted airspace unless specifically cleared through.", "Airspace"),
            TapFindTask("tf_sid_3", "Tap the non-standard 240'/NM takeoff climb requirement.", NormalizedRect(0.06f, 0.64f, 0.65f, 0.70f), "240'/NM to 5700'", "Applies to Rwys 10L/R only (Rwys 28L/R use standard 200'/NM).", "Takeoff Minimums"),
            TapFindTask("tf_sid_4", "Tap the Lost Communications instructions.", NormalizedRect(0.05f, 0.87f, 0.94f, 0.92f), "Lost Comms Note", "If not in contact at 10,000' (or lower assigned alt), continue to assigned alt & route.", "Lost Comms"),
        )
        "plate_star_metro3" -> listOf(
            TapFindTask("tf_star_1", "Tap the ANAHO 'Expect 16000̲' planning altitude.", NormalizedRect(0.41f, 0.41f, 0.74f, 0.49f), "Expect ≥16,000'", "Underline beneath 16000 denotes a floor: at or above 16,000' MSL.", "STAR Symbology"),
            TapFindTask("tf_star_2", "Tap the glider activity caution.", NormalizedRect(0.55f, 0.70f, 0.95f, 0.735f), "Gliders to FL180", "CAUTION: Intense glider activity up to FL180 along the Sierra arrival.", "Traffic Caution"),
            TapFindTask("tf_star_3", "Tap the LOVELOCK transition (116.5 LLC).", NormalizedRect(0.66f, 0.20f, 0.94f, 0.37f), "LOVELOCK Transition", "Via LLC R-240 (40 NM, MEA 15,000') to ANAHO INT/DME.", "STAR Transition"),
        )
        "plate_enroute_l14" -> listOf(
            TapFindTask("tf_enr_1", "Tap the Changeover Point (COP) bracket on V23.", NormalizedRect(0.46f, 0.31f, 0.62f, 0.44f), "COP 22 | 18", "Switch tuning from WEST VOR to EAST VOR at 22 NM eastbound (18 NM from EAST).", "Low Enroute"),
            TapFindTask("tf_enr_2", "Tap the MOCA altitude (*4500) beneath MEA 6000.", NormalizedRect(0.24f, 0.39f, 0.46f, 0.46f), "*MOCA 4500'", "Asterisk = MOCA: obstacle clearance full leg, VOR signal guaranteed only ≤22 NM.", "AIM 5-3-4"),
            TapFindTask("tf_enr_3", "Tap the compulsory reporting point triangle at KNOTS.", NormalizedRect(0.64f, 0.31f, 0.80f, 0.46f), "Solid ▲ KNOTS", "Solid triangle = mandatory position report in non-radar without request; R 6500 = MRA.", "Enroute Symbology"),
            TapFindTask("tf_enr_4", "Tap the Grid OROCA ('72').", NormalizedRect(0.09f, 0.44f, 0.28f, 0.58f), "OROCA 7,200'", "Off-route obstacle clearance ONLY — does NOT guarantee nav or comm reception.", "Enroute Legend"),
        )
        else -> PlateInteractiveAdvData.tapFindTasks(plate)
    }

    fun briefSteps(plate: ProcedurePlate): List<BriefStep> = listOf(
        BriefStep(
            id = "${plate.id}_b1",
            label = "1 · IDENT & FREQ",
            questionPrompt = "Confirm primary navaid, tower/CTAF, and weather frequency.",
            readbackValue = plate.frequencyLine,
            note = "Tune and positively IDENT primary nav before intercepting the procedure.",
            section = PlateSection.BRIEFING,
            rect = NormalizedRect(0.04f, 0.06f, 0.96f, 0.22f),
        ),
        BriefStep(
            id = "${plate.id}_b2",
            label = "2 · FINAL COURSE",
            questionPrompt = "Call out the published course / glidepath or routing.",
            readbackValue = plate.courseLine,
            note = "Set CDI/OBS (or confirm FMS active course) before crossing the IF.",
            section = PlateSection.BRIEFING,
            rect = NormalizedRect(0.04f, 0.06f, 0.45f, 0.12f),
        ),
        BriefStep(
            id = "${plate.id}_b3",
            label = "3 · ALTITUDES & FIXES",
            questionPrompt = "Scan Plan & Profile views for step-down floors and crossing restrictions.",
            readbackValue = plate.summary,
            note = "Never descend below a published step-down altitude until clearly past the fix.",
            section = PlateSection.PROFILE,
            rect = NormalizedRect(0.04f, 0.63f, 0.96f, 0.84f),
        ),
        BriefStep(
            id = "${plate.id}_b4",
            label = "4 · MINIMUMS",
            questionPrompt = "Lock in your aircraft category's DA/MDA and visibility requirement.",
            readbackValue = plate.minimumsLine,
            note = "Verify whether any NOTAMs, climb gradients, or inop lights increase minimums.",
            section = PlateSection.MINIMUMS,
            rect = NormalizedRect(0.04f, 0.81f, 0.96f, 0.94f),
        ),
        BriefStep(
            id = "${plate.id}_b5",
            label = "5 · MISSED APPROACH",
            questionPrompt = "Brief the FIRST climb altitude and turn direction out loud.",
            readbackValue = plate.missedLine,
            note = "Know where you go first before starting the descent past the FAF.",
            section = PlateSection.BRIEFING,
            rect = NormalizedRect(0.54f, 0.105f, 0.96f, 0.185f),
        ),
    )
}
