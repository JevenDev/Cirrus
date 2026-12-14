package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusAuroraRenderer;
import com.jvn.cirrus.client.util.CirrusCelestialRenderState;
import com.jvn.cirrus.client.CirrusCloudRenderer;
import com.jvn.cirrus.client.CirrusCloudDimensions;
import com.jvn.cirrus.client.CirrusAuroraBiomes;
import com.jvn.cirrus.client.CirrusCloudTimeFade;
import com.jvn.cirrus.client.CirrusCloudMode;
import com.jvn.cirrus.client.CirrusCloudAttachment;
import com.jvn.cirrus.client.CirrusEndSkyRenderer;
import com.jvn.cirrus.client.CirrusMilkyWayRenderer;
import com.jvn.cirrus.client.CirrusLightningLocator;
import com.jvn.cirrus.client.CirrusLightningSkyRenderer;
import com.jvn.cirrus.client.CirrusPrecipitationCeiling;
import com.jvn.cirrus.client.compat.betterclouds.BetterCloudsCompat;
import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.client.CirrusShaders;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder.RenderedBuffer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;
import java.util.function.Supplier;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererCloudMixin {
    @Shadow private ClientLevel level;
    @Shadow private int ticks;
    @Unique private final CirrusCloudRenderer cirrus$cloudRenderer = new CirrusCloudRenderer();
    @Unique private final CirrusAuroraRenderer cirrus$auroraRenderer = new CirrusAuroraRenderer();
    @Unique private final CirrusMilkyWayRenderer cirrus$milkyWayRenderer = new CirrusMilkyWayRenderer();
    @Unique private final CirrusLightningSkyRenderer cirrus$lightningSkyRenderer =
            new CirrusLightningSkyRenderer();
    @Unique private final CirrusEndSkyRenderer cirrus$endSkyRenderer = new CirrusEndSkyRenderer();
    @Unique private CloudStatus cirrus$lastCloudMode;
    @Unique private boolean cirrus$sunMaskActive;
    @Unique private float cirrus$precipitationCeiling = Float.POSITIVE_INFINITY;
    @Unique private final Consumer<float[]> cirrus$renderCloudsIntoDistantHorizons =
            this::cirrus$renderCloudsIntoDistantHorizons;
    @Unique private Matrix4f cirrus$frameFrustumMatrix;
    @Unique private Matrix4f cirrus$frameProjectionMatrix;
    @Unique private final Matrix4f cirrus$dhProjectionMatrix = new Matrix4f();
    @Unique private float cirrus$framePartialTick;
    @Unique private double cirrus$frameCameraX;
    @Unique private double cirrus$frameCameraY;
    @Unique private double cirrus$frameCameraZ;
    @Unique private boolean cirrus$cloudsRenderedIntoDistantHorizons;

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void cirrus$noticeCloudModeChange(
            PoseStack poseStack,
            float partialTick,
            long finishNanoTime,
            boolean renderBlockOutline,
            Camera camera,
            GameRenderer gameRenderer,
            LightTexture lightTexture,
            Matrix4f projectionMatrix,
            CallbackInfo ci
    ) {
        Matrix4f frustumMatrix = poseStack.last().pose();
        CirrusCloudAttachment.updateRenderTicks(ticks);
        CirrusCelestialRenderState.beginFrame(frustumMatrix);
        cirrus$cloudsRenderedIntoDistantHorizons = false;
        cirrus$frameFrustumMatrix = frustumMatrix;
        cirrus$frameProjectionMatrix = projectionMatrix;
        cirrus$framePartialTick = partialTick;
        cirrus$frameCameraX = camera.getPosition().x;
        cirrus$frameCameraY = camera.getPosition().y;
        cirrus$frameCameraZ = camera.getPosition().z;
        DistantHorizonsCompat.setBeforeApplyShaderCallback(
                DistantHorizonsCompat.shouldPrioritizeCirrusClouds()
                        && level != null && CirrusCloudDimensions.enabled(level.dimension().location())
                        ? cirrus$renderCloudsIntoDistantHorizons
                        : null
        );
        CloudStatus mode = Minecraft.getInstance().options.cloudStatus().get();
        if (mode != cirrus$lastCloudMode) {
            if (!CirrusCloudMode.isActive(mode)) {
                cirrus$cloudRenderer.invalidate();
            }
            cirrus$lastCloudMode = mode;
        }
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void cirrus$clearDistantHorizonsRenderCallback(
            PoseStack poseStack,
            float partialTick,
            long finishNanoTime,
            boolean renderBlockOutline,
            Camera camera,
            GameRenderer gameRenderer,
            LightTexture lightTexture,
            Matrix4f projectionMatrix,
            CallbackInfo ci
    ) {
        DistantHorizonsCompat.setBeforeApplyShaderCallback(null);
    }

    @WrapOperation(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;shouldCreateWorldFog()Z"
            )
    )
    private boolean cirrus$replaceEndBossFog(BossHealthOverlay overlay, Operation<Boolean> original) {
        boolean bossFog = original.call(overlay);
        if (CirrusSky.enabled(level) && Level.END.equals(level.dimension())
                && (CirrusEndSkyRenderer.skyEnabled() || CirrusEndSkyRenderer.veilEnabled())) {
            cirrus$endSkyRenderer.updateFight(level, bossFog, ticks);
            return false;
        }
        cirrus$endSkyRenderer.resetFight();
        return bossFog;
    }

    @Redirect(
            method = "renderLevel",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;getCloudsType()Lnet/minecraft/client/CloudStatus;"
            )
    )
    private CloudStatus cirrus$keepCloudPassEnabled(Options options) {
        CloudStatus cloudStatus = options.getCloudsType();
        return CirrusCloudMode.isActive(options) ? CloudStatus.FAST : cloudStatus;
    }

    @Inject(method = "renderClouds", at = @At("HEAD"), cancellable = true)
    private void cirrus$renderExtendedClouds(
            PoseStack poseStack,
            Matrix4f projectionMatrix,
            float partialTick,
            double cameraX,
            double cameraY,
            double cameraZ,
            CallbackInfo ci
    ) {
        if (!CirrusCloudMode.isActive(Minecraft.getInstance().options)) {
            return;
        }
        ci.cancel();
        if (level != null) {
            cirrus$cloudRenderer.render(
                    level,
                    new PoseStack(),
                    poseStack.last().pose(),
                    projectionMatrix,
                    partialTick,
                    ticks,
                    cameraX,
                    cameraY,
                    cameraZ,
                    cirrus$cloudsRenderedIntoDistantHorizons
            );
        }
    }

    @Unique
    private void cirrus$renderCloudsIntoDistantHorizons(float[] dhProjectionMatrix) {
        if (dhProjectionMatrix == null || dhProjectionMatrix.length != 16
                || cirrus$cloudsRenderedIntoDistantHorizons
                || level == null
                || !CirrusCloudDimensions.enabled(level.dimension().location())
                || CirrusCloudTimeFade.opacity(level, cirrus$framePartialTick) <= 0.0F
                || cirrus$frameFrustumMatrix == null
                || !CirrusCloudMode.isActive(Minecraft.getInstance().options)) {
            return;
        }

        cirrus$cloudsRenderedIntoDistantHorizons = true;
        cirrus$cloudRenderer.render(
                level,
                new PoseStack(),
                cirrus$frameFrustumMatrix,
                cirrus$dhProjectionMatrix.set(dhProjectionMatrix).transpose(),
                cirrus$framePartialTick,
                ticks,
                cirrus$frameCameraX,
                cirrus$frameCameraY,
                cirrus$frameCameraZ,
                false
        );
    }

    @Inject(method = "renderSnowAndRain", at = @At("HEAD"))
    private void cirrus$preparePrecipitationCeiling(
            LightTexture lightTexture,
            float partialTick,
            double cameraX,
            double cameraY,
            double cameraZ,
            CallbackInfo ci
    ) {
        cirrus$precipitationCeiling = CirrusPrecipitationCeiling.relative(level, cameraY);
    }

    @ModifyArg(
            method = "renderSnowAndRain",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(DDD)"
                            + "Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            ),
            index = 1
    )
    private double cirrus$capPrecipitationAtHighestCloudLayer(double y) {
        return Math.min(y, cirrus$precipitationCeiling);
    }

    @WrapOperation(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/LevelRenderer;renderEndSky(" +
                            "Lcom/mojang/blaze3d/vertex/PoseStack;)V"
            )
    )
    private void cirrus$renderEndSky(
            LevelRenderer renderer,
            PoseStack poseStack,
            Operation<Void> original,
            PoseStack skyPose,
            Matrix4f projectionMatrix,
            float partialTick,
            Camera camera,
            boolean isFoggy,
            Runnable skyFogSetup
    ) {
        if (!CirrusSky.enabled(level) || !Level.END.equals(level.dimension())) {
            original.call(renderer, poseStack);
            return;
        }
        boolean customSky = CirrusEndSkyRenderer.skyEnabled();
        if (!customSky) {
            original.call(renderer, poseStack);
        }
        if (customSky || CirrusEndSkyRenderer.veilEnabled()) {
            cirrus$endSkyRenderer.render(skyPose.last().pose(), projectionMatrix, partialTick, ticks);
        }
    }

    @Inject(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(" +
                            "Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;" +
                            "Lnet/minecraft/client/renderer/ShaderInstance;)V",
                    ordinal = 0,
                    shift = At.Shift.AFTER
            )
    )
    private void cirrus$renderMilkyWayBehindCelestials(
            PoseStack skyPose,
            Matrix4f projectionMatrix,
            float partialTick,
            Camera camera,
            boolean isFoggy,
            Runnable skyFogSetup,
            CallbackInfo ci
    ) {
        if (level != null) {
            cirrus$milkyWayRenderer.render(level, skyPose.last().pose(), projectionMatrix, partialTick);
        }
    }

    @Inject(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;blendFuncSeparate(" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;)V"
            )
    )
    private void cirrus$renderAurora(
            PoseStack skyPose,
            Matrix4f projectionMatrix,
            float partialTick,
            Camera camera,
            boolean isFoggy,
            Runnable skyFogSetup,
            CallbackInfo ci
    ) {
        if (level != null) {
            cirrus$lightningSkyRenderer.render(level, skyPose.last().pose(), projectionMatrix, partialTick, camera);
            cirrus$auroraRenderer.render(level, skyPose.last().pose(), projectionMatrix, partialTick, ticks, camera);
        }
    }

    @ModifyArg(
            method = "renderSky",
            slice = @Slice(from = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;blendFuncSeparate(" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$SourceFactor;" +
                            "Lcom/mojang/blaze3d/platform/GlStateManager$DestFactor;)V"
            )),
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShader(Ljava/util/function/Supplier;)V"
            )
    )
    private Supplier<ShaderInstance> cirrus$useAdditiveCelestialShader(Supplier<ShaderInstance> shader) {
        if (CirrusShaderPackCompat.isShaderPackInUse()) {
            return shader;
        }
        // 1.20.1 shaders can overwrite the sky blend state when applied
        return CirrusShaders::celestial;
    }

    @WrapOperation(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader("
                            + "Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
                    ordinal = 1
            )
    )
    private void cirrus$maskSunBehindClouds(RenderedBuffer mesh, Operation<Void> original) {
        ShaderInstance previousShader = RenderSystem.getShader();
        boolean masked = cirrus$beginSunMask(mesh);
        try {
            original.call(mesh);
        } finally {
            if (masked) {
                cirrus$clearSunMask();
                RenderSystem.depthMask(false);
                RenderSystem.setShader(() -> previousShader);
            }
        }
    }

    @Unique
    private boolean cirrus$beginSunMask(RenderedBuffer sunMesh) {
        if (level == null
                || CirrusShaderPackCompat.isShaderPackInUse()
                || !CirrusCloudMode.isActive(Minecraft.getInstance().options)) {
            return false;
        }
        // the sun mask can black out the scene when Better Clouds owns the cloud pass
        if (BetterCloudsCompat.rendersClouds(level)) {
            return false;
        }
        boolean maskRendered = cirrus$cloudRenderer.renderSunMask(
                sunMesh,
                level,
                cirrus$frameFrustumMatrix,
                cirrus$frameProjectionMatrix,
                cirrus$framePartialTick,
                ticks,
                cirrus$frameCameraX,
                cirrus$frameCameraY,
                cirrus$frameCameraZ
        );
        if (!maskRendered) {
            return false;
        }
        RenderSystem.setShader(CirrusShaders::sunOcclusion);
        cirrus$sunMaskActive = true;
        return true;
    }

    @Unique
    private void cirrus$clearSunMask() {
        if (cirrus$sunMaskActive) {
            try {
                RenderSystem.depthMask(true);
                RenderSystem.clear(256, Minecraft.ON_OSX);
            } finally {
                RenderSystem.disableScissor();
                cirrus$sunMaskActive = false;
            }
        }
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void cirrus$releaseCloudsOnWorldChange(ClientLevel newLevel, CallbackInfo ci) {
        cirrus$endSkyRenderer.resetFight();
        cirrus$cloudRenderer.invalidate();
        cirrus$auroraRenderer.invalidate();
        CirrusLightningLocator.invalidate();
    }

    @Inject(method = "onResourceManagerReload", at = @At("HEAD"))
    private void cirrus$releaseCloudsOnReload(ResourceManager resourceManager, CallbackInfo ci) {
        CirrusCloudDimensions.reload(resourceManager);
        CirrusAuroraBiomes.reload(resourceManager);
        cirrus$auroraRenderer.invalidate();
        cirrus$cloudRenderer.invalidate();
        CirrusCloudAttachment.invalidate();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void cirrus$releaseCloudsOnShutdown(CallbackInfo ci) {
        cirrus$cloudRenderer.close();
        cirrus$auroraRenderer.close();
        cirrus$milkyWayRenderer.close();
        cirrus$lightningSkyRenderer.close();
        cirrus$endSkyRenderer.close();
        CirrusCloudAttachment.invalidate();
        CirrusLightningLocator.invalidate();
    }
}
