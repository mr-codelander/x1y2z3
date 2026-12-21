package com.witchone.client.util;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import org.lwjgl.input.Keyboard;

public final class KeyBindings {
    public static KeyBinding MODULES;
    public static KeyBinding HUD_EDITOR;
    public static KeyBinding ZOOM;

    private static boolean registered;

    private KeyBindings() {}

    public static void register() {
        if (registered) return;
        registered = true;

        MODULES = new KeyBinding("key.witchone.modules", Keyboard.KEY_RSHIFT, "key.categories.witchone");
        HUD_EDITOR = new KeyBinding("key.witchone.hud", Keyboard.KEY_RMENU, "key.categories.witchone");
        ZOOM = new KeyBinding("key.witchone.zoom", Keyboard.KEY_C, "key.categories.witchone");

        ClientRegistry.registerKeyBinding(MODULES);
        ClientRegistry.registerKeyBinding(HUD_EDITOR);
        ClientRegistry.registerKeyBinding(ZOOM);
    }
}
