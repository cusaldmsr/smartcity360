package com.urbantech.smartcity360.chain;

public class CityManagerHandler extends ComplaintHandler {
    @Override public String roleName() { return "City Manager"; }
    @Override public int maxSeverity() { return Severity.CITY_MANAGER_MAX; }
    @Override protected String resolution(Complaint c) {
        return "Critical issue. Emergency response authorised for: " + c.getCategory();
    }
}
