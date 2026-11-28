package com.jvn.cirrus.client;

import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.config.CirrusConfigSpec;
import com.jvn.cirrus.client.util.CirrusEasing;
import com.jvn.cirrus.client.util.CirrusColors;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.Mth;

public final class CirrusSkyPalette {
    private static final int DAY_TICKS = 24000;

    private CirrusSkyPalette() {
    }

    public static Sample sample(ClientLevel level, float partialTick) {
        return sample(CirrusTimeTransition.visualDayTime(level, partialTick));
    }

    static Sample sample(double visualTime) {
        return sample(visualTime, false);
    }

    static Sample sampleTwilight(ClientLevel level, float partialTick) {
        return sample(CirrusTimeTransition.visualDayTime(level, partialTick), true);
    }

    public static float[] twilightGlow(ClientLevel level, float partialTick, float[] vanilla) {
        Sample palette = sampleTwilight(level, partialTick);
        float strength = palette.visibility(level, partialTick);
        if (strength <= 0.0F) {
            return vanilla;
        }

        float highlight = 0.18F * Math.max(palette.horizonRed, Math.max(palette.horizonGreen, palette.horizonBlue));
        return new float[] {
                Mth.lerp(strength, vanilla[0], Mth.lerp(highlight, palette.horizonRed, 1.0F)),
                Mth.lerp(strength, vanilla[1], Mth.lerp(highlight, palette.horizonGreen, 1.0F)),
                Mth.lerp(strength, vanilla[2], Mth.lerp(highlight, palette.horizonBlue, 1.0F)),
                vanilla[3]
        };
    }

    private static Sample sample(double visualTime, boolean twilightGlow) {
        float dayTick = (float)(visualTime % DAY_TICKS);
        if (dayTick < 0.0F) {
            dayTick += DAY_TICKS;
        }

        boolean stylized = CirrusConfig.STYLIZED_SKY_ENABLED.get();
        Phase current = Phase.MORNING;
        for (Phase phase : Phase.BY_START_TIME) {
            if (dayTick < phase.start(stylized)) {
                break;
            }
            current = phase;
        }

        Phase next = current.next();
        int span = current.ticksUntil(next, stylized);
        float elapsed = dayTick - current.start(stylized);
        if (elapsed < 0.0F) {
            elapsed += DAY_TICKS;
        }

        // keep short phases from fading in and out at the same fucking time
        float duration = Math.min(CirrusConfig.SKY_GRADIENT_TRANSITION_TICKS.get().floatValue(), span);
        Phase previous = current.previous();
        float fadeIn = 0.5F * Math.min(duration, previous.ticksUntil(current, stylized));
        if (elapsed < fadeIn) {
            float amount = CirrusEasing.smoothstep(0.5F + 0.5F * elapsed / fadeIn);
            return blend(previous.sample(stylized, twilightGlow), current.sample(stylized, twilightGlow), amount);
        }
        float fadeOut = 0.5F * Math.min(duration, next.ticksUntil(next.next(), stylized));
        float remaining = span - elapsed;
        if (remaining < fadeOut) {
            float amount = CirrusEasing.smoothstep(0.5F - 0.5F * remaining / fadeOut);
            return blend(current.sample(stylized, twilightGlow), next.sample(stylized, twilightGlow), amount);
        }
        return current.sample(stylized, twilightGlow);
    }

    private static Sample fromColors(int horizon, int zenith, float strength) {
        return new Sample(
                CirrusColors.red(horizon) / 255.0F,
                CirrusColors.green(horizon) / 255.0F,
                CirrusColors.blue(horizon) / 255.0F,
                CirrusColors.red(zenith) / 255.0F,
                CirrusColors.green(zenith) / 255.0F,
                CirrusColors.blue(zenith) / 255.0F,
                strength
        );
    }

    private static Sample blend(Sample from, Sample to, float amount) {
        return new Sample(
                Mth.lerp(amount, from.horizonRed, to.horizonRed),
                Mth.lerp(amount, from.horizonGreen, to.horizonGreen),
                Mth.lerp(amount, from.horizonBlue, to.horizonBlue),
                Mth.lerp(amount, from.zenithRed, to.zenithRed),
                Mth.lerp(amount, from.zenithGreen, to.zenithGreen),
                Mth.lerp(amount, from.zenithBlue, to.zenithBlue),
                Mth.lerp(amount, from.strength, to.strength)
        );
    }

    private enum Phase {
        DAY(2000, CirrusConfig.DAY_HORIZON_COLOR, CirrusConfig.DAY_ZENITH_COLOR,
                CirrusConfig.DAY_GRADIENT_STRENGTH, CirrusConfig.STYLIZED_DAY),
        EVENING(11500, CirrusConfig.EVENING_HORIZON_COLOR, CirrusConfig.EVENING_ZENITH_COLOR,
                CirrusConfig.EVENING_GRADIENT_STRENGTH, CirrusConfig.STYLIZED_EVENING),
        NIGHT(14000, CirrusConfig.NIGHT_HORIZON_COLOR, CirrusConfig.NIGHT_ZENITH_COLOR,
                CirrusConfig.NIGHT_GRADIENT_STRENGTH, CirrusConfig.STYLIZED_NIGHT),
        MORNING(23000, CirrusConfig.MORNING_HORIZON_COLOR, CirrusConfig.MORNING_ZENITH_COLOR,
                CirrusConfig.MORNING_GRADIENT_STRENGTH, CirrusConfig.STYLIZED_MORNING);

        private static final Phase[] BY_START_TIME = values();
        private final int regularStartTick;
        private final CirrusConfigSpec.IntValue horizon;
        private final CirrusConfigSpec.IntValue zenith;
        private final CirrusConfigSpec.DoubleValue strength;
        private final CirrusConfig.StylizedPhase palette;

        Phase(int regularStartTick, CirrusConfigSpec.IntValue horizon, CirrusConfigSpec.IntValue zenith,
              CirrusConfigSpec.DoubleValue strength, CirrusConfig.StylizedPhase palette) {
            this.regularStartTick = regularStartTick;
            this.horizon = horizon;
            this.zenith = zenith;
            this.strength = strength;
            this.palette = palette;
        }

        int start(boolean stylized) {
            return stylized ? palette.startTick().get() : regularStartTick;
        }

        int ticksUntil(Phase other, boolean stylized) {
            return Math.floorMod(other.start(stylized) - start(stylized), DAY_TICKS);
        }

        Phase next() {
            return BY_START_TIME[(ordinal() + 1) % BY_START_TIME.length];
        }

        Phase previous() {
            return BY_START_TIME[Math.floorMod(ordinal() - 1, BY_START_TIME.length)];
        }

        Sample sample(boolean stylized, boolean twilightGlow) {
            return fromColors(
                    (stylized ? palette.horizonColor() : horizon).get(),
                    (stylized ? palette.zenithColor() : zenith).get(),
                    twilightGlow && !stylized && horizon.get().equals(horizon.getDefault())
                            ? 0.0F : strength.get().floatValue()
            );
        }
    }

    public record Sample(
            float horizonRed,
            float horizonGreen,
            float horizonBlue,
            float zenithRed,
            float zenithGreen,
            float zenithBlue,
            float strength
    ) {
        public float visibility(ClientLevel level, float partialTick) {
            float rain = Mth.clamp(level.getRainLevel(partialTick), 0.0F, 1.0F);
            float thunder = Mth.clamp(level.getThunderLevel(partialTick), 0.0F, 1.0F);
            return strength * CirrusConfig.SKY_GRADIENT_OPACITY.get().floatValue()
                    * (1.0F - rain * 0.88F) * (1.0F - thunder * 0.12F);
        }
    }
}
