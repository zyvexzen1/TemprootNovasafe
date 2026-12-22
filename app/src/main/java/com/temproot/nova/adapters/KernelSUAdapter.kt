package com.temproot.nova.adapters

import com.temproot.nova.core.BackendType

class KernelSUAdapter(
    packageHint: suspend () -> Boolean
) : PackageHintBackend(BackendType.KERNELSU, packageHint)
