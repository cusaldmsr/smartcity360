package com.urbantech.smartcity360.service;

import com.urbantech.smartcity360.flyweight.NaiveStreetLight;
import com.urbantech.smartcity360.flyweight.StreetLight;
import com.urbantech.smartcity360.flyweight.StreetLightType;
import com.urbantech.smartcity360.flyweight.StreetLightTypeFactory;

import java.util.*;

/** Generates a fleet of lights with and without Flyweight and measures the difference. */
public class StreetLightService {
    private static final StreetLightService INSTANCE = new StreetLightService();
    public static StreetLightService getInstance() { return INSTANCE; }

    public static final int MAX_LIGHTS = 100_000;

    private static final Object[][] CATALOGUE = {
        {"LED-100", 100, "LED warm white", "18:00-06:00"},
        {"LED-60",   60, "LED cool white", "19:00-05:30"},
        {"SOD-150", 150, "High-pressure sodium", "18:30-06:00"},
        {"SOL-40",   40, "Solar LED", "dusk-dawn"},
    };

    /** Result of one generate-and-compare run. */
    public static class Comparison {
        private final int lights, types;
        private final long flyBytes, naiveBytes, lookups, hits;
        private final double flyMs, naiveMs;
        private final boolean naiveSkipped;

        Comparison(int lights, int types, long flyBytes, long naiveBytes, double flyMs, double naiveMs,
                   long lookups, long hits, boolean naiveSkipped) {
            this.lights = lights; this.types = types; this.flyBytes = flyBytes; this.naiveBytes = naiveBytes;
            this.flyMs = flyMs; this.naiveMs = naiveMs; this.lookups = lookups; this.hits = hits;
            this.naiveSkipped = naiveSkipped;
        }
        public int getLights() { return lights; }
        public int getTypes() { return types; }
        public String getFlyMb() { return mb(flyBytes); }
        public String getNaiveMb() { return mb(naiveBytes); }
        public String getFlyBytesPerLight() { return String.format("%.0f", (double) flyBytes / lights); }
        public String getNaiveBytesPerLight() { return String.format("%.0f", (double) naiveBytes / lights); }
        public String getSavingPct() {
            return naiveBytes <= 0 ? "n/a" : String.format("%.1f", 100.0 * (naiveBytes - flyBytes) / naiveBytes);
        }
        public int getFlyBar() { return naiveBytes <= 0 ? 100 : (int) Math.max(2, Math.min(100, 100.0 * flyBytes / naiveBytes)); }
        public String getFlyMs() { return String.format("%.1f", flyMs); }
        public String getNaiveMs() { return String.format("%.1f", naiveMs); }
        public long getLookups() { return lookups; }
        public long getHits() { return hits; }
        public String getHitRatio() { return lookups == 0 ? "0" : String.format("%.3f", 100.0 * hits / lookups); }
        public boolean isNaiveSkipped() { return naiveSkipped; }
        private static String mb(long b) { return String.format("%.2f", Math.max(0, b) / (1024.0 * 1024.0)); }
    }

    public static class TypeRow {
        private final StreetLightType type; private final long count;
        TypeRow(StreetLightType type, long count) { this.type = type; this.count = count; }
        public String getModel() { return type.getModel(); }
        public int getWattage() { return type.getWattage(); }
        public String getBulbType() { return type.getBulbType(); }
        public String getSchedule() { return type.getSchedule(); }
        public int getFirmwareSize() { return type.getFirmwareSize(); }
        public long getCount() { return count; }
    }

    private StreetLightTypeFactory factory = new StreetLightTypeFactory();
    private List<StreetLight> fleet = new ArrayList<>();
    private Comparison last;

    private StreetLightService() { }

    public synchronized Comparison generate(int n, boolean compareNaive) {
        if (n < 1 || n > MAX_LIGHTS) throw new IllegalArgumentException("Choose between 1 and " + MAX_LIGHTS + " lights");

        fleet = new ArrayList<>();                 // release the previous run
        factory = new StreetLightTypeFactory();
        long m0 = usedMemory();

        // ---- with Flyweight ----
        long t0 = System.nanoTime();
        List<StreetLight> lights = new ArrayList<>(n);
        Random rnd = new Random(42);
        for (int i = 1; i <= n; i++) {
            Object[] c = CATALOGUE[rnd.nextInt(CATALOGUE.length)];
            StreetLightType type = factory.get((String) c[0], (Integer) c[1], (String) c[2], (String) c[3]);
            lights.add(new StreetLight(i, 40 + rnd.nextDouble(), -75 + rnd.nextDouble(), type));
        }
        double flyMs = (System.nanoTime() - t0) / 1e6;
        fleet = lights;
        long m1 = usedMemory();
        long flyBytes = m1 - m0;

        // ---- without Flyweight (baseline) ----
        long naiveBytes = 0; double naiveMs = 0; boolean skipped = !compareNaive;
        if (compareNaive) {
            List<NaiveStreetLight> naive = null;
            try {
                long t1 = System.nanoTime();
                naive = new ArrayList<>(n);
                Random rnd2 = new Random(42);
                for (int i = 1; i <= n; i++) {
                    Object[] c = CATALOGUE[rnd2.nextInt(CATALOGUE.length)];
                    naive.add(new NaiveStreetLight(i, 40 + rnd2.nextDouble(), -75 + rnd2.nextDouble(),
                            (String) c[0], (Integer) c[1], (String) c[2], (String) c[3]));
                }
                naiveMs = (System.nanoTime() - t1) / 1e6;
                naiveBytes = usedMemory() - m1;
            } catch (OutOfMemoryError e) {
                naive = null;
                skipped = true;
            }
            if (naive != null) naive.clear();      // baseline is thrown away
        }

        last = new Comparison(n, factory.typeCount(), flyBytes, naiveBytes, flyMs, naiveMs,
                factory.getLookups(), factory.getHits(), skipped);
        return last;
    }

    public synchronized Comparison getLast() { return last; }

    public synchronized List<TypeRow> typeRows() {
        Map<StreetLightType, Long> counts = new IdentityHashMap<>();
        for (StreetLight l : fleet) counts.merge(l.getType(), 1L, Long::sum);
        List<TypeRow> rows = new ArrayList<>();
        counts.forEach((t, c) -> rows.add(new TypeRow(t, c)));
        rows.sort(Comparator.comparing(TypeRow::getModel));
        return rows;
    }

    public synchronized List<StreetLight> sample(int max) {
        return new ArrayList<>(fleet.subList(0, Math.min(max, fleet.size())));
    }

    public synchronized int fleetSize() { return fleet.size(); }
    public synchronized long litCount() { return fleet.stream().filter(StreetLight::isOn).count(); }

    public synchronized String switchAll(boolean on) {
        if (fleet.isEmpty()) throw new IllegalArgumentException("Generate lights first");
        fleet.forEach(on ? StreetLight::switchOn : StreetLight::switchOff);
        return "All " + fleet.size() + " lights switched " + (on ? "ON" : "OFF") + ".";
    }

    private static long usedMemory() {
        Runtime rt = Runtime.getRuntime();
        for (int i = 0; i < 3; i++) {
            System.gc();
            try { Thread.sleep(60); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
        }
        return rt.totalMemory() - rt.freeMemory();
    }
}
