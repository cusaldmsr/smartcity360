package com.urbantech.smartcity360.flyweight;

import java.util.Arrays;

/**
 * Baseline WITHOUT the pattern: every light stores its own copy of the shared
 * configuration. Used only to measure what Flyweight saves.
 */
public class NaiveStreetLight {
    private final int id;
    private final double latitude, longitude;
    private boolean on;
    private final String model, bulbType, schedule;
    private final int wattage;
    private final byte[] firmwareProfile;

    public NaiveStreetLight(int id, double latitude, double longitude,
                            String model, int wattage, String bulbType, String schedule) {
        this.id = id; this.latitude = latitude; this.longitude = longitude;
        this.model = new String(model); this.bulbType = new String(bulbType);   // duplicated per object
        this.schedule = new String(schedule); this.wattage = wattage;
        this.firmwareProfile = new byte[StreetLightType.FIRMWARE_PROFILE_BYTES];
        Arrays.fill(firmwareProfile, (byte) wattage);
    }

    public int getId() { return id; }
    public boolean isOn() { return on; }
}
