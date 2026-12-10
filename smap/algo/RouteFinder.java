package smap.algo;

import smap.ds.CampusGraph;
import smap.ds.DoublyLinkedList;
import smap.ds.DynamicArray;
import smap.ds.LinkedQueue;
import smap.model.Edge;
import smap.model.Location;
import smap.model.RouteResult;

/**
 * Route computation on the CampusGraph.
 *
 * - dijkstra(): shortest WALKING DISTANCE. Edge weights are non-negative meters.
 *   Array-based version: O(V^2 + E) time, O(V) extra space. (A binary-heap
 *   priority queue version is planned for the Final Term topic on heaps.)
 * - fewestStops(): breadth-first search; path with the fewest walkway segments,
 *   ignoring distance. O(V + E) time, O(V) extra space. Uses the group's LinkedQueue.
 * - traversalOrder(): plain BFS traversal, used to check which places are reachable.
 *
 * "avoidId" lets the user exclude one location (for example, an area that is closed).
 */
public final class RouteFinder {

    public static final String DIJKSTRA = "Dijkstra (shortest distance)";
    public static final String BFS = "Breadth-first search (fewest stops)";

    private RouteFinder() {
    }

    public static RouteResult dijkstra(CampusGraph graph, String startId, String goalId, String avoidId) {
        RouteResult problem = validate(graph, startId, goalId, avoidId, DIJKSTRA);
        if (problem != null) {
            return problem;
        }
        int n = graph.vertexCount();
        int start = graph.indexOf(startId);
        int goal = graph.indexOf(goalId);
        int avoid = avoidId == null ? -1 : graph.indexOf(avoidId);

        double[] dist = new double[n];
        int[] previous = new int[n];
        boolean[] done = new boolean[n];
        for (int i = 0; i < n; i++) {
            dist[i] = Double.POSITIVE_INFINITY;
            previous[i] = -1;
        }
        dist[start] = 0;
        int visited = 0;

        for (int round = 0; round < n; round++) {
            // 1. pick the unfinished vertex with the smallest distance (linear scan, O(V))
            int u = -1;
            for (int i = 0; i < n; i++) {
                if (!done[i] && i != avoid && (u == -1 || dist[i] < dist[u])) {
                    u = i;
                }
            }
            if (u == -1 || dist[u] == Double.POSITIVE_INFINITY) {
                break;                      // the remaining vertices cannot be reached
            }
            done[u] = true;
            visited++;
            if (u == goal) {
                break;                      // the goal distance is now final
            }
            // 2. relax every edge leaving u
            for (Edge e : graph.neighbors(u)) {
                int v = e.getTo();
                if (v == avoid || done[v]) {
                    continue;
                }
                double candidate = dist[u] + e.getMeters();
                if (candidate < dist[v]) {
                    dist[v] = candidate;
                    previous[v] = u;
                }
            }
        }
        if (dist[goal] == Double.POSITIVE_INFINITY) {
            return RouteResult.notFound(DIJKSTRA, noRouteMessage(graph, startId, goalId, avoidId), visited);
        }
        return RouteResult.found(buildPath(graph, previous, goal), dist[goal], DIJKSTRA, visited);
    }

    public static RouteResult fewestStops(CampusGraph graph, String startId, String goalId, String avoidId) {
        RouteResult problem = validate(graph, startId, goalId, avoidId, BFS);
        if (problem != null) {
            return problem;
        }
        int n = graph.vertexCount();
        int start = graph.indexOf(startId);
        int goal = graph.indexOf(goalId);
        int avoid = avoidId == null ? -1 : graph.indexOf(avoidId);

        boolean[] seen = new boolean[n];
        int[] previous = new int[n];
        for (int i = 0; i < n; i++) {
            previous[i] = -1;
        }
        LinkedQueue<Integer> queue = new LinkedQueue<>();
        queue.enqueue(start);
        seen[start] = true;
        int visited = 0;

        while (!queue.isEmpty()) {
            int u = queue.dequeue();
            visited++;
            if (u == goal) {
                break;
            }
            for (Edge e : graph.neighbors(u)) {
                int v = e.getTo();
                if (!seen[v] && v != avoid) {
                    seen[v] = true;
                    previous[v] = u;
                    queue.enqueue(v);
                }
            }
        }
        if (!seen[goal]) {
            return RouteResult.notFound(BFS, noRouteMessage(graph, startId, goalId, avoidId), visited);
        }
        DoublyLinkedList<Location> path = buildPath(graph, previous, goal);
        return RouteResult.found(path, pathLength(graph, previous, goal), BFS, visited);
    }

    /** BFS traversal order from a start vertex (reachable places only). O(V + E). */
    public static DynamicArray<Location> traversalOrder(CampusGraph graph, String startId) {
        DynamicArray<Location> order = new DynamicArray<>();
        int start = graph.indexOf(startId);
        if (start < 0) {
            return order;
        }
        boolean[] seen = new boolean[graph.vertexCount()];
        LinkedQueue<Integer> queue = new LinkedQueue<>();
        queue.enqueue(start);
        seen[start] = true;
        while (!queue.isEmpty()) {
            int u = queue.dequeue();
            order.add(graph.getLocation(u));
            for (Edge e : graph.neighbors(u)) {
                if (!seen[e.getTo()]) {
                    seen[e.getTo()] = true;
                    queue.enqueue(e.getTo());
                }
            }
        }
        return order;
    }

    /** Checks the inputs before any search. Returns null when the inputs are valid. */
    static RouteResult validate(CampusGraph graph, String startId, String goalId, String avoidId, String algo) {
        if (startId == null || startId.trim().isEmpty() || goalId == null || goalId.trim().isEmpty()) {
            return RouteResult.notFound(algo, "Please select both a starting point and a destination.", 0);
        }
        if (!graph.hasLocation(startId)) {
            return RouteResult.notFound(algo, "Unknown starting point: " + startId, 0);
        }
        if (!graph.hasLocation(goalId)) {
            return RouteResult.notFound(algo, "Unknown destination: " + goalId, 0);
        }
        if (avoidId != null && !graph.hasLocation(avoidId)) {
            return RouteResult.notFound(algo, "Unknown location to avoid: " + avoidId, 0);
        }
        if (avoidId != null && (avoidId.equalsIgnoreCase(startId) || avoidId.equalsIgnoreCase(goalId))) {
            return RouteResult.notFound(algo, "The starting point or destination cannot be the avoided area.", 0);
        }
        if (startId.equalsIgnoreCase(goalId)) {
            DoublyLinkedList<Location> single = new DoublyLinkedList<>();
            single.addLast(graph.getLocation(startId));
            return RouteResult.found(single, 0, algo, 1);
        }
        return null;
    }

    /** Walks the previous[] links from the goal back to the start using addFirst (O(1) each). */
    static DoublyLinkedList<Location> buildPath(CampusGraph graph, int[] previous, int goal) {
        DoublyLinkedList<Location> path = new DoublyLinkedList<>();
        for (int v = goal; v != -1; v = previous[v]) {
            path.addFirst(graph.getLocation(v));
        }
        return path;
    }

    private static double pathLength(CampusGraph graph, int[] previous, int goal) {
        double total = 0;
        for (int v = goal; previous[v] != -1; v = previous[v]) {
            total += graph.distanceBetween(previous[v], v);
        }
        return total;
    }

    private static String noRouteMessage(CampusGraph graph, String startId, String goalId, String avoidId) {
        String text = "No available route from " + graph.getLocation(startId).getName()
                + " to " + graph.getLocation(goalId).getName();
        if (avoidId != null) {
            text += " while avoiding " + graph.getLocation(avoidId).getName();
        }
        return text + ".";
    }
}
