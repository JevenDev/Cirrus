package com.jvn.cirrus.client;

import com.jvn.cirrus.config.CirrusConfig;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import com.jvn.cirrus.platform.CirrusTimeAccess;
import com.jvn.cirrus.client.util.CirrusEasing;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.world.clock.WorldClock;

/**
 * Smooths abrupt client-side day-time corrections for rendering without delaying
 * the authoritative time used by the rest of the client world.
 */
public final class CirrusTimeTransition {
    private static final long ABRUPT_TIME_CHANGE_TICKS = 40L;
    private static final double MIN_DURATION_TICKS = 40.0;
    private static final double MAX_DURATION_TICKS = 180.0;
    private static final double NANOS_PER_TICK = 50_000_000.0;

    private static ClientLevel trackedLevel;
    private static double dayCycleTicks = 24000.0;
    private static long lastActualDayTime;
    private static long lastGameTime;
    private static long visualDayTime;
    private static double displayedDayTime;
    private static double transitionStartDayTime;
    private static long transitionTargetDayTime;
    private static double transitionDelta;
    private static long transitionStartNanos;
    private static double transitionDurationTicks;
    private static boolean transitionActive;
    private static boolean rendering;
    private static boolean awaitingInitialTime;

    private CirrusTimeTransition() {
    }

    public static void beginFrame(ClientLevel level) {
        endFrame();

        long actualDayTime = level.getDefaultClockTime();
        long gameTime = level.getGameTime();
        if (CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_TIME_TRANSITIONS_WITH_SHADER_PACK)) {
            reset(level, actualDayTime, gameTime);
            return;
        }
        long now = System.nanoTime();
        if (!CirrusConfig.SMOOTH_TIME_TRANSITIONS.get() || trackedLevel != level
                || dayCycleTicks != CirrusDayCycle.periodTicks(level)) {
            reset(level, actualDayTime, gameTime);
        } else if (!level.dimensionType().hasFixedTime()) {
            long actualDelta = actualDayTime - lastActualDayTime;
            long gameTimeDelta = gameTime - lastGameTime;
            if (isAbruptChange(level, actualDelta, gameTimeDelta)) {
                updateTransition(lastActualDayTime, now);
                startTransition(actualDayTime, now);
            } else {
                updateTransition(actualDayTime, now);
            }
            lastActualDayTime = actualDayTime;
            lastGameTime = gameTime;
        } else {
            reset(level, actualDayTime, gameTime);
        }

        visualDayTime = Math.round(displayedDayTime);
        rendering = true;
        // cached timeline values must not cross between visual and authoritative time
        level.environmentAttributes().invalidateTickCache();
    }

    public static void endFrame() {
        if (rendering) {
            trackedLevel.environmentAttributes().invalidateTickCache();
        }
        rendering = false;
    }

    /**
     * Marks the time sync following a login or respawn as a new visual baseline.
     */
    public static void beginLevelLoad() {
        endFrame();
        trackedLevel = null;
        transitionActive = false;
        awaitingInitialTime = true;
    }

    public static void acceptServerTimeUpdate(ClientLevel level) {
        long actualDayTime = level.getDefaultClockTime();
        long gameTime = level.getGameTime();
        if (awaitingInitialTime
                || trackedLevel != level
                || dayCycleTicks != CirrusDayCycle.periodTicks(level)
                || !CirrusConfig.SMOOTH_TIME_TRANSITIONS.get()
                || CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_TIME_TRANSITIONS_WITH_SHADER_PACK)
                || level.dimensionType().hasFixedTime()) {
            awaitingInitialTime = false;
            reset(level, actualDayTime, gameTime);
            return;
        }

        long actualDelta = actualDayTime - lastActualDayTime;
        if (Math.abs(actualDelta) > ABRUPT_TIME_CHANGE_TICKS) {
            long now = System.nanoTime();
            updateTransition(lastActualDayTime, now);
            startTransition(actualDayTime, now);
        }
        lastActualDayTime = actualDayTime;
        lastGameTime = gameTime;
    }

    public static boolean isRenderingWith(Holder<WorldClock> clock) {
        return rendering
                && trackedLevel != null
                && trackedLevel.dimensionType().defaultClock()
                        .filter(defaultClock -> defaultClock.unwrapKey()
                                .map(clock::is)
                                .orElseGet(() -> defaultClock == clock
                                        || defaultClock.value() == clock.value()))
                        .isPresent();
    }

    public static boolean canUseVisualTime(ClientLevel level) {
        return level != null
                && trackedLevel == level
                && CirrusConfig.SMOOTH_TIME_TRANSITIONS.get()
                && !CirrusShaderPackCompat.disables(CirrusConfig.DISABLE_TIME_TRANSITIONS_WITH_SHADER_PACK)
                && !level.dimensionType().hasFixedTime();
    }

    public static long visualDayTime() {
        return visualDayTime;
    }

    public static double visualDayTime(ClientLevel level, float partialTick) {
        float configuredRate = CirrusTimeAccess.dayTimePerTick(level);
        double time = trackedLevel == level ? displayedDayTime : level.getDefaultClockTime();
        return interpolateTime(time, CirrusTimeAccess.dayTimeFraction(level), partialTick, configuredRate);
    }

    static double interpolateTime(double time, float fraction, float partialTick, float configuredRate) {
        double ticksPerGameTick = configuredRate < 0.0F ? 1.0 : configuredRate;
        return time + fraction + partialTick * ticksPerGameTick;
    }

    private static void reset(ClientLevel level, long actualDayTime, long gameTime) {
        trackedLevel = level;
        dayCycleTicks = CirrusDayCycle.periodTicks(level);
        lastActualDayTime = actualDayTime;
        lastGameTime = gameTime;
        visualDayTime = actualDayTime;
        displayedDayTime = actualDayTime;
        transitionActive = false;
    }

    private static boolean isAbruptChange(ClientLevel level, long actualDelta, long gameTimeDelta) {
        double expectedDelta = 0.0;
        if (gameTimeDelta > 0L) {
            float configuredRate = CirrusTimeAccess.dayTimePerTick(level);
            double ticksPerGameTick = configuredRate < 0.0F ? 1.0 : configuredRate;
            expectedDelta = gameTimeDelta * ticksPerGameTick;
        }
        return Math.abs(actualDelta - expectedDelta) > ABRUPT_TIME_CHANGE_TICKS;
    }

    private static void startTransition(long targetDayTime, long now) {
        transitionStartDayTime = displayedDayTime;
        transitionTargetDayTime = targetDayTime;
        transitionDelta = shortestDayDelta(displayedDayTime, targetDayTime);
        transitionDurationTicks = durationTicks(Math.abs(transitionDelta));
        transitionStartNanos = now;
        transitionActive = true;
    }

    private static double shortestDayDelta(double startDayTime, long targetDayTime) {
        double delta = (targetDayTime - startDayTime) % dayCycleTicks;
        double halfCycle = dayCycleTicks * 0.5;
        if (delta > halfCycle) {
            delta -= dayCycleTicks;
        } else if (delta < -halfCycle) {
            delta += dayCycleTicks;
        }
        return delta;
    }

    private static void updateTransition(long actualDayTime, long now) {
        if (!transitionActive) {
            displayedDayTime = actualDayTime;
            return;
        }

        double elapsedTicks = Math.max(0.0, (now - transitionStartNanos) / NANOS_PER_TICK);
        double progress = transitionDurationTicks <= 0.0
                ? 1.0
                : Math.min(1.0, elapsedTicks / transitionDurationTicks);
        double easedProgress = CirrusEasing.smootherstep(progress);
        double naturalTimePassed = actualDayTime - transitionTargetDayTime;
        displayedDayTime = transitionStartDayTime
                + transitionDelta * easedProgress
                + naturalTimePassed;
        if (progress >= 1.0) {
            displayedDayTime = actualDayTime;
            transitionActive = false;
        }
    }

    private static double durationTicks(double delta) {
        double nightFraction = Math.min(1.0, delta / (dayCycleTicks * 0.5));
        double baseDuration = MIN_DURATION_TICKS
                + (MAX_DURATION_TICKS - MIN_DURATION_TICKS) * nightFraction;
        return baseDuration / CirrusConfig.TIME_TRANSITION_SPEED.get();
    }
}
