package smap.model;

/**
 * A point on the campus graph: a building, a gate, or a walkway junction.
 * x and y are the centre of the place on the UNO-R campus map (map units, not GPS values);
 * width and height give the simplified rectangle drawn for a building (0 for junctions).
 * code is the number shown on the campus map (for example "10"), or a short code such as "IS".
 */
public class Location {

    public enum Kind { BUILDING, GATE, JUNCTION, FACILITY }

    private final String id;
    private final String name;
    private final Kind kind;
    private final int x;
    private final int y;
    private final String code;
    private final int width;
    private final int height;

    public Location(String id, String name, Kind kind, int x, int y) {
        this(id, "", name, kind, x, y, 0, 0);
    }

    public Location(String id, String code, String name, Kind kind, int x, int y, int width, int height) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Location id must not be empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Location name must not be empty.");
        }
        this.id = id.trim().toUpperCase();
        this.name = name.trim();
        this.kind = kind;
        this.x = x;
        this.y = y;
        this.code = code == null ? "" : code.trim();
        this.width = Math.max(0, width);
        this.height = Math.max(0, height);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Kind getKind() { return kind; }
    public int getX() { return x; }
    public int getY() { return y; }
    public String getCode() { return code; }
    public int getWidth() { return width; }
    public int getHeight() { return height; }

    /** Junctions are walkway points; they are not shown as destinations. */
    public boolean isSelectable() {
        return kind != Kind.JUNCTION;
    }

    /** Shows the campus map number in lists, e.g. "10. Fray Luis de Leon Library". */
    @Override
    public String toString() {
        return code.matches("\\d+") ? code + ". " + name : name;
    }
}
