package com.urbantech.smartcity360.interpreter;

/** Thrown when a rule is not valid in the policy language. Carries the error position. */
public class ParseException extends RuntimeException {
    private final int position;
    public ParseException(String message, int position) { super(message); this.position = position; }
    public int getPosition() { return position; }
}
