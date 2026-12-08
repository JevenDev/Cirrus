package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusSkyPalette;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DimensionSpecialEffects.class)
public abstract class DimensionSpecialEffectsMixin {
    @ModifyReturnValue(method = "getSunriseColor", at = @At("RETURN"))
    private float[] cirrus$tintTwilightGlow(float[] original, float timeOfDay, float partialTick) {
        if (original == null || !CirrusSky.gradientsEnabled()) {
            return original;
        }
        ClientLevel level = Minecraft.getInstance().level;
        if (!CirrusSky.enabled(level) || level.effects() != (Object)this
                || level.effects().skyType() != DimensionSpecialEffects.SkyType.NORMAL) {
            return original;
        }
        return CirrusSkyPalette.twilightGlow(level, partialTick, original);
    }
}
