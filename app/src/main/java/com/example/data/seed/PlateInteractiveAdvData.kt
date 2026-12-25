package com.example.data.seed

object PlateInteractiveAdvData {

    fun exploreItems(plate: ProcedurePlate): List<PlateExploreItem> = when (plate.id) {
        "plate_lda_dca_19" -> listOf(
            PlateExploreItem("ex_lda_strip", PlateSection.BRIEFING, "I-VWH Freq & APP CRS 147°", plate.frequencyLine + " · " + plate.courseLine, "DME required and RADAR required for procedure entry.", NormalizedRect(0.04f, 0.06f, 0.44f, 0.115f)),
            PlateExploreItem("ex_lda_notes", PlateSection.BRIEFING, "Notes & Circling Restrictions", "Circling NA northeast of Rwy 15-33 and Circling Rwy 4 NA. Inop table does not apply. Rwy 19 heli vis <1 SM NA.", "Triangle-A and Triangle-T flags require checking TPP front matter.", NormalizedRect(0.04f, 0.115f, 0.54f, 0.17f)),
            PlateExploreItem("ex_lda_missed", PlateSection.BRIEFING, "Missed Approach Box", plate.missedLine, "Right turn avoids P-56 north of DCA — continue climb-in-hold to 3,000'.", NormalizedRect(0.54f, 0.11f, 0.95f, 0.17f)),
            PlateExploreItem("ex_lda_offset", PlateSection.PLAN, "LOC Offset 40.00° Box", "LOCALIZER 111.35 I-VWH Chan 50(Y) — massive 40.00° offset from Runway 19 centerline!", "Plan your visual final turn early after breaking out clear of weather.", NormalizedRect(0.73f, 0.40f, 0.95f, 0.47f)),
            PlateExploreItem("ex_lda_msa", PlateSection.PLAN, "MSA DCA 25 NM", "2,500' MSL all-around Minimum Safe Altitude within 25 NM of DCA.", "Verify Prohibited Areas P-56A, P-56B, and P-73 depicted nearby.", NormalizedRect(0.05f, 0.48f, 0.24f, 0.60f)),
            PlateExploreItem("ex_lda_prof", PlateSection.PROFILE, "BESSE FAF & Step-Downs", "FERGI 3000 → DARIC 2700 → HATAL 2300 → BESSE (FAF, 5.9) 1700 → WEVPU (4.0) 1100 → ZAXEB (1.6 MAP).", "Descent angle 3.00° / TCH 50' down to MDA.", NormalizedRect(0.34f, 0.70f, 0.95f, 0.85f)),
            PlateExploreItem("ex_lda_mins", PlateSection.MINIMUMS, "S-19 & Circling Minimums", plate.minimumsLine, "MALSF lighting (A4) supports lower visual cue acquisition.", NormalizedRect(0.34f, 0.85f, 0.95f, 0.94f)),
        )
        "plate_locdme_ase_e" -> listOf(
            PlateExploreItem("ex_ase_strip", PlateSection.BRIEFING, "I-ASE Freq & Apt Elev 7838'", plate.frequencyLine + " · " + plate.courseLine, "Rwy Ldg and TDZE read N/A because this is a circling-only procedure.", NormalizedRect(0.04f, 0.06f, 0.42f, 0.115f)),
            PlateExploreItem("ex_ase_notes", PlateSection.BRIEFING, "NA Night · A-NA · ❄ -21°C", "Procedure NA at night. Alternate minimums NA. Cold-temp snowflake -21°C. Circling NA Cat C southwest of Rwy 15-33.", "High terrain requires strict adherence to daytime and cold-temp limits.", NormalizedRect(0.04f, 0.115f, 0.42f, 0.17f)),
            PlateExploreItem("ex_ase_missed", PlateSection.BRIEFING, "I-PKN Missed Approach", plate.missedLine, "Pre-tune I-PKN 108.5 NW course (303°) before crossing DOYPE!", NormalizedRect(0.42f, 0.11f, 0.95f, 0.17f)),
            PlateExploreItem("ex_ase_msa", PlateSection.PLAN, "Split Mountain MSA (13100/15700)", "25 NM around DBL VOR/DME: 13,100' W/NW vs 15,700' E/SE over the Elk Mountains.", "Check terrain contours shaded up to 13,000'+ surrounding the valley.", NormalizedRect(0.05f, 0.20f, 0.22f, 0.31f)),
            PlateExploreItem("ex_ase_dual", PlateSection.PLAN, "DUAL VHF Receivers Required", "Mandatory note printed directly across top of plan view — track I-ASE inbound while pre-tuning I-PKN/DBL for missed.", "Verify both nav receivers pass operational checks prior to departure.", NormalizedRect(0.22f, 0.20f, 0.52f, 0.27f)),
            PlateExploreItem("ex_ase_prof", PlateSection.PROFILE, "Extreme 6.59° Descent Angle", "JARGU 13400 → KICER 12900 → FIMSO 12300 → DOYPE (FAF, 7.1) 11700 → 6.59° / TCH 55' → CEYAG (4.0 MAP).", "VGSI is only 3.50° — expect a very steep stabilized descent from DOYPE.", NormalizedRect(0.34f, 0.72f, 0.95f, 0.89f)),
            PlateExploreItem("ex_ase_mins", PlateSection.MINIMUMS, "Circling-Only Minimums (Cat D NA)", plate.minimumsLine, "High density altitude and sloped runway (1.9% UP / 2.0% DOWN) demand briefing.", NormalizedRect(0.34f, 0.89f, 0.95f, 0.94f)),
        )
        "plate_ils_cat23_den_34l" -> listOf(
            PlateExploreItem("ex_den_strip", PlateSection.BRIEFING, "I-DXU 111.9 & Rwy 16,000'", plate.frequencyLine + " · " + plate.courseLine, "RNP APCH - GPS authorized from IAFs LDORA, BOSSS, TELLR.", NormalizedRect(0.04f, 0.06f, 0.44f, 0.115f)),
            PlateExploreItem("ex_den_notes", PlateSection.BRIEFING, "CAT II RVR 1000 & ALSF-2", "CAT II RVR 1000 requires OpSpec/MSpec/LOA plus autoland or HUD to touchdown. Simultaneous approach authorized.", "ALSF-2 lighting provides red terminating & side row bars for 100' gate.", NormalizedRect(0.04f, 0.115f, 0.55f, 0.17f)),
            PlateExploreItem("ex_den_missed", PlateSection.BRIEFING, "Missed Approach Box", plate.missedLine, "Climb straight to 5,800', then left turn to 11,000' hdg 270° to HYGEN.", NormalizedRect(0.55f, 0.11f, 0.95f, 0.17f)),
            PlateExploreItem("ex_den_im", PlateSection.PLAN, "Inner Marker (IM)", "Located 1,090' prior to threshold (~5422' MSL) to mark the CAT II 100 ft decision height.", "Radio altimeter (RA 108) is primary height reference at CAT II DH.", NormalizedRect(0.51f, 0.28f, 0.65f, 0.34f)),
            PlateExploreItem("ex_den_msa", PlateSection.PLAN, "MSA DVV 25 NM", "8,100' MSL all-around obstacle clearance centered on Mile High VORTAC (DVV 114.7).", "Denver TDZE is already 5,327' MSL — high true airspeed applies!", NormalizedRect(0.73f, 0.55f, 0.94f, 0.67f)),
            PlateExploreItem("ex_den_prof", PlateSection.PROFILE, "Profile View & VGSI Note", "KALHR (IF) 10000 → MERKL 10000 → RNOLD 9000 → WINTR 7000 → GS 3.00° / TCH 55' (VGSI TCH 70').", "IM sits at 5422' MSL just prior to threshold.", NormalizedRect(0.34f, 0.68f, 0.95f, 0.84f)),
            PlateExploreItem("ex_den_mins", PlateSection.MINIMUMS, "CAT II (RA 108/12) & CAT III (RVR 03)", plate.minimumsLine, "Special aircrew and aircraft certification required — strictly prohibited otherwise.", NormalizedRect(0.34f, 0.84f, 0.95f, 0.90f)),
        )
        "plate_rnav_rnp_jac_19" -> listOf(
            PlateExploreItem("ex_jac_strip", PlateSection.BRIEFING, "APP CRS 187° & TDZE 6451'", plate.frequencyLine + " · " + plate.courseLine, "RNP AR APCH-GPS — Authorization Required.", NormalizedRect(0.04f, 0.06f, 0.44f, 0.115f)),
            PlateExploreItem("ex_jac_cold", PlateSection.BRIEFING, "❄ -21°C & Baro-VNAV Limits", "Uncompensated Baro-VNAV NA below -27°C or above 54°C. Inop ALS raises RNP 0.30 all Cats visibility to 1¾ SM.", "Separate from the -21°C cold-temp snowflake correction threshold.", NormalizedRect(0.04f, 0.115f, 0.40f, 0.17f)),
            PlateExploreItem("ex_jac_missed", PlateSection.BRIEFING, "Tiered Climb Gradients (*226 / #210)", plate.missedLine, "Lowest RNP 0.11 DA* requires 226'/NM to 11,400' — check OEI climb performance!", NormalizedRect(0.45f, 0.11f, 0.95f, 0.17f)),
            PlateExploreItem("ex_jac_msa", PlateSection.PLAN, "MSA RW19 25 NM: 14,900'", "Teton Range peaks push 25 NM MSA to nearly 15,000' MSL.", "Check oxygen requirements if holding or diverting above 12,500' MSL.", NormalizedRect(0.24f, 0.21f, 0.42f, 0.32f)),
            PlateExploreItem("ex_jac_rf", PlateSection.PLAN, "Multi-Segment Path & Speed Caps", "ZIBIV (11000 / 210K) → 232° → ZOSUV (9800 / 190K) → 205° → WOMRU (8700) → 187° → YUSGU (FAF, 8000).", "Respect 210K/190K speed limits to stay inside tight valley protection.", NormalizedRect(0.15f, 0.32f, 0.56f, 0.67f)),
            PlateExploreItem("ex_jac_prof", PlateSection.PROFILE, "Profile Descent (GP 3.00° / TCH 50')", "ZIBIV 11000 → ZOSUV 9800 → WOMRU 8700 → YUSGU 8000 → RW19.", "All leg tracks turn right through 232° → 205° → 187° while descending.", NormalizedRect(0.12f, 0.68f, 0.66f, 0.83f)),
            PlateExploreItem("ex_jac_mins", PlateSection.MINIMUMS, "RNP 0.11 vs RNP 0.30 DA Lines", plate.minimumsLine, "AUTHORIZATION REQUIRED banner applies to all rows.", NormalizedRect(0.05f, 0.83f, 0.66f, 0.91f)),
        )
        else -> emptyList()
    }

    fun tapFindTasks(plate: ProcedurePlate): List<TapFindTask> = when (plate.id) {
        "plate_lda_dca_19" -> listOf(
            TapFindTask("tf_lda_1", "Tap the LOC offset 40.00° callout box.", NormalizedRect(0.73f, 0.40f, 0.95f, 0.47f), "LOC Offset 40.00°", "I-VWH 111.35 is offset 40° from Runway 19 to keep traffic clear of P-56.", "Plan View"),
            TapFindTask("tf_lda_2", "Tap the DCA 25 NM MSA circle (2500').", NormalizedRect(0.05f, 0.48f, 0.24f, 0.60f), "MSA 2500'", "All-around 2,500' MSL obstacle clearance within 25 NM of DCA.", "MSA Circle"),
            TapFindTask("tf_lda_3", "Tap the briefing notes listing circling restrictions (Rwy 4 NA).", NormalizedRect(0.04f, 0.115f, 0.54f, 0.17f), "Circling Notes", "Circling NA northeast of Rwy 15-33, Circling Rwy 4 NA, and Inop table NA.", "Briefing Notes"),
            TapFindTask("tf_lda_4", "Tap the S-19 straight-in minimums row.", NormalizedRect(0.34f, 0.855f, 0.95f, 0.895f), "S-19 Minimums", "A: 780/50 · B: 780/55 · C/D: 780-2½ (767 ft height above TDZE).", "Minimums Table"),
        )
        "plate_locdme_ase_e" -> listOf(
            TapFindTask("tf_ase_1", "Tap the cold-temp snowflake (-21°C) / A-NA notes box.", NormalizedRect(0.04f, 0.115f, 0.42f, 0.17f), "NA Night / A-NA / -21°C", "No night ops, no alternate filing, and cold-temp corrections at or below -21°C.", "Briefing Notes"),
            TapFindTask("tf_ase_2", "Tap the DUAL VHF NAVIGATION RECEIVERS REQUIRED warning.", NormalizedRect(0.22f, 0.20f, 0.52f, 0.27f), "Dual VHF Required", "Needed to track I-ASE inbound and I-PKN (108.5) / DBL VOR on missed.", "Plan View"),
            TapFindTask("tf_ase_3", "Tap the steep 6.59° final descent segment on the Profile View.", NormalizedRect(0.62f, 0.78f, 0.85f, 0.88f), "6.59° Descent Angle", "Nearly double the 3.50° VGSI — drops ~700 ft/NM inside DOYPE.", "Profile View"),
            TapFindTask("tf_ase_4", "Tap the circling-only minimums table.", NormalizedRect(0.34f, 0.89f, 0.95f, 0.94f), "Circling Minimums", "A: 9840-3 · B: 10220-3 · C: 10960-3 · D: NA.", "Minimums Table"),
        )
        "plate_ils_cat23_den_34l" -> listOf(
            TapFindTask("tf_den_1", "Tap the CAT II RVR 1000 authorization note.", NormalizedRect(0.04f, 0.115f, 0.55f, 0.17f), "CAT II RVR 1000 Note", "Requires specific OpSpec/MSpec/LOA plus autoland or HUD to touchdown.", "Briefing Notes"),
            TapFindTask("tf_den_2", "Tap the Inner Marker (IM) symbol on the Plan View.", NormalizedRect(0.51f, 0.28f, 0.65f, 0.34f), "Inner Marker (IM)", "Marks ~100 ft above TDZE (5422' MSL) just prior to the Rwy 34L threshold.", "CAT II/III Symbology"),
            TapFindTask("tf_den_3", "Tap the DVV 25 NM MSA circle (8100').", NormalizedRect(0.73f, 0.55f, 0.94f, 0.67f), "MSA 8100'", "8,100' MSL obstacle clearance within 25 NM of Mile High VORTAC.", "MSA Circle"),
            TapFindTask("tf_den_4", "Tap the CAT II & CAT III minimums rows.", NormalizedRect(0.34f, 0.84f, 0.95f, 0.90f), "RA 108/12 & RVR 03", "CAT II uses Radio Altimeter DH 108 / RVR 1200; CAT III goes to RVR 300 ft.", "Minimums Table"),
        )
        "plate_rnav_rnp_jac_19" -> listOf(
            TapFindTask("tf_jac_1", "Tap the uncompensated Baro-VNAV & -21°C notes box.", NormalizedRect(0.04f, 0.115f, 0.40f, 0.17f), "Baro-VNAV Temp Limits", "NA below -27°C or above 54°C; separate -21°C cold-temp snowflake applies.", "Briefing Notes"),
            TapFindTask("tf_jac_2", "Tap the missed approach climb gradient notes (*226'/NM & #210'/NM).", NormalizedRect(0.45f, 0.11f, 0.95f, 0.17f), "Tiered Climb Gradients", "*226'/NM to 11,400' unlocks RNP 0.11; #210'/NM unlocks RNP 0.30 DA#.", "Missed Approach"),
            TapFindTask("tf_jac_3", "Tap the 14,900' MSA circle centered on RW19.", NormalizedRect(0.24f, 0.21f, 0.42f, 0.32f), "MSA 14,900'", "Extreme Teton mountain terrain forces MSA to nearly 15,000' MSL.", "MSA Circle"),
            TapFindTask("tf_jac_4", "Tap the RNP 0.11 DA* (6781/40) row.", NormalizedRect(0.05f, 0.835f, 0.66f, 0.865f), "RNP 0.11 DA*", "330 HAT / RVR 4000 (¾ SM) with 226'/NM missed climb & AR approval.", "Minimums Table"),
        )
        else -> emptyList()
    }
}
