package com.jvn.cirrus.forge;

import com.jvn.cirrus.Cirrus;
import com.jvn.cirrus.client.CirrusConfigScreen;
import com.jvn.cirrus.client.CirrusShaders;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import java.io.IOException;

@Mod(Cirrus.MOD_ID)
public final class CirrusForge {
    public CirrusForge(FMLJavaModLoadingContext context) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> Client.init(context));
    }

    private static final class Client {
        private static void init(FMLJavaModLoadingContext context) {
            Cirrus.init();
            context.registerExtensionPoint(
                    ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((minecraft, parent) -> CirrusConfigScreen.create(parent))
            );
            context.getModEventBus().addListener(CirrusForge::registerShaders);
        }
    }

    private static void registerShaders(RegisterShadersEvent event) {
        try {
            CirrusShaders.register((id, vertexFormat, onLoaded) ->
                    event.registerShader(
                            new ShaderInstance(event.getResourceProvider(), id, vertexFormat),
                            onLoaded
                    )
            );
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to register Cirrus shaders", exception);
        }
    }
}
