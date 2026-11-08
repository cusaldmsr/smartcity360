package com.urbantech.smartcity360.composite;

/** Levels of the hierarchy: City > District > Street > Building. */
public enum ZoneType {
    CITY("City"), DISTRICT("District"), STREET("Street"), BUILDING("Building");

    private final String label;
    ZoneType(String label) { this.label = label; }
    public String getLabel() { return label; }

    /** The only type a zone of this level may contain, or null for a leaf. */
    public ZoneType childType() {
        return switch (this) {
            case CITY -> DISTRICT;
            case DISTRICT -> STREET;
            case STREET -> BUILDING;
            case BUILDING -> null;
        };
    }
}
