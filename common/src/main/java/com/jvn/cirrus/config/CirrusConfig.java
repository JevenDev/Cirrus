package com.jvn.cirrus.config;

import com.jvn.cirrus.config.CirrusConfigSpec;

public final class CirrusConfig {
    public static final DoubleSetting CLOUD_TIME_FADE_SETTING = new DoubleSetting(0.0, 0.0, 1.0, 0.05);
    public static final IntSetting CLOUD_RENDER_DISTANCE_SETTING = new IntSetting(64, 2, 128, 1);
    public static final IntSetting DETAILED_CLOUD_RADIUS_SETTING = new IntSetting(64, 2, 128, 1);
    public static final DoubleSetting RAIN_CLOUD_COVERAGE_SETTING = new DoubleSetting(0.55, 0.0, 1.0, 0.05);
    public static final DoubleSetting THUNDER_CLOUD_COVERAGE_SETTING = new DoubleSetting(0.75, 0.0, 1.0, 0.05);
    public static final DoubleSetting LIGHTNING_BOLT_INTENSITY_SETTING =
            new DoubleSetting(1.0, 0.25, 2.0, 0.05);
    public static final DoubleSetting LIGHTNING_CLOUD_FLASH_OPACITY_SETTING =
            new DoubleSetting(0.75, 0.0, 1.0, 0.05);
    public static final DoubleSetting LOWER_LAYER_HEIGHT_SETTING = new DoubleSetting(0.0, -128.0, 128.0, 1.0);
    public static final DoubleSetting LOWER_LAYER_SPEED_SETTING = new DoubleSetting(2.0, 0.0, 4.0, 0.05);
    public static final DoubleSetting LOWER_LAYER_OPACITY_SETTING = new DoubleSetting(0.25, 0.05, 1.0, 0.05);
    public static final DoubleSetting UPPER_LAYER_HEIGHT_SETTING = new DoubleSetting(64.0, 16.0, 256.0, 1.0);
    public static final DoubleSetting UPPER_LAYER_SPEED_SETTING = new DoubleSetting(1.0, 0.0, 4.0, 0.05);
    public static final DoubleSetting UPPER_LAYER_OPACITY_SETTING = new DoubleSetting(0.50, 0.05, 1.0, 0.05);
    public static final DoubleSetting TOP_LAYER_HEIGHT_SETTING = new DoubleSetting(64.0, 16.0, 256.0, 1.0);
    public static final DoubleSetting TOP_LAYER_SPEED_SETTING = new DoubleSetting(0.50, 0.0, 4.0, 0.05);
    public static final DoubleSetting TOP_LAYER_OPACITY_SETTING = new DoubleSetting(0.15, 0.05, 1.0, 0.05);
    public static final DoubleSetting TIME_TRANSITION_SPEED_SETTING = new DoubleSetting(1.0, 0.25, 4.0, 0.05);
    public static final IntSetting STAR_DENSITY_SETTING = new IntSetting(2000, 250, 8000, 250);
    public static final DoubleSetting STAR_MIN_OPACITY_SETTING = new DoubleSetting(0.25, 0.0, 1.0, 0.05);
    public static final DoubleSetting STAR_MAX_OPACITY_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting STAR_MIN_SIZE_SETTING = new DoubleSetting(0.55, 0.25, 4.0, 0.05);
    public static final DoubleSetting STAR_MAX_SIZE_SETTING = new DoubleSetting(2.0, 0.25, 4.0, 0.05);
    public static final DoubleSetting STAR_TWINKLE_STRENGTH_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting STAR_TWINKLE_SPEED_SETTING = new DoubleSetting(1.0, 0.0, 3.0, 0.05);
    public static final DoubleSetting STAR_COLOR_VARIATION_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_FREQUENCY_SETTING = new DoubleSetting(1.0, 0.0, 12.0, 0.25);
    public static final DoubleSetting SHOOTING_STAR_OPACITY_SETTING = new DoubleSetting(0.85, 0.0, 1.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_MIN_SIZE_SETTING = new DoubleSetting(0.75, 0.25, 4.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_MAX_SIZE_SETTING = new DoubleSetting(1.5, 0.25, 4.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_MIN_SPEED_SETTING = new DoubleSetting(0.80, 0.25, 3.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_MAX_SPEED_SETTING = new DoubleSetting(1.80, 0.25, 3.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_SPEED_VARIATION_SETTING = new DoubleSetting(0.65, 0.0, 1.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_TRAIL_LENGTH_SETTING = new DoubleSetting(3.0, 0.25, 3.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_BLOOM_SETTING = new DoubleSetting(2.0, 0.0, 2.0, 0.05);
    public static final DoubleSetting SHOOTING_STAR_COLOR_VARIATION_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting SKY_GRADIENT_OPACITY_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting FOG_HORIZON_TINT_STRENGTH_SETTING = new DoubleSetting(0.6, 0.0, 1.0, 0.01);
    public static final DoubleSetting SKY_GRADIENT_TRANSITION_TICKS_SETTING =
            new DoubleSetting(1800.0, 0.0, 2400.0, 100.0);
    public static final DoubleSetting SKY_GRADIENT_HEIGHT_SETTING = new DoubleSetting(0.90, 0.15, 0.90, 0.05);
    public static final DoubleSetting MORNING_GRADIENT_STRENGTH_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting DAY_GRADIENT_STRENGTH_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting EVENING_GRADIENT_STRENGTH_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting NIGHT_GRADIENT_STRENGTH_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting MILKY_WAY_OPACITY_SETTING = new DoubleSetting(0.65, 0.0, 1.0, 0.05);
    public static final IntSetting MILKY_WAY_PIXELATION_RESOLUTION_SETTING = new IntSetting(320, 32, 640, 16);
    public static final IntSetting AURORA_PIXELATION_RESOLUTION_SETTING = new IntSetting(320, 32, 640, 16);
    public static final IntSetting END_SKY_PIXELATION_RESOLUTION_SETTING = new IntSetting(480, 32, 640, 16);
    public static final DoubleSetting AURORA_OPACITY_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting AURORA_ANIMATION_SPEED_SETTING = new DoubleSetting(5.0, 0.0, 5.0, 0.05);
    public static final DoubleSetting AURORA_MOVEMENT_SETTING = new DoubleSetting(2.0, 0.0, 2.0, 0.05);
    public static final DoubleSetting AURORA_RIBBON_WIDTH_SETTING = new DoubleSetting(1.0, 0.5, 2.0, 0.05);
    public static final DoubleSetting AURORA_HEIGHT_SETTING = new DoubleSetting(-10.0, -20.0, 30.0, 1.0);
    public static final DoubleSetting AURORA_NIGHTLY_VARIATION_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting END_SKY_INTENSITY_SETTING = new DoubleSetting(1.0, 0.0, 2.0, 0.05);
    public static final DoubleSetting END_SKY_ANIMATION_SPEED_SETTING = new DoubleSetting(1.0, 0.0, 3.0, 0.05);
    public static final DoubleSetting END_SKY_MORPH_SPEED_SETTING = new DoubleSetting(3.0, 0.0, 3.0, 0.05);
    public static final DoubleSetting END_SKY_VOID_COVERAGE_SETTING = new DoubleSetting(2.0, 0.0, 2.0, 0.05);
    public static final DoubleSetting END_SKY_VOID_DARKNESS_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);
    public static final DoubleSetting END_SKY_LIGHTNING_FREQUENCY_SETTING = new DoubleSetting(3.0, 0.0, 3.0, 0.05);
    public static final DoubleSetting END_SKY_LIGHTNING_INTENSITY_SETTING = new DoubleSetting(2.0, 0.0, 2.0, 0.05);
    public static final DoubleSetting END_SKY_SURGE_FREQUENCY_SETTING = new DoubleSetting(3.0, 0.0, 3.0, 0.05);
    public static final DoubleSetting END_SKY_SURGE_STRENGTH_SETTING = new DoubleSetting(1.0, 0.0, 1.0, 0.05);

    public static final CirrusConfigSpec.DoubleValue DAY_CLOUD_FADE;
    public static final CirrusConfigSpec.BooleanValue DAY_CLOUD_FADE_TRANSITION_ONLY;
    public static final CirrusConfigSpec.DoubleValue NOON_CLOUD_FADE;
    public static final CirrusConfigSpec.BooleanValue NOON_CLOUD_FADE_TRANSITION_ONLY;
    public static final CirrusConfigSpec.DoubleValue EVENING_CLOUD_FADE;
    public static final CirrusConfigSpec.BooleanValue EVENING_CLOUD_FADE_TRANSITION_ONLY;
    public static final CirrusConfigSpec.DoubleValue NIGHT_CLOUD_FADE;
    public static final CirrusConfigSpec.BooleanValue NIGHT_CLOUD_FADE_TRANSITION_ONLY;
    public static final CirrusConfigSpec.DimensionMapValue CLOUD_DIMENSIONS;
    public static final CirrusConfigSpec.DimensionMapValue SKY_DIMENSIONS;
    public static final CirrusConfigSpec.DimensionTintMapValue CLOUD_DIMENSION_TINTS;
    public static final CirrusConfigSpec.BooleanValue CLOUD_TIME_TINT_ENABLED;
    public static final CirrusConfigSpec.IntValue SUN_CLOUD_BACKLIGHT_COLOR;
    public static final CirrusConfigSpec.IntValue MOON_CLOUD_BACKLIGHT_COLOR;
    public static final CirrusConfigSpec.IntValue DAY_CLOUD_TINT;
    public static final CirrusConfigSpec.IntValue NOON_CLOUD_TINT;
    public static final CirrusConfigSpec.IntValue EVENING_CLOUD_TINT;
    public static final CirrusConfigSpec.IntValue NIGHT_CLOUD_TINT;
    public static final CirrusConfigSpec.BooleanValue CUSTOM_CLOUDS_ENABLED;
    public static final CirrusConfigSpec.BooleanValue SHADER_PACK_WARNINGS_ENABLED;
    public static final CirrusConfigSpec.BooleanValue VANILLA_CLOUD_WARNING_ENABLED;
    public static final CirrusConfigSpec.BooleanValue DISABLE_ALL_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_CLOUDS_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_SKY_GRADIENTS_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_HORIZON_FOG_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_SUN_ORBIT_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_MOON_ORBIT_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_STARS_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_SHOOTING_STARS_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_MILKY_WAY_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_AURORA_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_LIGHTNING_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_END_SKY_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_END_VEIL_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISABLE_TIME_TRANSITIONS_WITH_SHADER_PACK;
    public static final CirrusConfigSpec.BooleanValue DISTANT_HORIZONS_COMPATIBILITY;
    public static final CirrusConfigSpec.BooleanValue SYNC_CLOUD_DISTANCE_WITH_DISTANT_HORIZONS;
    public static final CirrusConfigSpec.BooleanValue TRANSLUCENT_LAYER_OVERLAP;
    public static final CirrusConfigSpec.IntValue CLOUD_RENDER_DISTANCE;
    public static final CirrusConfigSpec.IntValue DETAILED_CLOUD_RADIUS;
    public static final CirrusConfigSpec.DoubleValue RAIN_CLOUD_COVERAGE;
    public static final CirrusConfigSpec.DoubleValue THUNDER_CLOUD_COVERAGE;
    public static final CirrusConfigSpec.BooleanValue CUSTOM_LIGHTNING_ENABLED;
    public static final CirrusConfigSpec.DoubleValue LIGHTNING_BOLT_INTENSITY;
    public static final CirrusConfigSpec.BooleanValue HIDE_LIGHTNING_CLOUD_FLASHES;
    public static final CirrusConfigSpec.DoubleValue LIGHTNING_CLOUD_FLASH_OPACITY;
    public static final CirrusConfigSpec.EnumValue<CloudStyle> LOWER_LAYER_STYLE;
    public static final CirrusConfigSpec.DoubleValue LOWER_LAYER_HEIGHT_OFFSET;
    public static final CirrusConfigSpec.DoubleValue LOWER_LAYER_SPEED;
    public static final CirrusConfigSpec.DoubleValue LOWER_LAYER_OPACITY;
    public static final CirrusConfigSpec.BooleanValue UPPER_LAYER_ENABLED;
    public static final CirrusConfigSpec.EnumValue<CloudStyle> UPPER_LAYER_STYLE;
    public static final CirrusConfigSpec.DoubleValue UPPER_LAYER_HEIGHT_OFFSET;
    public static final CirrusConfigSpec.DoubleValue UPPER_LAYER_SPEED;
    public static final CirrusConfigSpec.DoubleValue UPPER_LAYER_OPACITY;
    public static final CirrusConfigSpec.BooleanValue TOP_LAYER_ENABLED;
    public static final CirrusConfigSpec.EnumValue<CloudStyle> TOP_LAYER_STYLE;
    public static final CirrusConfigSpec.DoubleValue TOP_LAYER_HEIGHT_OFFSET;
    public static final CirrusConfigSpec.DoubleValue TOP_LAYER_SPEED;
    public static final CirrusConfigSpec.DoubleValue TOP_LAYER_OPACITY;
    public static final CirrusConfigSpec.BooleanValue SMOOTH_TIME_TRANSITIONS;
    public static final CirrusConfigSpec.DoubleValue TIME_TRANSITION_SPEED;
    public static final CirrusConfigSpec.BooleanValue SUN_ANGLED_ORBIT;
    public static final CirrusConfigSpec.BooleanValue MOON_ANGLED_ORBIT;
    public static final CirrusConfigSpec.BooleanValue STARS_ANGLED_ORBIT;
    public static final CirrusConfigSpec.BooleanValue MILKY_WAY_ANGLED_ORBIT;
    public static final CirrusConfigSpec.BooleanValue CUSTOM_STARS_ENABLED;
    public static final CirrusConfigSpec.IntValue STAR_DENSITY;
    public static final CirrusConfigSpec.DoubleValue STAR_MIN_OPACITY;
    public static final CirrusConfigSpec.DoubleValue STAR_MAX_OPACITY;
    public static final CirrusConfigSpec.DoubleValue STAR_MIN_SIZE;
    public static final CirrusConfigSpec.DoubleValue STAR_MAX_SIZE;
    public static final CirrusConfigSpec.DoubleValue STAR_TWINKLE_STRENGTH;
    public static final CirrusConfigSpec.DoubleValue STAR_TWINKLE_SPEED;
    public static final CirrusConfigSpec.BooleanValue STAR_CUSTOM_COLORS;
    public static final CirrusConfigSpec.IntValue STAR_BASE_COLOR;
    public static final CirrusConfigSpec.IntValue STAR_WARM_COLOR;
    public static final CirrusConfigSpec.IntValue STAR_COOL_COLOR;
    public static final CirrusConfigSpec.DoubleValue STAR_COLOR_VARIATION;
    public static final CirrusConfigSpec.BooleanValue SHOOTING_STARS_ENABLED;
    public static final CirrusConfigSpec.BooleanValue SHOOTING_STAR_PIXELATED_TRAIL;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_FREQUENCY;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_OPACITY;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_MIN_SIZE;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_MAX_SIZE;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_MIN_SPEED;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_MAX_SPEED;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_SPEED_VARIATION;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_TRAIL_LENGTH;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_BLOOM;
    public static final CirrusConfigSpec.DoubleValue SHOOTING_STAR_COLOR_VARIATION;
    public static final CirrusConfigSpec.BooleanValue SKY_GRADIENTS_ENABLED;
    public static final CirrusConfigSpec.BooleanValue SKY_SUN_BACKLIGHT;
    public static final CirrusConfigSpec.BooleanValue FOG_USES_HORIZON_COLOR;
    public static final CirrusConfigSpec.DoubleValue FOG_HORIZON_TINT_STRENGTH;
    public static final CirrusConfigSpec.DoubleValue SKY_GRADIENT_OPACITY;
    public static final CirrusConfigSpec.DoubleValue SKY_GRADIENT_TRANSITION_TICKS;
    public static final CirrusConfigSpec.DoubleValue SKY_GRADIENT_HEIGHT;
    public static final CirrusConfigSpec.IntValue MORNING_HORIZON_COLOR;
    public static final CirrusConfigSpec.IntValue MORNING_ZENITH_COLOR;
    public static final CirrusConfigSpec.DoubleValue MORNING_GRADIENT_STRENGTH;
    public static final CirrusConfigSpec.IntValue DAY_HORIZON_COLOR;
    public static final CirrusConfigSpec.IntValue DAY_ZENITH_COLOR;
    public static final CirrusConfigSpec.DoubleValue DAY_GRADIENT_STRENGTH;
    public static final CirrusConfigSpec.IntValue EVENING_HORIZON_COLOR;
    public static final CirrusConfigSpec.IntValue EVENING_ZENITH_COLOR;
    public static final CirrusConfigSpec.DoubleValue EVENING_GRADIENT_STRENGTH;
    public static final CirrusConfigSpec.IntValue NIGHT_HORIZON_COLOR;
    public static final CirrusConfigSpec.IntValue NIGHT_ZENITH_COLOR;
    public static final CirrusConfigSpec.DoubleValue NIGHT_GRADIENT_STRENGTH;
    public static final CirrusConfigSpec.BooleanValue STYLIZED_SKY_ENABLED;
    public static final CirrusConfigSpec.BooleanValue STYLIZED_HORIZON_FOG;
    public static final CirrusConfigSpec.BooleanValue STYLIZED_SUN_BACKLIGHT;
    public static final StylizedPhase STYLIZED_MORNING;
    public static final StylizedPhase STYLIZED_DAY;
    public static final StylizedPhase STYLIZED_EVENING;
    public static final StylizedPhase STYLIZED_NIGHT;
    public static final CirrusConfigSpec.BooleanValue MILKY_WAY_ENABLED;
    public static final CirrusConfigSpec.BooleanValue MILKY_WAY_PIXELATION_ENABLED;
    public static final CirrusConfigSpec.IntValue MILKY_WAY_PIXELATION_RESOLUTION;
    public static final CirrusConfigSpec.DoubleValue MILKY_WAY_OPACITY;
    public static final CirrusConfigSpec.BooleanValue AURORA_ENABLED;
    public static final CirrusConfigSpec.BooleanValue AURORA_PIXELATION_ENABLED;
    public static final CirrusConfigSpec.IntValue AURORA_PIXELATION_RESOLUTION;
    public static final CirrusConfigSpec.BooleanValue AURORA_COLD_BIOMES_ONLY;
    public static final CirrusConfigSpec.BooleanValue AURORA_UNLISTED_BIOMES;
    public static final CirrusConfigSpec.BiomeMapValue AURORA_BIOMES;
    public static final CirrusConfigSpec.DoubleValue AURORA_OPACITY;
    public static final CirrusConfigSpec.BooleanValue AURORA_CUSTOM_COLORS;
    public static final CirrusConfigSpec.IntValue AURORA_LOWER_COLOR;
    public static final CirrusConfigSpec.IntValue AURORA_MIDDLE_COLOR;
    public static final CirrusConfigSpec.IntValue AURORA_UPPER_COLOR;
    public static final CirrusConfigSpec.DoubleValue AURORA_ANIMATION_SPEED;
    public static final CirrusConfigSpec.DoubleValue AURORA_MOVEMENT;
    public static final CirrusConfigSpec.DoubleValue AURORA_RIBBON_WIDTH;
    public static final CirrusConfigSpec.DoubleValue AURORA_HEIGHT_DEGREES;
    public static final CirrusConfigSpec.DoubleValue AURORA_NIGHTLY_VARIATION;
    public static final CirrusConfigSpec.BooleanValue END_SKY_ENABLED;
    public static final CirrusConfigSpec.BooleanValue END_GLASS_ENABLED;
    public static final CirrusConfigSpec.BooleanValue END_GLASS_PERSISTENT;
    public static final CirrusConfigSpec.EnumValue<EndSkyQuality> END_SKY_QUALITY;
    public static final CirrusConfigSpec.BooleanValue END_SKY_PIXELATION_ENABLED;
    public static final CirrusConfigSpec.IntValue END_SKY_PIXELATION_RESOLUTION;
    public static final CirrusConfigSpec.DoubleValue END_SKY_INTENSITY;
    public static final CirrusConfigSpec.DoubleValue END_SKY_ANIMATION_SPEED;
    public static final CirrusConfigSpec.DoubleValue END_SKY_MORPH_SPEED;
    public static final CirrusConfigSpec.DoubleValue END_SKY_VOID_COVERAGE;
    public static final CirrusConfigSpec.DoubleValue END_SKY_VOID_DARKNESS;
    public static final CirrusConfigSpec.DoubleValue END_SKY_LIGHTNING_FREQUENCY;
    public static final CirrusConfigSpec.DoubleValue END_SKY_LIGHTNING_INTENSITY;
    public static final CirrusConfigSpec.DoubleValue END_SKY_SURGE_FREQUENCY;
    public static final CirrusConfigSpec.DoubleValue END_SKY_SURGE_STRENGTH;
    public static final CirrusConfigSpec SPEC;

    static {
        CirrusConfigSpec.Builder builder = new CirrusConfigSpec.Builder();
        builder.comment("Cloud rendering").push("clouds");
        CUSTOM_CLOUDS_ENABLED = builder
                .comment("Replace vanilla clouds with Cirrus clouds.")
                .define("enabled", true);
        CLOUD_DIMENSIONS = builder.defineDimensions("dimensions");
        CLOUD_DIMENSION_TINTS = builder.defineDimensionTints("dimensionTints");
        CLOUD_TIME_TINT_ENABLED = builder.define("timeTintEnabled", false);
        SUN_CLOUD_BACKLIGHT_COLOR = defineColor(
                builder, "sunBacklightColor", 0xFFF7E4, "Backlight tint for clouds toward the sun."
        );
        MOON_CLOUD_BACKLIGHT_COLOR = defineColor(
                builder, "moonBacklightColor", 0xA4BFFF, "Backlight tint for clouds toward the moon."
        );
        DAY_CLOUD_TINT = defineColor(builder, "dayTint", 0xFFD8B0, "Cloud tint during the morning.");
        NOON_CLOUD_TINT = defineColor(builder, "noonTint", 0xFFFFFF, "Cloud tint around midday.");
        EVENING_CLOUD_TINT = defineColor(builder, "eveningTint", 0xFFA080, "Cloud tint around sunset.");
        NIGHT_CLOUD_TINT = defineColor(builder, "nightTint", 0x8695CF, "Cloud tint during the night.");
        DAY_CLOUD_FADE = CLOUD_TIME_FADE_SETTING.define(builder, "dayFade", "Cloud fade during the morning.");
        DAY_CLOUD_FADE_TRANSITION_ONLY = builder.define("dayFadeTransitionOnly", false);
        NOON_CLOUD_FADE = CLOUD_TIME_FADE_SETTING.define(builder, "noonFade", "Cloud fade around midday.");
        NOON_CLOUD_FADE_TRANSITION_ONLY = builder.define("noonFadeTransitionOnly", false);
        EVENING_CLOUD_FADE = CLOUD_TIME_FADE_SETTING.define(builder, "eveningFade", "Cloud fade around sunset.");
        EVENING_CLOUD_FADE_TRANSITION_ONLY = builder.define("eveningFadeTransitionOnly", false);
        NIGHT_CLOUD_FADE = CLOUD_TIME_FADE_SETTING.define(builder, "nightFade", "Cloud fade during the night.");
        NIGHT_CLOUD_FADE_TRANSITION_ONLY = builder.define("nightFadeTransitionOnly", false);
        SHADER_PACK_WARNINGS_ENABLED = builder
                .comment("Show compatibility warnings for incompatible or unknown shader packs.")
                .define("shaderPackWarningsEnabled", true);
        VANILLA_CLOUD_WARNING_ENABLED = builder.define("vanillaCloudWarningEnabled", true);
        DISTANT_HORIZONS_COMPATIBILITY = builder
                .comment("When Distant Horizons is installed, disable its overlapping LOD clouds and keep Cirrus"
                        + " clouds visible when DH turns Minecraft clouds off.")
                .define("distantHorizonsCompatibility", true);
        SYNC_CLOUD_DISTANCE_WITH_DISTANT_HORIZONS = builder
                .comment("Use Distant Horizons' LOD render distance for Cirrus clouds while compatibility is enabled."
                        + " Clouds beyond the detailed cloud radius use simplified geometry.")
                .define("syncCloudDistanceWithDistantHorizons", false);
        TRANSLUCENT_LAYER_OVERLAP = builder
                .comment("Allow farther cloud layers to remain visible through nearer translucent layers."
                        + " Disabled preserves the denser depth-occluded appearance.")
                .define("translucentLayerOverlap", true);
        CLOUD_RENDER_DISTANCE = CLOUD_RENDER_DISTANCE_SETTING.define(
                builder,
                "renderDistanceChunks",
                "Cloud render distance in chunks, independent of terrain render distance."
        );
        DETAILED_CLOUD_RADIUS = DETAILED_CLOUD_RADIUS_SETTING.define(
                builder,
                "detailedCloudRadiusChunks",
                "Radius in chunks that uses tiled cloud geometry. The cheaper distant ring is used beyond it."
        );
        RAIN_CLOUD_COVERAGE = RAIN_CLOUD_COVERAGE_SETTING.define(
                builder,
                "rainCloudCoverage",
                "Strength of the additional cloud pattern blended into every layer at full rain."
        );
        THUNDER_CLOUD_COVERAGE = THUNDER_CLOUD_COVERAGE_SETTING.define(
                builder,
                "thunderCloudCoverage",
                "Strength of a second additional cloud pattern blended into every layer at full thunder."
        );
        CUSTOM_LIGHTNING_ENABLED = builder
                .comment("Replace vanilla lightning bolts with Cirrus' branching, layered renderer.")
                .define("customLightningEnabled", true);
        LIGHTNING_BOLT_INTENSITY = LIGHTNING_BOLT_INTENSITY_SETTING.define(
                builder,
                "lightningBoltIntensity",
                "Brightness of Cirrus lightning bolt cores and glow."
        );
        HIDE_LIGHTNING_CLOUD_FLASHES = builder
                .comment("Hide Cirrus cloud illumination during lightning without changing the vanilla sky flash.")
                .define("hideLightningCloudFlashes", false);
        LIGHTNING_CLOUD_FLASH_OPACITY = LIGHTNING_CLOUD_FLASH_OPACITY_SETTING.define(
                builder,
                "lightningCloudFlashOpacity",
                "Maximum opacity of lightning illumination on nearby clouds."
        );
        LOWER_LAYER_STYLE = builder
                .comment("Cloud geometry used by the lower layer. Fast is a flat plane; Fancy has four-block thickness.")
                .defineEnum("lowerLayerStyle", CloudStyle.FAST);
        LOWER_LAYER_HEIGHT_OFFSET = LOWER_LAYER_HEIGHT_SETTING.define(
                builder,
                "lowerLayerHeightOffset",
                "Normal cloud layer height offset from the dimension's cloud height, in blocks."
        );
        LOWER_LAYER_SPEED = LOWER_LAYER_SPEED_SETTING.define(
                builder,
                "lowerLayerSpeed",
                "Normal cloud layer speed multiplier. Zero makes the layer stationary."
        );
        LOWER_LAYER_OPACITY = LOWER_LAYER_OPACITY_SETTING.define(
                builder,
                "lowerLayerOpacity",
                "Normal cloud layer opacity. Defaults more transparent than the upper layer."
        );
        UPPER_LAYER_ENABLED = builder
                .comment("Render a second, independently sampled cloud layer above the dimension's normal clouds.")
                .define("upperLayerEnabled", true);
        UPPER_LAYER_STYLE = builder
                .comment("Cloud geometry used by the upper layer. Fast is a flat plane; Fancy has four-block thickness.")
                .defineEnum("upperLayerStyle", CloudStyle.FAST);
        UPPER_LAYER_HEIGHT_OFFSET = UPPER_LAYER_HEIGHT_SETTING.define(
                builder,
                "upperLayerHeightOffset",
                "Upper cloud layer height above the normal cloud layer, in blocks."
        );
        UPPER_LAYER_SPEED = UPPER_LAYER_SPEED_SETTING.define(
                builder,
                "upperLayerSpeed",
                "Upper cloud layer speed multiplier. Defaults slower than the normal layer."
        );
        UPPER_LAYER_OPACITY = UPPER_LAYER_OPACITY_SETTING.define(
                builder,
                "upperLayerOpacity",
                "Upper cloud layer opacity."
        );
        TOP_LAYER_ENABLED = builder
                .comment("Render a third, independently sampled cloud layer above the upper cloud layer.")
                .define("topLayerEnabled", true);
        TOP_LAYER_STYLE = builder
                .comment("Cloud geometry used by the top layer. Fast is a flat plane; Fancy has four-block thickness.")
                .defineEnum("topLayerStyle", CloudStyle.FAST);
        TOP_LAYER_HEIGHT_OFFSET = TOP_LAYER_HEIGHT_SETTING.define(
                builder,
                "topLayerHeightOffset",
                "Top cloud layer height above the upper cloud layer, in blocks."
        );
        TOP_LAYER_SPEED = TOP_LAYER_SPEED_SETTING.define(
                builder,
                "topLayerSpeed",
                "Top cloud layer speed multiplier. Defaults slower than the upper layer."
        );
        TOP_LAYER_OPACITY = TOP_LAYER_OPACITY_SETTING.define(
                builder,
                "topLayerOpacity",
                "Top cloud layer opacity. Defaults more transparent than the other layers."
        );
        builder.pop();

        builder.comment("Sky rendering").push("sky");
        SKY_DIMENSIONS = builder.defineDimensions("dimensions");
        SMOOTH_TIME_TRANSITIONS = builder
                .comment("Smooth abrupt visual changes in the sky when the world's day time changes.")
                .define("smoothTimeTransitions", true);
        TIME_TRANSITION_SPEED = TIME_TRANSITION_SPEED_SETTING.define(
                builder,
                "timeTransitionSpeed",
                "Speed multiplier for smooth time transitions. Higher values complete transitions faster."
        );
        SUN_ANGLED_ORBIT = builder
                .comment("Rotate the sun around Cirrus' tilted polar axis instead of the vanilla axis.")
                .define("sunAngledOrbit", true);
        MOON_ANGLED_ORBIT = builder
                .comment("Rotate the moon around Cirrus' tilted polar axis instead of the vanilla axis.")
                .define("moonAngledOrbit", true);
        STARS_ANGLED_ORBIT = builder
                .comment("Rotate shader stars around Cirrus' tilted polar axis instead of the vanilla axis.")
                .define("starsAngledOrbit", true);
        MILKY_WAY_ANGLED_ORBIT = builder
                .comment("Rotate the Milky Way around Cirrus' tilted polar axis instead of the vanilla axis.")
                .define("milkyWayAngledOrbit", true);
        CUSTOM_STARS_ENABLED = builder
                .comment("Replace vanilla stars with Cirrus' shader-driven star field.")
                .define("customStarsEnabled", true);
        STAR_DENSITY = STAR_DENSITY_SETTING.define(
                builder,
                "starDensity",
                "Maximum number of stars distributed across the complete celestial sphere."
        );
        STAR_MIN_OPACITY = STAR_MIN_OPACITY_SETTING.define(
                builder,
                "starMinimumOpacity",
                "Opacity of the dimmest stars."
        );
        STAR_MAX_OPACITY = STAR_MAX_OPACITY_SETTING.define(
                builder,
                "starMaximumOpacity",
                "Opacity of the brightest stars."
        );
        STAR_MIN_SIZE = STAR_MIN_SIZE_SETTING.define(
                builder,
                "starMinimumSize",
                "Size multiplier used by the smallest stars."
        );
        STAR_MAX_SIZE = STAR_MAX_SIZE_SETTING.define(
                builder,
                "starMaximumSize",
                "Size multiplier used by the largest stars."
        );
        STAR_TWINKLE_STRENGTH = STAR_TWINKLE_STRENGTH_SETTING.define(
                builder,
                "starTwinkleStrength",
                "Amount that individual stars gently vary in brightness."
        );
        STAR_TWINKLE_SPEED = STAR_TWINKLE_SPEED_SETTING.define(
                builder,
                "starTwinkleSpeed",
                "Speed of the star twinkle animation. Zero freezes the animation."
        );
        STAR_CUSTOM_COLORS = builder
                .comment("Use a custom palette for stars, the North Star, and shooting stars.")
                .define("starCustomColors", false);
        STAR_BASE_COLOR = defineColor(
                builder, "starBaseColor", 0xEDF6FF, "Base RGB color for the custom star palette."
        );
        STAR_WARM_COLOR = defineColor(
                builder, "starWarmColor", 0xFFD1AB, "First RGB variation color for the custom star palette."
        );
        STAR_COOL_COLOR = defineColor(
                builder, "starCoolColor", 0xA8CCFF, "Second RGB variation color for the custom star palette."
        );
        STAR_COLOR_VARIATION = STAR_COLOR_VARIATION_SETTING.define(
                builder,
                "starColorVariation",
                "Strength of subtle warm and cool color differences between stars."
        );
        SHOOTING_STARS_ENABLED = builder
                .comment("Occasionally render shader-animated shooting stars at night.")
                .define("shootingStarsEnabled", true);
        SHOOTING_STAR_PIXELATED_TRAIL = builder
                .comment("Render shooting-star trails as a chain of crisp, block-like light fragments.")
                .define("shootingStarPixelatedTrail", true);
        SHOOTING_STAR_FREQUENCY = SHOOTING_STAR_FREQUENCY_SETTING.define(
                builder,
                "shootingStarFrequency",
                "Average shooting-star events per real-world minute. Zero disables events."
        );
        SHOOTING_STAR_OPACITY = SHOOTING_STAR_OPACITY_SETTING.define(
                builder,
                "shootingStarOpacity",
                "Maximum opacity of shooting-star heads and trails."
        );
        SHOOTING_STAR_MIN_SIZE = SHOOTING_STAR_MIN_SIZE_SETTING.define(
                builder,
                "shootingStarMinimumSize",
                "Size multiplier used by the smallest shooting stars."
        );
        SHOOTING_STAR_MAX_SIZE = SHOOTING_STAR_MAX_SIZE_SETTING.define(
                builder,
                "shootingStarMaximumSize",
                "Size multiplier used by the largest shooting stars."
        );
        SHOOTING_STAR_MIN_SPEED = SHOOTING_STAR_MIN_SPEED_SETTING.define(
                builder,
                "shootingStarMinimumSpeed",
                "Speed multiplier used by the slowest shooting stars."
        );
        SHOOTING_STAR_MAX_SPEED = SHOOTING_STAR_MAX_SPEED_SETTING.define(
                builder,
                "shootingStarMaximumSpeed",
                "Speed multiplier used by the fastest shooting stars."
        );
        SHOOTING_STAR_SPEED_VARIATION = SHOOTING_STAR_SPEED_VARIATION_SETTING.define(
                builder,
                "shootingStarSpeedVariation",
                "Strength of per-event acceleration and deceleration. Zero keeps motion at a constant speed."
        );
        SHOOTING_STAR_TRAIL_LENGTH = SHOOTING_STAR_TRAIL_LENGTH_SETTING.define(
                builder,
                "shootingStarTrailLength",
                "Length multiplier for shooting-star trails."
        );
        SHOOTING_STAR_BLOOM = SHOOTING_STAR_BLOOM_SETTING.define(
                builder,
                "shootingStarBloom",
                "Strength of the soft glow around shooting-star cores and trails."
        );
        SHOOTING_STAR_COLOR_VARIATION = SHOOTING_STAR_COLOR_VARIATION_SETTING.define(
                builder,
                "shootingStarColorVariation",
                "Strength of warm and cool color variation between shooting stars."
        );
        SKY_GRADIENTS_ENABLED = builder
                .comment("Overlay configurable horizon-to-zenith gradients that transition through the full day.")
                .define("skyGradientsEnabled", true);
        SKY_SUN_BACKLIGHT = builder.define("blendSunBacklightAtTwilight", true);
        FOG_USES_HORIZON_COLOR = builder
                .comment("Match normal air fog to Cirrus' horizon sky color at every viewing angle and soften the"
                        + " terrain transition. Water, lava, powder snow, visibility effects, and non-normal skies keep"
                        + " their original fog.")
                .define("fogUsesHorizonColor", true);
        FOG_HORIZON_TINT_STRENGTH = FOG_HORIZON_TINT_STRENGTH_SETTING.define(
                builder,
                "fogHorizonTintStrength",
                "Amount of sky color matching and terrain fog transition smoothing."
        );
        SKY_GRADIENT_OPACITY = SKY_GRADIENT_OPACITY_SETTING.define(
                builder,
                "skyGradientOpacity",
                "Overall strength of every custom sky gradient."
        );
        SKY_GRADIENT_TRANSITION_TICKS = SKY_GRADIENT_TRANSITION_TICKS_SETTING.define(
                builder,
                "skyGradientTransitionTicks",
                "Duration of each smooth transition between morning, day, evening, and night."
        );
        SKY_GRADIENT_HEIGHT = SKY_GRADIENT_HEIGHT_SETTING.define(
                builder,
                "skyGradientHeight",
                "How far each horizon color reaches toward the top of the sky."
        );
        MORNING_HORIZON_COLOR = defineColor(
                builder, "morningHorizonColor", 0xFF9E78, "RGB color at the morning horizon."
        );
        MORNING_ZENITH_COLOR = defineColor(
                builder, "morningZenithColor", 0x7397CC, "RGB color at the top of the morning sky."
        );
        MORNING_GRADIENT_STRENGTH = MORNING_GRADIENT_STRENGTH_SETTING.define(
                builder, "morningGradientStrength", "Strength of the morning gradient."
        );
        DAY_HORIZON_COLOR = defineColor(
                builder, "dayHorizonColor", 0xB9DAF2, "RGB color at the daytime horizon."
        );
        DAY_ZENITH_COLOR = defineColor(
                builder, "dayZenithColor", 0x4D88CA, "RGB color at the top of the daytime sky."
        );
        DAY_GRADIENT_STRENGTH = DAY_GRADIENT_STRENGTH_SETTING.define(
                builder, "dayGradientStrength", "Strength of the daytime gradient."
        );
        EVENING_HORIZON_COLOR = defineColor(
                builder, "eveningHorizonColor", 0xF07862, "RGB color at the evening horizon."
        );
        EVENING_ZENITH_COLOR = defineColor(
                builder, "eveningZenithColor", 0x5C5B9E, "RGB color at the top of the evening sky."
        );
        EVENING_GRADIENT_STRENGTH = EVENING_GRADIENT_STRENGTH_SETTING.define(
                builder, "eveningGradientStrength", "Strength of the evening gradient."
        );
        NIGHT_HORIZON_COLOR = defineColor(
                builder, "nightHorizonColor", 0x40264F, "RGB color at the night horizon."
        );
        NIGHT_ZENITH_COLOR = defineColor(
                builder, "nightZenithColor", 0x171B48, "RGB color at the top of the night sky."
        );
        NIGHT_GRADIENT_STRENGTH = NIGHT_GRADIENT_STRENGTH_SETTING.define(
                builder, "nightGradientStrength", "Strength of the night gradient."
        );
        builder.push("stylizedSky");
        STYLIZED_SKY_ENABLED = builder.define("enabled", false);
        STYLIZED_HORIZON_FOG = builder.define("useHorizonColorForFog", false);
        STYLIZED_SUN_BACKLIGHT = builder.define("blendSunBacklightAtTwilight", true);
        STYLIZED_MORNING = StylizedPhase.define(
                builder, "morning", new IntSetting(22600, 20000, 23900, 100), 0xF99194, 0x61334A
        );
        STYLIZED_DAY = StylizedPhase.define(
                builder, "day", new IntSetting(2000, 0, 9900, 100), 0xF0BBEC, 0x9E78B3
        );
        STYLIZED_EVENING = StylizedPhase.define(
                builder, "evening", new IntSetting(11500, 10000, 13900, 100), 0xFC8C87, 0x542E42
        );
        STYLIZED_NIGHT = StylizedPhase.define(
                builder, "night", new IntSetting(14000, 14000, 19900, 100), 0x543260, 0x23192C
        );
        builder.pop();
        MILKY_WAY_ENABLED = builder
                .comment("Render a shader-driven Milky Way behind clouds and northern lights.")
                .define("milkyWayEnabled", true);
        MILKY_WAY_PIXELATION_ENABLED = builder
                .comment("Render the Milky Way through a sky-fixed pixel grid.")
                .define("milkyWayPixelationEnabled", true);
        MILKY_WAY_PIXELATION_RESOLUTION = MILKY_WAY_PIXELATION_RESOLUTION_SETTING.define(
                builder,
                "milkyWayPixelationResolution",
                "Number of pixel-grid cells across each face. Lower values produce larger pixels."
        );
        MILKY_WAY_OPACITY = MILKY_WAY_OPACITY_SETTING.define(
                builder,
                "milkyWayOpacity",
                "Maximum opacity of the Milky Way's galactic haze."
        );
        AURORA_ENABLED = builder
                .comment("Render animated northern lights at night. Biome restrictions are configured separately.")
                .define("auroraEnabled", true);
        AURORA_PIXELATION_ENABLED = builder
                .comment("Render northern lights through a sky-fixed pixel grid.")
                .define("auroraPixelationEnabled", true);
        AURORA_PIXELATION_RESOLUTION = AURORA_PIXELATION_RESOLUTION_SETTING.define(
                builder,
                "auroraPixelationResolution",
                "Number of pixel-grid cells across each face. Lower values produce larger pixels."
        );
        AURORA_UNLISTED_BIOMES = builder
                .comment("Allow auroras in biomes without an explicit config or resource-pack rule.")
                .define("auroraUnlistedBiomes", true);
        AURORA_BIOMES = builder.defineBiomes("auroraBiomes");
        AURORA_COLD_BIOMES_ONLY = builder
                .comment("Restrict unlisted biomes to freezing temperatures. Explicit biome rules take priority.")
                .define("auroraColdBiomesOnly", true);
        AURORA_OPACITY = AURORA_OPACITY_SETTING.define(
                builder,
                "auroraOpacity",
                "Maximum opacity of the northern lights."
        );
        AURORA_CUSTOM_COLORS = builder
                .comment("Use custom lower, middle, and upper colors instead of the animated aurora palette.")
                .define("auroraCustomColors", true);
        AURORA_LOWER_COLOR = defineColor(
                builder, "auroraLowerColor", 0x1EFA72, "RGB color of the lower aurora curtains."
        );
        AURORA_MIDDLE_COLOR = defineColor(
                builder, "auroraMiddleColor", 0x1EBEFA, "RGB color of the middle aurora ribbons."
        );
        AURORA_UPPER_COLOR = defineColor(
                builder, "auroraUpperColor", 0xDB4FF5, "RGB color of the upper aurora glow."
        );
        AURORA_ANIMATION_SPEED = AURORA_ANIMATION_SPEED_SETTING.define(
                builder,
                "auroraAnimationSpeed",
                "Animation speed multiplier. Zero freezes the aurora in place."
        );
        AURORA_MOVEMENT = AURORA_MOVEMENT_SETTING.define(
                builder,
                "auroraMovement",
                "Amount of drifting, waving, and breathing in the aurora."
        );
        AURORA_RIBBON_WIDTH = AURORA_RIBBON_WIDTH_SETTING.define(
                builder,
                "auroraRibbonWidth",
                "Width multiplier for the aurora ribbons."
        );
        AURORA_HEIGHT_DEGREES = AURORA_HEIGHT_SETTING.define(
                builder,
                "auroraHeightDegrees",
                "Vertical offset of the aurora in degrees."
        );
        AURORA_NIGHTLY_VARIATION = AURORA_NIGHTLY_VARIATION_SETTING.define(
                builder,
                "auroraNightlyVariation",
                "How strongly the aurora layout and color blending change from one night to the next."
        );
        END_SKY_ENABLED = builder
                .comment("Replace the vanilla End sky with moving clouds, lightning, and spreading darkness.")
                .define("endSkyEnabled", true);
        END_GLASS_ENABLED = builder
                .comment("Render End glass and dragon defeat effects. Independent of the custom End sky.")
                .define("endGlassEnabled", true);
        END_GLASS_PERSISTENT = builder
                .comment("Keep End glass visible after the dragon fight and on later visits. Defeat beams still play, but the glass never shatters or flashes.")
                .define("endGlassPersistent", false);
        END_SKY_QUALITY = builder
                .comment("End sky texture detail. Lower quality selects fewer precomputed noise octaves.")
                .defineEnum("endSkyQuality", EndSkyQuality.BALANCED);
        END_SKY_PIXELATION_ENABLED = builder
                .comment("Sample the End sky through a sky-fixed pixel grid for a Minecraft-native finish.")
                .define("endSkyPixelationEnabled", true);
        END_SKY_PIXELATION_RESOLUTION = END_SKY_PIXELATION_RESOLUTION_SETTING.define(
                builder,
                "endSkyPixelationResolution",
                "Resolution of the End sky's pixel grid. Lower values produce larger pixels."
        );
        END_SKY_INTENSITY = END_SKY_INTENSITY_SETTING.define(
                builder,
                "endSkyIntensity",
                "Brightness and color strength of the custom End sky's nebulas and storms. Does not dim vanilla-sky glass, light beams, or the shatter flash."
        );
        END_SKY_ANIMATION_SPEED = END_SKY_ANIMATION_SPEED_SETTING.define(
                builder,
                "endSkyAnimationSpeed",
                "Speed multiplier for the End sky's layered drift. Zero freezes positional movement."
        );
        END_SKY_MORPH_SPEED = END_SKY_MORPH_SPEED_SETTING.define(
                builder, "endSkyMorphSpeed",
                "Speed multiplier for clouds reshaping and merging. Zero freezes shape changes."
        );
        END_SKY_VOID_COVERAGE = END_SKY_VOID_COVERAGE_SETTING.define(
                builder, "endSkyVoidCoverage",
                "Amount of the End sky occupied by morphing black voids."
        );
        END_SKY_VOID_DARKNESS = END_SKY_VOID_DARKNESS_SETTING.define(
                builder, "endSkyVoidDarkness",
                "Strength of the permanent black voids. Zero removes their darkening."
        );
        END_SKY_LIGHTNING_FREQUENCY = END_SKY_LIGHTNING_FREQUENCY_SETTING.define(
                builder, "endSkyLightningFrequency",
                "Frequency multiplier for chain and distant lightning. Zero disables both."
        );
        END_SKY_LIGHTNING_INTENSITY = END_SKY_LIGHTNING_INTENSITY_SETTING.define(
                builder, "endSkyLightningIntensity",
                "Brightness of End lightning bolts and their illumination."
        );
        END_SKY_SURGE_FREQUENCY = END_SKY_SURGE_FREQUENCY_SETTING.define(
                builder, "endSkySurgeFrequency",
                "Frequency multiplier for irregular darkness-spreading events. Zero disables them."
        );
        END_SKY_SURGE_STRENGTH = END_SKY_SURGE_STRENGTH_SETTING.define(
                builder, "endSkySurgeStrength",
                "Maximum strength of temporary darkness-spreading events."
        );
        builder.pop();

        builder.push("shaderPackOverrides");
        DISABLE_ALL_WITH_SHADER_PACK = builder.define("all", false);
        DISABLE_CLOUDS_WITH_SHADER_PACK = builder.define("clouds", false);
        DISABLE_SKY_GRADIENTS_WITH_SHADER_PACK = builder.define("skyGradients", false);
        DISABLE_HORIZON_FOG_WITH_SHADER_PACK = builder.define("horizonFog", false);
        DISABLE_SUN_ORBIT_WITH_SHADER_PACK = builder.define("sunOrbit", false);
        DISABLE_MOON_ORBIT_WITH_SHADER_PACK = builder.define("moonOrbit", false);
        DISABLE_STARS_WITH_SHADER_PACK = builder.define("stars", false);
        DISABLE_SHOOTING_STARS_WITH_SHADER_PACK = builder.define("shootingStars", false);
        DISABLE_MILKY_WAY_WITH_SHADER_PACK = builder.define("milkyWay", false);
        DISABLE_AURORA_WITH_SHADER_PACK = builder.define("aurora", false);
        DISABLE_LIGHTNING_WITH_SHADER_PACK = builder.define("lightning", false);
        DISABLE_END_SKY_WITH_SHADER_PACK = builder.define("endSky", false);
        DISABLE_END_VEIL_WITH_SHADER_PACK = builder.define("endVeil", false);
        DISABLE_TIME_TRANSITIONS_WITH_SHADER_PACK = builder.define("timeTransitions", false);
        builder.pop();
        SPEC = builder.build();
    }

    public enum CloudStyle {
        FAST,
        FANCY
    }

    public enum EndSkyQuality {
        LOW(2),
        BALANCED(3),
        HIGH(4);

        private final int noiseOctaves;

        EndSkyQuality(int noiseOctaves) {
            this.noiseOctaves = noiseOctaves;
        }

        public int noiseOctaves() {
            return noiseOctaves;
        }
    }

    private CirrusConfig() {
    }

    private static CirrusConfigSpec.IntValue defineColor(
            CirrusConfigSpec.Builder builder,
            String name,
            int defaultValue,
            String comment
    ) {
        return builder.comment(comment).defineInRange(name, defaultValue, 0x000000, 0xFFFFFF);
    }

    public record StylizedPhase(
            IntSetting timeRange, CirrusConfigSpec.IntValue startTick,
            CirrusConfigSpec.IntValue horizonColor, CirrusConfigSpec.IntValue zenithColor
    ) {
        private static StylizedPhase define(
                CirrusConfigSpec.Builder builder, String name, IntSetting range, int horizon, int zenith
        ) {
            builder.push(name);
            StylizedPhase phase = new StylizedPhase(
                    range, range.define(builder, "startTick", "Midpoint of the transition into this phase."),
                    defineColor(builder, "horizonColor", horizon, "RGB color at the horizon."),
                    defineColor(builder, "zenithColor", zenith, "RGB color overhead.")
            );
            builder.pop();
            return phase;
        }
    }

    public record IntSetting(int defaultValue, int minimum, int maximum, int step) {
        private CirrusConfigSpec.IntValue define(CirrusConfigSpec.Builder builder, String name, String comment) {
            return builder.comment(comment).defineInRange(name, defaultValue, minimum, maximum);
        }
    }

    public record DoubleSetting(double defaultValue, double minimum, double maximum, double step) {
        private CirrusConfigSpec.DoubleValue define(CirrusConfigSpec.Builder builder, String name, String comment) {
            return builder.comment(comment).defineInRange(name, defaultValue, minimum, maximum);
        }
    }
}
