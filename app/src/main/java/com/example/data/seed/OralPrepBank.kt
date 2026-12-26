package com.example.data.seed

data class OralQuestion(
    val prompt: String,
    val modelAnswer: String,
    val referenceTag: String,
    val followUpTrap: String,
)

data class OralScenario(
    val id: String,
    val title: String,
    val acsFocus: String,
    val briefing: String,
    val questions: List<OralQuestion>,
)

object OralPrepBank {
    val scenarios: List<OralScenario> = listOf(
        OralScenario(
            id = "oral_xc_weather",
            title = "Cross-Country Planning & Alternate Traps",
            acsFocus = "IR.I.B · IR.I.C",
            briefing = "You're planning a 220 NM IFR flight in a Skyhawk (G1000, WAAS) from KPTK to KMDW. Destination TAF at ETA ±1 hr is BKN018 4SM BR. You consider KORD (600-2 std) or KPWK (inverted 'A' triangle, NA on RNAV).",
            questions = listOf(
                OralQuestion(
                    prompt = "1. Do you need an alternate, and how much fuel must you legally carry?",
                    modelAnswer = "Yes — BKN018 is below 2,000 ft AGL within ±1 hr of ETA, failing the 1-2-3 Rule. Per §91.167, carry enough fuel to fly to KMDW, then to the alternate, plus 45 minutes at normal cruising speed.",
                    referenceTag = "14 CFR §91.167 & §91.169",
                    followUpTrap = "Trap: For alternate airport flight planning with WAAS avionics, you may not base alternate eligibility on LPV minimums — use LNAV or circling minimums (non-precision) to confirm weather eligibility.",
                ),
                OralQuestion(
                    prompt = "2. Can you pick KPWK if its TAF shows 800-2 and the plate displays an inverted triangle 'A' with 'NA' for your aircraft?",
                    modelAnswer = "No. 'NA' under alternate minimums prohibits filing that procedure as an alternate. You must check the TPP Alternate Minimums pages anytime the black triangle 'A' appears.",
                    referenceTag = "AIM 5-1-8 / TPP Legend",
                    followUpTrap = "Trap: What if an airport has NO weather reporting? Then you generally cannot use it as a standard alternate unless specifically approved/forecast under §91.169(c).",
                ),
                OralQuestion(
                    prompt = "3. You discover KMDW's glideslope is out of service (NOTAM). Can you still shoot the ILS?",
                    modelAnswer = "You cannot fly the ILS minimums, but you may fly the LOC minimums if listed, provided required equipment (marker beacon/DME/GPS fix) is operational and you check NOTAMs for visibility/ceiling increases.",
                    referenceTag = "14 CFR §91.175 & Inop Comp Table",
                    followUpTrap = "Trap: Does losing the localizer approach lighting system (MALSR) change minimums? Yes — check the Inoperative Components or Visual Aids Table in the TPP front pages.",
                ),
            ),
        ),
        OralScenario(
            id = "oral_lost_comms",
            title = "Lost Communications in IMC (AVE-F / MEA)",
            acsFocus = "IR.VII.A",
            briefing = "Cruising IMC at 6,000 ft on V45 toward the XYZ VOR. Your clearance was: 'Cleared to KABC via V45, maintain 6,000, expect 8,000 in 10 minutes.' Five minutes in, both COM radios fail completely. Squawk 7600.",
            questions = listOf(
                OralQuestion(
                    prompt = "1. Which route do you fly?",
                    modelAnswer = "AVE-F in priority order: Assigned route (V45), Vectored (if being vectored, direct to fix/route specified), Expected (if previously given), then Filed.",
                    referenceTag = "14 CFR §91.185(c)(1)",
                    followUpTrap = "Trap: If you're currently on a radar vector when comms fail, do NOT immediately turn back to your original airway — fly direct from where you are to the fix/route specified in the vector clearance.",
                ),
                OralQuestion(
                    prompt = "2. Which altitude do you fly after 10 minutes?",
                    modelAnswer = "MEA — the HIGHEST of: Minimum Enroute Altitude (or MOCA if within 22 NM of VOR), Expected altitude (8,000 ft once 10 minutes have elapsed), or Assigned altitude (6,000 ft).",
                    referenceTag = "14 CFR §91.185(c)(2)",
                    followUpTrap = "Trap: You fly 8,000 ft only for the route segment where it applies — if an upcoming segment has an MEA of 9,000 ft, you climb to 9,000 ft at the boundary.",
                ),
                OralQuestion(
                    prompt = "3. You arrive at the clearance limit (which IS an IAF) 20 minutes early. When do you begin descent?",
                    modelAnswer = "Hold until the EFC (Expect Further Clearance) time if received. If no EFC was received, descend as close as possible to your ETA (as filed or amended with ATC). If the clearance limit is NOT an IAF, depart it at the EFC (or upon arrival if no EFC) and proceed to an IAF to begin the approach.",
                    referenceTag = "14 CFR §91.185(c)(3)",
                    followUpTrap = "Trap: If you encounter VMC at any point during lost comms, continue under VFR and land as soon as practicable (then notify ATC!).",
                ),
            ),
        ),
        OralScenario(
            id = "oral_currency_docs",
            title = "IFR Currency, Equipment & Logs",
            acsFocus = "IR.I.A · IR.II.A",
            briefing = "A fellow pilot asks if they are legal to launch IMC tonight in a rented Cessna 172. Their last logged instrument flight was 7 months ago (4 approaches, holding, tracking). The VOR check is 28 days old.",
            questions = listOf(
                OralQuestion(
                    prompt = "1. Is your friend legal to act as PIC under IFR tonight?",
                    modelAnswer = "No. Within the preceding 6 calendar months, §61.57(c) requires 6 instrument approaches, holding procedures/tasks, and intercepting & tracking courses. Being 7 months out places them in the 6-month grace period where they must regain currency with a safety pilot (VMC) or CFII.",
                    referenceTag = "14 CFR §61.57(c)-(d)",
                    followUpTrap = "Trap: If they pass 12 calendar months without regaining currency, a safety pilot is no longer enough — they need an Instrument Proficiency Check (IPC).",
                ),
                OralQuestion(
                    prompt = "2. Is the aircraft's VOR check still valid for IFR flight?",
                    modelAnswer = "Yes. §91.171 requires a VOR operational check within the preceding 30 days. At 28 days, it is legal — provided the date, place, bearing error, and signature are logged.",
                    referenceTag = "14 CFR §91.171",
                    followUpTrap = "Trap: Know your tolerances! VOT: ±4°; ground checkpoint: ±4°; airborne checkpoint: ±6°; dual VOR cross-check: 4° between each other.",
                ),
                OralQuestion(
                    prompt = "3. What inspections must be current for IFR flight (AVIATE)?",
                    modelAnswer = "Annual (12 cal mo), VOR (30 days for IFR), 100-hr (if for hire), Altimeter/Pitot-Static (24 cal mo for IFR), Transponder (24 cal mo), ELT (12 cal mo / 1 hr use / 50% battery).",
                    referenceTag = "14 CFR §91.409, §91.411, §91.413, §91.171",
                    followUpTrap = "Trap: You don't technically need a static system check for VFR flight in Class G/E, but you DO for IFR in controlled airspace.",
                ),
            ),
        ),
        OralScenario(
            id = "oral_approach_mins",
            title = "Descending Below DA / MDA & Circling",
            acsFocus = "IR.VI.A · IR.VI.D · IR.VI.E",
            briefing = "On an ILS approach at night in blowing snow, at DA (200 ft AGL) you briefly see ONLY the white steady-burning approach light bar (MALSR) ahead, no red side row bars, and no threshold.",
            questions = listOf(
                OralQuestion(
                    prompt = "1. Can you descend all the way to touchdown?",
                    modelAnswer = "No! With only the approach lights in sight (no red terminating or red side row bars), you may ONLY descend to 100 ft above TDZE. Unless the runway environment (threshold, markings, lights, VGSI, TDZ, etc.) becomes clearly visible by 100 ft above TDZE, you must go missed.",
                    referenceTag = "14 CFR §91.175(c)(3)(i)",
                    followUpTrap = "Trap: Red terminating bars or red side row bars (available on ALSF-1/ALSF-2) let you continue below 100 ft above TDZE.",
                ),
                OralQuestion(
                    prompt = "2. On a non-precision approach, you have a GPS-derived VDP at 1.2 NM from the runway. What does that mean?",
                    modelAnswer = "The Visual Descent Point marks the point on the final approach course where a normal descent (~3°) from MDA to the touchdown zone begins. It is advisory — do not descend below MDA until you have the required runway environment in sight and are in a normal position to land.",
                    referenceTag = "AIM 5-4-5(d)",
                    followUpTrap = "Trap: When an approach notes 'VDP NA', do not assume a descent from that spot clears obstacles below MDA.",
                ),
                OralQuestion(
                    prompt = "3. You break out and elect to circle-to-land on a Category A aircraft, but lose sight of the runway while turning base.",
                    modelAnswer = "Execute a missed approach immediately by climbing directly toward the landing runway (turning toward the landing runway to intercept the missed approach course/segment) to remain inside protected circling airspace.",
                    referenceTag = "AIM 5-4-21",
                    followUpTrap = "Trap: Approach category is driven by VREF (or 1.3 × VSO) at max certificated landing weight — NOT the speed you happen to fly today (though flying faster than Cat A speed means you MUST use the higher category minimums!).",
                ),
            ),
        ),
        OralScenario(
            id = "oral_holds_atc",
            title = "Holding Instructions & Mandatory Reports",
            acsFocus = "IR.III.A · IR.III.B",
            briefing = "ATC instructs: 'N123AB, hold northwest of the XYZ VOR on the 310 radial, left turns, expect further clearance 1830Z.' You are heading 090° approaching the fix. You are in a non-radar environment.",
            questions = listOf(
                OralQuestion(
                    prompt = "1. What is your inbound course, turn direction, and recommended entry?",
                    modelAnswer = "Holding on the 310 radial puts the inbound course at 130° TO the VOR with LEFT turns. By AIM 5-3-8 heading sectors for left turns: Teardrop is 310°–020° (70°), Parallel is 200°–310° (110°), and Direct is 020°–200° (180°). Heading 090° places you cleanly in the Direct sector — cross the fix and turn left to 310° outbound.",
                    referenceTag = "AIM 5-3-8",
                    followUpTrap = "Trap: Speed limit at or below 6,000 ft MSL is 200 KIAS; 6,001–14,000 ft is 230 KIAS; above 14,000 ft is 265 KIAS (civilian).",
                ),
                OralQuestion(
                    prompt = "2. As you enter the hold, what is your mandatory non-radar radio report?",
                    modelAnswer = "Report the time and altitude upon reaching the holding fix (e.g., 'XYZ at 1814, 6,000 feet, entering hold'). Also report when leaving the holding fix!",
                    referenceTag = "AIM 5-3-3(a)",
                    followUpTrap = "Trap: Use the MARVELOUS VFR C500 mnemonic for mandatory reports (Missed approach, Airspeed change >10 kt or 5% [whichever is greater], Reaching holding fix, VFR-on-top alt change, ETA change >2 min domestic non-radar / ≥3 min NAT, Leaving holding fix, Outer marker/FAF inbound non-radar, Unforecast weather, Safety of flight, Vacating altitude, Final approach fix [non-radar, if no OM], Radio/nav failure, Compulsory reporting points, unable 500 fpm climb/descent [radar & non-radar]).",
                ),
                OralQuestion(
                    prompt = "3. How long are your outbound legs at 5,000 ft MSL?",
                    modelAnswer = "1 minute outbound at or below 14,000 ft MSL (1.5 minutes above 14,000 ft MSL), adjusted for wind so the INBOUND leg times out to exactly 1 minute (or 1.5 minutes). Start outbound timing abeam the fix or wings level, whichever is later.",
                    referenceTag = "AIM 5-3-8(j)",
                    followUpTrap = "Trap: Don't forget to reduce airspeed to holding speed within 3 minutes of ETA at the holding fix.",
                ),
            ),
        ),
        OralScenario(
            id = "oral_systems_icing",
            title = "Inflight Icing & Partial Panel Emergencies",
            acsFocus = "IR.II.A · IR.IV.B · IR.VII.D",
            briefing = "At 7,000 ft in stratiform clouds, OAT is -3°C. Your pitot tube and static port become iced over despite pitot heat being ON (circuit breaker popped). Moments later, your vacuum pump shears.",
            questions = listOf(
                OralQuestion(
                    prompt = "1. What happens to your airspeed indicator if the pitot tube AND drain hole freeze completely?",
                    modelAnswer = "It acts like an altimeter: it reads accurately only at the trapped altitude; climbing causes it to over-read (read artificially HIGH), and descending causes it to under-read (read LOW).",
                    referenceTag = "PHAK Ch. 8 / IFH Ch. 5",
                    followUpTrap = "Trap: If only the ram-air inlet freezes and the drain hole stays OPEN, ram pressure bleeds out and the airspeed drops toward zero.",
                ),
                OralQuestion(
                    prompt = "2. If you pull the alternate static air valve inside an unpressurized cabin, what errors occur?",
                    modelAnswer = "Because cabin air pressure is slightly LOWER than outside ambient pressure (venturi effect around the cabin), the altimeter reads slightly HIGH, the airspeed indicator reads slightly HIGH, and the VSI momentarily shows a climb.",
                    referenceTag = "PHAK Ch. 8",
                    followUpTrap = "Trap: In a real emergency with an iced static port and no alternate source, breaking the glass of the VSI provides an emergency static source (making VSI read backwards).",
                ),
                OralQuestion(
                    prompt = "3. On partial panel (no attitude indicator or DG), what is your primary instrument for pitch in straight-and-level flight, and what error must you respect when turning with the magnetic compass?",
                    modelAnswer = "Altimeter is primary for pitch (VSI/ASI supporting). With the magnetic compass, remember ANDS (Accelerate North, Decelerate South) and UNOS (Undershoot North, Overshoot South) in the Northern Hemisphere — roll out of turns early on North headings and late on South headings.",
                    referenceTag = "IFH Ch. 5 & Ch. 6",
                    followUpTrap = "Trap: Never chase the magnetic compass during turbulence or steep bank — use timed turns (standard rate = 3°/sec).",
                ),
            ),
        ),
    )
}
