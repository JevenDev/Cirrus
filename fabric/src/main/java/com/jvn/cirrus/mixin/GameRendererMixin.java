package com.jvn.cirrus.mixin;

import com.jvn.cirrus.client.CirrusCloudMode;
import com.jvn.cirrus.client.CirrusEndSkyRenderer;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.world.level.Level;
import com.jvn.cirrus.client.compat.polytone.SunbathingLegacyPostCompat;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import com.jvn.cirrus.client.CirrusSky;
import com.jvn.cirrus.client.CirrusTimeTransition;
import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.client.compat.shaderpacks.CirrusShaderPackCompat;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Shadow @Final private CrossFrameResourcePool resourcePool;

    @Inject(method = "renderLevel", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/LevelRenderer;renderLevel(Lcom/mojang/blaze3d/resource/GraphicsResourceAllocator;Lnet/minecraft/client/DeltaTracker;ZLnet/minecraft/client/Camera;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lorg/joml/Matrix4f;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;Lorg/joml/Vector4f;Z)V",
            shift = At.Shift.AFTER
    ))
    private void cirrus$renderSunbathing(DeltaTracker deltaTracker, CallbackInfo ci) {
        if (!CirrusShaderPackCompat.disablesAllEffects()) {
            SunbathingLegacyPostCompat.render(resourcePool, deltaTracker.getGameTimeDeltaPartialTick(false));
        }
    }

    @WrapOperation(method = "renderLevel", at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/BossHealthOverlay;shouldCreateWorldFog()Z"
    ))
    private boolean cirrus$replaceEndBossFog(BossHealthOverlay overlay, Operation<Boolean> original) {
        boolean bossFog = original.call(overlay);
        ClientLevel level = Minecraft.getInstance().level;
        return bossFog && !(CirrusSky.enabled(level) && Level.END.equals(level.dimension())
                && (CirrusEndSkyRenderer.skyEnabled() || CirrusEndSkyRenderer.veilEnabled()));
    }

    @Inject(method = "renderLevel", at = @At("HEAD"))
    private void cirrus$beginTimeTransitionFrame(DeltaTracker deltaTracker, CallbackInfo ci) {
        CirrusShaderPackCompat.beginFrame();
        DistantHorizonsCompat.beginFrame();
        ClientLevel level = Minecraft.getInstance().level;
        if (level != null) {
            CirrusTimeTransition.beginFrame(level);
        }
    }

    @Inject(method = "renderLevel", at = @At("RETURN"))
    private void cirrus$endTimeTransitionFrame(DeltaTracker deltaTracker, CallbackInfo ci) {
        CirrusTimeTransition.endFrame();
        CirrusShaderPackCompat.endFrame();
    }

    @Inject(method = "getDepthFar", at = @At("RETURN"), cancellable = true)
    private void cirrus$keepCloudsInsideProjection(CallbackInfoReturnable<Float> cir) {
        boolean cirrusCloudsActive = CirrusCloudMode.isActive(
                Minecraft.getInstance().options.getCloudsType()
        );
        cir.setReturnValue(Math.max(
                cir.getReturnValueF(),
                CirrusSky.minimumFarPlane(cirrusCloudsActive)
        ));
    }
}
