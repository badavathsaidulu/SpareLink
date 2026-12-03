package com.sparelink.model;

public enum ProductCondition {
    NEW("New"),
    USED_EXCELLENT("Used - Excellent"),
    USED_GOOD("Used - Good"),
    USED_FAIR("Used - Fair"),
    REFURBISHED("Refurbished");

    private final String label;

    ProductCondition(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
