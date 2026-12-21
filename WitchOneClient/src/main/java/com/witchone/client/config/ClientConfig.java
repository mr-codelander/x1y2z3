package com.witchone.client.config;

import com.witchone.client.module.ModuleManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Properties;

public final class ClientConfig {
    private static final Properties PROPERTIES = new Properties();
    private static File configFile;

    public static int hudX = 8;
    public static int hudY = 8;
    public static boolean hudBackground = true;

    private ClientConfig() {}

    public static void load(File file) {
        configFile = file;
        if (configFile.isFile()) {
            FileInputStream input = null;
            try {
                input = new FileInputStream(configFile);
                PROPERTIES.load(input);
            } catch (Exception ignored) {
            } finally {
                if (input != null) {
                    try { input.close(); } catch (Exception ignored) {}
                }
            }
        }

        hudX = parseInt(PROPERTIES.getProperty("hud.x"), 8);
        hudY = parseInt(PROPERTIES.getProperty("hud.y"), 8);
        hudBackground = Boolean.parseBoolean(PROPERTIES.getProperty("hud.background", "true"));
        ModuleManager.load(PROPERTIES);
    }

    public static synchronized void save() {
        if (configFile == null) return;
        PROPERTIES.setProperty("hud.x", Integer.toString(hudX));
        PROPERTIES.setProperty("hud.y", Integer.toString(hudY));
        PROPERTIES.setProperty("hud.background", Boolean.toString(hudBackground));
        ModuleManager.save(PROPERTIES);

        File parent = configFile.getParentFile();
        if (parent != null && !parent.exists()) parent.mkdirs();

        FileOutputStream output = null;
        try {
            output = new FileOutputStream(configFile);
            PROPERTIES.store(output, "WitchOne Client settings");
        } catch (Exception ignored) {
        } finally {
            if (output != null) {
                try { output.close(); } catch (Exception ignored) {}
            }
        }
    }

    private static int parseInt(String value, int fallback) {
        try {
            return Integer.parseInt(value);
        } catch (Exception ignored) {
            return fallback;
        }
    }
}
