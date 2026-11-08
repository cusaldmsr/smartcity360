package com.urbantech.smartcity360.chain;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The request object that travels along the chain, collecting an audit trail. */
public class Complaint {
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

    /** One step in the escalation trail (traceability). */
    public static class TrailEntry {
        private final String handler, action, note, time;
        TrailEntry(String handler, String action, String note) {
            this.handler = handler; this.action = action; this.note = note;
            this.time = LocalDateTime.now().format(FMT);
        }
        public String getHandler() { return handler; }
        public String getAction() { return action; }
        public String getNote() { return note; }
        public String getTime() { return time; }
        public String getBadge() {
            return switch (action) { case "RESOLVED" -> "success"; case "ESCALATED" -> "warning"; default -> "danger"; };
        }
    }

    private final int id;
    private final String resident, category, description, submittedAt;
    private final int severity;
    private ComplaintStatus status = ComplaintStatus.OPEN;
    private String resolvedBy = "-";
    private final List<TrailEntry> trail = new ArrayList<>();

    public Complaint(int id, String resident, String category, String description, int severity) {
        this.id = id; this.resident = resident; this.category = category;
        this.description = description; this.severity = severity;
        this.submittedAt = LocalDateTime.now().format(FMT);
    }

    public void addTrail(String handler, String action, String note) {
        trail.add(new TrailEntry(handler, action, note));
    }
    public void markResolved(String by) { status = ComplaintStatus.RESOLVED; resolvedBy = by; }
    public void markUnhandled() { status = ComplaintStatus.UNHANDLED; }

    public int getId() { return id; }
    public String getResident() { return resident; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public int getSeverity() { return severity; }
    public String getSubmittedAt() { return submittedAt; }
    public ComplaintStatus getStatus() { return status; }
    public String getResolvedBy() { return resolvedBy; }
    public List<TrailEntry> getTrail() { return Collections.unmodifiableList(trail); }
    public String getBadge() {
        return switch (status) { case RESOLVED -> "success"; case UNHANDLED -> "danger"; case OPEN -> "secondary"; };
    }
}
