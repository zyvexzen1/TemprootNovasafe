package com.temproot.nova.adapters

import com.temproot.nova.core.BackendType

class APatchAdapter(
    packageHint: suspend () -> Boolean
) : PackageHintBackend(BackendType.APATCH, packageHint)
