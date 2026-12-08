package com.jvn.cirrus.client;

import com.jvn.cirrus.client.render.CirrusRenderContext;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.client.util.CirrusSkyDome;
import com.jvn.cirrus.client.util.CirrusShaderUniforms;
import com.mojang.blaze3d.vertex.PoseStack;
import com.jvn.cirrus.client.render.CirrusVertexBuffer;
import net.minecraft.client.multiplayer.ClientLevel;
import com.jvn.cirrus.client.render.CirrusShader;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;

public final class CirrusMilkyWayRenderer implements AutoCloseable {
    private static final float DOME_RADIUS = 100.0F;
    private static final int AZIMUTH_SEGMENTS = 64;
    private static final int ELEVATION_SEGMENTS = 24;
    private static final float MIN_ELEVATION = (float)Math.toRadians(-30.0);
    private static final float MAX_ELEVATION = (float)Math.toRadians(90.0);

    private CirrusVertexBuffer domeBuffer;

    public void render(
            ClientLevel level,
            Matrix4f frustumMatrix,
            Matrix4f projectionMatrix,
            float partialTick
    ) {
        boolean milkyWayEnabled = CirrusConfig.MILKY_WAY_ENABLED.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_MILKY_WAY_WITH_SHADER_PACK);
        boolean skyGradientsEnabled = CirrusSky.gradientsEnabled();
        if (!CirrusSky.enabled(level) || (!milkyWayEnabled && !skyGradientsEnabled)) {
            return;
        }

        float nightStrength = Mth.clamp(CirrusRenderContext.starBrightness(level, partialTick) * 1.6F, 0.0F, 1.0F);
        float rain = Mth.clamp(level.getRainLevel(partialTick), 0.0F, 1.0F);
        float thunder = Mth.clamp(level.getThunderLevel(partialTick), 0.0F, 1.0F);
        float weatherVisibility = (1.0F - rain * 0.88F) * (1.0F - thunder * 0.12F);
        float milkyWayIntensity = milkyWayEnabled
                ? nightStrength
                        * weatherVisibility
                        * CirrusConfig.MILKY_WAY_OPACITY.get().floatValue()
                : 0.0F;
        CirrusSkyPalette.Sample skyPalette = skyGradientsEnabled
                ? CirrusSkyPalette.sample(level, partialTick)
                : null;
        float skyGradientIntensity = skyPalette != null
                ? skyPalette.strength()
                        * weatherVisibility
                        * CirrusConfig.SKY_GRADIENT_OPACITY.get().floatValue()
                : 0.0F;
        if (Math.max(milkyWayIntensity, skyGradientIntensity) < 0.002F) {
            return;
        }

        prepareDome();
        CirrusShader shader = CirrusShaders.milkyWay();
        CirrusShaderUniforms.setUniform(shader, "CirrusMilkyWayIntensity", milkyWayIntensity);
        CirrusShaderUniforms.setUniform(
                shader, "CirrusMilkyWayPixelation", CirrusConfig.MILKY_WAY_PIXELATION_ENABLED.get()
        );
        CirrusShaderUniforms.setUniform(
                shader, "CirrusMilkyWayPixelationResolution",
                CirrusConfig.MILKY_WAY_PIXELATION_RESOLUTION.get().floatValue()
        );
        CirrusShaderUniforms.setUniform(shader, "CirrusSkyGradientIntensity", skyGradientIntensity);
        CirrusShaderUniforms.setUniform(
                shader, "CirrusSkyGradientHeight", CirrusConfig.SKY_GRADIENT_HEIGHT.get().floatValue()
        );
        if (skyPalette != null) {
            CirrusShaderUniforms.setUniform(
                    shader, "CirrusSkyHorizonColor",
                    skyPalette.horizonRed(), skyPalette.horizonGreen(), skyPalette.horizonBlue()
            );
            CirrusShaderUniforms.setUniform(
                    shader, "CirrusSkyZenithColor",
                    skyPalette.zenithRed(), skyPalette.zenithGreen(), skyPalette.zenithBlue()
            );
        }
        // Use the same smoothed celestial angle as Minecraft's sun, moon,
        // and stars so the galactic band remains attached to the sky.
        CirrusShaderUniforms.setUniform(
                shader, "CirrusMilkyWayRotation", level.getTimeOfDay(partialTick) * Mth.TWO_PI
        );

        CirrusShaderUniforms.setUniform(
                shader, "CirrusMilkyWayAngledOrbit", CirrusConfig.MILKY_WAY_ANGLED_ORBIT.get()
        );

        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(frustumMatrix);
        domeBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader);
    }

    private void prepareDome() {
        if (domeBuffer == null) {
            domeBuffer = CirrusSkyDome.create(
                    DOME_RADIUS, AZIMUTH_SEGMENTS, ELEVATION_SEGMENTS, MIN_ELEVATION, MAX_ELEVATION
            );
        }
    }

    @Override
    public void close() {
        if (domeBuffer != null) {
            domeBuffer.close();
            domeBuffer = null;
        }
    }
}
