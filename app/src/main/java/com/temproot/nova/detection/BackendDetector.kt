package com.temproot.nova.detection

import com.temproot.nova.core.BackendStatus

interface BackendDetector {
    suspend fun scan(): List<BackendStatus>
}
