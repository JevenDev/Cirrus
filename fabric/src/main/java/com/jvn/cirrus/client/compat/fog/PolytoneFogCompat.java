package com.jvn.cirrus.client.compat.fog;

import com.jvn.cirrus.Cirrus;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.attribute.EnvironmentAttribute;
import net.minecraft.world.attribute.EnvironmentAttributeSystem;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.phys.Vec3;

public final class PolytoneFogCompat {
    private static final boolean LOADED = FabricLoader.getInstance().isModLoaded("polytone");
    private static final AtomicBoolean WARNING_LOGGED = new AtomicBoolean();
    private static final Field VANILLA_SYSTEMS = findVanillaSystems();
    private static final BiomeAccess BIOME_ACCESS = findBiomeAccess();

    private PolytoneFogCompat() {
    }

    public static boolean overridesFogColor(ClientLevel level, Vec3 position) {
        if (!LOADED) {
            return false;
        }
        try {
            if (BIOME_ACCESS != null && Boolean.TRUE.equals(BIOME_ACCESS.hasOverride().invoke(
                    BIOME_ACCESS.manager().get(null), EnvironmentAttributes.FOG_COLOR))) {
                return true;
            }
            if (VANILLA_SYSTEMS == null || !(VANILLA_SYSTEMS.get(null) instanceof Map<?, ?> systems)
                    || !(systems.get(level) instanceof EnvironmentAttributeSystem vanilla)
                    || vanilla == level.environmentAttributes()) {
                return false;
            }
            // Polytone keeps the old sampler when it installs its pack layers
            vanilla.invalidateTickCache();
            return !Objects.equals(
                    vanilla.getValue(EnvironmentAttributes.FOG_COLOR, position),
                    level.environmentAttributes().getValue(EnvironmentAttributes.FOG_COLOR, position)
            );
        } catch (ReflectiveOperationException | LinkageError exception) {
            if (WARNING_LOGGED.compareAndSet(false, true)) {
                Cirrus.LOGGER.warn("Could not read Polytone fog attributes", exception);
            }
            return false;
        }
    }

    private static Field findVanillaSystems() {
        if (!LOADED) {
            return null;
        }
        try {
            Field systems = Class.forName("net.mehvahdjukaar.polytone.common.attributes.EnvironmentAttributesSystemRebuilder",
                    false, PolytoneFogCompat.class.getClassLoader()).getDeclaredField("vanillaSystemByLevel");
            return systems.trySetAccessible() ? systems : null;
        } catch (ClassNotFoundException | NoSuchFieldException | LinkageError ignored) {
            return null;
        }
    }

    private static BiomeAccess findBiomeAccess() {
        if (!LOADED) {
            return null;
        }
        try {
            Field manager = Class.forName("net.mehvahdjukaar.polytone.Polytone",
                    false, PolytoneFogCompat.class.getClassLoader()).getField("BIOME_MODIFIERS");
            Method hasOverride = manager.getType().getMethod("doesAttributeNeedSpatialInterpolation", EnvironmentAttribute.class);
            return new BiomeAccess(manager, hasOverride);
        } catch (ClassNotFoundException | NoSuchFieldException | NoSuchMethodException | LinkageError ignored) {
            return null;
        }
    }

    private record BiomeAccess(Field manager, Method hasOverride) {
    }
}
