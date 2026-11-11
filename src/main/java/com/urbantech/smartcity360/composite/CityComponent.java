package com.urbantech.smartcity360.composite;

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
