package com.jvn.cirrus.mixin.compat.polytone;

import com.jvn.cirrus.client.compat.fog.FogModCompat;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "net.mehvahdjukaar.polytone.content.dimension.DimensionEffectsManager", remap = false)
public abstract class DimensionEffectsManagerMixin {
    @ModifyReturnValue(method = "modifyFogColor", at = @At("RETURN"), require = 0)
    private Vec3 cirrus$trackPackFogColor(Vec3 color) {
        if (color != null) {
            FogModCompat.markPackFogColor();
        }
        return color;
    }
}
