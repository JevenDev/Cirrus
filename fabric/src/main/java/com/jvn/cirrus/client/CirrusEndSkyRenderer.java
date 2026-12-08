package com.jvn.cirrus.client;

import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.client.util.CirrusSkyDome;
import com.jvn.cirrus.client.util.CirrusEndGlassMesh;
import com.jvn.cirrus.client.util.CirrusShaderUniforms;
import com.mojang.blaze3d.vertex.PoseStack;
import com.jvn.cirrus.client.render.CirrusVertexBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import com.jvn.cirrus.client.render.CirrusShader;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class CirrusEndSkyRenderer implements AutoCloseable {
    private static final ResourceLocation VANILLA_END_SKY_TEXTURE =
            ResourceLocation.withDefaultNamespace("textures/environment/end_sky.png");
    private static final float DOME_RADIUS = 100.0F;
    private static final Vec3 DEFAULT_IMPACT_DIRECTION = new Vec3(0.0, 1.0, 0.0);
    private static final int AZIMUTH_SEGMENTS = 64;
    private static final int ELEVATION_SEGMENTS = 32;

    private CirrusVertexBuffer domeBuffer;
    private CirrusVertexBuffer glassBuffer;
    private CirrusVertexBuffer beamBuffer;
    private CirrusEndVeil veil;
    private Vec3 impactDirection = DEFAULT_IMPACT_DIRECTION;
    private int lastFightTick = Integer.MIN_VALUE;

    public void updateFight(ClientLevel level, boolean bossFog, int ticks) {
        if (ticks == lastFightTick) {
            return;
        }
        lastFightTick = ticks;
        if (veil == null) {
            veil = new CirrusEndVeil();
        }
        int dragonDeathTicks = 0;
        if (bossFog) {
            for (Entity entity : level.entitiesForRendering()) {
                if (entity instanceof EnderDragon dragon && dragon.dragonDeathTime > 0) {
                    dragonDeathTicks = dragon.dragonDeathTime;
                    if (veil.charge(ticks) == 0.0F) {
                        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
                        Vec3 offset = dragon.position().subtract(camera);
                        impactDirection = offset.lengthSqr() > 0.001 ? offset.normalize() : DEFAULT_IMPACT_DIRECTION;
                    }
                    break;
                }
            }
        }
        veil.update(bossFog, dragonDeathTicks, ticks, CirrusConfig.END_GLASS_PERSISTENT.get());
    }

    public void resetFight() {
        veil = null;
        impactDirection = DEFAULT_IMPACT_DIRECTION;
        lastFightTick = Integer.MIN_VALUE;
    }

    public static boolean skyEnabled() {
        return CirrusConfig.END_SKY_ENABLED.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_END_SKY_WITH_SHADER_PACK);
    }

    public static boolean veilEnabled() {
        return CirrusConfig.END_GLASS_ENABLED.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_END_VEIL_WITH_SHADER_PACK);
    }

    public void render(
            Matrix4f frustumMatrix,
            Matrix4f projectionMatrix,
            float partialTick,
            int ticks
    ) {
        boolean customSky = skyEnabled();
        boolean glass = veilEnabled();
        if (!customSky && !glass) {
            return;
        }
        prepareDome();
        CirrusShader shader = CirrusShaders.endSky();
        if (!glass) {
            clearGlass(CirrusShaders.endGlass());
            clearGlass(CirrusShaders.endBeams());
        }
        AbstractTexture skyTexture = customSky ? null
                : Minecraft.getInstance().getTextureManager().getTexture(VANILLA_END_SKY_TEXTURE);
        configureSky(shader, ticks + partialTick);
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(frustumMatrix);
        if (customSky && (!glass || veil == null || !veil.occludesSky(ticks + partialTick))) {
            domeBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader, skyTexture);
        }
        if (glass) {
            renderGlass(poseStack.last().pose(), projectionMatrix, ticks + partialTick, skyTexture);
        }
        float flash = !glass || veil == null ? 0.0F : veil.flash(ticks + partialTick);
        if (flash > 0.0F) {
            CirrusShaderUniforms.setUniform(shader, "CirrusEndFlash", flash);
            domeBuffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader, skyTexture);
        }
    }

    private void clearGlass(CirrusShader shader) {
        CirrusShaderUniforms.setUniform(shader, "CirrusEndVeil", 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndCharge", 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndShatter", 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndBeamPass", 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndFlash", 0.0F);
    }

    private void configureSky(CirrusShader shader, float ticks) {
        boolean glass = veilEnabled() && veil != null;
        CirrusShaderUniforms.setUniform(shader, "CirrusEndSkyEnabled", skyEnabled());
        CirrusShaderUniforms.setUniform(shader, "CirrusEndBeamPass", 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndFlash", 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndShatter", glass ? veil.shatter(ticks) : 0.0F);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndCharge", glass ? veil.charge(ticks) : 0.0F);
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndImpact", (float)impactDirection.x, (float)impactDirection.y, (float)impactDirection.z, 0.0F
        );
        CirrusShaderUniforms.setUniform(shader, "CirrusEndTime", ticks / 20.0F);
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndNoiseOctaves", (float)CirrusConfig.END_SKY_QUALITY.get().noiseOctaves()
        );
        CirrusShaderUniforms.setUniform(shader, "CirrusEndIntensity", CirrusConfig.END_SKY_INTENSITY.get().floatValue());
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndAnimationSpeed", CirrusConfig.END_SKY_ANIMATION_SPEED.get().floatValue()
        );
        CirrusShaderUniforms.setUniform(shader, "CirrusEndMorphSpeed", CirrusConfig.END_SKY_MORPH_SPEED.get().floatValue());
        CirrusShaderUniforms.setUniform(shader, "CirrusEndVoidCoverage", CirrusConfig.END_SKY_VOID_COVERAGE.get().floatValue());
        CirrusShaderUniforms.setUniform(shader, "CirrusEndVoidDarkness", CirrusConfig.END_SKY_VOID_DARKNESS.get().floatValue());
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndLightningFrequency", CirrusConfig.END_SKY_LIGHTNING_FREQUENCY.get().floatValue()
        );
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndLightningIntensity", CirrusConfig.END_SKY_LIGHTNING_INTENSITY.get().floatValue()
        );
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndSurgeFrequency", CirrusConfig.END_SKY_SURGE_FREQUENCY.get().floatValue()
        );
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndSurgeStrength", CirrusConfig.END_SKY_SURGE_STRENGTH.get().floatValue()
        );
        CirrusShaderUniforms.setUniform(shader, "CirrusEndPixelation", CirrusConfig.END_SKY_PIXELATION_ENABLED.get());
        CirrusShaderUniforms.setUniform(
                shader, "CirrusEndPixelationResolution", CirrusConfig.END_SKY_PIXELATION_RESOLUTION.get().floatValue()
        );
    }

    private void renderGlass(
            Matrix4f modelViewMatrix, Matrix4f projectionMatrix, float ticks, AbstractTexture skyTexture
    ) {
        CirrusShader shader = CirrusShaders.endGlass();
        float opacity = veil == null ? 0.0F : veil.opacity(ticks);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndVeil", opacity);
        CirrusShaderUniforms.setUniform(shader, "CirrusEndShatter", veil == null ? 0.0F : veil.shatter(ticks));
        if (opacity <= 0.0F) {
            return;
        }
        if (glassBuffer == null) {
            glassBuffer = CirrusEndGlassMesh.create(DOME_RADIUS);
        }
        configureSky(shader, ticks);
        glassBuffer.drawWithShader(modelViewMatrix, projectionMatrix, shader, skyTexture);
        if (veil.charge(ticks) > 0.0F && veil.shatter(ticks) < 0.43F) {
            if (beamBuffer == null) {
                beamBuffer = CirrusEndGlassMesh.createBeams(DOME_RADIUS);
            }
            CirrusShader beams = CirrusShaders.endBeams();
            configureSky(beams, ticks);
            CirrusShaderUniforms.setUniform(beams, "CirrusEndBeamPass", 1.0F);
            CirrusShaderUniforms.setUniform(beams, "CirrusEndVeil", opacity);
            beamBuffer.drawWithShader(modelViewMatrix, projectionMatrix, beams, skyTexture);
        }
    }

    private void prepareDome() {
        if (domeBuffer == null) {
            domeBuffer = CirrusSkyDome.create(
                    DOME_RADIUS, AZIMUTH_SEGMENTS, ELEVATION_SEGMENTS, -Mth.HALF_PI, Mth.HALF_PI
            );
        }
    }

    @Override
    public void close() {
        resetFight();
        if (beamBuffer != null) {
            beamBuffer.close();
            beamBuffer = null;
        }
        if (glassBuffer != null) {
            glassBuffer.close();
            glassBuffer = null;
        }
        if (domeBuffer != null) {
            domeBuffer.close();
            domeBuffer = null;
        }
    }
}
