package com.urbantech.smartcity360.flyweight;

import java.util.Arrays;

/**
 * Flyweight: holds the INTRINSIC (shared, immutable) state that is identical for
 * thousands of lights. One instance is shared by every light of that kind.
 */
public final class StreetLightType {
    public static final int FIRMWARE_PROFILE_BYTES = 512;   // simulated heavy shared configuration

    private final String model;
    private final int wattage;
    private final String bulbType;
    private final String schedule;
    private final byte[] firmwareProfile;

    StreetLightType(String model, int wattage, String bulbType, String schedule) {
        this.model = model; this.wattage = wattage; this.bulbType = bulbType; this.schedule = schedule;
        this.firmwareProfile = new byte[FIRMWARE_PROFILE_BYTES];
        Arrays.fill(firmwareProfile, (byte) wattage);
    }

    public String getModel() { return model; }
    public int getWattage() { return wattage; }
    public String getBulbType() { return bulbType; }
    public String getSchedule() { return schedule; }
    public int getFirmwareSize() { return firmwareProfile.length; }
}
