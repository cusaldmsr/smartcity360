package com.urbantech.smartcity360.service;

import com.urbantech.smartcity360.chain.*;

import java.util.*;

/** Stores complaints in memory and builds the handler chain from the current configuration. */
public class ComplaintService {
    private static final ComplaintService INSTANCE = new ComplaintService();
    public static ComplaintService getInstance() { return INSTANCE; }

    private final List<Complaint> complaints = new ArrayList<>();
    private int seq = 0;
    private boolean localEnabled = true, supervisorEnabled = true, managerEnabled = true;

    private ComplaintService() { }

    /** Builds the chain at runtime: the escalation path is data, not hard-coded logic. */
    private ComplaintHandler buildChain() {
        ComplaintHandler head = null, tail = null;
        List<ComplaintHandler> active = new ArrayList<>();
        if (localEnabled) active.add(new LocalStaffHandler());
        if (supervisorEnabled) active.add(new SupervisorHandler());
        if (managerEnabled) active.add(new CityManagerHandler());
        for (ComplaintHandler h : active) {
            if (head == null) head = h; else tail.setNext(h);
            tail = h;
        }
        return head;
    }

    public synchronized Complaint submit(String resident, String category, String description, String severityText) {
        if (isBlank(resident)) throw new IllegalArgumentException("Resident name is required");
        if (isBlank(description)) throw new IllegalArgumentException("Description is required");
        int severity;
        try { severity = Integer.parseInt(severityText.trim()); }
        catch (Exception e) { throw new IllegalArgumentException("Severity must be a whole number"); }
        if (severity < Severity.MIN || severity > Severity.CITY_MANAGER_MAX)
            throw new IllegalArgumentException("Severity must be between " + Severity.MIN + " and " + Severity.CITY_MANAGER_MAX);

        Complaint c = new Complaint(++seq, resident.trim(), isBlank(category) ? "General" : category.trim(),
                description.trim(), severity);
        ComplaintHandler head = buildChain();
        if (head == null) {
            c.addTrail("System", "UNHANDLED", "No handlers are enabled in the chain");
            c.markUnhandled();
        } else {
            head.handle(c);                     // the only line that touches the chain
        }
        complaints.add(c);
        return c;
    }

    public synchronized void configure(boolean local, boolean supervisor, boolean manager) {
        localEnabled = local; supervisorEnabled = supervisor; managerEnabled = manager;
    }

    public synchronized List<Complaint> newestFirst() {
        List<Complaint> copy = new ArrayList<>(complaints);
        Collections.reverse(copy);
        return copy;
    }

    public synchronized String chainDescription() {
        List<String> parts = new ArrayList<>();
        if (localEnabled) parts.add("Local Staff (1-" + Severity.LOCAL_STAFF_MAX + ")");
        if (supervisorEnabled) parts.add("Supervisor (up to " + Severity.SUPERVISOR_MAX + ")");
        if (managerEnabled) parts.add("City Manager (up to " + Severity.CITY_MANAGER_MAX + ")");
        return parts.isEmpty() ? "(empty chain)" : String.join(" -> ", parts);
    }

    public synchronized Map<String, Long> stats() {
        Map<String, Long> m = new LinkedHashMap<>();
        m.put("Total", (long) complaints.size());
        for (String role : new String[]{"Local Staff", "Supervisor", "City Manager"})
            m.put("Resolved by " + role, complaints.stream().filter(c -> role.equals(c.getResolvedBy())).count());
        m.put("Unhandled", complaints.stream().filter(c -> c.getStatus() == ComplaintStatus.UNHANDLED).count());
        return m;
    }

    public synchronized boolean isLocalEnabled() { return localEnabled; }
    public synchronized boolean isSupervisorEnabled() { return supervisorEnabled; }
    public synchronized boolean isManagerEnabled() { return managerEnabled; }

    private static boolean isBlank(String s) { return s == null || s.isBlank(); }
}
