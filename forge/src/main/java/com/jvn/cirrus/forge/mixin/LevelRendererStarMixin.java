package com.jvn.cirrus.forge.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusStarRenderer;
import com.jvn.cirrus.client.util.CirrusCelestialRenderState;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.ShaderInstance;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Caelum redirects the same vanilla star draw at the default priority.
// Applying afterward and making the redirect optional lets Caelum own stars without disabling other Cirrus sky effects.
@Mixin(value = LevelRenderer.class, priority = 900)
public abstract class LevelRendererStarMixin {
    @Shadow private ClientLevel level;
    @Shadow private int ticks;
    @Unique private final CirrusStarRenderer cirrus$starRenderer = new CirrusStarRenderer();

    @Redirect(
            method = "renderSky",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/mojang/blaze3d/vertex/VertexBuffer;drawWithShader(" +
                            "Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;" +
                            "Lnet/minecraft/client/renderer/ShaderInstance;)V",
                    ordinal = 1
            ),
            require = 0
    )
    private void cirrus$renderShaderStars(
            VertexBuffer vanillaStars,
            Matrix4f modelViewMatrix,
            Matrix4f projectionMatrix,
            ShaderInstance vanillaShader,
            PoseStack poseStack,
            Matrix4f renderSkyProjectionMatrix,
            float partialTick,
            Camera camera,
            boolean isFoggy,
            Runnable skyFogSetup
    ) {
        boolean renderStarField = CirrusStarRenderer.starsEnabled();
        boolean renderShootingStars = CirrusStarRenderer.shootingStarsEnabled();
        if (CirrusSky.enabled(level) && (renderStarField || renderShootingStars)) {
            if (!renderStarField) {
                vanillaStars.drawWithShader(modelViewMatrix, projectionMatrix, vanillaShader);
            }
            cirrus$starRenderer.render(
                    level,
                    projectionMatrix,
                    CirrusCelestialRenderState.viewMatrix(),
                    partialTick,
                    ticks,
                    renderStarField
            );
        } else {
            vanillaStars.drawWithShader(modelViewMatrix, projectionMatrix, vanillaShader);
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void cirrus$releaseStarsOnShutdown(CallbackInfo ci) {
        cirrus$starRenderer.close();
    }
}
