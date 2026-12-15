package com.weiter.mixin;

import com.mojang.blaze3d.textures.GpuSampler;
import com.weiter.VoxyFrame;
import com.weiter.Weiter;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.viewport.Viewport;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.chunk.ChunkSectionLayerGroup;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Sodium 0.9.2 for 26.2 has no {@code prepareChunkRendering}: fog comes from {@code setupTerrain}, the matrices and
 * camera from {@code drawChunkLayer}. The opaque group's draw is also where Voxy's LODs go in, so they use this
 * frame's matrices (the main pass lambda only reaches the "solidTerrain" section before Sodium has them).
 */
@Mixin(value = SodiumWorldRenderer.class, remap = false)
public class SodiumWorldRendererMixin {

    @Unique
    private FogParameters weiter$fog;

    @Inject(method = "setupTerrain", at = @At("HEAD"))
    private void weiter$fog(Camera camera, Viewport viewport, FogParameters fog, boolean spectator,
                            boolean updateChunksImmediately, Matrix4f cullMatrix, CallbackInfo ci) {
        weiter$fog = fog;
    }

    @Inject(method = "drawChunkLayer", at = @At("HEAD"))
    private void weiter$capture(ChunkSectionLayerGroup group, ChunkRenderMatrices matrices, double x, double y, double z,
                                GpuSampler sampler, CallbackInfo ci) {
        VoxyFrame.capture(matrices.projection(), matrices.modelView(), x, y, z, weiter$fog);
        if (group == ChunkSectionLayerGroup.OPAQUE && Weiter.isVulkan()) {
            VoxyFrame.beforeOpaquePassPending();
        }
    }
}
