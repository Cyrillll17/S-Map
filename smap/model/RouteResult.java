package smap.model;

import smap.ds.DoublyLinkedList;

/**
 * Output of a route computation. The path is stored in the group's
 * DoublyLinkedList so that the GUI can step forward and backward.
 */
public class RouteResult {

    private final boolean found;
    private final DoublyLinkedList<Location> path;
    private final double totalMeters;
    private final String algorithm;
    private final String message;
    private final int verticesVisited;

    private RouteResult(boolean found, DoublyLinkedList<Location> path, double totalMeters,
                        String algorithm, String message, int verticesVisited) {
        this.found = found;
        this.path = path;
        this.totalMeters = totalMeters;
        this.algorithm = algorithm;
        this.message = message;
        this.verticesVisited = verticesVisited;
    }

    public static RouteResult found(DoublyLinkedList<Location> path, double meters,
                                    String algorithm, int visited) {
        return new RouteResult(true, path, meters, algorithm, "Route found.", visited);
    }

    public static RouteResult notFound(String algorithm, String message, int visited) {
        return new RouteResult(false, new DoublyLinkedList<>(), Double.POSITIVE_INFINITY,
                algorithm, message, visited);
    }

    public boolean isFound() { return found; }
    public DoublyLinkedList<Location> getPath() { return path; }
    public double getTotalMeters() { return totalMeters; }
    public String getAlgorithm() { return algorithm; }
    public String getMessage() { return message; }
    public int getVerticesVisited() { return verticesVisited; }

    /** Number of walkway segments (edges) on the route. */
    public int getStops() {
        return Math.max(0, path.size() - 1);
    }
}
