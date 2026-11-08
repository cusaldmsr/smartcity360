package com.urbantech.smartcity360.composite;

/**
 * Component: the uniform interface for leaves (Building) and composites (Zone).
 * Client code calls these methods without caring which level it is talking to.
 */
public interface CityComponent {
    String getId();
    String getName();
    ZoneType getType();

    void shutdownPower();
    void restorePower();
    double reportUsage();          // kWh
    int countBuildings();
    PowerStatus getPowerStatus();
}
