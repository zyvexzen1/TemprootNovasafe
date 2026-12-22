package com.temproot.nova.adapters

import com.temproot.nova.core.BackendType

class MagiskAdapter(
    packageHint: suspend () -> Boolean
) : PackageHintBackend(BackendType.MAGISK, packageHint)
