package com.example.data.seed

/**
 * Maps IFR Deck question IDs to official FAA-S-ACS-8C (Instrument Rating - Airplane)
 * Area of Operation and Task codes.
 */
object AcsCodes {
    data class AcsAreaInfo(
        val prefix: String,
        val areaTitle: String,
    )

    val areas: List<AcsAreaInfo> = listOf(
        AcsAreaInfo("IR.I.A", "Pilot Qualifications"),
        AcsAreaInfo("IR.I.B", "Weather Information"),
        AcsAreaInfo("IR.I.C", "Cross-Country Flight Planning"),
        AcsAreaInfo("IR.II.A", "Aircraft Systems (IFR)"),
        AcsAreaInfo("IR.II.B", "Flight Instruments & Nav"),
        AcsAreaInfo("IR.II.C", "Instrument Flight Deck Check"),
        AcsAreaInfo("IR.III.A", "ATC Clearances"),
        AcsAreaInfo("IR.III.B", "Holding Procedures"),
        AcsAreaInfo("IR.IV.A", "Basic Instrument Flight"),
        AcsAreaInfo("IR.IV.B", "Unusual Attitudes"),
        AcsAreaInfo("IR.V.A", "Nav Systems & DME Arcs"),
        AcsAreaInfo("IR.V.B", "Departure, Enroute & Arrival"),
        AcsAreaInfo("IR.VI.A", "Nonprecision Approaches"),
        AcsAreaInfo("IR.VI.B", "Precision Approaches"),
        AcsAreaInfo("IR.VI.C", "Missed Approach"),
        AcsAreaInfo("IR.VI.D", "Circling Approach"),
        AcsAreaInfo("IR.VI.E", "Landing from an Approach"),
        AcsAreaInfo("IR.VII.A", "Loss of Communications"),
        AcsAreaInfo("IR.VII.D", "Loss of Primary Instruments"),
        AcsAreaInfo("IR.VIII.A", "Postflight Procedures"),
    )

    private val areaTitleMap: Map<String, String> = areas.associate { it.prefix to it.areaTitle }

    fun taskTitle(acsCode: String): String {
        val parts = acsCode.split(".")
        if (parts.size >= 3) {
            val key = "${parts[0]}.${parts[1]}.${parts[2]}"
            return areaTitleMap[key] ?: acsCode
        }
        return acsCode
    }

    fun taskPrefix(acsCode: String): String {
        val parts = acsCode.split(".")
        return if (parts.size >= 3) "${parts[0]}.${parts[1]}.${parts[2]}" else acsCode
    }

    private val explicitMap: Map<String, String> = mapOf(
        // Regulations & Currency (core)
        "reg_01" to "IR.I.A.K1",
        "reg_02" to "IR.I.C.K1",
        "reg_03" to "IR.I.C.K2",
        "reg_04" to "IR.I.C.K2",
        "reg_05" to "IR.VII.A.K1",
        "reg_06" to "IR.VII.A.K1",
        "reg_07" to "IR.II.A.K1",
        "reg_08" to "IR.II.B.K2",
        "reg_09" to "IR.I.A.K2",
        "reg_10" to "IR.III.A.K2",
        // Instruments (core)
        "ins_01" to "IR.II.B.K1",
        "ins_02" to "IR.II.B.K1",
        "ins_03" to "IR.IV.A.K1",
        "ins_04" to "IR.IV.A.K1",
        "ins_05" to "IR.VII.D.K1",
        "ins_06" to "IR.II.B.K1",
        "ins_07" to "IR.II.B.K1",
        "ins_08" to "IR.IV.A.K1",
        "ins_09" to "IR.I.C.K3",
        "ins_10" to "IR.II.B.K1",
        // Weather (core)
        "wx_01" to "IR.I.B.K1",
        "wx_02" to "IR.I.B.K3",
        "wx_03" to "IR.I.B.K2",
        "wx_04" to "IR.I.B.K2",
        "wx_05" to "IR.I.B.K2",
        "wx_06" to "IR.I.B.K1",
        "wx_07" to "IR.I.B.K1",
        "wx_08" to "IR.I.B.K3",
        "wx_09" to "IR.I.B.K1",
        "wx_10" to "IR.I.B.K3",
        // Navigation (ops)
        "nav_01" to "IR.III.B.K1",
        "nav_02" to "IR.III.B.K1",
        "nav_03" to "IR.V.A.K1",
        "nav_04" to "IR.V.A.K1",
        "nav_05" to "IR.V.B.K1",
        "nav_06" to "IR.V.A.K2",
        "nav_07" to "IR.III.B.K1",
        "nav_08" to "IR.V.A.K1",
        "nav_09" to "IR.V.B.K1",
        "nav_10" to "IR.III.A.K1",
        // Approaches (ops)
        "app_01" to "IR.VI.B.K1",
        "app_02" to "IR.VI.A.K1",
        "app_03" to "IR.VI.E.K1",
        "app_04" to "IR.VI.A.K1",
        "app_05" to "IR.VI.D.K1",
        "app_06" to "IR.VI.B.K1",
        "app_07" to "IR.VI.C.K1",
        "app_08" to "IR.VI.B.K1",
        "app_09" to "IR.V.B.K2",
        "app_10" to "IR.VI.A.K1",
        // Planning (ops)
        "pln_01" to "IR.V.B.K1",
        "pln_02" to "IR.I.A.K3",
        "pln_03" to "IR.II.A.K2",
        "pln_04" to "IR.I.A.K3",
        "pln_05" to "IR.I.A.K3",
        "pln_06" to "IR.IV.B.K1",
        "pln_07" to "IR.I.A.K3",
        "pln_08" to "IR.VI.E.K1",
        "pln_09" to "IR.II.B.K1",
        "pln_10" to "IR.I.A.K3",
    )

    fun forQuestion(id: String, explicitAcs: String = ""): String {
        if (explicitAcs.isNotBlank()) return explicitAcs
        return explicitMap[id] ?: when {
            id.startsWith("reg_") -> "IR.I.A.K1"
            id.startsWith("ins_") -> "IR.II.B.K1"
            id.startsWith("wx_") -> "IR.I.B.K2"
            id.startsWith("nav_") -> "IR.V.B.K1"
            id.startsWith("app_") -> "IR.VI.A.K1"
            else -> "IR.I.C.K1"
        }
    }
}
