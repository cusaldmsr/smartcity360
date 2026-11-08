package com.urbantech.smartcity360.interpreter;

/** Thrown when a valid rule cannot be evaluated (missing variable, wrong value type). */
public class EvaluationException extends RuntimeException {
    public EvaluationException(String message) { super(message); }
}
