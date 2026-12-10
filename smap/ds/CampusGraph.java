package smap.ds;

import smap.model.Edge;
import smap.model.Location;

/**
 * Custom undirected weighted graph using an ADJACENCY LIST (written by the group).
 *
 * - Vertices: campus locations (buildings, gates, walkway junctions), kept in a DynamicArray.
 * - Edges:    walkable connections; weight = estimated walking distance in meters.
 * - Lookup:   location id -> vertex index uses the group's HashTable (expected O(1)).
 *
 * An adjacency list was chosen over an adjacency matrix because a campus map is
 * sparse: each place connects to only a few neighbors, so the list uses O(V + E)
 * memory instead of O(V^2).
 */
public class CampusGraph {

    private final DynamicArray<Location> vertices = new DynamicArray<>();
    private final DynamicArray<DynamicArray<Edge>> adjacency = new DynamicArray<>();
    private final HashTable<Integer> indexById = new HashTable<>();
    private int edgeCount;

    /** Adds a vertex. Expected O(1). @throws IllegalArgumentException on a duplicate id */
    public int addLocation(Location location) {
        if (location == null) {
            throw new IllegalArgumentException("Location must not be null.");
        }
        if (indexById.containsKey(location.getId())) {
            throw new IllegalArgumentException("Duplicate location id: " + location.getId());
        }
        int index = vertices.size();
        vertices.add(location);
        adjacency.add(new DynamicArray<>());
        indexById.put(location.getId(), index);
        return index;
    }

    /**
     * Adds an undirected walkway between two existing locations.
     * O(d) where d is the degree of the endpoints (to check for an existing edge).
     * @return true if a new edge was added, false if an existing edge weight was updated
     * @throws IllegalArgumentException for a missing vertex, a self-loop, or an invalid weight
     */
    public boolean addPath(String fromId, String toId, double meters) {
        Integer a = indexById.get(fromId);
        Integer b = indexById.get(toId);
        if (a == null) {
            throw new IllegalArgumentException("Unknown location: " + fromId);
        }
        if (b == null) {
            throw new IllegalArgumentException("Unknown location: " + toId);
        }
        if (a.intValue() == b.intValue()) {
            throw new IllegalArgumentException("A walkway cannot start and end at the same location.");
        }
        if (Double.isNaN(meters) || Double.isInfinite(meters) || meters <= 0) {
            throw new IllegalArgumentException("Invalid distance " + meters + ": it must be a positive number.");
        }
        boolean updated = updateWeight(a, b, meters);
        updateWeight(b, a, meters);
        if (updated) {
            return false;
        }
        adjacency.get(a).add(new Edge(b, meters));
        adjacency.get(b).add(new Edge(a, meters));
        edgeCount++;
        return true;
    }

    private boolean updateWeight(int from, int to, double meters) {
        DynamicArray<Edge> list = adjacency.get(from);
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getTo() == to) {
                list.set(i, new Edge(to, meters));
                return true;
            }
        }
        return false;
    }

    /** Vertex index of an id, or -1 if missing. Expected O(1) through the hash table. */
    public int indexOf(String id) {
        Integer index = indexById.get(id);
        return index == null ? -1 : index;
    }

    public boolean hasLocation(String id) {
        return indexById.containsKey(id);
    }

    public Location getLocation(int index) {
        return vertices.get(index);
    }

    public Location getLocation(String id) {
        int index = indexOf(id);
        return index < 0 ? null : vertices.get(index);
    }

    public DynamicArray<Edge> neighbors(int index) {
        return adjacency.get(index);
    }

    /** Weight of the edge between two vertices, or -1 if they are not directly connected. */
    public double distanceBetween(int a, int b) {
        for (Edge e : adjacency.get(a)) {
            if (e.getTo() == b) {
                return e.getMeters();
            }
        }
        return -1;
    }

    public int vertexCount() {
        return vertices.size();
    }

    public int edgeCount() {
        return edgeCount;
    }

    public DynamicArray<Location> getVertices() {
        return vertices;
    }
}
