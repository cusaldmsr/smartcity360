package com.urbantech.smartcity360.service;

import com.urbantech.smartcity360.decorator.*;

import java.util.ArrayList;
import java.util.List;

/** Builds the decorator chain dynamically from the user's choices. */
public class EnergyStreamService {

    /** One row in the result table. */
    public static class Step {
        private final String layer, output;
        private final int length;
        public Step(String layer, String output) {
            this.layer = layer; this.output = output; this.length = output.length();
        }
        public String getLayer() { return layer; }
        public String getOutput() { return output; }
        public int getLength() { return length; }
    }

    public static class Result {
        private final String chain;
        private final List<Step> steps;
        public Result(String chain, List<Step> steps) { this.chain = chain; this.steps = steps; }
        public String getChain() { return chain; }
        public List<Step> getSteps() { return steps; }
    }

    /** Layers are applied inside-out in this order: Compression, Encryption, Authentication. */
    public Result run(String meterId, String reading, boolean compress, boolean encrypt, boolean authenticate) {
        DataStream stream = new EnergyMeterStream(meterId);          // core, untouched
        if (compress)     stream = new CompressionDecorator(stream);
        if (encrypt)      stream = new EncryptionDecorator(stream);
        if (authenticate) stream = new AuthenticationDecorator(stream);

        String finalOutput = stream.process(reading);

        // Walk the chain from the outermost decorator inward to collect each layer's output
        List<Step> reversed = new ArrayList<>();
        DataStream cursor = stream;
        while (cursor instanceof StreamDecorator d) {
            reversed.add(new Step(d.layerName(), d.getLastOutput()));
            cursor = d.getWrapped();
        }
        List<Step> steps = new ArrayList<>();
        steps.add(new Step("Core (EnergyMeterStream)", cursor.process(reading)));
        for (int i = reversed.size() - 1; i >= 0; i--) steps.add(reversed.get(i));

        return new Result(stream.describe(), steps);
    }
}
