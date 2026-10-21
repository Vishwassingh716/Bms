package com.vishwas.bms.types;

public enum CompanySize {
    SIZE_1_10("1-10"),
    SIZE_11_20("11-20"),
    SIZE_21_50("21-50"),
    SIZE_51_100("51-100");

    private final String label;

    CompanySize(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
