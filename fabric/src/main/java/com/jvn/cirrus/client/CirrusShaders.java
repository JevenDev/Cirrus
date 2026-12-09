package com.jvn.cirrus.client;

import static com.jvn.cirrus.client.render.CirrusShader.uniform;

import com.jvn.cirrus.Cirrus;
import com.jvn.cirrus.client.render.CirrusShader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class CirrusShaders {
    private static final CirrusShader CLOUDS = new CirrusShader(
            "cirrus_clouds",
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
            CirrusShader.Blend.TRANSLUCENT,
            Identifier.withDefaultNamespace("textures/environment/clouds.png"),
            true,
            true,
            true,
            uniform("ColorModulator", 4, 1.0F, 1.0F, 1.0F, 1.0F),
            uniform("CirrusTimeOpacity", 1, 1.0F),
            uniform("CirrusEnabled", 1, 0.0F),
            uniform("CirrusLightDirection", 2, 0.0F, 0.0F),
            uniform("CirrusSunWeight", 1, 1.0F),
            uniform("CirrusLightViewDirection", 4, 0.0F, 1.0F, 0.0F, 0.0F),
            uniform("CirrusMoonViewDirection", 4, 0.0F, -1.0F, 0.0F, 0.0F),
            uniform("CirrusRainLevel", 1, 0.0F),
            uniform("CirrusThunderLevel", 1, 0.0F),
            uniform("CirrusRainCloudCoverage", 1, 0.0F),
            uniform("CirrusThunderCloudCoverage", 1, 0.0F),
            uniform("CirrusLightningFlash", 1, 0.0F),
            uniform("CirrusLightningViewPosition", 4, 0.0F, 0.0F, 0.0F, 0.0F),
            uniform("CirrusWorldUpViewDirection", 4, 0.0F, 1.0F, 0.0F, 0.0F),
            uniform("CirrusLightningRadius", 1, 640.0F),
            uniform("CirrusFogOverride", 4, 0.0F, 0.0F, 0.0F, 0.0F),
            uniform("CirrusFogDistance", 2, 0.0F, 1024.0F)
    );
    private static final CirrusShader CLOUD_MASK = new CirrusShader(
            "cirrus_cloud_mask",
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
            CirrusShader.Blend.NONE,
            Identifier.withDefaultNamespace("textures/environment/clouds.png"),
            false,
            true,
            uniform("CirrusRainCloudCoverage", 1, 0.0F),
            uniform("CirrusThunderCloudCoverage", 1, 0.0F),
            uniform("CirrusLayerOpacity", 1, 1.0F)
    );
    private static final CirrusShader AURORA = new CirrusShader(
            "cirrus_aurora",
            DefaultVertexFormat.POSITION,
            CirrusShader.Blend.ADDITIVE,
            Cirrus.texture("environment/aurora_noise.png"),
            true,
            false,
            uniform("CirrusAuroraTime", 1, 0.0F),
            uniform("CirrusAuroraIntensity", 1, 0.0F),
            uniform("CirrusAuroraPixelation", 1, 1.0F),
            uniform("CirrusAuroraPixelationResolution", 1, 320.0F),
            uniform("CirrusAuroraVariant", 4, 0.5F, 0.5F, 0.5F, 0.5F),
            uniform("CirrusAuroraSettings", 4, 1.25F, 1.0F, 0.0F, 0.0F),
            uniform("CirrusAuroraLowerColor", 3, 0.10F, 1.0F, 0.38F),
            uniform("CirrusAuroraMiddleColor", 3, 0.07F, 0.76F, 0.92F),
            uniform("CirrusAuroraUpperColor", 3, 0.44F, 0.34F, 0.92F)
    );
    private static final CirrusShader MILKY_WAY = new CirrusShader(
            "cirrus_milky_way",
            DefaultVertexFormat.POSITION,
            CirrusShader.Blend.TRANSLUCENT,
            Cirrus.texture("environment/milky_way_lookup.png"),
            true,
            false,
            uniform("CirrusMilkyWayIntensity", 1, 0.0F),
            uniform("CirrusMilkyWayPixelation", 1, 1.0F),
            uniform("CirrusMilkyWayPixelationResolution", 1, 320.0F),
            uniform("CirrusSkyGradientIntensity", 1, 0.0F),
            uniform("CirrusSkyGradientHeight", 1, 0.55F),
            uniform("CirrusMilkyWayRotation", 1, 0.0F),
            uniform("CirrusMilkyWayAngledOrbit", 1, 1.0F),
            uniform("CirrusSkyHorizonColor", 3, 1.0F, 0.62F, 0.47F),
            uniform("CirrusSkyZenithColor", 3, 0.45F, 0.59F, 0.80F)
    );
    private static final CirrusShader STARS = new CirrusShader(
            "cirrus_stars",
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
            CirrusShader.Blend.TRANSLUCENT,
            Cirrus.texture("environment/north_star.png"),
            true,
            false,
            uniform("CirrusStarAppearance", 4, 1.0F, 0.25F, 1.0F, 1.0F),
            uniform("CirrusStarAnimation", 4, 0.55F, 2.0F, 0.0F, 1.0F),
            uniform("CirrusStarAtmosphere", 2, 0.0F, 1.0F),
            uniform("CirrusShootingStarAppearance", 4, 1.0F, 0.75F, 1.5F, 0.85F),
            uniform("CirrusShootingStarAnimation", 4, 0.0F, 1.0F, 0.65F, 1.35F),
            uniform("CirrusShootingStarDynamics", 2, 0.65F, 0.0F),
            uniform("CirrusShootingStarVisual", 4, 3.0F, 2.0F, 1.0F, 0.0F),
            uniform("CirrusStarRenderMode", 1, 0.0F),
            uniform("CirrusStarCustomColors", 1, 0.0F),
            uniform("CirrusStarBaseColor", 3, 237.0F / 255.0F, 246.0F / 255.0F, 1.0F),
            uniform("CirrusStarWarmColor", 3, 1.0F, 209.0F / 255.0F, 171.0F / 255.0F),
            uniform("CirrusStarCoolColor", 3, 168.0F / 255.0F, 0.8F, 1.0F),
            uniform("CirrusShootingEvent", 3, 0.0F, 0.0F, 0.0F)
    );
    private static final CirrusShader END_SKY = new CirrusShader(
            "cirrus_end_sky",
            DefaultVertexFormat.POSITION,
            CirrusShader.Blend.TRANSLUCENT,
            Cirrus.texture("environment/end_noise.png"),
            true,
            false,
            uniform("CirrusEndNoiseOctaves", 1, 3.0F),
            uniform("CirrusEndTime", 1, 0.0F),
            uniform("CirrusEndIntensity", 1, 1.0F),
            uniform("CirrusEndAnimationSpeed", 1, 1.0F),
            uniform("CirrusEndMorphSpeed", 1, 1.0F),
            uniform("CirrusEndVoidCoverage", 1, 1.0F),
            uniform("CirrusEndVoidDarkness", 1, 1.0F),
            uniform("CirrusEndLightningFrequency", 1, 1.0F),
            uniform("CirrusEndLightningIntensity", 1, 1.0F),
            uniform("CirrusEndSurgeFrequency", 1, 1.0F),
            uniform("CirrusEndSurgeStrength", 1, 1.0F),
            uniform("CirrusEndPixelationResolution", 1, 480.0F),
            uniform("CirrusEndPixelation", 1, 1.0F),
            uniform("CirrusEndGlass", 1, 0.0F),
            uniform("CirrusEndFlash", 1, 0.0F),
            uniform("CirrusEndShatter", 1, 0.0F),
            uniform("CirrusEndCharge", 1, 0.0F),
            uniform("CirrusEndImpact", 4, 0.0F, 1.0F, 0.0F, 0.0F),
            uniform("CirrusEndBeamPass", 1, 0.0F),
            uniform("CirrusEndVeil", 1, 0.0F),
            uniform("CirrusEndSkyEnabled", 1, 1.0F)
    );
    private static final CirrusShader END_GLASS = new CirrusShader(
            "cirrus_end_glass",
            "cirrus_end_glass",
            "cirrus_end_sky",
            PrimitiveTopology.TRIANGLES,
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
            CirrusShader.Blend.TRANSLUCENT,
            Cirrus.texture("environment/end_noise.png"),
            true,
            false,
            false,
            uniform("CirrusEndNoiseOctaves", 1, 3.0F),
            uniform("CirrusEndTime", 1, 0.0F),
            uniform("CirrusEndIntensity", 1, 1.0F),
            uniform("CirrusEndAnimationSpeed", 1, 1.0F),
            uniform("CirrusEndMorphSpeed", 1, 1.0F),
            uniform("CirrusEndVoidCoverage", 1, 1.0F),
            uniform("CirrusEndVoidDarkness", 1, 1.0F),
            uniform("CirrusEndLightningFrequency", 1, 1.0F),
            uniform("CirrusEndLightningIntensity", 1, 1.0F),
            uniform("CirrusEndSurgeFrequency", 1, 1.0F),
            uniform("CirrusEndSurgeStrength", 1, 1.0F),
            uniform("CirrusEndPixelationResolution", 1, 480.0F),
            uniform("CirrusEndPixelation", 1, 1.0F),
            uniform("CirrusEndGlass", 1, 1.0F),
            uniform("CirrusEndFlash", 1, 0.0F),
            uniform("CirrusEndShatter", 1, 0.0F),
            uniform("CirrusEndCharge", 1, 0.0F),
            uniform("CirrusEndImpact", 4, 0.0F, 1.0F, 0.0F, 0.0F),
            uniform("CirrusEndBeamPass", 1, 0.0F),
            uniform("CirrusEndVeil", 1, 0.0F),
            uniform("CirrusEndSkyEnabled", 1, 1.0F)
    );
    private static final CirrusShader END_BEAMS = new CirrusShader(
            "cirrus_end_beams",
            "cirrus_end_glass",
            "cirrus_end_sky",
            PrimitiveTopology.TRIANGLES,
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL,
            CirrusShader.Blend.ADDITIVE,
            Cirrus.texture("environment/end_noise.png"),
            true,
            false,
            false,
            uniform("CirrusEndNoiseOctaves", 1, 3.0F),
            uniform("CirrusEndTime", 1, 0.0F),
            uniform("CirrusEndIntensity", 1, 1.0F),
            uniform("CirrusEndAnimationSpeed", 1, 1.0F),
            uniform("CirrusEndMorphSpeed", 1, 1.0F),
            uniform("CirrusEndVoidCoverage", 1, 1.0F),
            uniform("CirrusEndVoidDarkness", 1, 1.0F),
            uniform("CirrusEndLightningFrequency", 1, 1.0F),
            uniform("CirrusEndLightningIntensity", 1, 1.0F),
            uniform("CirrusEndSurgeFrequency", 1, 1.0F),
            uniform("CirrusEndSurgeStrength", 1, 1.0F),
            uniform("CirrusEndPixelationResolution", 1, 480.0F),
            uniform("CirrusEndPixelation", 1, 1.0F),
            uniform("CirrusEndGlass", 1, 1.0F),
            uniform("CirrusEndFlash", 1, 0.0F),
            uniform("CirrusEndShatter", 1, 0.0F),
            uniform("CirrusEndCharge", 1, 0.0F),
            uniform("CirrusEndImpact", 4, 0.0F, 1.0F, 0.0F, 0.0F),
            uniform("CirrusEndBeamPass", 1, 1.0F),
            uniform("CirrusEndVeil", 1, 0.0F),
            uniform("CirrusEndSkyEnabled", 1, 1.0F)
    );
    private static final CirrusShader LIGHTNING_SKY = new CirrusShader(
            "cirrus_lightning_sky",
            DefaultVertexFormat.POSITION,
            CirrusShader.Blend.ADDITIVE,
            null,
            true,
            false,
            uniform("CirrusLightningSkyDirection", 3, 0.0F, 1.0F, 0.0F),
            uniform("CirrusLightningSkyIntensity", 1, 0.0F)
    );

    public static final RenderPipeline MASKED_SUN = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
            .withLocation(Cirrus.id("pipeline/masked_sun"))
            .withVertexShader("core/position_tex")
            .withFragmentShader("core/position_tex")
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withColorTargetState(new ColorTargetState(BlendFunction.OVERLAY))
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false))
            .build();

    private static final RenderPipeline CLEAR_SUN_MASK = RenderPipeline.builder()
            .withLocation(Cirrus.id("pipeline/clear_sun_mask"))
            .withVertexShader(Cirrus.id("core/cirrus_clear_depth"))
            .withFragmentShader(Cirrus.id("core/cirrus_clear_depth"))
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .withCull(false)
            .withColorTargetState(new ColorTargetState(
                    Optional.empty(), ColorTargetState.WRITE_NONE
            ))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, true))
            .build();

    private static final CirrusShader[] ALL = {
            CLOUDS, CLOUD_MASK, AURORA, MILKY_WAY, STARS, END_SKY, END_GLASS, END_BEAMS, LIGHTNING_SKY
    };

    private static boolean samplerTexturesLoaded;

    private CirrusShaders() {
    }

    public static void clearSunMask(RenderPass renderPass) {
        renderPass.setPipeline(RenderSystem.getCompiledPipeline(CLEAR_SUN_MASK, renderPass.activeSubpass()));
        renderPass.draw(3, 1, 0, 0);
    }

    public static void endFrame() {
        for (CirrusShader shader : ALL) {
            shader.endFrame();
        }
    }

    public static void closeBuffers() {
        for (CirrusShader shader : ALL) {
            shader.closeBuffers();
        }
    }

    public static void preloadSamplerTextures(Minecraft minecraft) {
        if (samplerTexturesLoaded) {
            return;
        }

        minecraft.getTextureManager().getTexture(
                Identifier.withDefaultNamespace("textures/environment/clouds.png")
        );
        minecraft.getTextureManager().getTexture(Cirrus.texture("environment/aurora_noise.png"));
        minecraft.getTextureManager().getTexture(Cirrus.texture("environment/milky_way_lookup.png"));
        minecraft.getTextureManager().getTexture(Cirrus.texture("environment/north_star.png"));
        minecraft.getTextureManager().getTexture(Cirrus.texture("environment/end_noise.png"));
        minecraft.getTextureManager().getTexture(
                Identifier.withDefaultNamespace("textures/environment/end_sky.png")
        );
        samplerTexturesLoaded = true;
    }

    public static CirrusShader clouds() {
        return CLOUDS;
    }

    public static CirrusShader cloudMask() {
        return CLOUD_MASK;
    }

    public static CirrusShader aurora() {
        return AURORA;
    }

    public static CirrusShader milkyWay() {
        return MILKY_WAY;
    }

    public static CirrusShader stars() {
        return STARS;
    }

    public static CirrusShader endSky() {
        return END_SKY;
    }

    public static CirrusShader endGlass() {
        return END_GLASS;
    }

    public static CirrusShader endBeams() {
        return END_BEAMS;
    }

    public static CirrusShader lightningSky() {
        return LIGHTNING_SKY;
    }
}
