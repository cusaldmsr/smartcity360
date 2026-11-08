package com.urbantech.smartcity360.decorator;

/** Concrete Component: the core logic. It is never modified when new layers are added. */
public class EnergyMeterStream implements DataStream {
    private final String meterId;

    public EnergyMeterStream(String meterId) { this.meterId = meterId; }

    @Override
    public String process(String data) {
        return "meter=" + meterId + ";reading=" + data;
    }

    @Override
    public String describe() { return "EnergyMeterStream"; }
}
