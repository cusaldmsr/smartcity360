package com.urbantech.smartcity360.composite;

/** Leaf: has no children and does the real work itself. */
public class Building implements CityComponent {
    private final String id, name;
    private final double usageKwh;
    private boolean powered = true;

    public Building(String id, String name, double usageKwh) {
        this.id = id; this.name = name; this.usageKwh = usageKwh;
    }

    @Override public String getId() { return id; }
    @Override public String getName() { return name; }
    @Override public ZoneType getType() { return ZoneType.BUILDING; }

    @Override public void shutdownPower() { powered = false; }
    @Override public void restorePower() { powered = true; }
    @Override public double reportUsage() { return powered ? usageKwh : 0; }
    @Override public int countBuildings() { return 1; }
    @Override public PowerStatus getPowerStatus() { return powered ? PowerStatus.ON : PowerStatus.OFF; }
}
