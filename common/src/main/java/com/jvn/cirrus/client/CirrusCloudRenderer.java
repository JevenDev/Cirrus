package com.jvn.cirrus.client;

import com.jvn.cirrus.Cirrus;
import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.client.compat.fog.FogModCompat;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.config.CirrusConfigSpec;
import com.jvn.cirrus.client.util.CirrusColors;
import com.jvn.cirrus.client.util.CirrusSunScissor;
import com.jvn.cirrus.client.util.CirrusCelestialRenderState;
import com.jvn.cirrus.client.util.CirrusEasing;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.shaders.FogShape;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import java.io.IOException;
import java.io.InputStream;
import java.util.IdentityHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

public final class CirrusCloudRenderer implements AutoCloseable {
    private static final float WORLD_SCALE = 12.0F;
    private static final int TILE_SIZE = 8;
    private static final int DISTANT_RING_SEGMENTS = 256;
    private static final float FANCY_CLOUD_THICKNESS = 4.0F;
    private static final float SURFACE_EPSILON = 9.765625E-4F;
    private static final float UV_SCALE = 1.0F / 256.0F;
    private static final float TWILIGHT_TRANSITION = (float)Math.toRadians(12.0);
    private static final ResourceLocation CLOUDS_LOCATION =
            ResourceLocation.withDefaultNamespace("textures/environment/clouds.png");
    private static final int RAIN_CLOUD_PATTERN_OFFSET_X = 83;
    private static final int RAIN_CLOUD_PATTERN_OFFSET_Z = 47;
    private static final int THUNDER_CLOUD_PATTERN_OFFSET_X = 157;
    private static final int THUNDER_CLOUD_PATTERN_OFFSET_Z = 109;
    private static final int UPPER_PATTERN_OFFSET_X = 37;
    private static final int UPPER_PATTERN_OFFSET_Z = 91;
    private static final int TOP_PATTERN_OFFSET_X = 113;
    private static final int TOP_PATTERN_OFFSET_Z = 173;
    private static final LayerDefinition LOWER_LAYER = new LayerDefinition(LayerKind.LOWER, 0, 0);
    private static final LayerDefinition UPPER_LAYER = new LayerDefinition(
            LayerKind.UPPER,
            UPPER_PATTERN_OFFSET_X,
            UPPER_PATTERN_OFFSET_Z
    );
    private static final LayerDefinition TOP_LAYER = new LayerDefinition(
            LayerKind.TOP,
            TOP_PATTERN_OFFSET_X,
            TOP_PATTERN_OFFSET_Z
    );

    private final LayerMesh lowerMesh = new LayerMesh();
    private final LayerMesh upperMesh = new LayerMesh();
    private final LayerMesh topMesh = new LayerMesh();
    private final LayerMesh[] layers = {lowerMesh, upperMesh, topMesh};
    private final IdentityHashMap<ShaderInstance, CloudUniforms> cloudUniforms = new IdentityHashMap<>();
    private ShaderInstance cachedMaskShader;
    private CloudMaskUniforms cachedMaskUniforms;
    private long cloudUniformFrame;
    private float timeOpacity = 1.0F;
    private boolean celestialLighting;
    private final Vector4f twilightBacklight = new Vector4f();
    private DynamicTexture shaderPackWeatherTexture;
    private int[] baseCloudPixels;
    private int cloudTextureWidth;
    private int cloudTextureHeight;
    private int cachedRainCoverage = -1;
    private int cachedThunderCoverage = -1;
    private boolean weatherTextureLoadAttempted;

    public boolean renderSunMask(
            MeshData sunMesh,
            ClientLevel level,
            Matrix4f frustumMatrix,
            Matrix4f projectionMatrix,
            float partialTick,
            int ticks,
            double cameraX,
            double cameraY,
            double cameraZ
    ) {
        float cloudHeight = CirrusCloudDimensions.cloudHeight(level);
        timeOpacity = CirrusCloudTimeFade.opacity(level, partialTick);
        if (Float.isNaN(cloudHeight) || timeOpacity <= 0.0F) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        CirrusSunScissor scissor = CirrusSunScissor.forMesh(
                sunMesh, RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix(),
                minecraft.getMainRenderTarget().viewWidth, minecraft.getMainRenderTarget().viewHeight
        );
        if (scissor == null) {
            return false;
        }

        int distanceChunks = DistantHorizonsCompat.cloudRenderDistanceChunks();
        double cameraSampleX = cameraX / WORLD_SCALE;
        double cameraSampleZ = cameraZ / WORLD_SCALE;
        double windSample = (ticks + partialTick) * 0.03 / WORLD_SCALE;
        float rainLevel = smoothWeatherLevel(level.getRainLevel(partialTick));
        float thunderLevel = smoothWeatherLevel(level.getThunderLevel(partialTick));
        ShaderInstance maskShader = CirrusShaders.cloudMask();
        CloudMaskUniforms maskUniforms = cloudMaskUniforms(maskShader);
        boolean useTextureOffset = supportsTextureOffset();
        maskUniforms.setWeather(
                rainLevel * CirrusConfig.RAIN_CLOUD_COVERAGE.get().floatValue(),
                thunderLevel * CirrusConfig.THUNDER_CLOUD_COVERAGE.get().floatValue()
        );
        prepareLayer(
                lowerMesh, LOWER_LAYER, level, distanceChunks,
                cameraSampleX, cameraSampleZ, windSample, false, useTextureOffset
        );
        boolean upperEnabled = CirrusConfig.UPPER_LAYER_ENABLED.get();
        boolean topEnabled = CirrusConfig.TOP_LAYER_ENABLED.get();
        if (upperEnabled) {
            prepareLayer(
                    upperMesh, UPPER_LAYER, level, distanceChunks,
                    cameraSampleX, cameraSampleZ, windSample, false, useTextureOffset
            );
        }
        if (topEnabled) {
            prepareLayer(
                    topMesh, TOP_LAYER, level, distanceChunks,
                    cameraSampleX, cameraSampleZ, windSample, false, useTextureOffset
            );
        }

        RenderSystem.enableScissor(scissor.x(), scissor.y(), scissor.width(), scissor.height());
        int oldTexture = RenderSystem.getShaderTexture(0);
        boolean completed = false;
        try {
            RenderSystem.enableDepthTest();
            RenderSystem.depthMask(true);
            RenderSystem.colorMask(false, false, false, false);
            RenderSystem.disableBlend();
            RenderSystem.disableCull();
            RenderSystem.setShaderTexture(0, CLOUDS_LOCATION);
            drawMaskLayer(lowerMesh, LOWER_LAYER, frustumMatrix, projectionMatrix,
                    maskShader, maskUniforms,
                    cloudHeight + CirrusConfig.LOWER_LAYER_HEIGHT_OFFSET.get() - cameraY + 0.33,
                    cameraSampleX, cameraSampleZ, windSample, rainLevel, thunderLevel, timeOpacity);
            if (upperEnabled) {
                drawMaskLayer(upperMesh, UPPER_LAYER, frustumMatrix, projectionMatrix,
                        maskShader, maskUniforms,
                        cloudHeight + CirrusConfig.LOWER_LAYER_HEIGHT_OFFSET.get()
                                + CirrusConfig.UPPER_LAYER_HEIGHT_OFFSET.get() - cameraY + 0.33,
                        cameraSampleX, cameraSampleZ, windSample, rainLevel, thunderLevel, timeOpacity);
            }
            if (topEnabled) {
                drawMaskLayer(topMesh, TOP_LAYER, frustumMatrix, projectionMatrix,
                        maskShader, maskUniforms,
                        cloudHeight + CirrusConfig.LOWER_LAYER_HEIGHT_OFFSET.get()
                                + CirrusConfig.UPPER_LAYER_HEIGHT_OFFSET.get()
                                + CirrusConfig.TOP_LAYER_HEIGHT_OFFSET.get() - cameraY + 0.33,
                        cameraSampleX, cameraSampleZ, windSample, rainLevel, thunderLevel, timeOpacity);
            }
            completed = true;
            return true;
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(0, oldTexture);
            RenderSystem.colorMask(true, true, true, true);
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.enableCull();
            if (!completed) {
                RenderSystem.disableScissor();
            }
        }
    }

    private static void drawMaskLayer(
            LayerMesh mesh,
            LayerDefinition definition,
            Matrix4f frustumMatrix,
            Matrix4f projectionMatrix,
            ShaderInstance shader,
            CloudMaskUniforms uniforms,
            double relativeHeight,
            double cameraSampleX,
            double cameraSampleZ,
            double windSample,
            float rainLevel,
            float thunderLevel,
            float timeOpacity
    ) {
        if (mesh.buffer == null) {
            return;
        }
        double sampleX = sampleX(definition, cameraSampleX, windSample);
        double sampleZ = sampleZ(definition, cameraSampleZ);
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(frustumMatrix);
        poseStack.scale(WORLD_SCALE, 1.0F, WORLD_SCALE);
        poseStack.translate(-(sampleX - mesh.cachedAnchorX), relativeHeight, -(sampleZ - mesh.cachedAnchorZ));
        mesh.buffer.bind();
        uniforms.setLayerOpacity(definition.opacity(rainLevel, thunderLevel) * timeOpacity);
        uniforms.setTextureOffset(mesh);
        mesh.buffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader);
    }

    private CloudMaskUniforms cloudMaskUniforms(ShaderInstance shader) {
        if (shader != cachedMaskShader) {
            cachedMaskShader = shader;
            cachedMaskUniforms = new CloudMaskUniforms(shader);
        }
        return cachedMaskUniforms;
    }

    public void render(
            ClientLevel level,
            PoseStack poseStack,
            Matrix4f frustumMatrix,
            Matrix4f projectionMatrix,
            float partialTick,
            int ticks,
            double cameraX,
            double cameraY,
            double cameraZ,
            boolean depthOnlyPass
    ) {
        float cloudHeight = CirrusCloudDimensions.cloudHeight(level);
        timeOpacity = CirrusCloudTimeFade.opacity(level, partialTick);
        if (Float.isNaN(cloudHeight) || timeOpacity <= 0.0F) {
            return;
        }

        int distanceChunks = DistantHorizonsCompat.cloudRenderDistanceChunks();
        double cameraSampleX = cameraX / WORLD_SCALE;
        double cameraSampleZ = cameraZ / WORLD_SCALE;
        double cloudTime = ticks + partialTick;
        double windSample = cloudTime * 0.03 / WORLD_SCALE;
        boolean shaderPackInUse = CirrusShaderPackCompat.isShaderPackInUse();
        celestialLighting = level.effects().skyType() == DimensionSpecialEffects.SkyType.NORMAL;
        float timeOfDay = level.getTimeOfDay(partialTick);
        Vector3f sunWorldDirection = CirrusCelestialRenderState.sunDirection(
                new Vector3f(),
                timeOfDay,
                CirrusSky.enabled(level) && CirrusConfig.SUN_ANGLED_ORBIT.get()
        );
        float sunWeight = celestialSunWeight(sunWorldDirection.y);
        updateTwilightBacklight(level, partialTick, sunWeight);
        Vector3f sunViewDirection = frustumMatrix
                .transformDirection(new Vector3f(sunWorldDirection))
                .normalize();
        Vector3f moonViewDirection = CirrusCelestialRenderState.moonDirection(
                new Vector3f(),
                timeOfDay,
                CirrusSky.enabled(level) && CirrusConfig.MOON_ANGLED_ORBIT.get()
        );
        frustumMatrix.transformDirection(moonViewDirection).normalize();
        float rainLevel = smoothWeatherLevel(level.getRainLevel(partialTick));
        float thunderLevel = smoothWeatherLevel(level.getThunderLevel(partialTick));
        CloudTexture cloudTexture = cloudTexture(shaderPackInUse, rainLevel, thunderLevel);
        LightningState lightning = lightningState(
                level,
                frustumMatrix,
                partialTick,
                ticks,
                cameraX,
                cameraY,
                cameraZ,
                distanceChunks * 16.0F
        );
        long uniformFrame = ++cloudUniformFrame;
        boolean useTextureOffset = !shaderPackInUse && supportsTextureOffset();

        prepareLayer(
                lowerMesh, LOWER_LAYER, level, distanceChunks,
                cameraSampleX, cameraSampleZ, windSample, shaderPackInUse, useTextureOffset
        );
        boolean upperEnabled = CirrusConfig.UPPER_LAYER_ENABLED.get();
        if (upperEnabled) {
            prepareLayer(
                    upperMesh, UPPER_LAYER, level, distanceChunks,
                    cameraSampleX, cameraSampleZ, windSample, shaderPackInUse, useTextureOffset
            );
        } else {
            upperMesh.invalidate();
        }
        boolean topEnabled = CirrusConfig.TOP_LAYER_ENABLED.get();
        if (topEnabled) {
            prepareLayer(
                    topMesh, TOP_LAYER, level, distanceChunks,
                    cameraSampleX, cameraSampleZ, windSample, shaderPackInUse, useTextureOffset
            );
        } else {
            topMesh.invalidate();
        }
        if (lowerMesh.buffer == null && upperMesh.buffer == null && topMesh.buffer == null) {
            return;
        }

        float oldFogStart = RenderSystem.getShaderFogStart();
        float oldFogEnd = RenderSystem.getShaderFogEnd();
        FogShape oldFogShape = RenderSystem.getShaderFogShape();
        float[] oldFogColor = RenderSystem.getShaderFogColor();
        int oldTexture = RenderSystem.getShaderTexture(0);
        float oldFogRed = oldFogColor[0];
        float oldFogGreen = oldFogColor[1];
        float oldFogBlue = oldFogColor[2];
        float[] oldShaderColor = RenderSystem.getShaderColor();
        float oldShaderRed = oldShaderColor[0];
        float oldShaderGreen = oldShaderColor[1];
        float oldShaderBlue = oldShaderColor[2];
        float oldShaderAlpha = oldShaderColor[3];
        float distanceBlocks = distanceChunks * 16.0F;
        float fadeLength = Math.max(32.0F, distanceBlocks * 0.15F);
        float whiteningBrightness = FogModCompat.cloudWhiteningBrightness(level);
        boolean whitenClouds = Float.isFinite(whiteningBrightness);
        Vec3 baseCloudColor = whitenClouds
                ? new Vec3(whiteningBrightness, whiteningBrightness, whiteningBrightness)
                : level.getCloudColor(partialTick);
        Vec3 cloudColor = CirrusCloudTint.color(level, partialTick, baseCloudColor);
        double lowerHeight = cloudHeight
                + CirrusConfig.LOWER_LAYER_HEIGHT_OFFSET.get()
                - cameraY
                + 0.33;
        double upperHeight = lowerHeight + CirrusConfig.UPPER_LAYER_HEIGHT_OFFSET.get();
        double topHeight = upperHeight + CirrusConfig.TOP_LAYER_HEIGHT_OFFSET.get();
        boolean translucentLayerOverlap = CirrusConfig.TRANSLUCENT_LAYER_OVERLAP.get();
        double lowerDistance = translucentLayerOverlap ? Math.abs(lowerHeight) : 3.0;
        double upperDistance = upperEnabled
                ? (translucentLayerOverlap ? Math.abs(upperHeight) : 2.0)
                : -1.0;
        double topDistance = topEnabled
                ? (translucentLayerOverlap ? Math.abs(topHeight) : 1.0)
                : -1.0;
        int enabledLayerCount = 1 + (upperEnabled ? 1 : 0) + (topEnabled ? 1 : 0);
        boolean preserveVanillaFog = hasVisibilityLimitingFog(level, cameraX, cameraZ);

        try {
            if (FogModCompat.controlsFogDistance() && preserveVanillaFog) {
                Minecraft minecraft = Minecraft.getInstance();
                // cloud and distant-horizon passes can enter with sky fog or disabled fog
                FogRenderer.setupFog(
                        minecraft.gameRenderer.getMainCamera(),
                        FogRenderer.FogMode.FOG_TERRAIN,
                        minecraft.gameRenderer.getRenderDistance(),
                        level.effects().isFoggyAt(Mth.floor(cameraX), Mth.floor(cameraZ))
                                || minecraft.gui.getBossOverlay().shouldCreateWorldFog(),
                        partialTick
                );
            }
            FogRenderer.levelFogColor();
            if (!preserveVanillaFog) {
                RenderSystem.setShaderFogStart(Math.max(0.0F, distanceBlocks - fadeLength));
                RenderSystem.setShaderFogEnd(distanceBlocks);
                RenderSystem.setShaderFogShape(FogShape.CYLINDER);
            }
            if (whitenClouds && !preserveVanillaFog) {
                RenderSystem.setShaderFogColor((float)cloudColor.x, (float)cloudColor.y, (float)cloudColor.z);
            }
            RenderSystem.setShaderColor((float)cloudColor.x, (float)cloudColor.y, (float)cloudColor.z, 1.0F);

            for (int layerIndex = 0; layerIndex < enabledLayerCount; layerIndex++) {
                LayerMesh mesh;
                LayerDefinition definition;
                double relativeHeight;
                if (lowerDistance >= upperDistance && lowerDistance >= topDistance) {
                    mesh = lowerMesh;
                    definition = LOWER_LAYER;
                    relativeHeight = lowerHeight;
                    lowerDistance = -1.0;
                } else if (upperDistance >= topDistance) {
                    mesh = upperMesh;
                    definition = UPPER_LAYER;
                    relativeHeight = upperHeight;
                    upperDistance = -1.0;
                } else {
                    mesh = topMesh;
                    definition = TOP_LAYER;
                    relativeHeight = topHeight;
                    topDistance = -1.0;
                }
                drawLayer(
                        mesh,
                        definition,
                        poseStack,
                        frustumMatrix,
                        projectionMatrix,
                        relativeHeight,
                        cameraSampleX,
                        cameraSampleZ,
                        windSample,
                        cloudColor,
                        sunWorldDirection,
                        sunWeight,
                        sunViewDirection,
                        moonViewDirection,
                        rainLevel,
                        thunderLevel,
                        lightning,
                        cloudTexture,
                        uniformFrame,
                        shaderPackInUse,
                        depthOnlyPass
                );
            }
        } finally {
            VertexBuffer.unbind();
            RenderSystem.setShaderTexture(0, oldTexture);
            RenderSystem.setShaderColor(oldShaderRed, oldShaderGreen, oldShaderBlue, oldShaderAlpha);
            RenderSystem.setShaderFogColor(oldFogRed, oldFogGreen, oldFogBlue);
            RenderSystem.setShaderFogStart(oldFogStart);
            RenderSystem.setShaderFogEnd(oldFogEnd);
            RenderSystem.setShaderFogShape(oldFogShape);
        }
    }

    private static boolean hasVisibilityLimitingFog(ClientLevel level, double cameraX, double cameraZ) {
        Minecraft minecraft = Minecraft.getInstance();
        Entity cameraEntity = minecraft.getCameraEntity();
        if (cameraEntity instanceof LivingEntity livingEntity
                && (livingEntity.hasEffect(MobEffects.BLINDNESS)
                        || livingEntity.hasEffect(MobEffects.DARKNESS))) {
            return true;
        }
        if (minecraft.gameRenderer.getMainCamera().getFluidInCamera() != FogType.NONE) {
            return true;
        }
        return level.effects().isFoggyAt(Mth.floor(cameraX), Mth.floor(cameraZ))
                || minecraft.gui.getBossOverlay().shouldCreateWorldFog();
    }

    private void prepareLayer(
            LayerMesh mesh,
            LayerDefinition definition,
            ClientLevel level,
            int distanceChunks,
            double cameraSampleX,
            double cameraSampleZ,
            double windSample,
            boolean shaderPackDistanceFade,
            boolean useTextureOffset
    ) {
        CirrusConfig.CloudStyle style = definition.style();
        int detailedRadiusChunks = CirrusConfig.DETAILED_CLOUD_RADIUS.get();
        double sampleX = sampleX(definition, cameraSampleX, windSample);
        double sampleZ = sampleZ(definition, cameraSampleZ);
        int anchorX = Mth.floor(sampleX / TILE_SIZE) * TILE_SIZE;
        int anchorZ = Mth.floor(sampleZ / TILE_SIZE) * TILE_SIZE;
        if (mesh.matches(level, distanceChunks, detailedRadiusChunks, style, shaderPackDistanceFade, useTextureOffset)
                && (useTextureOffset || mesh.cachedAnchorX == anchorX && mesh.cachedAnchorZ == anchorZ)) {
            mesh.cachedAnchorX = anchorX;
            mesh.cachedAnchorZ = anchorZ;
            return;
        }

        mesh.closeBuffer();
        if (useTextureOffset) {
            // the shader supplies each layer's anchor, so matching layers have identical vertices
            for (LayerMesh other : layers) {
                if (other.matches(level, distanceChunks, detailedRadiusChunks, style, shaderPackDistanceFade, true)) {
                    mesh.buffer = other.buffer;
                    break;
                }
            }
        }
        if (mesh.buffer == null) {
            // the sun mesh still owns the shared tesselator while its cloud mask is built
            try (ByteBufferBuilder sourceBuffer = new ByteBufferBuilder(262144)) {
                MeshData builtMesh = buildMesh(
                        sourceBuffer,
                        distanceChunks,
                        detailedRadiusChunks,
                        useTextureOffset ? 0 : anchorX,
                        useTextureOffset ? 0 : anchorZ,
                        style,
                        shaderPackDistanceFade
                );
                mesh.buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
                mesh.buffer.bind();
                mesh.buffer.upload(builtMesh);
                VertexBuffer.unbind();
            }
        }
        mesh.cachedLevel = level;
        mesh.cachedDistanceChunks = distanceChunks;
        mesh.cachedDetailedRadiusChunks = detailedRadiusChunks;
        mesh.cachedStyle = style;
        mesh.cachedShaderPackDistanceFade = shaderPackDistanceFade;
        mesh.cachedUseTextureOffset = useTextureOffset;
        mesh.cachedAnchorX = anchorX;
        mesh.cachedAnchorZ = anchorZ;
    }

    private void drawLayer(
            LayerMesh mesh,
            LayerDefinition definition,
            PoseStack poseStack,
            Matrix4f frustumMatrix,
            Matrix4f projectionMatrix,
            double relativeHeight,
            double cameraSampleX,
            double cameraSampleZ,
            double windSample,
            Vec3 cloudColor,
            Vector3f sunWorldDirection,
            float sunWeight,
            Vector3f sunViewDirection,
            Vector3f moonViewDirection,
            float rainLevel,
            float thunderLevel,
            LightningState lightning,
            CloudTexture cloudTexture,
            long uniformFrame,
            boolean shaderPackInUse,
            boolean depthOnlyPass
    ) {
        if (mesh.buffer == null) {
            return;
        }
        double sampleX = sampleX(definition, cameraSampleX, windSample);
        double sampleZ = sampleZ(definition, cameraSampleZ);
        poseStack.pushPose();
        try {
            RenderSystem.setShaderColor(
                    (float)cloudColor.x,
                    (float)cloudColor.y,
                    (float)cloudColor.z,
                    definition.opacity(rainLevel, thunderLevel) * (shaderPackInUse ? timeOpacity : 1.0F)
            );
            poseStack.mulPose(frustumMatrix);
            poseStack.scale(WORLD_SCALE, 1.0F, WORLD_SCALE);
            poseStack.translate(
                    -(sampleX - mesh.cachedAnchorX),
                    relativeHeight,
                    -(sampleZ - mesh.cachedAnchorZ)
            );

            mesh.buffer.bind();
            boolean renderingForDistantHorizons = DistantHorizonsCompat.isRenderingClouds();
            int framebuffer = renderingForDistantHorizons
                    ? GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) : 0;
            if (depthOnlyPass || definition.style() == CirrusConfig.CloudStyle.FANCY) {
                RenderType depthOnly = RenderType.cloudsDepthOnly();
                depthOnly.setupRenderState();
                if (depthOnlyPass) {
                    Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
                } else if (renderingForDistantHorizons) {
                    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
                }
                if (DistantHorizonsCompat.isRenderingWithReversedDepth()) {
                    RenderSystem.depthFunc(GL11.GL_GEQUAL);
                }
                try {
                    RenderSystem.setShaderTexture(0, cloudTexture.textureId());
                    ShaderInstance shader = cloudShader(shaderPackInUse);
                    setCloudEnvironment(
                            shader,
                            uniformFrame,
                            mesh,
                            sunWorldDirection,
                            sunWeight,
                            sunViewDirection,
                            moonViewDirection,
                            rainLevel,
                            thunderLevel,
                            lightning,
                            cloudTexture.weatherPrecomposed()
                    );
                    mesh.buffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader);
                } finally {
                    depthOnly.clearRenderState();
                }
            }
            if (depthOnlyPass) {
                return;
            }
            RenderType clouds = RenderType.clouds();
            clouds.setupRenderState();
            if (renderingForDistantHorizons) {
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, framebuffer);
            }
            if (DistantHorizonsCompat.isRenderingWithReversedDepth()) {
                RenderSystem.depthFunc(GL11.GL_GEQUAL);
            }
            try {
                RenderSystem.setShaderTexture(0, cloudTexture.textureId());
                ShaderInstance shader = cloudShader(shaderPackInUse);
                setCloudEnvironment(
                        shader,
                        uniformFrame,
                        mesh,
                        sunWorldDirection,
                        sunWeight,
                        sunViewDirection,
                        moonViewDirection,
                        rainLevel,
                        thunderLevel,
                        lightning,
                        cloudTexture.weatherPrecomposed()
                );
                mesh.buffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader);
            } finally {
                clouds.clearRenderState();
            }
            if (Minecraft.useShaderTransparency() && !renderingForDistantHorizons) {
                RenderType depthOnly = RenderType.cloudsDepthOnly();
                depthOnly.setupRenderState();
                try {
                    Minecraft.getInstance().getMainRenderTarget().bindWrite(false);
                    RenderSystem.setShaderTexture(0, cloudTexture.textureId());
                    ShaderInstance shader = cloudShader(shaderPackInUse);
                    setCloudEnvironment(
                            shader,
                            uniformFrame,
                            mesh,
                            sunWorldDirection,
                            sunWeight,
                            sunViewDirection,
                            moonViewDirection,
                            rainLevel,
                            thunderLevel,
                            lightning,
                            cloudTexture.weatherPrecomposed()
                    );
                    mesh.buffer.drawWithShader(poseStack.last().pose(), projectionMatrix, shader);
                } finally {
                    depthOnly.clearRenderState();
                }
            }
            VertexBuffer.unbind();
        } finally {
            VertexBuffer.unbind();
            poseStack.popPose();
        }
    }

    private CloudTexture cloudTexture(boolean shaderPackInUse, float rainLevel, float thunderLevel) {
        int originalTexture = Minecraft.getInstance()
                .getTextureManager()
                .getTexture(CLOUDS_LOCATION)
                .getId();
        if (!shaderPackInUse) {
            return new CloudTexture(originalTexture, false);
        }

        int rainCoverage = coverageLevel(
                rainLevel * CirrusConfig.RAIN_CLOUD_COVERAGE.get().floatValue()
        );
        int thunderCoverage = coverageLevel(
                thunderLevel * CirrusConfig.THUNDER_CLOUD_COVERAGE.get().floatValue()
        );
        if ((rainCoverage == 0 && thunderCoverage == 0)
                || !updateWeatherTexture(rainCoverage, thunderCoverage)) {
            return new CloudTexture(originalTexture, false);
        }
        return new CloudTexture(shaderPackWeatherTexture.getId(), true);
    }

    private boolean updateWeatherTexture(int rainCoverage, int thunderCoverage) {
        if (!loadWeatherTexture()) {
            return false;
        }
        if (rainCoverage == cachedRainCoverage && thunderCoverage == cachedThunderCoverage) {
            return true;
        }

        NativeImage output = shaderPackWeatherTexture.getPixels();
        if (output == null) {
            return false;
        }
        float rainWeight = rainCoverage / 255.0F;
        float thunderWeight = thunderCoverage / 255.0F;
        for (int y = 0; y < cloudTextureHeight; y++) {
            int rainY = Mth.positiveModulo(y + RAIN_CLOUD_PATTERN_OFFSET_Z, cloudTextureHeight);
            int thunderY = Mth.positiveModulo(y + THUNDER_CLOUD_PATTERN_OFFSET_Z, cloudTextureHeight);
            for (int x = 0; x < cloudTextureWidth; x++) {
                int base = baseCloudPixels[y * cloudTextureWidth + x];
                int rain = baseCloudPixels[
                        rainY * cloudTextureWidth
                                + Mth.positiveModulo(x + RAIN_CLOUD_PATTERN_OFFSET_X, cloudTextureWidth)
                ];
                int thunder = baseCloudPixels[
                        thunderY * cloudTextureWidth
                                + Mth.positiveModulo(x + THUNDER_CLOUD_PATTERN_OFFSET_X, cloudTextureWidth)
                ];
                output.setPixelRGBA(
                        x,
                        y,
                        composeWeatherPixel(base, rain, thunder, rainWeight, thunderWeight)
                );
            }
        }
        shaderPackWeatherTexture.upload();
        cachedRainCoverage = rainCoverage;
        cachedThunderCoverage = thunderCoverage;
        return true;
    }

    private boolean loadWeatherTexture() {
        if (weatherTextureLoadAttempted) {
            return shaderPackWeatherTexture != null;
        }
        weatherTextureLoadAttempted = true;
        Resource resource = Minecraft.getInstance()
                .getResourceManager()
                .getResource(CLOUDS_LOCATION)
                .orElse(null);
        if (resource == null) {
            return false;
        }

        try (InputStream input = resource.open(); NativeImage source = NativeImage.read(input)) {
            cloudTextureWidth = source.getWidth();
            cloudTextureHeight = source.getHeight();
            baseCloudPixels = new int[cloudTextureWidth * cloudTextureHeight];
            for (int y = 0; y < cloudTextureHeight; y++) {
                for (int x = 0; x < cloudTextureWidth; x++) {
                    baseCloudPixels[y * cloudTextureWidth + x] = source.getPixelRGBA(x, y);
                }
            }
            shaderPackWeatherTexture = new DynamicTexture(
                    new NativeImage(cloudTextureWidth, cloudTextureHeight, false)
            );
            shaderPackWeatherTexture.setFilter(false, false);
            return true;
        } catch (IOException exception) {
            Cirrus.LOGGER.warn("Could not prepare shader-pack weather cloud texture", exception);
            return false;
        }
    }

    private static int composeWeatherPixel(
            int base,
            int rain,
            int thunder,
            float rainWeight,
            float thunderWeight
    ) {
        float baseAlpha = alpha(base);
        float rainAlpha = alpha(rain) * rainWeight;
        float thunderAlpha = alpha(thunder) * thunderWeight;
        float supplementalAlpha = 1.0F - (1.0F - rainAlpha) * (1.0F - thunderAlpha);
        int dominantWeather = rainAlpha >= thunderAlpha ? rain : thunder;
        int color = supplementalAlpha > baseAlpha ? dominantWeather : base;
        int combinedAlpha = Math.round(
                (1.0F - (1.0F - baseAlpha) * (1.0F - supplementalAlpha)) * 255.0F
        );
        return color & 0x00FFFFFF | combinedAlpha << 24;
    }

    private static float alpha(int pixel) {
        return (pixel >>> 24 & 0xFF) / 255.0F;
    }

    private static int coverageLevel(float coverage) {
        return Mth.clamp(Math.round(coverage * 255.0F), 0, 255);
    }

    private static ShaderInstance cloudShader(boolean shaderPackInUse) {
        if (shaderPackInUse) {
            ShaderInstance pipelineShader = RenderSystem.getShader();
            if (pipelineShader != null) {
                return pipelineShader;
            }
        }
        return CirrusShaders.clouds();
    }

    private static double wrapSample(double sample) {
        return sample - Mth.floor(sample / 2048.0) * 2048.0;
    }

    private static double sampleX(LayerDefinition definition, double cameraSampleX, double windSample) {
        return wrapSample(cameraSampleX + windSample * definition.speed() + definition.patternOffsetX);
    }

    private static double sampleZ(LayerDefinition definition, double cameraSampleZ) {
        return wrapSample(cameraSampleZ + definition.patternOffsetZ);
    }

    private void updateTwilightBacklight(ClientLevel level, float partialTick, float sunWeight) {
        twilightBacklight.zero();
        boolean blendEnabled = CirrusConfig.STYLIZED_SKY_ENABLED.get()
                ? CirrusConfig.STYLIZED_SUN_BACKLIGHT.get() : CirrusConfig.SKY_SUN_BACKLIGHT.get();
        if (!celestialLighting || sunWeight <= 0.0F || sunWeight >= 1.0F
                || !blendEnabled || !CirrusConfig.SKY_GRADIENTS_ENABLED.get() || !CirrusSky.enabled(level)) {
            return;
        }

        CirrusSkyPalette.Sample sky = CirrusSkyPalette.sampleTwilight(level, partialTick);
        float horizonWeight = 4.0F * sunWeight * (1.0F - sunWeight);
        twilightBacklight.set(sky.horizonRed(), sky.horizonGreen(), sky.horizonBlue(),
                horizonWeight * sky.visibility(level, partialTick));
    }

    private static float celestialSunWeight(float sunHeight) {
        float transitionHeight = Mth.sin(TWILIGHT_TRANSITION);
        float blend = Mth.clamp(
                (sunHeight + transitionHeight) / (2.0F * transitionHeight),
                0.0F,
                1.0F
        );
        return CirrusEasing.smoothstep(blend);
    }

    private static float smoothWeatherLevel(float level) {
        return CirrusEasing.smoothstep(level);
    }

    private LightningState lightningState(
            ClientLevel level,
            Matrix4f frustumMatrix,
            float partialTick,
            int ticks,
            double cameraX,
            double cameraY,
            double cameraZ,
            float cloudRenderDistance
    ) {
        float intensity = CirrusConfig.HIDE_LIGHTNING_CLOUD_FLASHES.get()
                || Minecraft.getInstance().options.hideLightningFlash().get()
                ? 0.0F
                : Mth.clamp(level.getSkyFlashTime() - partialTick, 0.0F, 1.0F)
                        * CirrusConfig.LIGHTNING_CLOUD_FLASH_OPACITY.get().floatValue();
        Vector3f viewUp = frustumMatrix.transformDirection(new Vector3f(0.0F, 1.0F, 0.0F)).normalize();
        float radius = Mth.clamp(cloudRenderDistance * 0.70F, 320.0F, 768.0F);
        if (intensity <= 0.0F) {
            return new LightningState(0.0F, new Vector3f(), viewUp, radius);
        }

        LightningBolt nearestLightning = CirrusLightningLocator.nearestHorizontal(
                level, cameraX, cameraZ
        );
        if (nearestLightning == null) {
            return new LightningState(0.0F, new Vector3f(), viewUp, radius);
        }

        Vec3 visualOrigin = CirrusCloudAttachment.findVisualOrigin(nearestLightning, partialTick);
        Vector3f viewPosition = new Vector3f(
                (float)(nearestLightning.getX() + visualOrigin.x - cameraX),
                (float)(nearestLightning.getY() + visualOrigin.y - cameraY),
                (float)(nearestLightning.getZ() + visualOrigin.z - cameraZ)
        );
        frustumMatrix.transformPosition(viewPosition);
        return new LightningState(intensity, viewPosition, viewUp, radius);
    }

    private void setCloudEnvironment(
            ShaderInstance shader,
            long uniformFrame,
            LayerMesh mesh,
            Vector3f sunWorldDirection,
            float sunWeight,
            Vector3f sunViewDirection,
            Vector3f moonViewDirection,
            float rainLevel,
            float thunderLevel,
            LightningState lightning,
            boolean weatherPrecomposed
    ) {
        CloudUniforms uniforms = cloudUniforms(shader);
        if (uniforms.textureOffset != null) {
            mesh.setTextureOffset(uniforms.textureOffset);
        }
        if (uniforms.isPreparedFor(uniformFrame)) {
            return;
        }
        uniforms.upload(
                uniformFrame,
                sunWorldDirection.x,
                sunWorldDirection.z,
                sunWeight,
                twilightBacklight,
                sunViewDirection,
                moonViewDirection,
                rainLevel,
                thunderLevel,
                weatherPrecomposed
                        ? 0.0F : rainLevel * CirrusConfig.RAIN_CLOUD_COVERAGE.get().floatValue(),
                weatherPrecomposed
                        ? 0.0F : thunderLevel * CirrusConfig.THUNDER_CLOUD_COVERAGE.get().floatValue(),
                lightning,
                timeOpacity,
                celestialLighting
        );
    }

    private boolean supportsTextureOffset() {
        return cloudUniforms(CirrusShaders.clouds()).textureOffset != null
                && cloudMaskUniforms(CirrusShaders.cloudMask()).textureOffset != null;
    }

    private CloudUniforms cloudUniforms(ShaderInstance shader) {
        CloudUniforms uniforms = cloudUniforms.get(shader);
        if (uniforms == null) {
            uniforms = new CloudUniforms(shader);
            cloudUniforms.put(shader, uniforms);
        }
        return uniforms;
    }

    private MeshData buildMesh(
            ByteBufferBuilder sourceBuffer,
            int distanceChunks,
            int detailedRadiusChunks,
            int anchorX,
            int anchorZ,
            CirrusConfig.CloudStyle style,
            boolean shaderPackDistanceFade
    ) {
        BufferBuilder bufferBuilder = new BufferBuilder(
                sourceBuffer,
                VertexFormat.Mode.QUADS,
                DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL
        );
        float radius = distanceChunks * 16.0F / WORLD_SCALE;
        CloudMeshBuilder builder = new CloudMeshBuilder(bufferBuilder, radius, shaderPackDistanceFade);
        float detailedRadius = Math.min(radius, detailedRadiusChunks * 16.0F / WORLD_SCALE);
        int tileRadius = Mth.ceil(detailedRadius / TILE_SIZE) + 1;
        float inclusionRadius = detailedRadius + TILE_SIZE * 0.7072F;
        float inclusionRadiusSquared = inclusionRadius * inclusionRadius;

        for (int tileX = -tileRadius; tileX <= tileRadius; tileX++) {
            for (int tileZ = -tileRadius; tileZ <= tileRadius; tileZ++) {
                float centerX = (tileX + 0.5F) * TILE_SIZE;
                float centerZ = (tileZ + 0.5F) * TILE_SIZE;
                if (centerX * centerX + centerZ * centerZ > inclusionRadiusSquared) {
                    continue;
                }
                float x = tileX * TILE_SIZE;
                float z = tileZ * TILE_SIZE;
                if (style == CirrusConfig.CloudStyle.FANCY) {
                    addFancyTile(builder, tileX, tileZ, x, z, anchorX, anchorZ);
                } else {
                    addFastTile(builder, x, z, anchorX, anchorZ);
                }
            }
        }
        if (radius > detailedRadius) {
            addDistantCloudRing(builder, detailedRadius, radius, style, anchorX, anchorZ);
        }
        return bufferBuilder.buildOrThrow();
    }

    private static void addDistantCloudRing(
            CloudMeshBuilder builder,
            float innerRadius,
            float outerRadius,
            CirrusConfig.CloudStyle style,
            int anchorX,
            int anchorZ
    ) {
        float surfaceHeight = style == CirrusConfig.CloudStyle.FANCY
                ? FANCY_CLOUD_THICKNESS - SURFACE_EPSILON * 2.0F
                : -SURFACE_EPSILON;
        float innerX0 = innerRadius;
        float innerZ0 = 0.0F;
        float outerX0 = outerRadius;
        float outerZ0 = 0.0F;
        for (int segment = 1; segment <= DISTANT_RING_SEGMENTS; segment++) {
            float angle = (float)(Math.PI * 2.0 * segment / DISTANT_RING_SEGMENTS);
            float cosine = Mth.cos(angle);
            float sine = Mth.sin(angle);
            float innerX1 = cosine * innerRadius;
            float innerZ1 = sine * innerRadius;
            float outerX1 = cosine * outerRadius;
            float outerZ1 = sine * outerRadius;

            vertex(builder, innerX0, surfaceHeight, innerZ0,
                    innerX0, innerZ0, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
            vertex(builder, innerX1, surfaceHeight, innerZ1,
                    innerX1, innerZ1, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
            vertex(builder, outerX1, surfaceHeight, outerZ1,
                    outerX1, outerZ1, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
            vertex(builder, outerX0, surfaceHeight, outerZ0,
                    outerX0, outerZ0, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);

            innerX0 = innerX1;
            innerZ0 = innerZ1;
            outerX0 = outerX1;
            outerZ0 = outerZ1;
        }
    }

    private static void addFastTile(
            CloudMeshBuilder builder,
            float x,
            float z,
            int anchorX,
            int anchorZ
    ) {
        float x1 = x + TILE_SIZE;
        float z1 = z + TILE_SIZE;
        vertex(builder, x, 0.0F, z, x, z, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(builder, x, 0.0F, z1, x, z1, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(builder, x1, 0.0F, z1, x1, z1, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(builder, x1, 0.0F, z, x1, z, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
    }

    private static void addFancyTile(
            CloudMeshBuilder builder,
            int tileX,
            int tileZ,
            float x,
            float z,
            int anchorX,
            int anchorZ
    ) {
        float x1 = x + TILE_SIZE;
        float z1 = z + TILE_SIZE;
        float top = FANCY_CLOUD_THICKNESS - SURFACE_EPSILON;

        vertex(builder, x, 0.0F, z1, x, z1, anchorX, anchorZ, 1.0F, 0.0F, -1.0F, 0.0F);
        vertex(builder, x1, 0.0F, z1, x1, z1, anchorX, anchorZ, 1.0F, 0.0F, -1.0F, 0.0F);
        vertex(builder, x1, 0.0F, z, x1, z, anchorX, anchorZ, 1.0F, 0.0F, -1.0F, 0.0F);
        vertex(builder, x, 0.0F, z, x, z, anchorX, anchorZ, 1.0F, 0.0F, -1.0F, 0.0F);

        vertex(builder, x, top, z1, x, z1, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(builder, x1, top, z1, x1, z1, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(builder, x1, top, z, x1, z, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);
        vertex(builder, x, top, z, x, z, anchorX, anchorZ, 1.0F, 0.0F, 1.0F, 0.0F);

        if (tileX >= 0) {
            for (int cell = 0; cell < TILE_SIZE; cell++) {
                float sideX = x + cell;
                float sampleX = x + cell + 0.5F;
                vertex(
                        builder, sideX, 0.0F, z1, sampleX, z1, anchorX, anchorZ,
                        0.90F, -1.0F, 0.0F, 0.0F
                );
                vertex(
                        builder, sideX, FANCY_CLOUD_THICKNESS, z1, sampleX, z1, anchorX, anchorZ,
                        0.90F, -1.0F, 0.0F, 0.0F
                );
                vertex(
                        builder, sideX, FANCY_CLOUD_THICKNESS, z, sampleX, z, anchorX, anchorZ,
                        0.90F, -1.0F, 0.0F, 0.0F
                );
                vertex(
                        builder, sideX, 0.0F, z, sampleX, z, anchorX, anchorZ,
                        0.90F, -1.0F, 0.0F, 0.0F
                );
            }
        }
        if (tileX <= 1) {
            for (int cell = 0; cell < TILE_SIZE; cell++) {
                float sideX = x + cell + 1.0F - SURFACE_EPSILON;
                float sampleX = x + cell + 0.5F;
                vertex(
                        builder, sideX, 0.0F, z1, sampleX, z1, anchorX, anchorZ,
                        0.90F, 1.0F, 0.0F, 0.0F
                );
                vertex(
                        builder, sideX, FANCY_CLOUD_THICKNESS, z1, sampleX, z1, anchorX, anchorZ,
                        0.90F, 1.0F, 0.0F, 0.0F
                );
                vertex(
                        builder, sideX, FANCY_CLOUD_THICKNESS, z, sampleX, z, anchorX, anchorZ,
                        0.90F, 1.0F, 0.0F, 0.0F
                );
                vertex(
                        builder, sideX, 0.0F, z, sampleX, z, anchorX, anchorZ,
                        0.90F, 1.0F, 0.0F, 0.0F
                );
            }
        }
        if (tileZ >= 0) {
            for (int cell = 0; cell < TILE_SIZE; cell++) {
                float sideZ = z + cell;
                float sampleZ = z + cell + 0.5F;
                vertex(
                        builder, x, FANCY_CLOUD_THICKNESS, sideZ, x, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, -1.0F
                );
                vertex(
                        builder, x1, FANCY_CLOUD_THICKNESS, sideZ, x1, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, -1.0F
                );
                vertex(
                        builder, x1, 0.0F, sideZ, x1, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, -1.0F
                );
                vertex(
                        builder, x, 0.0F, sideZ, x, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, -1.0F
                );
            }
        }
        if (tileZ <= 1) {
            for (int cell = 0; cell < TILE_SIZE; cell++) {
                float sideZ = z + cell + 1.0F - SURFACE_EPSILON;
                float sampleZ = z + cell + 0.5F;
                vertex(
                        builder, x, FANCY_CLOUD_THICKNESS, sideZ, x, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, 1.0F
                );
                vertex(
                        builder, x1, FANCY_CLOUD_THICKNESS, sideZ, x1, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, 1.0F
                );
                vertex(
                        builder, x1, 0.0F, sideZ, x1, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, 1.0F
                );
                vertex(
                        builder, x, 0.0F, sideZ, x, sampleZ, anchorX, anchorZ,
                        0.80F, 0.0F, 0.0F, 1.0F
                );
            }
        }
    }

    private static void vertex(
            CloudMeshBuilder builder,
            float x,
            float y,
            float z,
            float sampleX,
            float sampleZ,
            int anchorX,
            int anchorZ,
            float shade,
            float normalX,
            float normalY,
            float normalZ
    ) {
        builder.buffer.addVertex(x, y, z)
                .setUv((sampleX + anchorX) * UV_SCALE, (sampleZ + anchorZ) * UV_SCALE)
                .setColor(shade, shade, shade, builder.alpha(x, z))
                .setNormal(normalX, normalY, normalZ);
    }

    public void invalidate() {
        lowerMesh.invalidate();
        upperMesh.invalidate();
        topMesh.invalidate();
        cloudUniforms.clear();
        cachedMaskShader = null;
        cachedMaskUniforms = null;
        if (shaderPackWeatherTexture != null) {
            shaderPackWeatherTexture.close();
            shaderPackWeatherTexture = null;
        }
        baseCloudPixels = null;
        cloudTextureWidth = 0;
        cloudTextureHeight = 0;
        cachedRainCoverage = -1;
        cachedThunderCoverage = -1;
        weatherTextureLoadAttempted = false;
    }

    @Override
    public void close() {
        invalidate();
    }

    private record LayerDefinition(LayerKind kind, int patternOffsetX, int patternOffsetZ) {
        private double speed() {
            return switch (kind) {
                case LOWER -> CirrusConfig.LOWER_LAYER_SPEED.get();
                case UPPER -> CirrusConfig.UPPER_LAYER_SPEED.get();
                case TOP -> CirrusConfig.TOP_LAYER_SPEED.get();
            };
        }

        private CirrusConfig.CloudStyle style() {
            return switch (kind) {
                case LOWER -> CirrusConfig.LOWER_LAYER_STYLE.get();
                case UPPER -> CirrusConfig.UPPER_LAYER_STYLE.get();
                case TOP -> CirrusConfig.TOP_LAYER_STYLE.get();
            };
        }

        private float opacity(float rainLevel, float thunderLevel) {
            float baseOpacity = switch (kind) {
                case LOWER -> CirrusConfig.LOWER_LAYER_OPACITY.get().floatValue();
                case UPPER -> CirrusConfig.UPPER_LAYER_OPACITY.get().floatValue();
                case TOP -> CirrusConfig.TOP_LAYER_OPACITY.get().floatValue();
            };
            float rainBoost = switch (kind) {
                case LOWER -> 0.22F;
                case UPPER -> 0.16F;
                case TOP -> 0.12F;
            };
            float thunderBoost = switch (kind) {
                case LOWER -> 0.10F;
                case UPPER -> 0.08F;
                case TOP -> 0.06F;
            };
            return Mth.clamp(baseOpacity + rainLevel * rainBoost + thunderLevel * thunderBoost, 0.0F, 1.0F);
        }
    }

    private record CloudTexture(int textureId, boolean weatherPrecomposed) {
    }

    private enum LayerKind {
        LOWER,
        UPPER,
        TOP
    }

    private static final class CloudMeshBuilder {
        private final BufferBuilder buffer;
        private final float fadeStart;
        private final float fadeEnd;

        private CloudMeshBuilder(BufferBuilder buffer, float radius, boolean distanceFade) {
            this.buffer = buffer;
            this.fadeEnd = distanceFade ? radius : 0.0F;
            this.fadeStart = distanceFade
                    ? radius - Math.max(32.0F / WORLD_SCALE, radius * 0.15F)
                    : 0.0F;
        }

        private float alpha(float x, float z) {
            if (fadeEnd <= fadeStart) {
                return 1.0F;
            }
            float distance = (float)Math.sqrt(x * x + z * z);
            return Mth.clamp((fadeEnd - distance) / (fadeEnd - fadeStart), 0.0F, 1.0F);
        }
    }

    private static final class CloudMaskUniforms {
        private final Uniform rainCloudCoverage;
        private final Uniform thunderCloudCoverage;
        private final Uniform layerOpacity;
        private final Uniform textureOffset;

        private CloudMaskUniforms(ShaderInstance shader) {
            rainCloudCoverage = shader.getUniform("CirrusRainCloudCoverage");
            thunderCloudCoverage = shader.getUniform("CirrusThunderCloudCoverage");
            layerOpacity = shader.getUniform("CirrusLayerOpacity");
            textureOffset = shader.getUniform("CirrusTextureOffset");
        }

        private void setWeather(float rainCoverage, float thunderCoverage) {
            set(rainCloudCoverage, rainCoverage);
            set(thunderCloudCoverage, thunderCoverage);
        }

        private void setTextureOffset(LayerMesh mesh) {
            if (textureOffset != null) {
                mesh.setTextureOffset(textureOffset);
            }
        }

        private void setLayerOpacity(float opacity) {
            set(layerOpacity, opacity);
        }

        private static void set(Uniform uniform, float value) {
            if (uniform != null) {
                uniform.set(value);
            }
        }
    }

    private static final class CloudUniforms {
        private final Uniform textureOffset;
        private final Uniform enabled;
        private final Uniform timeOpacity;
        private final Uniform lightDirection;
        private final Uniform sunWeight;
        private final Uniform timeTintEnabled;
        private final Uniform lightViewDirection;
        private final Uniform moonViewDirection;
        private final Uniform sunBacklightColor;
        private final Uniform twilightBacklightColor;
        private final Uniform moonBacklightColor;
        private final Uniform rainLevel;
        private final Uniform thunderLevel;
        private final Uniform rainCloudCoverage;
        private final Uniform thunderCloudCoverage;
        private final Uniform lightningFlash;
        private final Uniform lightningViewPosition;
        private final Uniform worldUpViewDirection;
        private final Uniform lightningRadius;
        private long lastFrame = Long.MIN_VALUE;

        private CloudUniforms(ShaderInstance shader) {
            textureOffset = shader.getUniform("CirrusTextureOffset");
            enabled = shader.getUniform("CirrusEnabled");
            timeOpacity = shader.getUniform("CirrusTimeOpacity");
            lightDirection = shader.getUniform("CirrusLightDirection");
            sunWeight = shader.getUniform("CirrusSunWeight");
            timeTintEnabled = shader.getUniform("CirrusTimeTintEnabled");
            lightViewDirection = shader.getUniform("CirrusLightViewDirection");
            moonViewDirection = shader.getUniform("CirrusMoonViewDirection");
            sunBacklightColor = shader.getUniform("CirrusSunBacklightColor");
            twilightBacklightColor = shader.getUniform("CirrusTwilightBacklightColor");
            moonBacklightColor = shader.getUniform("CirrusMoonBacklightColor");
            rainLevel = shader.getUniform("CirrusRainLevel");
            thunderLevel = shader.getUniform("CirrusThunderLevel");
            rainCloudCoverage = shader.getUniform("CirrusRainCloudCoverage");
            thunderCloudCoverage = shader.getUniform("CirrusThunderCloudCoverage");
            lightningFlash = shader.getUniform("CirrusLightningFlash");
            lightningViewPosition = shader.getUniform("CirrusLightningViewPosition");
            worldUpViewDirection = shader.getUniform("CirrusWorldUpViewDirection");
            lightningRadius = shader.getUniform("CirrusLightningRadius");
        }

        private boolean isPreparedFor(long frame) {
            return lastFrame == frame;
        }

        private void upload(
                long frame,
                float lightDirectionX,
                float lightDirectionZ,
                float currentSunWeight,
                Vector4f currentTwilightBacklight,
                Vector3f currentLightViewDirection,
                Vector3f currentMoonViewDirection,
                float currentRainLevel,
                float currentThunderLevel,
                float currentRainCloudCoverage,
                float currentThunderCloudCoverage,
                LightningState lightning,
                float currentTimeOpacity,
                boolean hasCelestialLighting
        ) {
            if (lastFrame == frame) {
                return;
            }
            lastFrame = frame;
            set(enabled, hasCelestialLighting ? 1.0F : 0.0F);
            set(timeOpacity, currentTimeOpacity);
            if (lightDirection == null) {
                return;
            }
            lightDirection.set(lightDirectionX, lightDirectionZ);
            set(sunWeight, currentSunWeight);
            set(timeTintEnabled, CirrusConfig.CLOUD_TIME_TINT_ENABLED.get() ? 1.0F : 0.0F);
            set(lightViewDirection, currentLightViewDirection);
            set(moonViewDirection, currentMoonViewDirection);
            if (twilightBacklightColor != null) {
                twilightBacklightColor.set(currentTwilightBacklight);
            }
            setBacklightColor(sunBacklightColor, CirrusConfig.SUN_CLOUD_BACKLIGHT_COLOR);
            setBacklightColor(moonBacklightColor, CirrusConfig.MOON_CLOUD_BACKLIGHT_COLOR);
            set(rainLevel, currentRainLevel);
            set(thunderLevel, currentThunderLevel);
            set(rainCloudCoverage, currentRainCloudCoverage);
            set(thunderCloudCoverage, currentThunderCloudCoverage);
            set(lightningFlash, lightning.intensity());
            set(lightningViewPosition, lightning.viewPosition());
            set(worldUpViewDirection, lightning.viewUp());
            set(lightningRadius, lightning.radius());
        }

        private static void set(Uniform uniform, float value) {
            if (uniform != null) {
                uniform.set(value);
            }
        }

        private static void setBacklightColor(Uniform uniform, CirrusConfigSpec.IntValue setting) {
            if (uniform != null) {
                int color = setting.get();
                uniform.set(
                        CirrusColors.red(color) / 255.0F,
                        CirrusColors.green(color) / 255.0F,
                        CirrusColors.blue(color) / 255.0F,
                        color == setting.getDefault() ? 0.0F : 1.0F
                );
            }
        }

        private static void set(Uniform uniform, Vector3f value) {
            if (uniform != null) {
                uniform.set(value.x, value.y, value.z);
            }
        }
    }

    private record LightningState(float intensity, Vector3f viewPosition, Vector3f viewUp, float radius) {
    }

    private final class LayerMesh {
        private VertexBuffer buffer;
        private ClientLevel cachedLevel;
        private int cachedDistanceChunks = -1;
        private int cachedDetailedRadiusChunks = -1;
        private CirrusConfig.CloudStyle cachedStyle;
        private boolean cachedShaderPackDistanceFade;
        private boolean cachedUseTextureOffset;
        private int cachedAnchorX = Integer.MIN_VALUE;
        private int cachedAnchorZ = Integer.MIN_VALUE;

        private boolean matches(ClientLevel level, int distance, int detail, CirrusConfig.CloudStyle style,
                                boolean distanceFade, boolean textureOffset) {
            return buffer != null && cachedLevel == level && cachedDistanceChunks == distance
                    && cachedDetailedRadiusChunks == detail && cachedStyle == style
                    && cachedShaderPackDistanceFade == distanceFade && cachedUseTextureOffset == textureOffset;
        }

        private void setTextureOffset(Uniform uniform) {
            uniform.set(
                    cachedUseTextureOffset ? cachedAnchorX * UV_SCALE : 0.0F,
                    cachedUseTextureOffset ? cachedAnchorZ * UV_SCALE : 0.0F
            );
        }

        private void invalidate() {
            closeBuffer();
            cachedLevel = null;
            cachedDistanceChunks = -1;
            cachedDetailedRadiusChunks = -1;
            cachedStyle = null;
            cachedShaderPackDistanceFade = false;
            cachedUseTextureOffset = false;
            cachedAnchorX = Integer.MIN_VALUE;
            cachedAnchorZ = Integer.MIN_VALUE;
        }

        private void closeBuffer() {
            VertexBuffer released = buffer;
            if (released == null) return;
            buffer = null;
            for (LayerMesh other : layers) {
                if (other.buffer == released) return;
            }
            released.close();
        }
    }
}
