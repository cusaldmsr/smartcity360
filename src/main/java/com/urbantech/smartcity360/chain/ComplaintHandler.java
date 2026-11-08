package com.urbantech.smartcity360.chain;

/**
 * Handler: each link decides to resolve the complaint or pass it on.
 * The sender never knows which handler will finish the job.
 */
public abstract class ComplaintHandler {
    private ComplaintHandler next;

    /** Returns the handler passed in, so links can be chained fluently. */
    public ComplaintHandler setNext(ComplaintHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(Complaint c) {
        if (canHandle(c)) {
            c.addTrail(roleName(), "RESOLVED", resolution(c));
            c.markResolved(roleName());
        } else if (next != null) {
            c.addTrail(roleName(), "ESCALATED",
                    "Severity " + c.getSeverity() + " is above my limit of " + maxSeverity());
            next.handle(c);
        } else {
            c.addTrail(roleName(), "UNHANDLED",
                    "Severity " + c.getSeverity() + " is above my limit of " + maxSeverity()
                            + " and there is no higher level");
            c.markUnhandled();
        }
    }

    protected boolean canHandle(Complaint c) { return c.getSeverity() <= maxSeverity(); }

    public abstract String roleName();
    public abstract int maxSeverity();
    protected abstract String resolution(Complaint c);
}
