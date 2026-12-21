package com.witchone.client.module;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;

public final class ModuleManager {
    private static final List<ClientModule> MODULES = new ArrayList<ClientModule>();
    private static boolean initialized;

    private ModuleManager() {}

    public static void registerDefaults() {
        if (initialized) return;
        initialized = true;

        // HUD and diagnostics
        add("cps", "CPS", "Counts left and right mouse clicks per second.", ModuleCategory.HUD, FeatureStatus.READY, true);
        add("fps", "FPS", "Displays the current frame rate.", ModuleCategory.HUD, FeatureStatus.READY, true);
        add("keystrokes", "Keystrokes", "Shows WASD, jump and mouse-button input.", ModuleCategory.HUD, FeatureStatus.READY, true);
        add("coordinates", "Coordinates", "Displays XYZ coordinates.", ModuleCategory.HUD, FeatureStatus.READY, true);
        add("ping", "Ping", "Displays the current connection latency.", ModuleCategory.HUD, FeatureStatus.READY, true);
        add("potions", "Potion Effects", "Lists active potion effects and their duration.", ModuleCategory.HUD, FeatureStatus.READY, true);
        add("scoreboard", "Scoreboard", "Adds a compact client-side scoreboard readout.", ModuleCategory.HUD, FeatureStatus.READY, false);
        add("bossbar", "Boss Bar", "Custom boss-bar layout and visibility controls.", ModuleCategory.HUD, FeatureStatus.PLANNED, false);
        add("tnttimer", "TNT Timer", "Shows the fuse of the nearest primed TNT.", ModuleCategory.HUD, FeatureStatus.READY, true);

        // Visual modules
        add("hitboxplus", "Hitbox+", "Enhanced visible entity outlines; does not change hit detection.", ModuleCategory.VISUAL, FeatureStatus.EXPERIMENTAL, false);
        add("crosshair", "Crosshair", "Replaces the vanilla crosshair with a compact purple cross.", ModuleCategory.VISUAL, FeatureStatus.READY, false);
        add("blockoverlay", "Block Overlay", "Custom block-selection overlay.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("fullbright", "FullBright", "Temporarily raises client gamma while enabled.", ModuleCategory.VISUAL, FeatureStatus.READY, false);
        add("motionblur", "Motion Blur+", "Frame-history blur with renderer and GPU compatibility fallback.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("particles", "Particles", "Custom particle controls and presets.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("glintcolor", "Glint Color", "Custom enchantment-glint colors.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("hitcolor", "Hit Color", "Custom hit feedback color.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("nametag", "Nametag", "Nametag layout and background options.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("tab", "Tab", "Custom player-list layout and transparent background option.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);
        add("chat", "Chat", "Chat layout and transparent background option.", ModuleCategory.VISUAL, FeatureStatus.PLANNED, false);

        // Animation modules
        add("oldanimations", "Old Animations", "Legacy first-person animation transforms.", ModuleCategory.ANIMATION, FeatureStatus.PLANNED, false);
        add("animations", "Animations", "Animation presets and toggles.", ModuleCategory.ANIMATION, FeatureStatus.PLANNED, false);
        add("itemphysics", "Item Physics", "World-item rotation and drop physics.", ModuleCategory.ANIMATION, FeatureStatus.PLANNED, false);

        // World and utility
        add("zoom", "Zoom", "Hold C to zoom while this module is enabled.", ModuleCategory.WORLD, FeatureStatus.READY, true);
        add("timechanger", "Time Changer", "Applies a local visual time override where the world permits it.", ModuleCategory.WORLD, FeatureStatus.READY, false);
        add("weatherchanger", "Weather Changer", "Hides local rain visuals; server weather may override it.", ModuleCategory.WORLD, FeatureStatus.READY, false);
        add("autotext", "Auto Text", "User-configured, manually triggered chat text.", ModuleCategory.MISC, FeatureStatus.PLANNED, false);

        // Combat-related configuration and account/server placeholders
        add("hitdelayfix", "Hit Delay Fix", "Compatibility setting for legacy client input timing.", ModuleCategory.COMBAT, FeatureStatus.PLANNED, false);
        add("cosmetics", "WitchOne Cosmetics", "Waiting for the WitchOne cosmetics service/API.", ModuleCategory.ACCOUNT, FeatureStatus.PLANNED, false);
    }

    private static void add(String id, String name, String description,
                            ModuleCategory category, FeatureStatus status,
                            boolean defaultEnabled) {
        MODULES.add(new ClientModule(id, name, description, category, status, defaultEnabled));
    }

    public static List<ClientModule> getModules() {
        return Collections.unmodifiableList(MODULES);
    }

    public static List<ClientModule> getModules(ModuleCategory category) {
        List<ClientModule> result = new ArrayList<ClientModule>();
        for (ClientModule module : MODULES) {
            if (module.getCategory() == category) result.add(module);
        }
        return result;
    }

    public static ClientModule get(String id) {
        for (ClientModule module : MODULES) {
            if (module.getId().equalsIgnoreCase(id)) return module;
        }
        return null;
    }

    public static boolean isEnabled(String id) {
        ClientModule module = get(id);
        return module != null && module.isEnabled();
    }

    public static void toggle(String id) {
        ClientModule module = get(id);
        if (module == null || module.getStatus() == FeatureStatus.PLANNED) return;
        module.setEnabledInternal(!module.isEnabled());
        com.witchone.client.config.ClientConfig.save();
    }

    public static void setEnabled(String id, boolean enabled) {
        ClientModule module = get(id);
        if (module == null || module.getStatus() == FeatureStatus.PLANNED) return;
        module.setEnabledInternal(enabled);
        com.witchone.client.config.ClientConfig.save();
    }

    public static void load(Properties properties) {
        for (ClientModule module : MODULES) {
            String value = properties.getProperty("module." + module.getId());
            if (value != null && module.getStatus() != FeatureStatus.PLANNED) {
                module.setEnabledInternal(Boolean.parseBoolean(value));
            }
        }
    }

    public static void save(Properties properties) {
        for (ClientModule module : MODULES) {
            properties.setProperty("module." + module.getId(), Boolean.toString(module.isEnabled()));
        }
    }
}
