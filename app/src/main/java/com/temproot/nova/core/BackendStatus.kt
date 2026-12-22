package com.temproot.nova.core

enum class DetectionConfidence { NONE, PACKAGE_HINT, VERIFIED_BY_OFFICIAL_INTEGRATION }

data class BackendStatus(
    val type: BackendType,
    val detected: Boolean,
    val confidence: DetectionConfidence,
    val detail: String
)
