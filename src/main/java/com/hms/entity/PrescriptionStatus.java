package com.hms.entity;

public enum PrescriptionStatus {
    DRAFT("Draft"),
    ISSUED("Issued"),
    DISPENSED("Dispensed");

    private final String displayName;

    PrescriptionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
