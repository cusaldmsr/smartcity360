package com.urbantech.smartcity360.chain;

public class SupervisorHandler extends ComplaintHandler {
    @Override public String roleName() { return "Supervisor"; }
    @Override public int maxSeverity() { return Severity.SUPERVISOR_MAX; }
    @Override protected String resolution(Complaint c) {
        return "Serious issue. Field supervisor team assigned for: " + c.getCategory();
    }
}
