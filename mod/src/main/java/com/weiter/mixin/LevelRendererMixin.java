package com.weiter.mixin;

import com.weiter.VoxyFrame;
import com.weiter.Weiter;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.ResourceHandle;
import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Voxy's LODs go into the main target right before the opaque world pass ("Solid"/"Main") opens.
 * Applied after Voxy's LevelRenderer mixins (higher priority) so that
 * {@link com.weiter.WeiterMixinPlugin#postApply} also sees Voxy's merged Iris hook.
 */
@Mixin(value = LevelRenderer.class, priority = 2000)
public class LevelRendererMixin {

    // 26.2: the main pass lambda has no createRenderPass of its own; the opaque terrain starts at the
    // "solidTerrain" profiler section, and the main target is the lambda's mainTarget handle (third handle).
    @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE_STRING",
        target = "Lnet/minecraft/util/profiling/ProfilerFiller;push(Ljava/lang/String;)V", args = "ldc=solidTerrain"))
    private void weiter$drawLods(CallbackInfo ci,
                                 @Local(ordinal = 2, argsOnly = true) ResourceHandle<RenderTarget> mainTarget) {
        if (Weiter.isVulkan()) {
            VoxyFrame.mainTargetForFrame(mainTarget.get());
        }
    }
}
