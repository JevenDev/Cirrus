package com.jvn.cirrus.client;

import com.jvn.cirrus.client.render.CirrusRenderContext;
import static com.jvn.cirrus.client.util.CirrusRandom.signedFloat;

import com.jvn.cirrus.Cirrus;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.client.util.CirrusCelestialTransform;
import com.jvn.cirrus.client.util.CirrusColors;
import com.jvn.cirrus.client.util.CirrusShaderUniforms;
import com.jvn.cirrus.client.render.CirrusUniform;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.jvn.cirrus.client.render.CirrusVertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.util.Random;
import net.minecraft.client.multiplayer.ClientLevel;
import com.jvn.cirrus.client.render.CirrusShader;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class CirrusStarRenderer implements AutoCloseable {
    public static final int MAX_STAR_COUNT = 8000;
    private static final int SHOOTING_STAR_CANDIDATE_COUNT = 32;
    private static final int SHOOTING_STAR_TRAIL_SEGMENTS = 12;
    private static final float CELESTIAL_RADIUS = 100.0F;
    private static final long STAR_SEED = 10842L;
    private static final long SHOOTING_STAR_SEED = 734287L;
    private static final float NORTH_STAR_ELEVATION = (float)Math.toRadians(45.0);
    private static final float NORTH_STAR_Y = Mth.sin(NORTH_STAR_ELEVATION);
    private static final float NORTH_STAR_Z = -Mth.cos(NORTH_STAR_ELEVATION);
    private static final Identifier NORTH_STAR_TEXTURE =
            Cirrus.texture("environment/north_star.png");
    private static final float FULL_ROTATION = (float)(Math.PI * 2.0);
    private static final float[][] CORNERS = {
            {1.0F, -1.0F},
            {1.0F, 1.0F},
            {-1.0F, 1.0F},
            {-1.0F, -1.0F}
    };

    private CirrusVertexBuffer starBuffer;
    private CirrusVertexBuffer northStarBuffer;
    private CirrusVertexBuffer shootingStarBuffer;
    private final Matrix4f starModelViewMatrix = new Matrix4f();

    public static boolean starsEnabled() {
        return CirrusConfig.CUSTOM_STARS_ENABLED.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_STARS_WITH_SHADER_PACK);
    }

    public static boolean shootingStarsEnabled() {
        return CirrusConfig.SHOOTING_STARS_ENABLED.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_SHOOTING_STARS_WITH_SHADER_PACK);
    }

    public void render(
            ClientLevel level,
            Matrix4f projectionMatrix,
            Matrix4f fixedSkyModelViewMatrix,
            float partialTick,
            int ticks,
            boolean renderStarField
    ) {
        float visibility = CirrusRenderContext.starBrightness(level, partialTick)
                * (1.0F - level.getRainLevel(partialTick));
        if (visibility <= 0.0F) {
            return;
        }

        float shootingFrequency = CirrusConfig.SHOOTING_STAR_FREQUENCY.get().floatValue();
        boolean renderShootingStars = shootingStarsEnabled()
                && shootingFrequency > 0.0F
                && CirrusConfig.SHOOTING_STAR_OPACITY.get() > 0.0;
        if (!renderStarField && !renderShootingStars) {
            return;
        }

        prepareStars();
        CirrusShader shader = CirrusShaders.stars();
        float minimumOpacity = CirrusConfig.STAR_MIN_OPACITY.get().floatValue();
        float maximumOpacity = CirrusConfig.STAR_MAX_OPACITY.get().floatValue();
        float minimumSize = CirrusConfig.STAR_MIN_SIZE.get().floatValue();
        float maximumSize = CirrusConfig.STAR_MAX_SIZE.get().floatValue();
        float twinkleStrength = CirrusConfig.STAR_TWINKLE_STRENGTH.get().floatValue();

        CirrusUniform appearance = shader.getUniform("CirrusStarAppearance");
        if (appearance != null) {
            appearance.set(
                    CirrusConfig.STAR_DENSITY.get() / (float)MAX_STAR_COUNT,
                    Math.min(minimumOpacity, maximumOpacity),
                    Math.max(minimumOpacity, maximumOpacity),
                    twinkleStrength
            );
        }

        CirrusUniform animation = shader.getUniform("CirrusStarAnimation");
        if (animation != null) {
            animation.set(
                    Math.min(minimumSize, maximumSize),
                    Math.max(minimumSize, maximumSize),
                    (ticks + partialTick) / 20.0F,
                    CirrusConfig.STAR_TWINKLE_SPEED.get().floatValue()
            );
        }

        CirrusUniform atmosphere = shader.getUniform("CirrusStarAtmosphere");
        if (atmosphere != null) {
            atmosphere.set(
                    visibility,
                    CirrusConfig.STAR_COLOR_VARIATION.get().floatValue()
            );
        }

        CirrusShaderUniforms.setUniform(shader, "CirrusStarCustomColors", CirrusConfig.STAR_CUSTOM_COLORS.get());
        setColorUniform(shader, "CirrusStarBaseColor", CirrusConfig.STAR_BASE_COLOR.get());
        setColorUniform(shader, "CirrusStarWarmColor", CirrusConfig.STAR_WARM_COLOR.get());
        setColorUniform(shader, "CirrusStarCoolColor", CirrusConfig.STAR_COOL_COLOR.get());

        float shootingMinimumSize = CirrusConfig.SHOOTING_STAR_MIN_SIZE.get().floatValue();
        float shootingMaximumSize = CirrusConfig.SHOOTING_STAR_MAX_SIZE.get().floatValue();
        CirrusUniform shootingAppearance = shader.getUniform("CirrusShootingStarAppearance");
        if (shootingAppearance != null) {
            shootingAppearance.set(
                    1.0F,
                    Math.min(shootingMinimumSize, shootingMaximumSize),
                    Math.max(shootingMinimumSize, shootingMaximumSize),
                    CirrusConfig.SHOOTING_STAR_OPACITY.get().floatValue()
            );
        }

        float shootingMinimumSpeed = CirrusConfig.SHOOTING_STAR_MIN_SPEED.get().floatValue();
        float shootingMaximumSpeed = CirrusConfig.SHOOTING_STAR_MAX_SPEED.get().floatValue();
        CirrusUniform shootingAnimation = shader.getUniform("CirrusShootingStarAnimation");
        if (shootingAnimation != null) {
            shootingAnimation.set(
                    (ticks + partialTick) / 20.0F,
                    shootingFrequency,
                    Math.min(shootingMinimumSpeed, shootingMaximumSpeed),
                    Math.max(shootingMinimumSpeed, shootingMaximumSpeed)
            );
        }

        CirrusUniform shootingDynamics = shader.getUniform("CirrusShootingStarDynamics");
        if (shootingDynamics != null) {
            shootingDynamics.set(
                    CirrusConfig.SHOOTING_STAR_SPEED_VARIATION.get().floatValue(),
                    0.0F
            );
        }

        CirrusUniform shootingVisual = shader.getUniform("CirrusShootingStarVisual");
        if (shootingVisual != null) {
            shootingVisual.set(
                    CirrusConfig.SHOOTING_STAR_TRAIL_LENGTH.get().floatValue(),
                    CirrusConfig.SHOOTING_STAR_BLOOM.get().floatValue(),
                    CirrusConfig.SHOOTING_STAR_COLOR_VARIATION.get().floatValue(),
                    CirrusConfig.SHOOTING_STAR_PIXELATED_TRAIL.get() ? 1.0F : 0.0F
            );
        }

        CirrusUniform renderMode = shader.getUniform("CirrusStarRenderMode");
        if (renderMode != null) {
            renderMode.set(0.0F);
        }

        if (renderStarField) {
            starBuffer.bind();
            CirrusCelestialTransform.skyModelView(
                    starModelViewMatrix, fixedSkyModelViewMatrix,
                    CirrusRenderContext.sunAngle(partialTick) / Mth.TWO_PI,
                    CirrusConfig.STARS_ANGLED_ORBIT.get()
            );
            starBuffer.drawWithShader(starModelViewMatrix, projectionMatrix, shader);
        }

        if (renderShootingStars) {
            if (renderMode != null) {
                renderMode.set(2.0F);
            }
            shootingStarBuffer.bind();
            shootingStarBuffer.drawWithShader(fixedSkyModelViewMatrix, projectionMatrix, shader);
        }

        if (renderStarField) {
            if (appearance != null) {
                appearance.set(
                        1.0F,
                        Math.max(minimumOpacity, maximumOpacity),
                        Math.max(minimumOpacity, maximumOpacity),
                        0.0F
                );
            }
            if (renderMode != null) {
                renderMode.set(1.0F);
            }
            northStarBuffer.bind();
            northStarBuffer.drawWithShader(
                    CirrusConfig.STARS_ANGLED_ORBIT.get() ? fixedSkyModelViewMatrix : starModelViewMatrix,
                    projectionMatrix, shader
            );
        }
    }

    private static void setColorUniform(CirrusShader shader, String name, int color) {
        CirrusShaderUniforms.setUniform(
                shader,
                name,
                CirrusColors.red(color) / 255.0F,
                CirrusColors.green(color) / 255.0F,
                CirrusColors.blue(color) / 255.0F
        );
    }

    private void prepareStars() {
        if (starBuffer != null) {
        return;
        }

        Random random = new Random(STAR_SEED);
        BufferBuilder builder = Tesselator.getInstance().begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL
        );
        for (int index = 0; index < MAX_STAR_COUNT; index++) {
        float vertical = signedFloat(random);
        float azimuth = random.nextFloat() * FULL_ROTATION;
        float horizontal = Mth.sqrt(1.0F - vertical * vertical);
        Vector3f direction = new Vector3f(
                horizontal * Mth.cos(azimuth),
                vertical,
                horizontal * Mth.sin(azimuth)
        );
        Vector3f tangent = Math.abs(vertical) < 0.999F
                ? new Vector3f(-direction.z, 0.0F, direction.x).normalize()
                : new Vector3f(1.0F, 0.0F, 0.0F);
        Vector3f bitangent = new Vector3f(tangent).cross(direction);
        float rotation = random.nextFloat() * FULL_ROTATION;
        tangent.mul(Mth.cos(rotation)).add(bitangent.mul(Mth.sin(rotation))).normalize();

        float opacityRandom = random.nextFloat();
        float sizeRandom = random.nextFloat();
        float colorRandom = random.nextFloat();
        float twinklePhase = random.nextFloat();
        for (float[] corner : CORNERS) {
            builder.addVertex(
                            direction.x * CELESTIAL_RADIUS,
                            direction.y * CELESTIAL_RADIUS,
                            direction.z * CELESTIAL_RADIUS
                    )
                    .setUv(corner[0], corner[1])
                    .setColor(opacityRandom, sizeRandom, colorRandom, twinklePhase)
                    .setNormal(tangent.x, tangent.y, tangent.z);
        }
        }

        MeshData mesh = builder.buildOrThrow();
        starBuffer = new CirrusVertexBuffer();
        starBuffer.bind();
        starBuffer.upload(mesh);
        CirrusVertexBuffer.unbind();

        Random shootingRandom = new Random(SHOOTING_STAR_SEED);
        BufferBuilder shootingBuilder = Tesselator.getInstance().begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL
        );
        for (int index = 0; index < SHOOTING_STAR_CANDIDATE_COUNT; index++) {
        float vertical = 0.25F + shootingRandom.nextFloat() * 0.70F;
        float azimuth = shootingRandom.nextFloat() * FULL_ROTATION;
        float horizontal = Mth.sqrt(1.0F - vertical * vertical);
        Vector3f direction = new Vector3f(
                horizontal * Mth.cos(azimuth),
                vertical,
                horizontal * Mth.sin(azimuth)
        );
        Vector3f tangent = new Vector3f(-direction.z, 0.0F, direction.x).normalize();
        Vector3f bitangent = new Vector3f(tangent).cross(direction);
        float rotation = shootingRandom.nextFloat() * FULL_ROTATION;
        tangent.mul(Mth.cos(rotation)).add(bitangent.mul(Mth.sin(rotation))).normalize();

        float sizeRandom = shootingRandom.nextFloat();
        float speedRandom = shootingRandom.nextFloat();
        float colorRandom = shootingRandom.nextFloat();
        float candidateSlot = index / (float)(SHOOTING_STAR_CANDIDATE_COUNT - 1);
        for (int segment = 0; segment < SHOOTING_STAR_TRAIL_SEGMENTS; segment++) {
            float segmentStart = segment / (float)SHOOTING_STAR_TRAIL_SEGMENTS;
            float segmentEnd = (segment + 1) / (float)SHOOTING_STAR_TRAIL_SEGMENTS;
            for (float[] corner : CORNERS) {
                float alongTrail = corner[0] > 0.0F ? segmentEnd : segmentStart;
                shootingBuilder.addVertex(
                                direction.x * CELESTIAL_RADIUS,
                                direction.y * CELESTIAL_RADIUS,
                                direction.z * CELESTIAL_RADIUS
                        )
                        .setUv(alongTrail, corner[1])
                        .setColor(sizeRandom, speedRandom, colorRandom, candidateSlot)
                        .setNormal(tangent.x, tangent.y, tangent.z);
            }
        }
        }

        shootingStarBuffer = new CirrusVertexBuffer();
        shootingStarBuffer.bind();
        shootingStarBuffer.upload(shootingBuilder.buildOrThrow());
        CirrusVertexBuffer.unbind();

        Vector3f northDirection = new Vector3f(
            0.0F,
            NORTH_STAR_Y,
            NORTH_STAR_Z
        );
        BufferBuilder northBuilder = Tesselator.getInstance().begin(
            VertexFormat.Mode.QUADS,
            DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL
        );
        for (float[] corner : CORNERS) {
        northBuilder.addVertex(
                        northDirection.x * CELESTIAL_RADIUS,
                        northDirection.y * CELESTIAL_RADIUS,
                        northDirection.z * CELESTIAL_RADIUS
                )
                .setUv(corner[0], corner[1])
                .setColor(1.0F, 1.0F, 0.68F, 0.15F)
                .setNormal(1.0F, 0.0F, 0.0F);
        }

        northStarBuffer = new CirrusVertexBuffer();
        northStarBuffer.bind();
        northStarBuffer.upload(northBuilder.buildOrThrow());
        CirrusVertexBuffer.unbind();
    }

    @Override
    public void close() {
        if (starBuffer != null) {
        starBuffer.close();
        starBuffer = null;
        }
        if (northStarBuffer != null) {
        northStarBuffer.close();
        northStarBuffer = null;
        }
        if (shootingStarBuffer != null) {
        shootingStarBuffer.close();
        shootingStarBuffer = null;
        }
    }
}
