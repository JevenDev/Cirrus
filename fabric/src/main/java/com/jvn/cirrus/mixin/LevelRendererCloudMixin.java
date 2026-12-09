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
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.renderpearl.api.buffers.GpuBufferSlice;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.RenderPassLayout;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import net.minecraft.client.Camera;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderPassLayouts;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.joml.Matrix4f;
import org.joml.Vector4fc;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;
import java.util.OptionalDouble;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererCloudMixin {
    @Shadow @Final private LevelTargetBundle targets;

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
                cameraState.projectionMatrix, cameraState.fogData.color, partialTick, worldTicks, cloudTicks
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
            boolean consistentDepthRequired,
            CallbackInfo ci
    ) {
        DistantHorizonsCompat.setBeforeApplyShaderCallback(null);
        CirrusRenderContext.clear();
    }

    @WrapOperation(method = "render", at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;createInternal(Ljava/lang/String;Lcom/mojang/blaze3d/resource/ResourceDescriptor;)Lcom/mojang/blaze3d/resource/ResourceHandle;"
    ))
    private ResourceHandle<?> cirrus$addSkyDepth(
            FrameGraphBuilder frame, String name, ResourceDescriptor<?> descriptor, Operation<ResourceHandle<?>> original
    ) {
        // improved fog renders the sky separately and the sun mask needs a depth attachment
        if ("sky".equals(name) && descriptor instanceof RenderTargetDescriptor sky) {
            return original.call(frame, name, new RenderTargetDescriptor(
                    sky.width(), sky.height(), sky.color(), RenderTargetDescriptor.TextureProperties.DEFAULT_DEPTH
            ));
        }
        return original.call(frame, name, descriptor);
    }

    @WrapOperation(method = "lambda$addSkyPass$0", at = @At(
            value = "INVOKE",
            target = "Lcom/mojang/renderpearl/api/commands/CommandEncoder;createRenderPass(Ljava/util/function/Supplier;Lcom/mojang/renderpearl/api/pipeline/RenderPassLayout;Lcom/mojang/renderpearl/api/textures/GpuTextureView;Ljava/util/Optional;)Lcom/mojang/renderpearl/api/commands/RenderPass;"
    ))
    private RenderPass cirrus$attachSkyDepth(
            CommandEncoder encoder, Supplier<String> label, RenderPassLayout layout, GpuTextureView color,
            Optional<Vector4fc> clearColor, Operation<RenderPass> original
    ) {
        GpuTextureView depth = targets.sky.get().getDepthTextureView();
        return depth == null
                ? original.call(encoder, label, layout, color, clearColor)
                : encoder.createRenderPass(label, RenderPassLayouts.COLOR_DEPTH, color, clearColor, depth, OptionalDouble.of(0.0));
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
