package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusSkyPalette;
import com.jvn.cirrus.client.compat.fog.FogModCompat;
import com.jvn.cirrus.client.compat.fog.PolytoneFogCompat;
import com.jvn.cirrus.client.render.CirrusRenderContext;
import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.client.util.CirrusCelestialTransform;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.attribute.EnvironmentAttributes;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FogRenderer.class)
public abstract class FogRendererMixin {
    private static final float MATCHED_TERRAIN_FADE_FRACTION = 0.30F;

    private float cirrus$terrainFadeStrength;
    private float cirrus$farPlaneDistance;

    @Inject(method = "computeFogColor", at = @At("HEAD"))
    private void cirrus$beginFogColor(
            Camera camera,
            float partialTick,
            ClientLevel level,
            int renderDistanceChunks,
            float darkenWorldAmount,
            CallbackInfoReturnable<Vector4f> cir
    ) {
        FogModCompat.beginFogColor(CirrusSky.matchesFogColor(camera, level)
                && PolytoneFogCompat.overridesFogColor(level, camera.position()));
    }

    @Inject(method = "computeFogColor", at = @At("RETURN"), cancellable = true, order = 2000)
    private void cirrus$useHorizonFogColor(
            Camera camera,
            float partialTick,
            ClientLevel level,
            int renderDistanceChunks,
            float darkenWorldAmount,
            CallbackInfoReturnable<Vector4f> cir
    ) {
        Vector4f fogColor = cir.getReturnValue();
        boolean packFogColor = FogModCompat.hasPackFogColor();
        FogModCompat.beginFogColor(false);
        cirrus$terrainFadeStrength = 0.0F;
        cirrus$farPlaneDistance = renderDistanceChunks * 16.0F;
        if (packFogColor || !CirrusSky.matchesFog(camera, level)) {
            return;
        }

        CirrusSkyPalette.Sample palette = CirrusSkyPalette.sample(level, partialTick);
        float rain = Mth.clamp(level.getRainLevel(partialTick), 0.0F, 1.0F);
        float thunder = Mth.clamp(level.getThunderLevel(partialTick), 0.0F, 1.0F);
        float weatherVisibility = (1.0F - rain * 0.88F) * (1.0F - thunder * 0.12F);
        float gradientVisibility = Mth.clamp(
                palette.strength()
                        * CirrusConfig.SKY_GRADIENT_OPACITY.get().floatValue()
                        * weatherVisibility,
                0.0F,
                1.0F
        );
        if (gradientVisibility < 0.002F) {
            return;
        }

        float strength = Mth.clamp(
                CirrusConfig.FOG_HORIZON_TINT_STRENGTH.get().floatValue(),
                0.0F,
                1.0F
        );
        cirrus$terrainFadeStrength = strength;
        applyHorizonColorCorrection(
                camera,
                partialTick,
                level,
                renderDistanceChunks,
                palette,
                gradientVisibility,
                strength,
                fogColor
        );
        cir.setReturnValue(fogColor);
    }

    @ModifyArgs(
            method = "setupFog",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/fog/FogRenderer;updateBuffer(Ljava/nio/ByteBuffer;ILorg/joml/Vector4f;FFFFFF)V"
            ),
            order = 2000
    )
    private void cirrus$softenTerrainFogTransition(Args args) {
        float start = args.get(5);
        float end = args.get(6);
        if (FogModCompat.controlsFogDistance()) {
            FogModCompat.captureFogStart(start);
            FogModCompat.captureFogEnd(end);
            return;
        }
        if (cirrus$terrainFadeStrength < 0.002F) {
            return;
        }

        // keep fog distances set by other mods
        float vanillaFadeDistance = Mth.clamp(cirrus$farPlaneDistance / 10.0F, 4.0F, 64.0F);
        if (start != cirrus$farPlaneDistance - vanillaFadeDistance || end != cirrus$farPlaneDistance) {
            return;
        }
        float matchedFadeDistance = Math.max(
                vanillaFadeDistance,
                cirrus$farPlaneDistance * MATCHED_TERRAIN_FADE_FRACTION
        );
        float fadeDistance = Mth.lerp(
                cirrus$terrainFadeStrength,
                vanillaFadeDistance,
                matchedFadeDistance
        );
        args.set(5, Math.max(0.0F, cirrus$farPlaneDistance - fadeDistance));
    }

    private static void applyHorizonColorCorrection(
            Camera camera,
            float partialTick,
            ClientLevel level,
            int renderDistanceChunks,
            CirrusSkyPalette.Sample palette,
            float gradientVisibility,
            float strength,
            Vector4f fogColor
    ) {
        int vanillaSkyColor = camera.attributeProbe()
                .getValue(EnvironmentAttributes.SKY_COLOR, partialTick);
        float gradientAlpha = Mth.clamp(gradientVisibility * 0.38F, 0.0F, 1.0F);
        float vanillaRed = ARGB.redFloat(vanillaSkyColor);
        float vanillaGreen = ARGB.greenFloat(vanillaSkyColor);
        float vanillaBlue = ARGB.blueFloat(vanillaSkyColor);
        float red = Mth.lerp(gradientAlpha, vanillaRed, palette.horizonRed());
        float green = Mth.lerp(gradientAlpha, vanillaGreen, palette.horizonGreen());
        float blue = Mth.lerp(gradientAlpha, vanillaBlue, palette.horizonBlue());

        if (renderDistanceChunks >= 4) {
            int sunriseColor = camera.attributeProbe()
                    .getValue(EnvironmentAttributes.SUNRISE_SUNSET_COLOR, partialTick);
            float sunriseColorAlpha = ARGB.alphaFloat(sunriseColor);
            if (sunriseColorAlpha > 0.0F) {
                float viewYaw = camera.yRot() * Mth.DEG_TO_RAD;
                float sunriseAlpha = Mth.clamp(
                        CirrusCelestialTransform.sunViewAlignment(
                                CirrusRenderContext.sunAngle(partialTick) / Mth.TWO_PI,
                                CirrusSky.sunOrbitEnabled(level),
                                -Mth.sin(viewYaw), Mth.cos(viewYaw)
                        ),
                        0.0F,
                        1.0F
                ) * sunriseColorAlpha;
                red = Mth.lerp(sunriseAlpha, red, ARGB.redFloat(sunriseColor));
                green = Mth.lerp(sunriseAlpha, green, ARGB.greenFloat(sunriseColor));
                blue = Mth.lerp(sunriseAlpha, blue, ARGB.blueFloat(sunriseColor));
            }
        }

        fogColor.set(
                Mth.clamp(Mth.lerp(strength, fogColor.x, red), 0.0F, 1.0F),
                Mth.clamp(Mth.lerp(strength, fogColor.y, green), 0.0F, 1.0F),
                Mth.clamp(Mth.lerp(strength, fogColor.z, blue), 0.0F, 1.0F),
                fogColor.w
        );
    }
}
