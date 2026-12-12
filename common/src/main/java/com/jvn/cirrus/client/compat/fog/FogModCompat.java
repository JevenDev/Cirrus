package com.jvn.cirrus.client.compat.fog;

import dev.architectury.platform.Platform;
import net.minecraft.client.multiplayer.ClientLevel;

public final class FogModCompat {
    private static final boolean BETTER_FOG_LOADED = Platform.isModLoaded("betterfog");
    private static final boolean IMB11_FOG_LOADED = Platform.isModLoaded("fog");
    private static final boolean EXTERNAL_FOG_DISTANCE =
            BETTER_FOG_LOADED || IMB11_FOG_LOADED || Platform.isModLoaded("simplefog");

    private static boolean packFogColor;

    private FogModCompat() {
    }

    public static void beginFogColor() {
        packFogColor = false;
    }

    public static void markPackFogColor() {
        packFogColor = true;
    }

    public static boolean hasPackFogColor() {
        return packFogColor;
    }

    public static boolean controlsFogDistance() {
        return EXTERNAL_FOG_DISTANCE;
    }

    public static float cloudWhiteningBrightness(ClientLevel level) {
        return IMB11_FOG_LOADED ? Imb11FogCompat.cloudWhiteningBrightness(level) : Float.NaN;
    }
}
