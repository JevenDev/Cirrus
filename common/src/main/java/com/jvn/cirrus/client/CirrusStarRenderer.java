package com.jvn.cirrus.client;

import static com.jvn.cirrus.client.util.CirrusRandom.signedFloat;

import com.jvn.cirrus.Cirrus;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.client.util.CirrusCelestialTransform;
import com.jvn.cirrus.client.util.CirrusColors;
import com.jvn.cirrus.client.util.CirrusShaderUniforms;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.SingleThreadedRandomSource;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryUtil;

public final class CirrusStarRenderer implements AutoCloseable {
    public static final int MAX_STAR_COUNT = 8000;
    private static final int SHOOTING_STAR_CANDIDATE_COUNT = 32;
    private static final int SHOOTING_STAR_TRAIL_SEGMENTS = 12;
    private static final float CELESTIAL_RADIUS = 100.0F;
    private static final long STAR_SEED = 10842L;
    private static final long SHOOTING_STAR_SEED = 734287L;
    private static final ResourceLocation NORTH_STAR_TEXTURE =
            Cirrus.texture("environment/north_star.png");
    private static final float FULL_ROTATION = (float)(Math.PI * 2.0);
    private static final float[][] CORNERS = {
            {1.0F, -1.0F},
            {1.0F, 1.0F},
            {-1.0F, 1.0F},
            {-1.0F, -1.0F}
    };

    private VertexBuffer starBuffer;
    private VertexBuffer northStarBuffer;
    private VertexBuffer shootingStarBuffer;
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
        float visibility = level.getStarBrightness(partialTick)
                * (1.0F - level.getRainLevel(partialTick));
        if (visibility <= 0.0F) {
            return;
        }

        float shootingFrequency = CirrusConfig.SHOOTING_STAR_FREQUENCY.get().floatValue();
        boolean renderShootingStars = shootingStarsEnabled() && shootingFrequency > 0.0F
                && CirrusConfig.SHOOTING_STAR_OPACITY.get() > 0.0;
        if (!renderStarField && !renderShootingStars) return;
        ShaderInstance shader = CirrusShaders.stars();
        float seconds = (ticks + partialTick) / 20.0F;
        if (renderShootingStars) {
            renderShootingStars = prepareShootingEvent(shader, seconds, shootingFrequency);
        }
        if (renderStarField) prepareStarField();
        else if (!renderShootingStars) return;
        float minimumOpacity = CirrusConfig.STAR_MIN_OPACITY.get().floatValue();
        float maximumOpacity = CirrusConfig.STAR_MAX_OPACITY.get().floatValue();
        float minimumSize = CirrusConfig.STAR_MIN_SIZE.get().floatValue();
        float maximumSize = CirrusConfig.STAR_MAX_SIZE.get().floatValue();
        float twinkleStrength = CirrusConfig.STAR_TWINKLE_STRENGTH.get().floatValue();

        Uniform appearance = shader.getUniform("CirrusStarAppearance");
        if (appearance != null) {
            appearance.set(
                    CirrusConfig.STAR_DENSITY.get() / (float)MAX_STAR_COUNT,
                    Math.min(minimumOpacity, maximumOpacity),
                    Math.max(minimumOpacity, maximumOpacity),
                    twinkleStrength
            );
        }

        Uniform animation = shader.getUniform("CirrusStarAnimation");
        if (animation != null) {
            animation.set(
                    Math.min(minimumSize, maximumSize),
                    Math.max(minimumSize, maximumSize),
                    (ticks + partialTick) / 20.0F,
                    CirrusConfig.STAR_TWINKLE_SPEED.get().floatValue()
            );
        }

        Uniform atmosphere = shader.getUniform("CirrusStarAtmosphere");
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

        Uniform renderMode = shader.getUniform("CirrusStarRenderMode");
        if (renderMode != null) {
            renderMode.set(0.0F);
        }

        float[] previousColor = RenderSystem.getShaderColor();
        int previousTexture = RenderSystem.getShaderTexture(0);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, NORTH_STAR_TEXTURE);
        try {
            boolean angledOrbit = CirrusConfig.STARS_ANGLED_ORBIT.get();
            if (renderStarField) {
                CirrusCelestialTransform.skyModelView(
                        starModelViewMatrix,
                        fixedSkyModelViewMatrix,
                        level.getTimeOfDay(partialTick),
                        angledOrbit
                );
                starBuffer.bind();
                starBuffer.drawWithShader(starModelViewMatrix, projectionMatrix, shader);
            }

            if (renderShootingStars) {
                if (renderMode != null) {
                    renderMode.set(2.0F);
                }
                prepareShootingStars();
                shootingStarBuffer.bind();
                shootingStarBuffer.drawWithShader(fixedSkyModelViewMatrix, projectionMatrix, shader);
            }

            // Polaris is world-fixed instead of following the rotating
            // celestial matrix. Keep it bright, large, and gently twinkling.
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
                        angledOrbit ? fixedSkyModelViewMatrix : starModelViewMatrix,
                        projectionMatrix,
                        shader
                );
            }
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(0, previousTexture);
            RenderSystem.setShaderColor(
                    previousColor[0],
                    previousColor[1],
                    previousColor[2],
                    previousColor[3]
            );
        }
    }

    private static void setColorUniform(ShaderInstance shader, String name, int color) {
        CirrusShaderUniforms.setUniform(
                shader,
                name,
                CirrusColors.red(color) / 255.0F,
                CirrusColors.green(color) / 255.0F,
                CirrusColors.blue(color) / 255.0F
        );
    }

    private boolean prepareShootingEvent(ShaderInstance shader, float seconds, float shootingFrequency) {
        float speedA = CirrusConfig.SHOOTING_STAR_MIN_SPEED.get().floatValue();
        float speedB = CirrusConfig.SHOOTING_STAR_MAX_SPEED.get().floatValue();
        float minSpeed = Math.min(speedA, speedB);
        float maxSpeed = Math.max(speedA, speedB);
        Uniform event = shader.getUniform("CirrusShootingEvent");
        if (event != null) {
            float interval = 60.0F / Math.max(shootingFrequency, 0.001F);
            float cursor = seconds / interval + 0.61803398875F;
            float index = (float)Math.floor(cursor);
            float elapsed = (cursor - index) * interval;
            // even the slowest candidate has burned out by this point
            if (elapsed >= 1.25F / minSpeed) return false;
            event.set(index, elapsed, 1.0F);
        }
        float shootingMinimumSize = CirrusConfig.SHOOTING_STAR_MIN_SIZE.get().floatValue();
        float shootingMaximumSize = CirrusConfig.SHOOTING_STAR_MAX_SIZE.get().floatValue();
        Uniform shootingAppearance = shader.getUniform("CirrusShootingStarAppearance");
        if (shootingAppearance != null) {
            shootingAppearance.set(
                    1.0F,
                    Math.min(shootingMinimumSize, shootingMaximumSize),
                    Math.max(shootingMinimumSize, shootingMaximumSize),
                    CirrusConfig.SHOOTING_STAR_OPACITY.get().floatValue()
            );
        }

        Uniform shootingAnimation = shader.getUniform("CirrusShootingStarAnimation");
        if (shootingAnimation != null) {
            shootingAnimation.set(
                    seconds,
                    shootingFrequency,
                    minSpeed,
                    maxSpeed
            );
        }

        Uniform shootingDynamics = shader.getUniform("CirrusShootingStarDynamics");
        if (shootingDynamics != null) {
            shootingDynamics.set(
                    CirrusConfig.SHOOTING_STAR_SPEED_VARIATION.get().floatValue(),
                    0.0F
            );
        }

        Uniform shootingVisual = shader.getUniform("CirrusShootingStarVisual");
        if (shootingVisual != null) {
            shootingVisual.set(
                    CirrusConfig.SHOOTING_STAR_TRAIL_LENGTH.get().floatValue(),
                    CirrusConfig.SHOOTING_STAR_BLOOM.get().floatValue(),
                    CirrusConfig.SHOOTING_STAR_COLOR_VARIATION.get().floatValue(),
                    CirrusConfig.SHOOTING_STAR_PIXELATED_TRAIL.get() ? 1.0F : 0.0F
            );
        }

        return true;
    }

    private void prepareStarField() {
        if (starBuffer != null) {
            return;
        }

        VertexFormat format = DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL;
        int vertexCount = MAX_STAR_COUNT * CORNERS.length;
        int byteCount = vertexCount * format.getVertexSize();
        try (var storage = new ByteBufferBuilder(byteCount)) {
            // one reservation keeps the write pointer valid for the entire field
            writeStarField(storage.reserve(byteCount), format);
            var mode = VertexFormat.Mode.QUADS;
            var mesh = new MeshData(storage.build(), new MeshData.DrawState(format, vertexCount,
                    mode.indexCount(vertexCount), mode, VertexFormat.IndexType.least(vertexCount)));
            starBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
            starBuffer.bind();
            starBuffer.upload(mesh);
            VertexBuffer.unbind();
        }

        Vector3f northDirection = new Vector3f(
                0.0F,
                CirrusCelestialTransform.polarAxisY(),
                CirrusCelestialTransform.polarAxisZ()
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

        northStarBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        northStarBuffer.bind();
        northStarBuffer.upload(northBuilder.buildOrThrow());
        VertexBuffer.unbind();
    }

    private static void writeStarField(long vertex, VertexFormat format) {
        int positionOffset = format.getOffset(VertexFormatElement.POSITION);
        int uvOffset = format.getOffset(VertexFormatElement.UV0);
        int colorOffset = format.getOffset(VertexFormatElement.COLOR);
        int normalOffset = format.getOffset(VertexFormatElement.NORMAL);
        int stride = format.getVertexSize();
        var random = new SingleThreadedRandomSource(STAR_SEED);
        Vector3f direction = new Vector3f();
        Vector3f tangent = new Vector3f();
        Vector3f bitangent = new Vector3f();
        for (int index = 0; index < MAX_STAR_COUNT; index++) {
            float vertical = signedFloat(random);
            float azimuth = random.nextFloat() * FULL_ROTATION;
            float horizontal = Mth.sqrt(1.0F - vertical * vertical);
            direction.set(horizontal * Mth.cos(azimuth), vertical, horizontal * Mth.sin(azimuth));
            if (Math.abs(vertical) < 0.999F) {
                tangent.set(-direction.z, 0.0F, direction.x).normalize();
            } else {
                tangent.set(1.0F, 0.0F, 0.0F);
            }
            bitangent.set(tangent).cross(direction);
            float rotation = random.nextFloat() * FULL_ROTATION;
            tangent.mul(Mth.cos(rotation)).add(bitangent.mul(Mth.sin(rotation))).normalize();

            byte opacity = (byte)(random.nextFloat() * 255.0F);
            byte size = (byte)(random.nextFloat() * 255.0F);
            byte color = (byte)(random.nextFloat() * 255.0F);
            byte phase = (byte)(random.nextFloat() * 255.0F);
            byte normalX = packNormal(tangent.x);
            byte normalY = packNormal(tangent.y);
            byte normalZ = packNormal(tangent.z);
            direction.mul(CELESTIAL_RADIUS);
            for (float[] corner : CORNERS) {
                MemoryUtil.memPutFloat(vertex + positionOffset, direction.x);
                MemoryUtil.memPutFloat(vertex + positionOffset + Float.BYTES, direction.y);
                MemoryUtil.memPutFloat(vertex + positionOffset + 2 * Float.BYTES, direction.z);
                MemoryUtil.memPutFloat(vertex + uvOffset, corner[0]);
                MemoryUtil.memPutFloat(vertex + uvOffset + Float.BYTES, corner[1]);
                MemoryUtil.memPutByte(vertex + colorOffset, opacity);
                MemoryUtil.memPutByte(vertex + colorOffset + 1, size);
                MemoryUtil.memPutByte(vertex + colorOffset + 2, color);
                MemoryUtil.memPutByte(vertex + colorOffset + 3, phase);
                MemoryUtil.memPutByte(vertex + normalOffset, normalX);
                MemoryUtil.memPutByte(vertex + normalOffset + 1, normalY);
                MemoryUtil.memPutByte(vertex + normalOffset + 2, normalZ);
                vertex += stride;
            }
        }
    }

    private static byte packNormal(float component) {
        return (byte)(Mth.clamp(component, -1.0F, 1.0F) * 127.0F);
    }

    private void prepareShootingStars() {
        if (shootingStarBuffer != null) return;
        var shootingRandom = new SingleThreadedRandomSource(SHOOTING_STAR_SEED);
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

        shootingStarBuffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        shootingStarBuffer.bind();
        shootingStarBuffer.upload(shootingBuilder.buildOrThrow());
        VertexBuffer.unbind();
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
