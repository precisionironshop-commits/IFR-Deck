package com.example.data.seed

enum class EmergencyCategory(val label: String) {
    LOST_COMMS("Lost Comms"),
    PARTIAL_PANEL("Partial Panel"),
    SYSTEMS("Pitot / Icing"),
}

data class ScenarioOption(
    val id: String,
    val text: String,
    val isOptimal: Boolean,
    val feedback: String,
    val citation: String,
    val nextNodeId: String? = null,
)

data class ScenarioNode(
    val id: String,
    val stageLabel: String,
    val panelSnapshot: List<Pair<String, String>>,
    val prompt: String,
    val options: List<ScenarioOption>,
)

data class EmergencyScenario(
    val id: String,
    val category: EmergencyCategory,
    val title: String,
    val summary: String,
    val startNodeId: String,
    val nodes: Map<String, ScenarioNode>,
)

object EmergencyScenarioBank {
    val scenarios: List<EmergencyScenario> = listOf(
        EmergencyScenario(
            id = "emg_lost_comms_imc",
            category = EmergencyCategory.LOST_COMMS,
            title = "Lost Comms While Vectored (IMC)",
            summary = "91.185 AVE F route, MEA altitude & EFC departure timing.",
            startNodeId = "lc1_s1",
            nodes = mapOf(
                "lc1_s1" to ScenarioNode(
                    id = "lc1_s1",
                    stageLabel = "STEP 1 · ROUTE (AVE F)",
                    panelSnapshot = listOf(
                        "WX" to "Solid IMC · OVC008",
                        "HDG" to "Vectored 090° to V23",
                        "ALT" to "5,000 ft MSL",
                        "RAD" to "Both COM dead · TX ok?",
                    ),
                    prompt = "You lose two-way radio comms in solid IMC. ATC previously cleared you to KXYZ via V23, then vectored you heading 090° to intercept V23. What do you fly first?",
                    options = listOf(
                        ScenarioOption(
                            id = "lc1_s1_a",
                            text = "Fly direct from present position to the filed destination airport KXYZ.",
                            isOptimal = false,
                            feedback = "Direct-to-destination skips the 91.185 hierarchy. You were being vectored to V23 — rejoin V23 directly.",
                            citation = "14 CFR 91.185(c)(1)",
                            nextNodeId = "lc1_s2",
                        ),
                        ScenarioOption(
                            id = "lc1_s1_b",
                            text = "Squawk 7600 and proceed direct from where comms failed to the fix/airway specified in the vector (V23).",
                            isOptimal = true,
                            feedback = "Exact 91.185 rule: AVE F puts Vectored directly after Assigned. Rejoin V23 via the vector and squawk 7600.",
                            citation = "14 CFR 91.185(c)(1)",
                            nextNodeId = "lc1_s2",
                        ),
                        ScenarioOption(
                            id = "lc1_s1_c",
                            text = "Squawk 7700 and turn back toward your departure airport immediately.",
                            isOptimal = false,
                            feedback = "Lost comms alone is squawk 7600 (7700 is general emergency). Turning back breaks ATC's separation plan.",
                            citation = "AIM 6-4-1",
                            nextNodeId = "lc1_s2",
                        ),
                    ),
                ),
                "lc1_s2" to ScenarioNode(
                    id = "lc1_s2",
                    stageLabel = "STEP 2 · ALTITUDE (MEA)",
                    panelSnapshot = listOf(
                        "ASSIGNED" to "5,000 ft MSL",
                        "EXPECTED" to "7,000 ft in 10 min (elapsed)",
                        "SEG MEA" to "8,000 ft MSL (ahead)",
                        "SQUAWK" to "7600",
                    ),
                    prompt = "Your last assigned altitude was 5,000 ft, ATC told you to expect 7,000 ft in 10 minutes (time elapsed), and the next V23 segment has an MEA of 8,000 ft. What altitude do you fly?",
                    options = listOf(
                        ScenarioOption(
                            id = "lc1_s2_a",
                            text = "Stay at 5,000 ft since that was your last assigned altitude.",
                            isOptimal = false,
                            feedback = "5,000 ft is below the 8,000 ft MEA! Under 91.185 you must fly the HIGHEST of MEA, Expected, or Assigned.",
                            citation = "14 CFR 91.185(c)(2)",
                            nextNodeId = "lc1_s3",
                        ),
                        ScenarioOption(
                            id = "lc1_s2_b",
                            text = "Climb to 7,000 ft (Expected) and hold there.",
                            isOptimal = false,
                            feedback = "Expected (7,000) beats Assigned (5,000), but the upcoming MEA (8,000) is higher — terrain clearance wins.",
                            citation = "14 CFR 91.185(c)(2)",
                            nextNodeId = "lc1_s3",
                        ),
                        ScenarioOption(
                            id = "lc1_s2_c",
                            text = "Climb to 8,000 ft (MEA) for that route segment — highest of Minimum, Expected, Assigned.",
                            isOptimal = true,
                            feedback = "Correct. Always choose the HIGHEST of Minimum IFR altitude (MEA), Expected, or Assigned for each segment.",
                            citation = "14 CFR 91.185(c)(2)",
                            nextNodeId = "lc1_s3",
                        ),
                    ),
                ),
                "lc1_s3" to ScenarioNode(
                    id = "lc1_s3",
                    stageLabel = "STEP 3 · LEAVE CLEARANCE LIMIT",
                    panelSnapshot = listOf(
                        "LIMIT" to "VOR IAF (approach fix)",
                        "ETA" to "1540Z (from flight plan)",
                        "EFC" to "None issued",
                        "TIME NOW" to "1528Z",
                    ),
                    prompt = "You arrive at the clearance limit fix (an IAF for the approach) at 1528Z with NO EFC issued. Your flight-plan ETA is 1540Z. When do you begin the approach?",
                    options = listOf(
                        ScenarioOption(
                            id = "lc1_s3_a",
                            text = "Descend immediately at 1528Z to get on the ground faster.",
                            isOptimal = false,
                            feedback = "Too early. When the clearance limit IS an IAF and no EFC was given, hold until ETA (1540Z) so ATC expects your descent.",
                            citation = "14 CFR 91.185(c)(3)(i)",
                            nextNodeId = null,
                        ),
                        ScenarioOption(
                            id = "lc1_s3_b",
                            text = "Hold at the IAF and begin descent/approach as close as possible to your ETA of 1540Z.",
                            isOptimal = true,
                            feedback = "Spot on. No EFC + limit is an IAF → hold at the fix and commence descent/approach as close as possible to ETA.",
                            citation = "14 CFR 91.185(c)(3)(i)",
                            nextNodeId = null,
                        ),
                        ScenarioOption(
                            id = "lc1_s3_c",
                            text = "Wait 30 minutes past ETA before leaving the fix.",
                            isOptimal = false,
                            feedback = "Never add an arbitrary 30-minute buffer — execute as close as possible to the filed/amended ETA.",
                            citation = "14 CFR 91.185(c)(3)(i)",
                            nextNodeId = null,
                        ),
                    ),
                ),
            ),
        ),
        EmergencyScenario(
            id = "emg_lost_comms_vmc",
            category = EmergencyCategory.LOST_COMMS,
            title = "Lost Comms — VMC Breakout Trap",
            summary = "Classic DPE checkride trap: 91.185(b) VMC priority.",
            startNodeId = "lv_s1",
            nodes = mapOf(
                "lv_s1" to ScenarioNode(
                    id = "lv_s1",
                    stageLabel = "STEP 1 · CHECK WEATHER FIRST",
                    panelSnapshot = listOf(
                        "WX" to "Severe clear VMC · 15 SM",
                        "ALT" to "6,000 ft MSL (IFR flight plan)",
                        "DEST" to "120 NM ahead (OVC006 forecast)",
                        "NEARBY" to "Towered field 12 NM VMC",
                    ),
                    prompt = "You lose all radio comms while on an IFR flight plan in clear VMC weather. Forecast at your destination 120 NM away is OVC006. What is required?",
                    options = listOf(
                        ScenarioOption(
                            id = "lv_s1_a",
                            text = "Continue IFR on AVE F / MEA all the way to your destination.",
                            isOptimal = false,
                            feedback = "Classic DPE trap! Under 91.185(b), if in VMC you MUST remain VFR and land as soon as practicable — don't fly back into IMC.",
                            citation = "14 CFR 91.185(b)",
                            nextNodeId = "lv_s2",
                        ),
                        ScenarioOption(
                            id = "lv_s1_b",
                            text = "Squawk 7600, remain VFR, land at the nearest suitable VMC airport, and notify ATC ASAP.",
                            isOptimal = true,
                            feedback = "Exact 91.185(b) rule: VMC overrides AVE F / MEA. Stay VMC, land safely, and close your flight plan / notify ATC immediately.",
                            citation = "14 CFR 91.185(b)",
                            nextNodeId = "lv_s2",
                        ),
                    ),
                ),
                "lv_s2" to ScenarioNode(
                    id = "lv_s2",
                    stageLabel = "STEP 2 · AFTER LANDING",
                    panelSnapshot = listOf(
                        "FIELD" to "Towered Class D · VMC",
                        "SQUAWK" to "7600",
                        "LIGHT" to "Steady green received",
                    ),
                    prompt = "You entered the pattern watching for light-gun signals and received a steady green light on final. After landing clear of the runway, what next?",
                    options = listOf(
                        ScenarioOption(
                            id = "lv_s2_a",
                            text = "Shut down and call FSS/ATC by phone to report landing and cancel IFR.",
                            isOptimal = true,
                            feedback = "Correct! Always cancel IFR / notify ATC as soon as practicable so search & rescue is never triggered.",
                            citation = "14 CFR 91.185(b) & AIM 6-4-1",
                            nextNodeId = null,
                        ),
                        ScenarioOption(
                            id = "lv_s2_b",
                            text = "Wait for the battery to recharge; no phone call is needed since Tower saw you.",
                            isOptimal = false,
                            feedback = "Don't assume the controlling Center/Approach knows you landed safely at an alternate field — call and confirm cancellation.",
                            citation = "14 CFR 91.185(b)",
                            nextNodeId = null,
                        ),
                    ),
                ),
            ),
        ),
        EmergencyScenario(
            id = "emg_partial_panel",
            category = EmergencyCategory.PARTIAL_PANEL,
            title = "Vacuum / AI Failure in IMC",
            summary = "Failure diagnosis, ANDS/UNOS compass errors & timed turns.",
            startNodeId = "pp_s1",
            nodes = mapOf(
                "pp_s1" to ScenarioNode(
                    id = "pp_s1",
                    stageLabel = "STEP 1 · CROSS-CHECK & ISOLATE",
                    panelSnapshot = listOf(
                        "AI" to "Slowly rolling 25° right",
                        "DG" to "Drifting steadily",
                        "TC" to "Wings level · Ball centered",
                        "ALT/VSI" to "Steady 5,000 ft · 0 FPM",
                        "VAC" to "0.8 inHg (low)",
                    ),
                    prompt = "In IMC at 5,000 ft your attitude indicator starts rolling right and the DG drifts. Your turn coordinator shows wings level, altitude and VSI are steady, and vacuum reads 0.8 inHg. What is your FIRST action?",
                    options = listOf(
                        ScenarioOption(
                            id = "pp_s1_a",
                            text = "Roll left immediately to level the attitude indicator.",
                            isOptimal = false,
                            feedback = "Do NOT chase a failed AI! Cross-checking TC + ALT + VSI + vacuum confirms you are wings level — chasing it causes a spiral.",
                            citation = "FAA-H-8083-15B Ch. 5 & Ch. 6",
                            nextNodeId = "pp_s2",
                        ),
                        ScenarioOption(
                            id = "pp_s1_b",
                            text = "Cover/ignore failed AI & DG, transition to TC + mag compass + pitot-static, and declare/notify ATC.",
                            isOptimal = true,
                            feedback = "Correct! Cross-check confirms vacuum failure. Cover the failed gyros so they don't pull your scan, fly primary pitch/bank via altimeter/VSI/TC, and tell ATC.",
                            citation = "FAA-H-8083-15B & AIM 6-1-1 / 6-1-2",
                            nextNodeId = "pp_s2",
                        ),
                    ),
                ),
                "pp_s2" to ScenarioNode(
                    id = "pp_s2",
                    stageLabel = "STEP 2 · COMPASS TURNS",
                    panelSnapshot = listOf(
                        "HDG" to "360° (North)",
                        "TARGET" to "090° (East)",
                        "MODE" to "Timed turn (3°/sec)",
                    ),
                    prompt = "ATC gives you a vector to turn right from heading 360° to 090° on partial panel. How do you execute the turn accurately?",
                    options = listOf(
                        ScenarioOption(
                            id = "pp_s2_a",
                            text = "Hold a standard-rate right turn (TC wing on index) for 30 seconds, then level and check compass once straight.",
                            isOptimal = true,
                            feedback = "Exact! 90° ÷ 3°/sec = 30 seconds. Always read the magnetic compass only when wings are level, unaccelerated, and straight.",
                            citation = "FAA-H-8083-15B Ch. 5",
                            nextNodeId = "pp_s3",
                        ),
                        ScenarioOption(
                            id = "pp_s2_b",
                            text = "Watch the magnetic compass continuously and roll out precisely as it passes 090°.",
                            isOptimal = false,
                            feedback = "Compass dip/turning error causes lag on north and lead on south. Use timed standard-rate turns, then verify straight & level.",
                            citation = "FAA-H-8083-15B Ch. 5",
                            nextNodeId = "pp_s3",
                        ),
                    ),
                ),
                "pp_s3" to ScenarioNode(
                    id = "pp_s3",
                    stageLabel = "STEP 3 · APPROACH ASSISTANCE",
                    panelSnapshot = listOf(
                        "ATC" to "Offers no-gyro vectors",
                        "WX" to "OVC010 · 4 SM",
                    ),
                    prompt = "ATC offers 'no-gyro vectors' to the ILS final approach course. What does that mean you do?",
                    options = listOf(
                        ScenarioOption(
                            id = "pp_s3_a",
                            text = "Make standard-rate turns immediately on 'turn left/right', stop turning on 'stop turn'; half-standard rate on final.",
                            isOptimal = true,
                            feedback = "Correct! Standard rate prior to final, then HALF-standard rate once on final approach so you don't overshoot the localizer.",
                            citation = "AIM 5-4-11",
                            nextNodeId = null,
                        ),
                        ScenarioOption(
                            id = "pp_s3_b",
                            text = "Steep 30° bank turns to hit ATC's requested headings quickly.",
                            isOptimal = false,
                            feedback = "Never use steep banks on partial panel in IMC — stick to standard rate (and half-standard on final).",
                            citation = "AIM 5-4-11",
                            nextNodeId = null,
                        ),
                    ),
                ),
            ),
        ),
        EmergencyScenario(
            id = "emg_pitot_icing",
            category = EmergencyCategory.SYSTEMS,
            title = "Blocked Pitot & Structural Icing",
            summary = "Diagnose pitot blockage acting as altimeter & icing exit plan.",
            startNodeId = "pi_s1",
            nodes = mapOf(
                "pi_s1" to ScenarioNode(
                    id = "pi_s1",
                    stageLabel = "STEP 1 · DIAGNOSE INDICATIONS",
                    panelSnapshot = listOf(
                        "OAT" to "-2°C (in visible moisture)",
                        "ASI" to "Climbing steadily as you climb!",
                        "PITCH" to "Normal climb attitude",
                        "PITOT HT" to "OFF (forgot)",
                    ),
                    prompt = "In freezing visible moisture, as you climb through 7,000 ft your airspeed indicator starts rising abnormally even though your pitch and power haven't changed. What is blocked?",
                    options = listOf(
                        ScenarioOption(
                            id = "pi_s1_a",
                            text = "Static port only.",
                            isOptimal = false,
                            feedback = "If only static is blocked, ASI reads LOW during a climb (and altimeter/VSI freeze).",
                            citation = "FAA-H-8083-15B Ch. 5",
                            nextNodeId = "pi_s2",
                        ),
                        ScenarioOption(
                            id = "pi_s1_b",
                            text = "BOTH the pitot tube ram-air inlet and its drain hole.",
                            isOptimal = true,
                            feedback = "Spot on! Trapped ram pressure can't escape through the drain hole, so as ambient static drops in a climb the ASI rises like an altimeter.",
                            citation = "FAA-H-8083-15B Ch. 5",
                            nextNodeId = "pi_s2",
                        ),
                        ScenarioOption(
                            id = "pi_s1_c",
                            text = "Pitot ram-air inlet only (drain hole still open).",
                            isOptimal = false,
                            feedback = "If the drain hole stays open, trapped pressure bleeds out and the ASI drops to zero.",
                            citation = "FAA-H-8083-15B Ch. 5",
                            nextNodeId = "pi_s2",
                        ),
                    ),
                ),
                "pi_s2" to ScenarioNode(
                    id = "pi_s2",
                    stageLabel = "STEP 2 · ACTION & PIREP",
                    panelSnapshot = listOf(
                        "ICE" to "Light-to-moderate rime forming",
                        "PITOT HT" to "Turned ON",
                        "BELOW" to "Warmer air at 5,000 ft (MEA 4,500)",
                    ),
                    prompt = "You turn pitot heat ON and rime ice is accumulating on the leading edges. What is the safest immediate action?",
                    options = listOf(
                        ScenarioOption(
                            id = "pi_s2_a",
                            text = "Stay on course at 7,000 ft and wait to see if ice melts further ahead.",
                            isOptimal = false,
                            feedback = "Never linger in unforecast icing — request an immediate altitude/route change toward warmer/dry air.",
                            citation = "AC 91-74B",
                            nextNodeId = null,
                        ),
                        ScenarioOption(
                            id = "pi_s2_b",
                            text = "Request immediate descent to 5,000 ft (above MEA) or 180° turn out of icing, and give ATC a PIREP.",
                            isOptimal = true,
                            feedback = "Correct. Exit the icing stratum promptly, fly by pitch/power if ASI is unreliable, keep extra speed margin, and issue a PIREP to warn other pilots.",
                            citation = "AIM 7-1-20 & AC 91-74B",
                            nextNodeId = null,
                        ),
                    ),
                ),
            ),
        ),
        EmergencyScenario(
            id = "emg_lost_comms_efc",
            category = EmergencyCategory.LOST_COMMS,
            title = "Lost Comms in Hold w/ Icing",
            summary = "When 91.3 emergency authority overrides 91.185 hold waiting.",
            startNodeId = "eh_s1",
            nodes = mapOf(
                "eh_s1" to ScenarioNode(
                    id = "eh_s1",
                    stageLabel = "STEP 1 · HOLDING + EFC",
                    panelSnapshot = listOf(
                        "POS" to "Holding at FIX @ 9,000 ft",
                        "EFC" to "1930Z (now 1908Z)",
                        "WX" to "Clear ice · rapid build",
                        "COM" to "Total radio failure (7600)",
                    ),
                    prompt = "You are holding with lost comms (squawk 7600), EFC is 22 minutes away, and severe clear ice suddenly starts building on the windshield and wings. What should you do?",
                    options = listOf(
                        ScenarioOption(
                            id = "eh_s1_a",
                            text = "Continue holding until the 1930Z EFC to obey 91.185 strictly.",
                            isOptimal = false,
                            feedback = "Severe clear ice in a 22-minute hold is life-threatening. 91.3(b) emergency authority permits deviating from ANY rule to meet an emergency.",
                            citation = "14 CFR 91.3(b)",
                            nextNodeId = "eh_s2",
                        ),
                        ScenarioOption(
                            id = "eh_s1_b",
                            text = "Squawk 7700, immediately exit the icing via descent/approach to safest terrain-cleared altitude under 91.3(b).",
                            isOptimal = true,
                            feedback = "Exact! Switch from 7600 to 7700 so ATC sees emergency priority immediately and clears the airspace beneath you while you escape severe icing.",
                            citation = "14 CFR 91.3(b) & AIM 6-2-2",
                            nextNodeId = "eh_s2",
                        ),
                    ),
                ),
                "eh_s2" to ScenarioNode(
                    id = "eh_s2",
                    stageLabel = "STEP 2 · POST-EMERGENCY REPORT",
                    panelSnapshot = listOf(
                        "STATUS" to "Landed safely",
                        "RULE" to "91.3(b) exercised",
                    ),
                    prompt = "After landing safely, what does 14 CFR 91.3(c) require regarding your deviation?",
                    options = listOf(
                        ScenarioOption(
                            id = "eh_s2_a",
                            text = "Send a written report to the Administrator only if requested.",
                            isOptimal = true,
                            feedback = "Correct! Under 91.3(c), each pilot in command who deviates from a rule during an emergency must send a written report ONLY upon request of the Administrator.",
                            citation = "14 CFR 91.3(c)",
                            nextNodeId = null,
                        ),
                        ScenarioOption(
                            id = "eh_s2_b",
                            text = "Mandatory written report within 24 hours in every case.",
                            isOptimal = false,
                            feedback = "That's a common checkride myth — 91.3(c) requires a written report only if requested.",
                            citation = "14 CFR 91.3(c)",
                            nextNodeId = null,
                        ),
                    ),
                ),
            ),
        ),
    )
}
