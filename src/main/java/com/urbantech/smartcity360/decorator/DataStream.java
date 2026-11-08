package com.urbantech.smartcity360.decorator;

/** Component: common interface for the core stream and every decorator. */
public interface DataStream {
    String process(String data);
    String describe();
}
