package com.temproot.nova.history

import java.time.Instant

data class AuditEvent(
    val timestamp: Instant = Instant.now(),
    val category: String,
    val message: String,
    val changedDeviceState: Boolean = false
)
