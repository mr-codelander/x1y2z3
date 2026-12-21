package com.witchone.client.module;

public enum ModuleCategory {
    HUD("HUD"),
    VISUAL("Visual"),
    ANIMATION("Animation"),
    WORLD("World"),
    COMBAT("Combat"),
    MISC("Misc"),
    ACCOUNT("Account");

    private final String displayName;

    ModuleCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
