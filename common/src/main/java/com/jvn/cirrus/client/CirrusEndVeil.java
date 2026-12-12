package com.jvn.cirrus.client;

import net.minecraft.util.Mth;

public final class CirrusEndVeil {
    private static final float FADE_TICKS = 30.0F;
    private static final float SHATTER_TICKS = 40.0F;
    private static final float RUPTURE_DEATH_TICK = 180.0F;

    private boolean initialized;
    private boolean bossFog;
    private boolean keepGlass;
    private float deathStart = Float.NaN;
    private float fadeStart;
    private float fadeFrom;
    private float fadeTo;
    private float shatterStart = Float.NaN;

    public void update(boolean fog, int dragonDeathTicks, int ticks) {
        update(fog, dragonDeathTicks, ticks, false);
    }

    public void update(boolean fog, int dragonDeathTicks, int ticks, boolean keepGlass) {
        this.keepGlass = keepGlass;
        if (!initialized) {
            initialized = true;
            bossFog = fog;
            fadeFrom = fadeTo = fog ? 1.0F : 0.0F;
            fadeStart = ticks;
        }
        if (fog != bossFog) {
            float currentOpacity = opacity(ticks);
            if (fog) {
                shatterStart = Float.NaN;
                deathStart = Float.NaN;
                fadeFrom = currentOpacity;
                fadeTo = 1.0F;
            } else if (!Float.isNaN(deathStart)) {
                fadeFrom = fadeTo = currentOpacity;
            } else {
                // leaving the boss bar's range is not a dragon defeat
                fadeFrom = currentOpacity;
                fadeTo = 0.0F;
            }
            fadeStart = ticks;
            bossFog = fog;
        }
        if (fog && dragonDeathTicks > 0 && Float.isNaN(deathStart)) {
            deathStart = ticks - dragonDeathTicks;
            shatterStart = deathStart + RUPTURE_DEATH_TICK;
        }
    }

    public float opacity(float ticks) {
        if (keepGlass) {
            return 1.0F;
        }
        if (shatter(ticks) >= 1.0F) {
            return 0.0F;
        }
        float progress = Mth.clamp((ticks - fadeStart) / FADE_TICKS, 0.0F, 1.0F);
        progress = progress * progress * (3.0F - 2.0F * progress);
        return fadeFrom + (fadeTo - fadeFrom) * progress;
    }

    public boolean occludesSky(float ticks) {
        // the glass vertex shader starts opening cracks above this charge
        return opacity(ticks) >= 1.0F && charge(ticks) <= 0.35F && shatter(ticks) == 0.0F;
    }

    public float charge(float ticks) {
        float charge = Float.isNaN(deathStart)
                ? 0.0F
                : Mth.clamp((ticks - deathStart) / RUPTURE_DEATH_TICK, 0.0F, 1.0F);
        if (keepGlass) {
            float fade = shatterProgress(ticks);
            fade = fade * fade * (3.0F - 2.0F * fade);
            charge *= 1.0F - fade;
        }
        return charge;
    }

    public float flash(float ticks) {
        float progress = shatter(ticks);
        float rise = Mth.clamp(progress / 0.035F, 0.0F, 1.0F);
        float fall = Mth.clamp((progress - 0.25F) / 0.18F, 0.0F, 1.0F);
        rise = rise * rise * (3.0F - 2.0F * rise);
        fall = fall * fall * (3.0F - 2.0F * fall);
        return rise * (1.0F - fall) * 0.75F;
    }

    public float shatter(float ticks) {
        return keepGlass ? 0.0F : shatterProgress(ticks);
    }

    private float shatterProgress(float ticks) {
        return Float.isNaN(shatterStart)
                ? 0.0F
                : Mth.clamp((ticks - shatterStart) / SHATTER_TICKS, 0.0F, 1.0F);
    }
}
