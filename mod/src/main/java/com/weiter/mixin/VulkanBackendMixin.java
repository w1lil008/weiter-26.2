package com.weiter.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vulkan.VulkanBackend;
import com.mojang.blaze3d.vulkan.VulkanPhysicalDevice;
import com.mojang.blaze3d.vulkan.init.VulkanFeature;
import com.weiter.Interop;
import com.weiter.Weiter;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;
import org.lwjgl.vulkan.VkDevice;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * 26.2 has no optional FeatureSets (26.3's VulkanFeatureSets): the game's VkDevice gets the extensions OpenGL needs
 * to share images and semaphores by adding them to the list handed to {@code createDevice}, when the GPU has them.
 */
@Mixin(VulkanBackend.class)
public class VulkanBackendMixin {

    @WrapOperation(method = "createDevice(JLcom/mojang/blaze3d/shaders/ShaderSource;Lcom/mojang/blaze3d/shaders/GpuDebugOptions;Ljava/lang/Runnable;)Lcom/mojang/blaze3d/systems/GpuDevice;",
        order = 900,
        at = @At(value = "INVOKE",
            target = "Lcom/mojang/blaze3d/vulkan/VulkanBackend;createDevice(Ljava/util/Collection;Lcom/mojang/blaze3d/vulkan/VulkanPhysicalDevice;Ljava/util/Set;)Lorg/lwjgl/vulkan/VkDevice;"))
    private VkDevice weiter$interop(Collection<String> extensions, VulkanPhysicalDevice physical,
                                    Set<VulkanFeature> features, Operation<VkDevice> original) {
        Set<String> wanted = Interop.deviceExtensions();
        if (!wanted.isEmpty()) {
            Set<String> missing = physical.getMissingExtensions(wanted);
            if (missing.isEmpty()) {
                // A copy: the original collection may be immutable; the extra names only matter at device creation.
                Collection<String> all = new LinkedHashSet<>(extensions);
                all.addAll(wanted);
                Weiter.LOGGER.info("WEITER: enabling OpenGL interop extensions {}", wanted);
                extensions = all;
            } else {
                Weiter.LOGGER.warn("WEITER: the GPU lacks {}, Voxy stays off on Vulkan", missing);
            }
        }
        return original.call(extensions, physical, features);
    }
}
