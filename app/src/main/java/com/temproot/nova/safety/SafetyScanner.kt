package com.temproot.nova.safety

enum class SafetyLevel { INFO, CAUTION, UNKNOWN }

data class SafetyFinding(val level: SafetyLevel, val title: String, val explanation: String)

/** Passive findings only. This class does not modify device state. */
class SafetyScanner {
    fun baselineFindings(): List<SafetyFinding> = listOf(
        SafetyFinding(SafetyLevel.INFO, "Read-only scan", "This scan does not change boot, kernel, partitions, modules, or root grants."),
        SafetyFinding(SafetyLevel.CAUTION, "Detection limitations", "A manager package or su path is only an indicator, not proof of active root."),
        SafetyFinding(SafetyLevel.UNKNOWN, "Backend integration", "Permission management is not connected until an official supported interface is verified.")
    )
}
