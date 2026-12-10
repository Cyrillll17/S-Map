package smap.service;

import smap.ds.CampusGraph;
import smap.ds.CampusTree;
import smap.ds.DynamicArray;
import smap.model.Location;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Reads the campus data files (file handling):
 *   data/locations.csv  id,code,name,kind,x,y,width,height
 *   data/paths.csv      fromId,toId,meters
 *   data/directory.csv  buildingId,floor,office,category,aliases
 *
 * Invalid rows are skipped and reported as warnings instead of stopping the
 * application. Lines starting with # are comments.
 */
public class CampusDataLoader {

    private final DynamicArray<String> warnings = new DynamicArray<>();

    /** One row of directory.csv after reading. */
    public static final class OfficeRow {
        public final String buildingId;
        public final String floor;
        public final String office;
        public final String category;
        public final String[] aliases;

        OfficeRow(String buildingId, String floor, String office, String category, String[] aliases) {
            this.buildingId = buildingId;
            this.floor = floor;
            this.office = office;
            this.category = category;
            this.aliases = aliases;
        }
    }

    public DynamicArray<String> getWarnings() {
        return warnings;
    }

    public void loadLocations(Path file, CampusGraph graph) throws IOException {
        int lineNo = 0;
        for (String line : readLines(file)) {
            lineNo++;
            if (skip(line)) {
                continue;
            }
            String[] p = line.split(",", -1);
            try {
                if (p.length != 8) {
                    throw new IllegalArgumentException("expected 8 columns");
                }
                Location.Kind kind;
                try {
                    kind = Location.Kind.valueOf(p[3].trim().toUpperCase());
                } catch (IllegalArgumentException badKind) {
                    throw new IllegalArgumentException("unknown kind \"" + p[3].trim() + "\"");
                }
                graph.addLocation(new Location(p[0], p[1], p[2], kind,
                        Integer.parseInt(p[4].trim()), Integer.parseInt(p[5].trim()),
                        Integer.parseInt(p[6].trim()), Integer.parseInt(p[7].trim())));
            } catch (RuntimeException ex) {
                warnings.add(file.getFileName() + " line " + lineNo + " skipped: " + ex.getMessage());
            }
        }
    }

    public void loadPaths(Path file, CampusGraph graph) throws IOException {
        int lineNo = 0;
        for (String line : readLines(file)) {
            lineNo++;
            if (skip(line)) {
                continue;
            }
            String[] p = line.split(",", -1);
            try {
                if (p.length != 3) {
                    throw new IllegalArgumentException("expected 3 columns");
                }
                graph.addPath(p[0].trim(), p[1].trim(), Double.parseDouble(p[2].trim()));
            } catch (RuntimeException ex) {
                warnings.add(file.getFileName() + " line " + lineNo + " skipped: " + ex.getMessage());
            }
        }
    }

    public DynamicArray<OfficeRow> loadDirectory(Path file, CampusGraph graph, CampusTree tree) throws IOException {
        DynamicArray<OfficeRow> rows = new DynamicArray<>();
        int lineNo = 0;
        for (String line : readLines(file)) {
            lineNo++;
            if (skip(line)) {
                continue;
            }
            String[] p = line.split(",", -1);
            try {
                if (p.length != 5) {
                    throw new IllegalArgumentException("expected 5 columns");
                }
                Location building = graph.getLocation(p[0].trim());
                if (building == null) {
                    throw new IllegalArgumentException("unknown building id " + p[0].trim());
                }
                tree.addPath(building.getName(), building.getId(), p[1].trim(), p[2].trim());
                String[] aliases = p[4].trim().isEmpty() ? new String[0] : p[4].trim().split(";");
                rows.add(new OfficeRow(building.getId(), p[1].trim(), p[2].trim(), p[3].trim(), aliases));
            } catch (RuntimeException ex) {
                warnings.add(file.getFileName() + " line " + lineNo + " skipped: " + ex.getMessage());
            }
        }
        return rows;
    }

    private static boolean skip(String line) {
        String t = line.trim();
        return t.isEmpty() || t.startsWith("#");
    }

    /** Reads from the data folder; falls back to the copy packaged inside the program. */
    private static DynamicArray<String> readLines(Path file) throws IOException {
        DynamicArray<String> lines = new DynamicArray<>();
        if (Files.exists(file)) {
            for (String line : Files.readAllLines(file, StandardCharsets.UTF_8)) {
                lines.add(line);
            }
            return lines;
        }
        InputStream in = CampusDataLoader.class.getResourceAsStream("/data/" + file.getFileName());
        if (in == null) {
            throw new IOException("Data file not found: " + file);
        }
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                lines.add(line);
            }
        }
        return lines;
    }
}
