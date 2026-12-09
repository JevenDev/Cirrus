package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusEndSkyRenderer;
import com.jvn.cirrus.client.CirrusCloudAttachment;
import com.jvn.cirrus.client.CirrusCloudDimensions;
import com.jvn.cirrus.client.CirrusCloudMode;
import net.minecraft.world.level.Level;
import com.jvn.cirrus.client.CirrusCloudTimeFade;
import com.jvn.cirrus.client.CirrusLightningLocator;
import com.jvn.cirrus.client.CirrusRenderers;
import com.jvn.cirrus.client.CirrusShaders;
import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.client.render.CirrusRenderContext;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererCloudMixin {
    @Unique private CloudStatus cirrus$lastCloudMode;
    @Unique private final BiConsumer<float[], float[]> cirrus$renderCloudsIntoDistantHorizons =
            this::cirrus$renderCloudsIntoDistantHorizons;
    @Unique private final Matrix4f cirrus$dhProjectionMatrix = new Matrix4f();
    @Unique private final Matrix4f cirrus$dhModelViewMatrix = new Matrix4f();

    @Inject(method = "render", at = @At("HEAD"))
    private void cirrus$beginFrame(
            GraphicsResourceAllocator allocator,
            boolean renderBlockOutline,
            CameraRenderState cameraState,
            GpuBufferSlice shaderFog,
            Vector4f fogColor,
            boolean renderSky,
            boolean consistentDepthRequired,
            CallbackInfo ci
    ) {
        Minecraft minecraft = Minecraft.getInstance();
        CirrusShaders.preloadSamplerTextures(minecraft);
        ClientLevel level = minecraft.level;
        if (level == null) {
            return;
        }
        int worldTicks = (int)level.getGameTime();
        // Server time corrections must not move cloud wind backward or forward.
        long cloudTicks = ((MinecraftAccessor)minecraft).cirrusGetClientTickCount();
        float partialTick = minecraft.gameRenderer.gameRenderState().levelRenderState.worldPartialTicks;
        Camera camera = minecraft.gameRenderer.mainCamera();
        CirrusRenderContext.capture(
                level, camera, new Matrix4f(cameraState.viewRotationMatrix),
                cameraState.projectionMatrix, fogColor, partialTick, worldTicks, cloudTicks
        );
        CirrusCloudAttachment.updateRenderTicks(cloudTicks);
        if (CirrusSky.enabled(level) && Level.END.equals(level.dimension())
                && (CirrusEndSkyRenderer.skyEnabled() || CirrusEndSkyRenderer.veilEnabled())) {
            CirrusRenderers.endSky().updateFight(
                    level, Minecraft.getInstance().gui.hud.getBossOverlay().shouldCreateWorldFog(), worldTicks
            );
        } else {
            CirrusRenderers.endSky().resetFight();
        }
        DistantHorizonsCompat.setBeforeApplyShaderCallback(
                DistantHorizonsCompat.shouldPrioritizeCirrusClouds()
                        && CirrusRenderContext.hasVisibleClouds()
                        && level != null
                        && CirrusCloudDimensions.enabled(level.dimension().identifier())
                        ? cirrus$renderCloudsIntoDistantHorizons
                        : null
        );

        CloudStatus mode = Minecraft.getInstance().options.getCloudStatus();
        if (mode != cirrus$lastCloudMode) {
            if (!CirrusCloudMode.isActive(mode)) {
                CirrusRenderers.clouds().invalidate();
            }
            cirrus$lastCloudMode = mode;
        }
        if (CirrusCloudMode.isActive(mode) && CirrusRenderContext.hasVisibleClouds()
                && CirrusCloudDimensions.enabled(level.dimension().identifier())) {
            // upload shader-pack weather clouds before opening any render passes
            CirrusRenderers.clouds().prepareWeatherTexture(level, partialTick);
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void cirrus$endFrame(
            GraphicsResourceAllocator allocator,
            boolean renderBlockOutline,
            CameraRenderState cameraState,
            GpuBufferSlice shaderFog,
            Vector4f fogColor,
            boolean renderSky,
            boolean consistentDepthRequired,
            CallbackInfo ci
    ) {
        DistantHorizonsCompat.setBeforeApplyShaderCallback(null);
        CirrusRenderContext.clear();
    }

    @Redirect(
            method = {"addMainPass", "prepareTranslucents", "executeOit", "executeClassicTransparency"},
            at = @At(
                    value = "FIELD",
                    target = "Lnet/minecraft/client/renderer/state/OptionsRenderState;cloudStatus:Lnet/minecraft/client/CloudStatus;"
            )
    )
    private CloudStatus cirrus$keepCloudPassEnabled(OptionsRenderState options) {
        CloudStatus status = options.cloudStatus;
        return CirrusCloudMode.isActive(status) ? CloudStatus.FAST : status;
    }

    @Unique
    private void cirrus$renderCloudsIntoDistantHorizons(
            float[] dhProjectionMatrix,
            float[] dhModelViewMatrix
    ) {
        if (dhProjectionMatrix == null
                || dhProjectionMatrix.length != 16
                || CirrusRenderContext.cloudsRenderedIntoDistantHorizons()
                || dhModelViewMatrix == null
                || dhModelViewMatrix.length != 16
                || !CirrusRenderContext.isReady()
                || !CirrusRenderContext.hasVisibleClouds()
                || !CirrusCloudDimensions.enabled(CirrusRenderContext.level().dimension().identifier())
                || CirrusCloudTimeFade.opacity(
                        CirrusRenderContext.level(), CirrusRenderContext.partialTick()
                ) <= 0.0F
                || !CirrusCloudMode.isActive(Minecraft.getInstance().options.getCloudStatus())) {
            return;
        }

        CirrusRenderContext.markCloudsRenderedIntoDistantHorizons();
        CirrusRenderers.clouds().render(
                CirrusRenderContext.level(),
                new com.mojang.blaze3d.vertex.PoseStack(),
                cirrus$dhModelViewMatrix.set(dhModelViewMatrix).transpose(),
                cirrus$dhProjectionMatrix.set(dhProjectionMatrix).transpose(),
                CirrusRenderContext.partialTick(),
                CirrusRenderContext.cloudTicks(),
                CirrusRenderContext.camera().position().x,
                CirrusRenderContext.camera().position().y,
                CirrusRenderContext.camera().position().z
        );
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void cirrus$releaseOnShutdown(CallbackInfo ci) {
        CirrusRenderers.clouds().close();
        CirrusCloudAttachment.invalidate();
        CirrusLightningLocator.invalidate();
    }
}
