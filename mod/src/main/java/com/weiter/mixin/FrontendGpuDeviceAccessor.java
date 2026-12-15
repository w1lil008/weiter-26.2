package com.weiter.mixin;

import com.mojang.blaze3d.systems.GpuDeviceBackend;
import com.mojang.blaze3d.systems.GpuDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GpuDevice.class)
public interface FrontendGpuDeviceAccessor {

    @Accessor("backend")
    GpuDeviceBackend weiter$backend();
}
