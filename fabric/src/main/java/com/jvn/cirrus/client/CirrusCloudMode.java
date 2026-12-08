package com.jvn.cirrus.client;

import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.config.CirrusConfig;
import net.minecraft.client.CloudStatus;

public final class CirrusCloudMode {
    private CirrusCloudMode() {
    }

    public static boolean isEnabled() {
        return CirrusConfig.CUSTOM_CLOUDS_ENABLED.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_CLOUDS_WITH_SHADER_PACK);
    }

    public static boolean isActive(CloudStatus cloudStatus) {
        return isEnabled()
                && (cloudStatus != CloudStatus.OFF
                || DistantHorizonsCompat.shouldPrioritizeCirrusClouds());
    }
}
