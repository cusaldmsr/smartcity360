package com.urbantech.smartcity360.flyweight;

/**
 * Context object: holds the EXTRINSIC (unique) state of one physical light and a
 * reference to the shared flyweight. Only a few dozen bytes per light.
 */
public class StreetLight {
    private final int id;
    private final double latitude, longitude;
    private boolean on;
    private final StreetLightType type;       // shared, never copied

    public StreetLight(int id, double latitude, double longitude, StreetLightType type) {
        this.id = id; this.latitude = latitude; this.longitude = longitude; this.type = type;
    }

    public void switchOn() { on = true; }
    public void switchOff() { on = false; }

    public int getId() { return id; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public boolean isOn() { return on; }
    public StreetLightType getType() { return type; }

    /** Shared data is read from the flyweight, unique data from this object. */
    public String describe() {
        return String.format("Light #%d [%s, %dW] at (%.4f, %.4f) is %s",
                id, type.getModel(), type.getWattage(), latitude, longitude, on ? "ON" : "OFF");
    }
}
