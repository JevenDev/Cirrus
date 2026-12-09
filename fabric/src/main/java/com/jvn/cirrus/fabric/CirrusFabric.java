package com.jvn.cirrus.fabric;

import com.jvn.cirrus.Cirrus;
import net.fabricmc.api.ClientModInitializer;

public final class CirrusFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        Cirrus.init();
    }
}
