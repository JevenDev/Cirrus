package com.jvn.cirrus.client;

import com.jvn.cirrus.config.CirrusConfig;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.OptionGroup;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.DoubleSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import java.awt.Color;
import java.util.Comparator;
import java.util.Locale;
import java.util.TreeSet;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.Registries;
import com.jvn.cirrus.config.CirrusConfigSpec;

public final class CirrusConfigScreen {
    private CirrusConfigScreen() {
    }

    public static Screen create(Screen parent) {
        return YetAnotherConfigLib.createBuilder()
                .title(text("cirrus.config.title"))
                .category(cloudCategory())
                .category(skyCategory())
                .category(starsCategory())
                .category(auroraCategory())
                .category(endCategory())
                .category(dimensionsCategory())
                .category(stylizedSkyCategory())
                .category(compatibilityCategory())
                .save(CirrusConfig.SPEC::save)
                .build()
                .generateScreen(parent);
    }

    private static ConfigCategory cloudCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.clouds"))
                .tooltip(text("cirrus.config.category.clouds.description"))
                .option(booleanOption("cirrus.config.clouds.enabled", CirrusConfig.CUSTOM_CLOUDS_ENABLED))
                .option(booleanOption(
                        "cirrus.config.clouds.vanillaCloudWarningEnabled", CirrusConfig.VANILLA_CLOUD_WARNING_ENABLED
                ))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.cloudGeneral"))
                        .option(integerOption(
                                "cirrus.config.clouds.renderDistanceChunks",
                                CirrusConfig.CLOUD_RENDER_DISTANCE,
                                CirrusConfig.CLOUD_RENDER_DISTANCE_SETTING,
                                value -> Component.literal(value + " chunks")
                        ))
                        .option(integerOption(
                                "cirrus.config.clouds.detailedCloudRadiusChunks",
                                CirrusConfig.DETAILED_CLOUD_RADIUS,
                                CirrusConfig.DETAILED_CLOUD_RADIUS_SETTING,
                                value -> Component.literal(value + " chunks")
                        ))
                        .option(booleanOption(
                                "cirrus.config.clouds.translucentLayerOverlap",
                                CirrusConfig.TRANSLUCENT_LAYER_OVERLAP
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.lowerLayer"))
                        .collapsed(true)
                        .option(enumOption(
                                "cirrus.config.clouds.lowerLayerStyle",
                                CirrusConfig.LOWER_LAYER_STYLE,
                                CirrusConfig.CloudStyle.class,
                                style -> Component.translatable("options.clouds." + style.name().toLowerCase(Locale.ROOT))
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.lowerLayerHeightOffset",
                                CirrusConfig.LOWER_LAYER_HEIGHT_OFFSET,
                                CirrusConfig.LOWER_LAYER_HEIGHT_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.0f blocks", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.lowerLayerSpeed",
                                CirrusConfig.LOWER_LAYER_SPEED,
                                CirrusConfig.LOWER_LAYER_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.clouds.lowerLayerOpacity",
                                CirrusConfig.LOWER_LAYER_OPACITY,
                                CirrusConfig.LOWER_LAYER_OPACITY_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.upperLayer"))
                        .collapsed(true)
                        .option(booleanOption("cirrus.config.clouds.upperLayerEnabled", CirrusConfig.UPPER_LAYER_ENABLED))
                        .option(enumOption(
                                "cirrus.config.clouds.upperLayerStyle",
                                CirrusConfig.UPPER_LAYER_STYLE,
                                CirrusConfig.CloudStyle.class,
                                style -> Component.translatable("options.clouds." + style.name().toLowerCase(Locale.ROOT))
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.upperLayerHeightOffset",
                                CirrusConfig.UPPER_LAYER_HEIGHT_OFFSET,
                                CirrusConfig.UPPER_LAYER_HEIGHT_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.0f blocks", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.upperLayerSpeed",
                                CirrusConfig.UPPER_LAYER_SPEED,
                                CirrusConfig.UPPER_LAYER_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.clouds.upperLayerOpacity",
                                CirrusConfig.UPPER_LAYER_OPACITY,
                                CirrusConfig.UPPER_LAYER_OPACITY_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.topLayer"))
                        .collapsed(true)
                        .option(booleanOption("cirrus.config.clouds.topLayerEnabled", CirrusConfig.TOP_LAYER_ENABLED))
                        .option(enumOption(
                                "cirrus.config.clouds.topLayerStyle",
                                CirrusConfig.TOP_LAYER_STYLE,
                                CirrusConfig.CloudStyle.class,
                                style -> Component.translatable("options.clouds." + style.name().toLowerCase(Locale.ROOT))
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.topLayerHeightOffset",
                                CirrusConfig.TOP_LAYER_HEIGHT_OFFSET,
                                CirrusConfig.TOP_LAYER_HEIGHT_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.0f blocks", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.topLayerSpeed",
                                CirrusConfig.TOP_LAYER_SPEED,
                                CirrusConfig.TOP_LAYER_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.clouds.topLayerOpacity",
                                CirrusConfig.TOP_LAYER_OPACITY,
                                CirrusConfig.TOP_LAYER_OPACITY_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.cloudWeather"))
                        .collapsed(true)
                        .option(percentageOption(
                                "cirrus.config.clouds.rainCloudCoverage",
                                CirrusConfig.RAIN_CLOUD_COVERAGE,
                                CirrusConfig.RAIN_CLOUD_COVERAGE_SETTING
                        ))
                        .option(percentageOption(
                                "cirrus.config.clouds.thunderCloudCoverage",
                                CirrusConfig.THUNDER_CLOUD_COVERAGE,
                                CirrusConfig.THUNDER_CLOUD_COVERAGE_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.cloudTimeTint"))
                        .option(booleanOption("cirrus.config.clouds.timeTintEnabled", CirrusConfig.CLOUD_TIME_TINT_ENABLED))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.dayClouds"))
                        .collapsed(true)
                        .option(colorOption("cirrus.config.clouds.dayTint", CirrusConfig.DAY_CLOUD_TINT))
                        .option(percentageOption("cirrus.config.clouds.dayFade",
                                CirrusConfig.DAY_CLOUD_FADE, CirrusConfig.CLOUD_TIME_FADE_SETTING))
                        .option(booleanOption("cirrus.config.clouds.dayFadeTransitionOnly",
                                CirrusConfig.DAY_CLOUD_FADE_TRANSITION_ONLY))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.noonClouds"))
                        .collapsed(true)
                        .option(colorOption("cirrus.config.clouds.noonTint", CirrusConfig.NOON_CLOUD_TINT))
                        .option(percentageOption("cirrus.config.clouds.noonFade",
                                CirrusConfig.NOON_CLOUD_FADE, CirrusConfig.CLOUD_TIME_FADE_SETTING))
                        .option(booleanOption("cirrus.config.clouds.noonFadeTransitionOnly",
                                CirrusConfig.NOON_CLOUD_FADE_TRANSITION_ONLY))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.eveningClouds"))
                        .collapsed(true)
                        .option(colorOption("cirrus.config.clouds.eveningTint", CirrusConfig.EVENING_CLOUD_TINT))
                        .option(percentageOption("cirrus.config.clouds.eveningFade",
                                CirrusConfig.EVENING_CLOUD_FADE, CirrusConfig.CLOUD_TIME_FADE_SETTING))
                        .option(booleanOption("cirrus.config.clouds.eveningFadeTransitionOnly",
                                CirrusConfig.EVENING_CLOUD_FADE_TRANSITION_ONLY))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.nightClouds"))
                        .collapsed(true)
                        .option(colorOption("cirrus.config.clouds.nightTint", CirrusConfig.NIGHT_CLOUD_TINT))
                        .option(percentageOption("cirrus.config.clouds.nightFade",
                                CirrusConfig.NIGHT_CLOUD_FADE, CirrusConfig.CLOUD_TIME_FADE_SETTING))
                        .option(booleanOption("cirrus.config.clouds.nightFadeTransitionOnly",
                                CirrusConfig.NIGHT_CLOUD_FADE_TRANSITION_ONLY))
                        .build())
                .build();
    }

    private static ConfigCategory skyCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.sky"))
                .tooltip(text("cirrus.config.category.sky.description"))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.skyGradientGeneral"))
                        .option(booleanOption(
                                "cirrus.config.sky.skyGradientsEnabled",
                                CirrusConfig.SKY_GRADIENTS_ENABLED
                        ))
                        .option(booleanOption("cirrus.config.sky.sunBacklight", CirrusConfig.SKY_SUN_BACKLIGHT))
                        .option(percentageOption(
                                "cirrus.config.sky.skyGradientOpacity",
                                CirrusConfig.SKY_GRADIENT_OPACITY,
                                CirrusConfig.SKY_GRADIENT_OPACITY_SETTING
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.skyGradientTransitionTicks",
                                CirrusConfig.SKY_GRADIENT_TRANSITION_TICKS,
                                CirrusConfig.SKY_GRADIENT_TRANSITION_TICKS_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.0f ticks", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.skyGradientHeight",
                                CirrusConfig.SKY_GRADIENT_HEIGHT,
                                CirrusConfig.SKY_GRADIENT_HEIGHT_SETTING
                        ))
                        .build())
                .group(gradientPhaseGroup(
                        "morning",
                        CirrusConfig.MORNING_HORIZON_COLOR,
                        CirrusConfig.MORNING_ZENITH_COLOR,
                        CirrusConfig.MORNING_GRADIENT_STRENGTH,
                        CirrusConfig.MORNING_GRADIENT_STRENGTH_SETTING
                ))
                .group(gradientPhaseGroup(
                        "day",
                        CirrusConfig.DAY_HORIZON_COLOR,
                        CirrusConfig.DAY_ZENITH_COLOR,
                        CirrusConfig.DAY_GRADIENT_STRENGTH,
                        CirrusConfig.DAY_GRADIENT_STRENGTH_SETTING
                ))
                .group(gradientPhaseGroup(
                        "evening",
                        CirrusConfig.EVENING_HORIZON_COLOR,
                        CirrusConfig.EVENING_ZENITH_COLOR,
                        CirrusConfig.EVENING_GRADIENT_STRENGTH,
                        CirrusConfig.EVENING_GRADIENT_STRENGTH_SETTING
                ))
                .group(gradientPhaseGroup(
                        "night",
                        CirrusConfig.NIGHT_HORIZON_COLOR,
                        CirrusConfig.NIGHT_ZENITH_COLOR,
                        CirrusConfig.NIGHT_GRADIENT_STRENGTH,
                        CirrusConfig.NIGHT_GRADIENT_STRENGTH_SETTING
                ))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.fog"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.sky.fogUsesHorizonColor",
                                CirrusConfig.FOG_USES_HORIZON_COLOR
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.fogHorizonTintStrength",
                                CirrusConfig.FOG_HORIZON_TINT_STRENGTH,
                                CirrusConfig.FOG_HORIZON_TINT_STRENGTH_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.time"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.sky.smoothTimeTransitions",
                                CirrusConfig.SMOOTH_TIME_TRANSITIONS
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.timeTransitionSpeed",
                                CirrusConfig.TIME_TRANSITION_SPEED,
                                CirrusConfig.TIME_TRANSITION_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.celestialOrbits"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.sky.sunAngledOrbit",
                                CirrusConfig.SUN_ANGLED_ORBIT
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.moonAngledOrbit",
                                CirrusConfig.MOON_ANGLED_ORBIT
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.lightning"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.clouds.customLightningEnabled",
                                CirrusConfig.CUSTOM_LIGHTNING_ENABLED
                        ))
                        .option(doubleOption(
                                "cirrus.config.clouds.lightningBoltIntensity",
                                CirrusConfig.LIGHTNING_BOLT_INTENSITY,
                                CirrusConfig.LIGHTNING_BOLT_INTENSITY_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(booleanOption(
                                "cirrus.config.clouds.hideLightningCloudFlashes",
                                CirrusConfig.HIDE_LIGHTNING_CLOUD_FLASHES
                        ))
                        .option(percentageOption(
                                "cirrus.config.clouds.lightningCloudFlashOpacity",
                                CirrusConfig.LIGHTNING_CLOUD_FLASH_OPACITY,
                                CirrusConfig.LIGHTNING_CLOUD_FLASH_OPACITY_SETTING
                        ))
                        .build())
                .build();
    }

    private static OptionGroup gradientPhaseGroup(
            String phase,
            CirrusConfigSpec.IntValue horizonColor,
            CirrusConfigSpec.IntValue zenithColor,
            CirrusConfigSpec.DoubleValue strength,
            CirrusConfig.DoubleSetting strengthSetting
    ) {
        String key = "cirrus.config.sky." + phase;
        return OptionGroup.createBuilder()
                .name(text("cirrus.config.group." + phase + "Gradient"))
                .collapsed(true)
                .option(colorOption(key + "HorizonColor", horizonColor))
                .option(colorOption(key + "ZenithColor", zenithColor))
                .option(percentageOption(key + "GradientStrength", strength, strengthSetting))
                .build();
    }

    private static ConfigCategory starsCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.stars"))
                .tooltip(text("cirrus.config.category.stars.description"))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.stars"))
                        .option(booleanOption(
                                "cirrus.config.sky.customStarsEnabled",
                                CirrusConfig.CUSTOM_STARS_ENABLED
                        ))
                        .option(integerOption(
                                "cirrus.config.sky.starDensity",
                                CirrusConfig.STAR_DENSITY,
                                CirrusConfig.STAR_DENSITY_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%,d stars", value))
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.starsAngledOrbit",
                                CirrusConfig.STARS_ANGLED_ORBIT
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.starAppearance"))
                        .collapsed(true)
                        .option(percentageOption(
                                "cirrus.config.sky.starMinimumOpacity",
                                CirrusConfig.STAR_MIN_OPACITY,
                                CirrusConfig.STAR_MIN_OPACITY_SETTING
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.starMaximumOpacity",
                                CirrusConfig.STAR_MAX_OPACITY,
                                CirrusConfig.STAR_MAX_OPACITY_SETTING
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.starMinimumSize",
                                CirrusConfig.STAR_MIN_SIZE,
                                CirrusConfig.STAR_MIN_SIZE_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.starMaximumSize",
                                CirrusConfig.STAR_MAX_SIZE,
                                CirrusConfig.STAR_MAX_SIZE_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(booleanOption("cirrus.config.sky.starCustomColors", CirrusConfig.STAR_CUSTOM_COLORS))
                        .option(colorOption("cirrus.config.sky.starBaseColor", CirrusConfig.STAR_BASE_COLOR))
                        .option(colorOption("cirrus.config.sky.starWarmColor", CirrusConfig.STAR_WARM_COLOR))
                        .option(colorOption("cirrus.config.sky.starCoolColor", CirrusConfig.STAR_COOL_COLOR))
                        .option(percentageOption(
                                "cirrus.config.sky.starColorVariation",
                                CirrusConfig.STAR_COLOR_VARIATION,
                                CirrusConfig.STAR_COLOR_VARIATION_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.starTwinkle"))
                        .collapsed(true)
                        .option(percentageOption(
                                "cirrus.config.sky.starTwinkleStrength",
                                CirrusConfig.STAR_TWINKLE_STRENGTH,
                                CirrusConfig.STAR_TWINKLE_STRENGTH_SETTING
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.starTwinkleSpeed",
                                CirrusConfig.STAR_TWINKLE_SPEED,
                                CirrusConfig.STAR_TWINKLE_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.shootingStars"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.sky.shootingStarsEnabled",
                                CirrusConfig.SHOOTING_STARS_ENABLED
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.shootingStarFrequency",
                                CirrusConfig.SHOOTING_STAR_FREQUENCY,
                                CirrusConfig.SHOOTING_STAR_FREQUENCY_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2f/min", value))
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.shootingStarAppearance"))
                        .collapsed(true)
                        .option(percentageOption(
                                "cirrus.config.sky.shootingStarOpacity",
                                CirrusConfig.SHOOTING_STAR_OPACITY,
                                CirrusConfig.SHOOTING_STAR_OPACITY_SETTING
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.shootingStarMinimumSize",
                                CirrusConfig.SHOOTING_STAR_MIN_SIZE,
                                CirrusConfig.SHOOTING_STAR_MIN_SIZE_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.shootingStarMaximumSize",
                                CirrusConfig.SHOOTING_STAR_MAX_SIZE,
                                CirrusConfig.SHOOTING_STAR_MAX_SIZE_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.shootingStarColorVariation",
                                CirrusConfig.SHOOTING_STAR_COLOR_VARIATION,
                                CirrusConfig.SHOOTING_STAR_COLOR_VARIATION_SETTING
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.shootingStarPixelatedTrail",
                                CirrusConfig.SHOOTING_STAR_PIXELATED_TRAIL
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.shootingStarTrailLength",
                                CirrusConfig.SHOOTING_STAR_TRAIL_LENGTH,
                                CirrusConfig.SHOOTING_STAR_TRAIL_LENGTH_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.shootingStarBloom",
                                CirrusConfig.SHOOTING_STAR_BLOOM,
                                CirrusConfig.SHOOTING_STAR_BLOOM_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.shootingStarMotion"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.shootingStarMinimumSpeed",
                                CirrusConfig.SHOOTING_STAR_MIN_SPEED,
                                CirrusConfig.SHOOTING_STAR_MIN_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.shootingStarMaximumSpeed",
                                CirrusConfig.SHOOTING_STAR_MAX_SPEED,
                                CirrusConfig.SHOOTING_STAR_MAX_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.shootingStarSpeedVariation",
                                CirrusConfig.SHOOTING_STAR_SPEED_VARIATION,
                                CirrusConfig.SHOOTING_STAR_SPEED_VARIATION_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.milkyWay"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.sky.milkyWayEnabled",
                                CirrusConfig.MILKY_WAY_ENABLED
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.milkyWayOpacity",
                                CirrusConfig.MILKY_WAY_OPACITY,
                                CirrusConfig.MILKY_WAY_OPACITY_SETTING
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.milkyWayAngledOrbit",
                                CirrusConfig.MILKY_WAY_ANGLED_ORBIT
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.milkyWayPixelationEnabled",
                                CirrusConfig.MILKY_WAY_PIXELATION_ENABLED
                        ))
                        .option(integerOption(
                                "cirrus.config.sky.milkyWayPixelationResolution",
                                CirrusConfig.MILKY_WAY_PIXELATION_RESOLUTION,
                                CirrusConfig.MILKY_WAY_PIXELATION_RESOLUTION_SETTING,
                                value -> Component.literal(value + " cells")
                        ))
                        .build())
                .build();
    }

    private static OptionGroup auroraBiomesGroup() {
        var group = OptionGroup.createBuilder()
                .name(text("cirrus.config.group.auroraBiomes"))
                .description(OptionDescription.of(text("cirrus.config.group.auroraBiomes.description")))
                .collapsed(true)
                .option(booleanOption("cirrus.config.sky.auroraUnlistedBiomes", CirrusConfig.AURORA_UNLISTED_BIOMES));
        var biomes = new TreeSet<ResourceLocation>(Comparator.comparing(ResourceLocation::toString));
        biomes.addAll(CirrusAuroraBiomes.biomes());
        CirrusConfig.AURORA_BIOMES.get().keySet().forEach(id -> biomes.add(ResourceLocation.parse(id)));
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            biomes.addAll(connection.registryAccess().registryOrThrow(Registries.BIOME).keySet());
        }
        for (var biome : biomes) {
            group.option(Option.<CirrusAuroraBiomes.Selection>createBuilder()
                    .name(Component.literal(biome.toString()))
                    .description(OptionDescription.of(text("cirrus.config.sky.auroraBiome.description")))
                    .binding(CirrusAuroraBiomes.Selection.DEFAULT,
                            () -> CirrusAuroraBiomes.selection(biome),
                            selection -> CirrusAuroraBiomes.setSelection(biome, selection))
                    .controller(option -> EnumControllerBuilder.create(option)
                            .enumClass(CirrusAuroraBiomes.Selection.class)
                            .formatValue(selection -> text("cirrus.config.sky.auroraBiome."
                                    + selection.name().toLowerCase(Locale.ROOT))))
                    .build());
        }
        return group.build();
    }

    private static ConfigCategory auroraCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.aurora"))
                .tooltip(text("cirrus.config.category.aurora.description"))
                .option(booleanOption("cirrus.config.sky.auroraEnabled", CirrusConfig.AURORA_ENABLED))
                .group(auroraBiomesGroup())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.auroraVisibility"))
                        .option(booleanOption(
                                "cirrus.config.sky.auroraColdBiomesOnly",
                                CirrusConfig.AURORA_COLD_BIOMES_ONLY
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.auroraOpacity",
                                CirrusConfig.AURORA_OPACITY,
                                CirrusConfig.AURORA_OPACITY_SETTING
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.auroraNightlyVariation",
                                CirrusConfig.AURORA_NIGHTLY_VARIATION,
                                CirrusConfig.AURORA_NIGHTLY_VARIATION_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.auroraShape"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.auroraHeight",
                                CirrusConfig.AURORA_HEIGHT_DEGREES,
                                CirrusConfig.AURORA_HEIGHT_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%+.0f degrees", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.auroraRibbonWidth",
                                CirrusConfig.AURORA_RIBBON_WIDTH,
                                CirrusConfig.AURORA_RIBBON_WIDTH_SETTING
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.auroraPixelationEnabled",
                                CirrusConfig.AURORA_PIXELATION_ENABLED
                        ))
                        .option(integerOption(
                                "cirrus.config.sky.auroraPixelationResolution",
                                CirrusConfig.AURORA_PIXELATION_RESOLUTION,
                                CirrusConfig.AURORA_PIXELATION_RESOLUTION_SETTING,
                                value -> Component.literal(value + " cells")
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.auroraColors"))
                        .collapsed(true)
                        .option(booleanOption(
                                "cirrus.config.sky.auroraCustomColors",
                                CirrusConfig.AURORA_CUSTOM_COLORS
                        ))
                        .option(colorOption(
                                "cirrus.config.sky.auroraLowerColor",
                                CirrusConfig.AURORA_LOWER_COLOR
                        ))
                        .option(colorOption(
                                "cirrus.config.sky.auroraMiddleColor",
                                CirrusConfig.AURORA_MIDDLE_COLOR
                        ))
                        .option(colorOption(
                                "cirrus.config.sky.auroraUpperColor",
                                CirrusConfig.AURORA_UPPER_COLOR
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.auroraMotion"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.auroraAnimationSpeed",
                                CirrusConfig.AURORA_ANIMATION_SPEED,
                                CirrusConfig.AURORA_ANIMATION_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.auroraMovement",
                                CirrusConfig.AURORA_MOVEMENT,
                                CirrusConfig.AURORA_MOVEMENT_SETTING
                        ))
                        .build())
                .build();
    }

    private static ConfigCategory endCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.end"))
                .tooltip(text("cirrus.config.category.end.description"))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.endGlass"))
                        .option(booleanOption("cirrus.config.sky.endGlassEnabled", CirrusConfig.END_GLASS_ENABLED))
                        .option(booleanOption("cirrus.config.sky.endGlassPersistent", CirrusConfig.END_GLASS_PERSISTENT))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.endAppearance"))
                        .option(booleanOption("cirrus.config.sky.endSkyEnabled", CirrusConfig.END_SKY_ENABLED))
                        .option(enumOption(
                                "cirrus.config.sky.endSkyQuality",
                                CirrusConfig.END_SKY_QUALITY,
                                CirrusConfig.EndSkyQuality.class,
                                quality -> text("cirrus.config.sky.endSkyQuality." + quality.name().toLowerCase(Locale.ROOT))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.endSkyIntensity",
                                CirrusConfig.END_SKY_INTENSITY,
                                CirrusConfig.END_SKY_INTENSITY_SETTING
                        ))
                        .option(booleanOption(
                                "cirrus.config.sky.endSkyPixelationEnabled",
                                CirrusConfig.END_SKY_PIXELATION_ENABLED
                        ))
                        .option(integerOption(
                                "cirrus.config.sky.endSkyPixelationResolution",
                                CirrusConfig.END_SKY_PIXELATION_RESOLUTION,
                                CirrusConfig.END_SKY_PIXELATION_RESOLUTION_SETTING,
                                value -> Component.literal(value + " cells")
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.endMotion"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.endSkyAnimationSpeed",
                                CirrusConfig.END_SKY_ANIMATION_SPEED,
                                CirrusConfig.END_SKY_ANIMATION_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(doubleOption(
                                "cirrus.config.sky.endSkyMorphSpeed",
                                CirrusConfig.END_SKY_MORPH_SPEED,
                                CirrusConfig.END_SKY_MORPH_SPEED_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.endVoid"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.endSkyVoidCoverage",
                                CirrusConfig.END_SKY_VOID_COVERAGE,
                                CirrusConfig.END_SKY_VOID_COVERAGE_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.endSkyVoidDarkness",
                                CirrusConfig.END_SKY_VOID_DARKNESS,
                                CirrusConfig.END_SKY_VOID_DARKNESS_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.endLightning"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.endSkyLightningFrequency",
                                CirrusConfig.END_SKY_LIGHTNING_FREQUENCY,
                                CirrusConfig.END_SKY_LIGHTNING_FREQUENCY_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.endSkyLightningIntensity",
                                CirrusConfig.END_SKY_LIGHTNING_INTENSITY,
                                CirrusConfig.END_SKY_LIGHTNING_INTENSITY_SETTING
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.endSurges"))
                        .collapsed(true)
                        .option(doubleOption(
                                "cirrus.config.sky.endSkySurgeFrequency",
                                CirrusConfig.END_SKY_SURGE_FREQUENCY,
                                CirrusConfig.END_SKY_SURGE_FREQUENCY_SETTING,
                                value -> Component.literal(String.format(Locale.ROOT, "%.2fx", value))
                        ))
                        .option(percentageOption(
                                "cirrus.config.sky.endSkySurgeStrength",
                                CirrusConfig.END_SKY_SURGE_STRENGTH,
                                CirrusConfig.END_SKY_SURGE_STRENGTH_SETTING
                        ))
                        .build())
                .build();
    }

    private static ConfigCategory dimensionsCategory() {
        var category = ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.dimensions"))
                .tooltip(text("cirrus.config.category.dimensions.description"));
        var dimensions = new TreeSet<ResourceLocation>(Comparator.comparing(ResourceLocation::toString));
        dimensions.addAll(CirrusCloudDimensions.dimensions());
        CirrusConfig.SKY_DIMENSIONS.get().keySet().forEach(id ->
                dimensions.add(ResourceLocation.parse(id)));
        CirrusConfig.CLOUD_DIMENSIONS.get().keySet().forEach(id ->
                dimensions.add(ResourceLocation.parse(id)));
        CirrusConfig.CLOUD_DIMENSION_TINTS.get().keySet().forEach(id ->
                dimensions.add(ResourceLocation.parse(id)));
        var connection = Minecraft.getInstance().getConnection();
        if (connection != null) {
            connection.levels().forEach(dimension -> dimensions.add(dimension.location()));
        }
        for (var dimension : dimensions) {
            var group = OptionGroup.createBuilder()
                    .name(Component.literal(dimension.toString()));
            group.option(Option.<Boolean>createBuilder()
                    .name(text("cirrus.config.clouds.dimensionEnabled"))
                    .description(OptionDescription.of(text("cirrus.config.clouds.dimension.description")))
                    .binding(CirrusCloudDimensions.defaultEnabled(dimension),
                            () -> CirrusCloudDimensions.enabled(dimension),
                            enabled -> CirrusCloudDimensions.setEnabled(dimension, enabled))
                    .controller(TickBoxControllerBuilder::create)
                    .build());
            group.option(Option.<Boolean>createBuilder()
                    .name(text("cirrus.config.sky.dimensionEnabled"))
                    .description(OptionDescription.of(text("cirrus.config.sky.dimension.description")))
                    .binding(CirrusCloudDimensions.defaultSkyEnabled(dimension),
                            () -> CirrusCloudDimensions.skyEnabled(dimension),
                            enabled -> CirrusCloudDimensions.setSkyEnabled(dimension, enabled))
                    .controller(TickBoxControllerBuilder::create)
                    .build());
            group.option(Option.<Color>createBuilder()
                    .name(text("cirrus.config.clouds.dimensionColor"))
                    .description(OptionDescription.of(text("cirrus.config.clouds.dimensionTint.description")))
                    .binding(new Color(CirrusCloudDimensions.defaultTint(dimension)),
                            () -> new Color(CirrusCloudDimensions.tint(dimension)),
                            color -> CirrusCloudDimensions.setTint(dimension, color.getRGB() & 0xFFFFFF))
                    .customController(CirrusColorController::new)
                    .build());
            category.group(group.build());
        }
        return category.build();
    }

    private static ConfigCategory stylizedSkyCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.stylizedSky"))
                .tooltip(text("cirrus.config.category.stylizedSky.description"))
                .option(booleanOption("cirrus.config.sky.stylized.enabled", CirrusConfig.STYLIZED_SKY_ENABLED))
                .option(booleanOption("cirrus.config.sky.stylized.horizonFog", CirrusConfig.STYLIZED_HORIZON_FOG))
                .group(stylizedPhaseGroup("morning", CirrusConfig.STYLIZED_MORNING))
                .group(stylizedPhaseGroup("day", CirrusConfig.STYLIZED_DAY))
                .group(stylizedPhaseGroup("evening", CirrusConfig.STYLIZED_EVENING))
                .group(stylizedPhaseGroup("night", CirrusConfig.STYLIZED_NIGHT))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.cloudBacklighting"))
                        .option(colorOption("cirrus.config.clouds.sunBacklightColor", CirrusConfig.SUN_CLOUD_BACKLIGHT_COLOR))
                        .option(booleanOption("cirrus.config.sky.stylized.sunBacklight", CirrusConfig.STYLIZED_SUN_BACKLIGHT))
                        .option(colorOption("cirrus.config.clouds.moonBacklightColor", CirrusConfig.MOON_CLOUD_BACKLIGHT_COLOR))
                        .build())
                .build();
    }

    private static OptionGroup stylizedPhaseGroup(String phase, CirrusConfig.StylizedPhase settings) {
        String key = "cirrus.config.sky.stylized." + phase;
        return OptionGroup.createBuilder()
                .name(text("cirrus.config.group." + phase + "Gradient"))
                .collapsed(true)
                .option(integerOption(key + ".startTick", settings.startTick(), settings.timeRange(),
                        value -> Component.translatable("cirrus.config.sky.stylized.ticks", value)))
                .option(colorOption(key + ".horizon", settings.horizonColor()))
                .option(colorOption(key + ".zenith", settings.zenithColor()))
                .build();
    }

    private static ConfigCategory compatibilityCategory() {
        return ConfigCategory.createBuilder()
                .name(text("cirrus.config.category.compatibility"))
                .tooltip(text("cirrus.config.category.compatibility.description"))
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.shaders"))
                        .option(booleanOption(
                                "cirrus.config.clouds.shaderPackWarningsEnabled",
                                CirrusConfig.SHADER_PACK_WARNINGS_ENABLED
                        ))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.shaderPackOverrides"))
                        .option(booleanOption(
                                "cirrus.config.shaderPackOverrides.all", CirrusConfig.DISABLE_ALL_WITH_SHADER_PACK
                        ))
                        .option(shaderOverrideOption("clouds", CirrusConfig.DISABLE_CLOUDS_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("skyGradients", CirrusConfig.DISABLE_SKY_GRADIENTS_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("horizonFog", CirrusConfig.DISABLE_HORIZON_FOG_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("sunOrbit", CirrusConfig.DISABLE_SUN_ORBIT_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("moonOrbit", CirrusConfig.DISABLE_MOON_ORBIT_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("stars", CirrusConfig.DISABLE_STARS_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("shootingStars", CirrusConfig.DISABLE_SHOOTING_STARS_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("milkyWay", CirrusConfig.DISABLE_MILKY_WAY_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("aurora", CirrusConfig.DISABLE_AURORA_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("lightning", CirrusConfig.DISABLE_LIGHTNING_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("endSky", CirrusConfig.DISABLE_END_SKY_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("endVeil", CirrusConfig.DISABLE_END_VEIL_WITH_SHADER_PACK))
                        .option(shaderOverrideOption("timeTransitions", CirrusConfig.DISABLE_TIME_TRANSITIONS_WITH_SHADER_PACK))
                        .build())
                .group(OptionGroup.createBuilder()
                        .name(text("cirrus.config.group.distantHorizons"))
                        .option(booleanOption(
                                "cirrus.config.clouds.distantHorizonsCompatibility",
                                CirrusConfig.DISTANT_HORIZONS_COMPATIBILITY
                        ))
                        .option(booleanOption(
                                "cirrus.config.clouds.syncCloudDistanceWithDistantHorizons",
                                CirrusConfig.SYNC_CLOUD_DISTANCE_WITH_DISTANT_HORIZONS,
                                warningDescription("cirrus.config.clouds.syncCloudDistanceWithDistantHorizons")
                        ))
                        .build())
                .build();
    }

    private static Option<Boolean> shaderOverrideOption(String key, CirrusConfigSpec.BooleanValue value) {
        return booleanOption(
                "cirrus.config.shaderPackOverrides." + key,
                value,
                description("cirrus.config.group.shaderPackOverrides")
        );
    }

    private static Option<Boolean> booleanOption(String key, CirrusConfigSpec.BooleanValue value) {
        return booleanOption(key, value, description(key));
    }

    private static Option<Boolean> booleanOption(
            String key,
            CirrusConfigSpec.BooleanValue value,
            OptionDescription optionDescription
    ) {
        return Option.<Boolean>createBuilder()
                .name(text(key))
                .description(optionDescription)
                .binding(value.getDefault(), value::get, value::set)
                .controller(TickBoxControllerBuilder::create)
                .build();
    }

    private static <E extends Enum<E>> Option<E> enumOption(
            String key,
            CirrusConfigSpec.EnumValue<E> value,
            Class<E> enumClass,
            dev.isxander.yacl3.api.controller.ValueFormatter<E> formatter
    ) {
        return Option.<E>createBuilder()
                .name(text(key))
                .description(description(key))
                .binding(value.getDefault(), value::get, value::set)
                .controller(option -> EnumControllerBuilder.create(option)
                        .enumClass(enumClass)
                        .formatValue(formatter))
                .build();
    }

    private static Option<Color> colorOption(String key, CirrusConfigSpec.IntValue value) {
        return Option.<Color>createBuilder()
                .name(text(key))
                .description(description(key))
                .binding(
                        new Color(value.getDefault()),
                        () -> new Color(value.get()),
                        color -> value.set(color.getRGB() & 0xFFFFFF)
                )
                .customController(CirrusColorController::new)
                .build();
    }

    private static Option<Integer> integerOption(
            String key,
            CirrusConfigSpec.IntValue value,
            CirrusConfig.IntSetting setting,
            dev.isxander.yacl3.api.controller.ValueFormatter<Integer> formatter
    ) {
        return Option.<Integer>createBuilder()
                .name(text(key))
                .description(description(key))
                .binding(value.getDefault(), value::get, value::set)
                .controller(option -> IntegerSliderControllerBuilder.create(option)
                        .range(setting.minimum(), setting.maximum())
                        .step(setting.step())
                        .formatValue(formatter))
                .build();
    }

    private static Option<Double> doubleOption(
            String key,
            CirrusConfigSpec.DoubleValue value,
            CirrusConfig.DoubleSetting setting,
            dev.isxander.yacl3.api.controller.ValueFormatter<Double> formatter
    ) {
        return Option.<Double>createBuilder()
                .name(text(key))
                .description(description(key))
                .binding(value.getDefault(), value::get, value::set)
                .controller(option -> DoubleSliderControllerBuilder.create(option)
                        .range(setting.minimum(), setting.maximum())
                        .step(setting.step())
                        .formatValue(formatter))
                .build();
    }

    private static Option<Double> percentageOption(
            String key,
            CirrusConfigSpec.DoubleValue value,
            CirrusConfig.DoubleSetting setting
    ) {
        return doubleOption(
                key,
                value,
                setting,
                current -> Component.literal(String.format(Locale.ROOT, "%.0f%%", current * 100.0))
        );
    }

    private static OptionDescription description(String key) {
        return OptionDescription.of(text(key + ".description"));
    }

    private static OptionDescription warningDescription(String key) {
        return OptionDescription.createBuilder()
                .text(text(key + ".description"))
                .text(text(key + ".warning").copy().withStyle(ChatFormatting.RED))
                .build();
    }

    private static Component text(String key) {
        return Component.translatable(key);
    }
}
