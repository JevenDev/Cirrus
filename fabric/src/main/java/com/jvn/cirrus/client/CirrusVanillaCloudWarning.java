package com.jvn.cirrus.client;

import com.jvn.cirrus.client.compat.distanthorizons.DistantHorizonsCompat;
import com.jvn.cirrus.config.CirrusConfig;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;

public final class CirrusVanillaCloudWarning {
    private static final String ENABLE_COMMAND = "cirrus-enable-vanilla-clouds";
    private static final String IGNORE_COMMAND = "cirrus-ignore-vanilla-cloud-warning";

    private static boolean warningShown;

    private CirrusVanillaCloudWarning() {
    }

    public static void init() {
        if (DistantHorizonsCompat.isLoaded()) {
            return;
        }

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal(ENABLE_COMMAND)
                    .executes(context -> enableClouds(Minecraft.getInstance().options)));
            dispatcher.register(ClientCommandManager.literal(IGNORE_COMMAND)
                    .executes(context -> ignoreWarning()));
        });
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> warningShown = false);
        ClientTickEvents.END_CLIENT_TICK.register(CirrusVanillaCloudWarning::tick);
    }

    private static void tick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || !CirrusConfig.VANILLA_CLOUD_WARNING_ENABLED.get()
                || minecraft.options.cloudStatus().get() != CloudStatus.OFF) {
            warningShown = false;
            return;
        }
        if (warningShown) {
            return;
        }

        warningShown = true;
        player.displayClientMessage(Component.translatable(
                "cirrus.clouds.warning",
                Component.translatable("cirrus.clouds.warning.off").withStyle(ChatFormatting.RED, ChatFormatting.BOLD),
                link(ENABLE_COMMAND, 0x00FF00),
                link(IGNORE_COMMAND, ChatFormatting.YELLOW.getColor())
        ), false);
    }

    private static Component link(String command, int color) {
        return Component.translatable("cirrus.clouds.warning.here")
                .withStyle(style -> style.withColor(color).withUnderlined(true)
                        .withClickEvent(new ClickEvent.RunCommand("/" + command)));
    }

    private static int enableClouds(Options options) {
        if (options.cloudStatus().get() == CloudStatus.OFF) {
            options.cloudStatus().set(CloudStatus.FANCY);
            options.save();
        }
        return 1;
    }

    private static int ignoreWarning() {
        CirrusConfig.VANILLA_CLOUD_WARNING_ENABLED.set(false);
        CirrusConfig.SPEC.save();
        return 1;
    }
}
