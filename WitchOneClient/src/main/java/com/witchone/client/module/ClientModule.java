package com.witchone.client.module;

public final class ClientModule {
    private final String id;
    private final String name;
    private final String description;
    private final ModuleCategory category;
    private final FeatureStatus status;
    private boolean enabled;

    public ClientModule(String id, String name, String description,
                        ModuleCategory category, FeatureStatus status,
                        boolean defaultEnabled) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.category = category;
        this.status = status;
        this.enabled = defaultEnabled && status != FeatureStatus.PLANNED;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public ModuleCategory getCategory() { return category; }
    public FeatureStatus getStatus() { return status; }
    public boolean isEnabled() { return enabled; }

    void setEnabledInternal(boolean enabled) {
        this.enabled = status != FeatureStatus.PLANNED && enabled;
    }
}
