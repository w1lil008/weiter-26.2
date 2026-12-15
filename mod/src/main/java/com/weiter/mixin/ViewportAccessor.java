package com.weiter.mixin;

import me.cortex.voxy.client.core.RenderProperties;
import me.cortex.voxy.client.core.rendering.Viewport;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Voxy 0.2.19's {@code Viewport.properties} is private (public in 0.2.20). */
@Mixin(value = Viewport.class, remap = false)
public interface ViewportAccessor {

    @Accessor("properties")
    RenderProperties weiter$properties();
}
