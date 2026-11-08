package com.urbantech.smartcity360.service;

import com.urbantech.smartcity360.composite.*;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/** Holds the in-memory city tree (shared by all users) and exposes operations by node id. */
public class ZoneService {
    private static final ZoneService INSTANCE = new ZoneService();
    public static ZoneService getInstance() { return INSTANCE; }

    private final AtomicInteger seq = new AtomicInteger();
    private final Zone city;

    /** Flattened row for the JSP (JSP cannot recurse easily, so we pre-order the tree). */
    public static class Row {
        private final String id, name, typeLabel, usage, status, badge;
        private final int depth;
        private final boolean leaf, root;
        Row(CityComponent c, int depth, boolean root) {
            this.id = c.getId(); this.name = c.getName(); this.typeLabel = c.getType().getLabel();
            this.usage = String.format("%.1f", c.reportUsage());
            PowerStatus s = c.getPowerStatus();
            this.status = s.name();
            this.badge = switch (s) {
                case ON -> "success"; case OFF -> "danger"; case PARTIAL -> "warning"; case EMPTY -> "secondary";
            };
            this.depth = depth; this.leaf = c.getType() == ZoneType.BUILDING; this.root = root;
        }
        public String getId() { return id; }
        public String getName() { return name; }
        public String getTypeLabel() { return typeLabel; }
        public String getUsage() { return usage; }
        public String getStatus() { return status; }
        public String getBadge() { return badge; }
        public int getDepth() { return depth; }
        public int getIndent() { return depth * 28; }
        public boolean isLeaf() { return leaf; }
        public boolean isRoot() { return root; }
    }

    /** Option for the "add under" drop-down. */
    public static class ParentOption {
        private final String id, label;
        ParentOption(String id, String label) { this.id = id; this.label = label; }
        public String getId() { return id; }
        public String getLabel() { return label; }
    }

    private ZoneService() {
        city = new Zone(nextId("Z"), "Metro City", ZoneType.CITY);
        Zone north = new Zone(nextId("Z"), "North District", ZoneType.DISTRICT);
        Zone south = new Zone(nextId("Z"), "South District", ZoneType.DISTRICT);
        city.add(north); city.add(south);

        Zone main = new Zone(nextId("Z"), "Main Street", ZoneType.STREET);
        Zone park = new Zone(nextId("Z"), "Park Avenue", ZoneType.STREET);
        north.add(main); north.add(park);
        main.add(new Building(nextId("B"), "City Library", 320.5));
        main.add(new Building(nextId("B"), "Central Clinic", 780.0));
        park.add(new Building(nextId("B"), "Apartment Block A", 410.25));

        Zone harbor = new Zone(nextId("Z"), "Harbor Road", ZoneType.STREET);
        south.add(harbor);
        harbor.add(new Building(nextId("B"), "Fish Market", 265.0));
        harbor.add(new Building(nextId("B"), "Customs Office", 190.75));
    }

    private String nextId(String prefix) { return prefix + seq.incrementAndGet(); }

    public synchronized List<Row> rows() {
        List<Row> out = new ArrayList<>();
        flatten(city, 0, out);
        return out;
    }

    private void flatten(CityComponent c, int depth, List<Row> out) {
        out.add(new Row(c, depth, c == city));
        if (c instanceof Zone z) z.getChildren().forEach(ch -> flatten(ch, depth + 1, out));
    }

    public synchronized List<ParentOption> parentOptions() {
        List<ParentOption> out = new ArrayList<>();
        for (Row r : rows()) {
            if (!r.isLeaf()) {
                CityComponent c = find(city, r.getId());
                out.add(new ParentOption(r.getId(),
                        r.getName() + " (" + r.getTypeLabel() + ") -> add a "
                                + c.getType().childType().getLabel()));
            }
        }
        return out;
    }

    private CityComponent find(CityComponent c, String id) {
        if (c.getId().equals(id)) return c;
        if (c instanceof Zone z)
            for (CityComponent ch : z.getChildren()) {
                CityComponent hit = find(ch, id);
                if (hit != null) return hit;
            }
        return null;
    }

    private CityComponent require(String id) {
        CityComponent c = id == null ? null : find(city, id);
        if (c == null) throw new IllegalArgumentException("Unknown zone id: " + id);
        return c;
    }

    // The same call works whether id is the city, a district, a street or a building.
    public synchronized String shutdown(String id) {
        CityComponent c = require(id);
        c.shutdownPower();
        return "Power shut down for " + c.getName() + " (" + c.countBuildings() + " building(s) affected).";
    }

    public synchronized String restore(String id) {
        CityComponent c = require(id);
        c.restorePower();
        return "Power restored for " + c.getName() + ".";
    }

    public synchronized String report(String id) {
        CityComponent c = require(id);
        return String.format("%s (%s): %.2f kWh across %d building(s). Status: %s.",
                c.getName(), c.getType().getLabel(), c.reportUsage(), c.countBuildings(), c.getPowerStatus());
    }

    public synchronized String add(String parentId, String name, String usageText) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name is required");
        CityComponent parent = require(parentId);
        if (!(parent instanceof Zone zone)) throw new IllegalArgumentException("Buildings cannot have children");
        ZoneType childType = zone.getType().childType();
        CityComponent child;
        if (childType == ZoneType.BUILDING) {
            double usage;
            try { usage = Double.parseDouble(usageText.trim()); }
            catch (Exception e) { throw new IllegalArgumentException("Usage must be a number (kWh)"); }
            if (usage < 0) throw new IllegalArgumentException("Usage cannot be negative");
            child = new Building(nextId("B"), name.trim(), usage);
        } else {
            child = new Zone(nextId("Z"), name.trim(), childType);
        }
        zone.add(child);
        return childType.getLabel() + " \"" + child.getName() + "\" added to " + zone.getName() + ".";
    }

    public synchronized String remove(String id) {
        CityComponent c = require(id);
        if (c == city) throw new IllegalArgumentException("The city root cannot be removed");
        city.remove(id);
        return c.getName() + " removed.";
    }
}
