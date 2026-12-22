package com.temproot.nova.adapters

import com.temproot.nova.core.BackendStatus
import com.temproot.nova.core.BackendType
import com.temproot.nova.core.DetectionConfidence
import com.temproot.nova.core.RootBackend

/** Placeholder adapter based only on an externally supplied package-presence hint. */
abstract class PackageHintBackend(
    final override val type: BackendType,
    private val packageHint: suspend () -> Boolean
) : RootBackend {
    final override suspend fun inspect(): BackendStatus {
        val present = runCatching { packageHint() }.getOrDefault(false)
        return BackendStatus(
            type = type,
            detected = present,
            confidence = if (present) DetectionConfidence.PACKAGE_HINT else DetectionConfidence.NONE,
            detail = if (present) "Manager package hint found; active root is NOT verified."
                     else "No visible manager package hint; backend may still exist."
        )
    }
}
