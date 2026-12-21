package com.witchone.client.module;

public enum FeatureStatus {
    READY("READY"),
    EXPERIMENTAL("EXPERIMENTAL"),
    PLANNED("IN DEVELOPMENT");

    private final String label;

    FeatureStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
