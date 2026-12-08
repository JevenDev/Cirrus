package com.jvn.cirrus.mixin.compat.distanthorizons;

import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsApiCompat;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.seibel.distanthorizons.api.interfaces.render.renderDef.IDhApiAntiAliasRenderer;
import com.seibel.distanthorizons.api.methods.events.sharedParameterObjects.DhApiRenderParam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo
@Mixin(targets = "com.seibel.distanthorizons.core.render.renderer.LodRenderer", remap = false)
public abstract class LodRendererMixin {
    // fall back to the shader event if DH moves the anti-aliasing call
    @WrapOperation(
            method = "renderTerrain",
            at = @At(
                    value = "INVOKE",
                    target = "Lcom/seibel/distanthorizons/api/interfaces/render/renderDef/IDhApiAntiAliasRenderer;"
                            + "render(Lcom/seibel/distanthorizons/api/methods/events/sharedParameterObjects/DhApiRenderParam;)V"
            ),
            require = 0
    )
    private void cirrus$renderCloudsBeforeAntiAliasing(
            IDhApiAntiAliasRenderer renderer,
            DhApiRenderParam params,
            Operation<Void> original
    ) {
        // fill the sun mask before DH's temporal filter can spread its edges into the sky
        DistantHorizonsApiCompat.renderClouds(params);
        original.call(renderer, params);
    }
}
