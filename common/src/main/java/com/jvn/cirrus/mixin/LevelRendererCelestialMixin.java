package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.util.CirrusCelestialTransform;
import com.jvn.cirrus.client.util.CirrusCelestialRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LevelRenderer.class)
public abstract class LevelRendererCelestialMixin {
    @Shadow private ClientLevel level;
    @Unique private final Matrix4f cirrus$angledOrbitTransform = new Matrix4f();
    @Unique private final Matrix4f cirrus$sunModelView = new Matrix4f();
    @Unique private final Matrix4f cirrus$moonModelView = new Matrix4f();
    @Unique private final Matrix4f cirrus$sunriseModelView = new Matrix4f();
    @Unique private boolean cirrus$sunAngledOrbit;
    @Unique private boolean cirrus$moonAngledOrbit;

    @Inject(method = "renderSky", at = @At("HEAD"))
    private void cirrus$prepareCelestialOrbits(
            PoseStack skyPose,
            Matrix4f projectionMatrix,
            float partialTick,
            Camera camera,
            boolean isFoggy,
            Runnable skyFogSetup,
            CallbackInfo ci
    ) {
        if (level == null) {
            return;
        }
        float timeOfDay = level.getTimeOfDay(partialTick);
        cirrus$sunAngledOrbit = CirrusSky.sunOrbitEnabled(level);
        cirrus$moonAngledOrbit = CirrusSky.moonOrbitEnabled(level);
        CirrusCelestialTransform.sunriseModelView(
                cirrus$sunriseModelView,
                skyPose.last().pose(),
                timeOfDay
        );
        CirrusCelestialTransform.bodyOrbitTransform(
                cirrus$angledOrbitTransform,
                skyPose.last().pose(),
                timeOfDay
        );
    }

    @ModifyArg(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(" +
                            "Lorg/joml/Matrix4f;FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(" +
                                    "Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;" +
                                    "Lnet/minecraft/client/renderer/ShaderInstance;)V",
                            ordinal = 0
                    ),
                    to = @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(" +
                                    "Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
                            ordinal = 0
                    )
            ),
            index = 0
    )
    private Matrix4f cirrus$rotateSunrise(Matrix4f original) {
        return cirrus$sunAngledOrbit ? cirrus$sunriseModelView : original;
    }

    @ModifyArg(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(" +
                            "Lorg/joml/Matrix4f;FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(" +
                                    "ILnet/minecraft/resources/ResourceLocation;)V",
                            ordinal = 0
                    ),
                    to = @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(" +
                                    "Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
                            ordinal = 1
                    )
            ),
            index = 0
    )
    private Matrix4f cirrus$rotateSun(Matrix4f original) {
        Matrix4f modelView = cirrus$sunAngledOrbit
                ? cirrus$sunModelView.set(cirrus$angledOrbitTransform).mul(original) : original;
        CirrusCelestialRenderState.captureSun(modelView);
        return modelView;
    }

    @ModifyArg(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/BufferBuilder;vertex(" +
                            "Lorg/joml/Matrix4f;FFF)Lcom/mojang/blaze3d/vertex/VertexConsumer;"
            ),
            slice = @Slice(
                    from = @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/systems/RenderSystem;setShaderTexture(" +
                                    "ILnet/minecraft/resources/ResourceLocation;)V",
                            ordinal = 1
                    ),
                    to = @At(
                            value = "INVOKE",
                            target = "Lcom/mojang/blaze3d/vertex/BufferUploader;drawWithShader(" +
                                    "Lcom/mojang/blaze3d/vertex/BufferBuilder$RenderedBuffer;)V",
                            ordinal = 2
                    )
            ),
            index = 0
    )
    private Matrix4f cirrus$rotateMoon(Matrix4f original) {
        Matrix4f modelView = cirrus$moonAngledOrbit
                ? cirrus$moonModelView.set(cirrus$angledOrbitTransform).mul(original) : original;
        CirrusCelestialRenderState.captureMoon(modelView);
        return modelView;
    }
}
