package com.urbantech.smartcity360.decorator;

/**
 * Base Decorator: holds the wrapped DataStream and uses the Template Method idea.
 * process() always delegates inward first, then applies this layer's transformation.
 */
public abstract class StreamDecorator implements DataStream {
    protected final DataStream wrapped;
    private String lastOutput;               // lets the UI show what each layer produced

    protected StreamDecorator(DataStream wrapped) { this.wrapped = wrapped; }

    @Override
    public final String process(String data) {
        lastOutput = apply(wrapped.process(data));
        return lastOutput;
    }

    @Override
    public String describe() { return wrapped.describe() + " -> " + layerName(); }

    public DataStream getWrapped() { return wrapped; }
    public String getLastOutput() { return lastOutput; }

    protected abstract String apply(String input);
    public abstract String layerName();
}
