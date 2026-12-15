package com.weiter.mixin;

import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.CommandEncoderBackend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** 26.2's {@code CommandEncoder.backend()} is protected (public in 26.3's FrontendCommandEncoder). */
@Mixin(CommandEncoder.class)
public interface CommandEncoderAccessor {

    @Invoker("backend")
    CommandEncoderBackend weiter$backend();
}
