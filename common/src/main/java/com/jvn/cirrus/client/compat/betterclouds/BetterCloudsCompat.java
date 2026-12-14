package com.jvn.cirrus.client.compat.betterclouds;

import com.jvn.cirrus.Cirrus;
import dev.architectury.platform.Platform;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.material.FogType;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

public final class BetterCloudsCompat {
    private static final Access ACCESS = Platform.isModLoaded("betterclouds") ? findAccess() : null;
    private static boolean failed;

    private BetterCloudsCompat() {
    }

    public static boolean rendersClouds(ClientLevel level) {
        if (ACCESS == null || failed) {
            return false;
        }

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.gameRenderer.getMainCamera().getFluidInCamera() != FogType.NONE
                || !ACCESS.getRenderer().getDeclaringClass().isInstance(minecraft.levelRenderer)) {
            return false;
        }

        try {
            if (!(boolean) ACCESS.isEnabled().invoke(null)) {
                return false;
            }
            Object config = ACCESS.getConfig().invoke(null);
            if (!(ACCESS.enabledDimensions().get(config) instanceof List<?> dimensions)
                    || level.dimensionTypeRegistration().unwrapKey().filter(dimensions::contains).isEmpty()) {
                return false;
            }
            Object renderer = ACCESS.getRenderer().invoke(minecraft.levelRenderer);
            return renderer != null
                    && !(boolean) ACCESS.failedToLoadCritical().invoke(ACCESS.resources().invoke(renderer))
                    && !(boolean) ACCESS.arsCloudsRendering().invoke(null);
        } catch (ReflectiveOperationException | LinkageError exception) {
            failed = true;
            Cirrus.LOGGER.warn("Could not check whether Better Clouds is rendering", exception);
            return false;
        }
    }

    private static Access findAccess() {
        try {
            Class<?> betterClouds = Class.forName("com.qendolin.betterclouds.BetterClouds");
            Class<?> rendererAccess = Class.forName("com.qendolin.betterclouds.duck.WorldRendererDuck");
            Class<?> arsCompat = Class.forName("com.qendolin.betterclouds.compat.ArsNouveauCompat");
            Method getConfig = betterClouds.getMethod("getConfig");
            Method getRenderer = rendererAccess.getMethod("betterclouds$getRenderer");
            Method resources = getRenderer.getReturnType().getMethod("resources");
            return new Access(
                    betterClouds.getMethod("isEnabled"),
                    getConfig,
                    getConfig.getReturnType().getField("enabledDimensions"),
                    getRenderer,
                    resources,
                    resources.getReturnType().getMethod("failedToLoadCritical"),
                    arsCompat.getMethod("isSkyTextureCloudsRendering")
            );
        } catch (ReflectiveOperationException | LinkageError exception) {
            Cirrus.LOGGER.warn("Could not find the Better Clouds renderer", exception);
            return null;
        }
    }

    private record Access(
            Method isEnabled,
            Method getConfig,
            Field enabledDimensions,
            Method getRenderer,
            Method resources,
            Method failedToLoadCritical,
            Method arsCloudsRendering
    ) {
    }
}
