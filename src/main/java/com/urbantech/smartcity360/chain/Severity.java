package com.urbantech.smartcity360.chain;

/** Named constants instead of magic numbers (an anti-pattern we deliberately avoid). */
public final class Severity {
    public static final int MIN = 1;
    public static final int LOCAL_STAFF_MAX = 3;
    public static final int SUPERVISOR_MAX = 7;
    public static final int CITY_MANAGER_MAX = 10;   // also the overall maximum
    private Severity() { }
}
