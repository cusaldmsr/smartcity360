package com.urbantech.smartcity360.chain;

public class LocalStaffHandler extends ComplaintHandler {
    @Override public String roleName() { return "Local Staff"; }
    @Override public int maxSeverity() { return Severity.LOCAL_STAFF_MAX; }
    @Override protected String resolution(Complaint c) {
        return "Routine issue. Local crew dispatched for: " + c.getCategory();
    }
}
