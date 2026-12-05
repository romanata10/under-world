package com.underworld.mod.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.underworld.mod.client.gui.ScarePanelScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.lwjgl.glfw.GLFW;

/**
 * The two ways into the scare panel that do not need a permission, a server or a cheat.
 *
 * <p>F9 opens it from anywhere in the game, and {@code /scares} works as an ordinary client
 * command even on a server that has never heard of this mod. That matters because the events
 * themselves are entirely client side - only the trigger was locked behind a server command.
 */
public final class ClientScareKeys {
    /** Registered in the vanilla Controls screen, so it can be rebound. */
    private static KeyMapping openPanel;

    private ClientScareKeys() {}

    /** Registered explicitly from the mod event bus, like every other client hook. */
    public static void registerKeys(final RegisterKeyMappingsEvent event) {
        openPanel = new KeyMapping("key.under_world.scares", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_F9, "key.categories.under_world");
        event.register(openPanel);
    }

    @SubscribeEvent
    public static void onKey(final InputEvent.Key event) {
        if (openPanel == null || event.getAction() != GLFW.GLFW_PRESS) {
            return;
        }
        if (InputConstants.getKey(event.getKey(), event.getScanCode())
                .equals(openPanel.getKey())) {
            open();
        }
    }

    @SubscribeEvent
    public static void onClientCommands(final RegisterClientCommandsEvent event) {
        event.getDispatcher().register(
                net.minecraft.commands.Commands.literal("scares")
                        .executes(ctx -> {
                            open();
                            return 1;
                        }));
    }

    /** Opens the panel over whatever is on screen, or over nothing at all. */
    public static void open() {
        Minecraft mc = Minecraft.getInstance();
        mc.setScreen(new ScarePanelScreen(mc.screen));
    }
}
