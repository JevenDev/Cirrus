package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusEndSkyRenderer;
import com.jvn.cirrus.client.CirrusCloudAttachment;
import com.jvn.cirrus.client.CirrusCloudDimensions;
import com.jvn.cirrus.client.CirrusAuroraBiomes;
import com.jvn.cirrus.client.CirrusCloudMode;
import net.minecraft.world.level.Level;
import com.jvn.cirrus.client.CirrusCloudTimeFade;
import com.jvn.cirrus.client.CirrusLightningLocator;
import com.jvn.cirrus.client.CirrusRenderers;
import com.jvn.cirrus.client.CirrusShaders;
import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.client.render.CirrusRenderContext;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.state.OptionsRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.server.packs.resources.ResourceManager;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.BiConsumer;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererCloudMixin {
    @Shadow private ClientLevel level;
    @Shadow private int ticks;
    @Unique private CloudStatus cirrus$lastCloudMode;
    @Unique private final BiConsumer<float[], float[]> cirrus$renderCloudsIntoDistantHorizons =
            this::cirrus$renderCloudsIntoDistantHorizons;
    @Unique private final Matrix4f cirrus$dhProjectionMatrix = new Matrix4f();
    @Unique private final Matrix4f cirrus$dhModelViewMatrix = new Matrix4f();

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void cirrus$beginFrame(
            GraphicsResourceAllocator allocator,
            DeltaTracker deltaTracker,
            boolean renderBlockOutline,
            CameraRenderState cameraState,
            Matrix4fc modelViewMatrix,
            GpuBufferSlice shaderFog,
            Vector4f fogColor,
            boolean renderSky,
            ChunkSectionsToRender chunkSectionsToRender,
            CallbackInfo ci
    ) {
        CirrusShaders.preloadSamplerTextures(Minecraft.getInstance());
        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
        CirrusRenderContext.capture(
                level, camera, new Matrix4f(modelViewMatrix),
                cameraState.projectionMatrix, fogColor, partialTick, ticks
        );
        CirrusCloudAttachment.updateRenderTicks(ticks);
        if (CirrusSky.enabled(level) && Level.END.equals(level.dimension())
                && (CirrusEndSkyRenderer.skyEnabled() || CirrusEndSkyRenderer.veilEnabled())) {
            CirrusRenderers.endSky().updateFight(
                    level, Minecraft.getInstance().gui.getBossOverlay().shouldCreateWorldFog(), ticks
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
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void cirrus$endFrame(
            GraphicsResourceAllocator allocator,
            DeltaTracker deltaTracker,
            boolean renderBlockOutline,
            CameraRenderState cameraState,
            Matrix4fc modelViewMatrix,
            GpuBufferSlice shaderFog,
            Vector4f fogColor,
            boolean renderSky,
            ChunkSectionsToRender chunkSectionsToRender,
            CallbackInfo ci
    ) {
        DistantHorizonsCompat.setBeforeApplyShaderCallback(null);
        CirrusRenderContext.clear();
    }

    @Redirect(
            method = "renderLevel",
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
                || !CirrusCloudDimensions.enabled(level.dimension().identifier())
                || CirrusCloudTimeFade.opacity(level, CirrusRenderContext.partialTick()) <= 0.0F
                || !CirrusCloudMode.isActive(Minecraft.getInstance().options.getCloudStatus())) {
            return;
        }

        CirrusRenderContext.markCloudsRenderedIntoDistantHorizons();
        CirrusRenderContext.beginRenderingCloudsForDistantHorizons();
        try {
            CirrusRenderers.clouds().render(
                    level,
                    new com.mojang.blaze3d.vertex.PoseStack(),
                    cirrus$dhModelViewMatrix.set(dhModelViewMatrix).transpose(),
                    cirrus$dhProjectionMatrix.set(dhProjectionMatrix).transpose(),
                    CirrusRenderContext.partialTick(),
                    ticks,
                    CirrusRenderContext.camera().position().x,
                    CirrusRenderContext.camera().position().y,
                    CirrusRenderContext.camera().position().z,
                    false
            );
        } finally {
            CirrusRenderContext.endRenderingCloudsForDistantHorizons();
        }
    }

    @Inject(method = "setLevel", at = @At("HEAD"))
    private void cirrus$releaseOnWorldChange(ClientLevel newLevel, CallbackInfo ci) {
        CirrusRenderers.endSky().resetFight();
        CirrusRenderers.clouds().invalidate();
        CirrusRenderers.aurora().invalidate();
        CirrusLightningLocator.invalidate();
    }

    @Inject(method = "onResourceManagerReload", at = @At("HEAD"))
    private void cirrus$releaseOnReload(ResourceManager resourceManager, CallbackInfo ci) {
        CirrusCloudDimensions.reload(resourceManager);
        CirrusAuroraBiomes.reload(resourceManager);
        CirrusRenderers.aurora().invalidate();
        CirrusRenderers.clouds().invalidate();
        CirrusCloudAttachment.invalidate();
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void cirrus$releaseOnShutdown(CallbackInfo ci) {
        CirrusRenderers.clouds().close();
        CirrusCloudAttachment.invalidate();
        CirrusLightningLocator.invalidate();
    }
}
