package com.temproot.nova.core

/** Backend-neutral read-only contract. */
interface RootBackend {
    val type: BackendType
    /** Package presence is not proof of active root. */
    suspend fun inspect(): BackendStatus
}
