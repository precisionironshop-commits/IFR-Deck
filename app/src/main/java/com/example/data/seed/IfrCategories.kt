package com.example.data.seed

enum class IfrCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val subtitle: String,
    val code: String,
    val refTag: String,
    val versionTag: String,
    val sizeKb: Int,
) {
    REGULATIONS(
        id = "regulations",
        title = "Regulations & Currency",
        shortTitle = "Regs",
        subtitle = "14 CFR Part 61 & 91, fuel, alternates, lost comms",
        code = "FAR",
        refTag = "14 CFR 61/91",
        versionTag = "v2026.13",
        sizeKb = 420,
    ),
    INSTRUMENTS(
        id = "instruments",
        title = "Instruments & Systems",
        shortTitle = "Systems",
        subtitle = "Pitot-static, gyros, AHRS, magnetic compass errors",
        code = "SYS",
        refTag = "IFH Ch. 5",
        versionTag = "v2026.13",
        sizeKb = 510,
    ),
    WEATHER(
        id = "weather",
        title = "Aviation Weather",
        shortTitle = "Weather",
        subtitle = "METAR/TAF, icing, fronts, thunderstorms, fog",
        code = "WX",
        refTag = "8083-28A",
        versionTag = "v2026.13",
        sizeKb = 465,
    ),
    NAVIGATION(
        id = "navigation",
        title = "Navigation & Enroute",
        shortTitle = "Nav",
        subtitle = "VOR/GPS/RNAV, holds, MEA/MOCA, airway charts",
        code = "NAV",
        refTag = "AIM Ch. 5",
        versionTag = "v2026.13",
        sizeKb = 580,
    ),
    APPROACHES(
        id = "approaches",
        title = "Approach Procedures",
        shortTitle = "Approach",
        subtitle = "ILS/LPV/LOC, DA/MDA, VDP, circling, lighting",
        code = "IAP",
        refTag = "AIM 5-4",
        versionTag = "v2026.13",
        sizeKb = 610,
    ),
    PLANNING(
        id = "planning",
        title = "Flight Planning & ADM",
        shortTitle = "Planning",
        subtitle = "Cruise altitudes, oxygen, spatial disorientation",
        code = "ADM",
        refTag = "PHAK Ch. 17",
        versionTag = "v2026.13",
        sizeKb = 395,
    );

    companion object {
        fun fromId(id: String): IfrCategory = entries.firstOrNull { it.id == id } ?: REGULATIONS
    }
}

object DiagramType {
    const val NONE = ""
    const val HOLDING_ENTRY = "holding_entry"
    const val VOR_CDI = "vor_cdi"
    const val ILS_GLIDESLOPE = "ils_glideslope"
    const val PITOT_STATIC = "pitot_static"
    const val COMPASS_ERRORS = "compass_errors"
    const val CRUISE_ALTITUDES = "cruise_altitudes"
}
