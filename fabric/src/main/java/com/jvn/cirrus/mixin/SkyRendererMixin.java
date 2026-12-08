package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusCloudMode;
import com.jvn.cirrus.client.CirrusEndSkyRenderer;
import com.jvn.cirrus.client.CirrusStarRenderer;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.jvn.cirrus.client.CirrusRenderers;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.client.render.CirrusRenderContext;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.MoonPhase;
import org.joml.Matrix4fc;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = SkyRenderer.class, priority = 900)
public abstract class SkyRendererMixin {
    @Unique private boolean cirrus$sunMaskActive;

    @Inject(method = "renderSunMoonAndStars", at = @At("HEAD"))
    private void cirrus$renderMilkyWay(
            PoseStack poseStack,
            float sunAngle,
            float moonAngle,
            float starAngle,
            MoonPhase moonPhase,
            float rainBrightness,
            float starBrightness,
            CallbackInfo ci
    ) {
        if (CirrusRenderContext.isReady()) {
            CirrusRenderers.milkyWay().render(
                    CirrusRenderContext.level(),
                    CirrusRenderContext.frustumMatrix(),
                    CirrusRenderContext.projectionMatrix(),
                    CirrusRenderContext.partialTick()
            );
        }
    }

    @Inject(method = "renderSunMoonAndStars", at = @At("TAIL"))
    private void cirrus$renderAuroraAndLightning(
            PoseStack poseStack,
            float sunAngle,
            float moonAngle,
            float starAngle,
            MoonPhase moonPhase,
            float rainBrightness,
            float starBrightness,
            CallbackInfo ci
    ) {
        if (!CirrusRenderContext.isReady()) {
            return;
        }
        CirrusRenderers.lightningSky().render(
                CirrusRenderContext.level(),
                CirrusRenderContext.frustumMatrix(),
                CirrusRenderContext.projectionMatrix(),
                CirrusRenderContext.partialTick(),
                CirrusRenderContext.camera()
        );
        CirrusRenderers.aurora().render(
                CirrusRenderContext.level(),
                CirrusRenderContext.frustumMatrix(),
                CirrusRenderContext.projectionMatrix(),
                CirrusRenderContext.partialTick(),
                CirrusRenderContext.ticks(),
                CirrusRenderContext.camera()
        );
    }

    @Inject(method = "renderStars", at = @At("HEAD"), cancellable = true)
    private void cirrus$renderStars(float brightness, PoseStack poseStack, CallbackInfo ci) {
        if (!CirrusRenderContext.isReady()) {
            return;
        }
        boolean renderStarField = CirrusStarRenderer.starsEnabled();
        boolean renderShootingStars = CirrusStarRenderer.shootingStarsEnabled();
        if (!CirrusSky.enabled(CirrusRenderContext.level()) || (!renderStarField && !renderShootingStars)) {
            return;
        }

        CirrusRenderers.stars().render(
                CirrusRenderContext.level(),
                CirrusRenderContext.projectionMatrix(),
                CirrusRenderContext.frustumMatrix(),
                CirrusRenderContext.partialTick(),
                CirrusRenderContext.ticks(),
                renderStarField
        );
        if (renderStarField) {
            ci.cancel();
        }
    }

    @WrapMethod(method = "renderEndSky")
    private void cirrus$renderEndSky(Operation<Void> original) {
        if (!CirrusRenderContext.isReady()
                || !CirrusSky.enabled(CirrusRenderContext.level())
                || !Level.END.equals(CirrusRenderContext.level().dimension())) {
            original.call();
            return;
        }

        boolean customSky = CirrusEndSkyRenderer.skyEnabled();
        if (!customSky) {
            original.call();
        }
        if (customSky || CirrusEndSkyRenderer.veilEnabled()) {
            CirrusRenderers.endSky().render(
                    CirrusRenderContext.frustumMatrix(),
                    CirrusRenderContext.projectionMatrix(),
                    CirrusRenderContext.partialTick(),
                    CirrusRenderContext.ticks()
            );
        }
    }

    @ModifyArg(
            method = "renderSun",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/DynamicUniforms;writeTransform(Lorg/joml/Matrix4fc;Lorg/joml/Vector4fc;Lorg/joml/Vector3fc;Lorg/joml/Matrix4fc;)Lcom/mojang/blaze3d/buffers/GpuBufferSlice;"
            ),
            index = 0
    )
    private Matrix4fc cirrus$maskSun(Matrix4fc sunModelView) {
        if (!CirrusRenderContext.isReady()
                || CirrusShaderPackCompat.isShaderPackInUse()
                || !CirrusCloudMode.isActive(Minecraft.getInstance().options.getCloudStatus())) {
            return sunModelView;
        }

        cirrus$sunMaskActive = CirrusRenderers.clouds().renderSunMask(
                sunModelView,
                CirrusRenderContext.level(),
                CirrusRenderContext.frustumMatrix(),
                CirrusRenderContext.projectionMatrix(),
                CirrusRenderContext.partialTick(),
                CirrusRenderContext.ticks(),
                CirrusRenderContext.camera().position().x,
                CirrusRenderContext.camera().position().y,
                CirrusRenderContext.camera().position().z
        );
        return sunModelView;
    }

    @Inject(method = "renderSun", at = @At("TAIL"))
    private void cirrus$clearSunMask(float rainBrightness, PoseStack poseStack, CallbackInfo ci) {
        if (cirrus$sunMaskActive) {
            RenderSystem.getDevice()
                    .createCommandEncoder()
                    .clearDepthTexture(Minecraft.getInstance().getMainRenderTarget().getDepthTexture(), 1.0);
            cirrus$sunMaskActive = false;
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void cirrus$releaseSky(CallbackInfo ci) {
        CirrusRenderers.closeSky();
    }
}
