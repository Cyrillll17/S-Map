package smap.algo;

import smap.ds.CampusGraph;
import smap.ds.DoublyLinkedList;
import smap.ds.DynamicArray;
import smap.model.Edge;
import smap.model.Location;
import smap.model.RouteResult;

/**
 * Recursive BACKTRACKING search for alternative routes (written by the group).
 *
 * Used by the "Alternative Routes" button: if the main walkway is crowded or
 * blocked, the user can see up to three different routes and their distances.
 *
 * Choose   : walk to an unvisited neighbor and mark it visited.
 * Explore  : call the method again from that neighbor (recursive case).
 * Unchoose : unmark it and remove it from the current path (backtrack),
 *            so the neighbor can be used by a different route.
 *
 * Base cases: (1) the goal is reached -> save the route; (2) the route already
 * uses maxStops segments; (3) the route is already longer than the worst of the
 * best routes kept so far (pruning).
 *
 * Worst-case time is exponential in V because it may try every simple path; the
 * stop limit and pruning keep it small for the campus graph. Recursion depth is O(V).
 */
public final class AlternativeRouteFinder {

    private final CampusGraph graph;
    private final int maxRoutes;
    private final int maxStops;

    private boolean[] visited;
    private int[] currentPath;
    private int avoid;
    private int goal;
    private DynamicArray<RouteResult> best;
    private long recursiveCalls;

    public AlternativeRouteFinder(CampusGraph graph, int maxRoutes, int maxStops) {
        if (maxRoutes < 1 || maxStops < 1) {
            throw new IllegalArgumentException("maxRoutes and maxStops must be at least 1.");
        }
        this.graph = graph;
        this.maxRoutes = maxRoutes;
        this.maxStops = maxStops;
    }

    /** @return up to maxRoutes routes sorted from shortest to longest (empty if none) */
    public DynamicArray<RouteResult> find(String startId, String goalId, String avoidId) {
        best = new DynamicArray<>();
        recursiveCalls = 0;
        RouteResult problem = RouteFinder.validate(graph, startId, goalId, avoidId, "Backtracking");
        if (problem != null) {
            if (problem.isFound()) {
                best.add(problem);   // start == goal
            }
            return best;
        }
        int n = graph.vertexCount();
        visited = new boolean[n];
        currentPath = new int[n];
        goal = graph.indexOf(goalId);
        avoid = avoidId == null ? -1 : graph.indexOf(avoidId);
        int start = graph.indexOf(startId);

        visited[start] = true;
        currentPath[0] = start;
        explore(start, 1, 0.0);
        return best;
    }

    private void explore(int current, int length, double meters) {
        recursiveCalls++;
        if (current == goal) {                                   // base case 1
            save(length, meters);
            return;
        }
        if (length - 1 >= maxStops) {                            // base case 2
            return;
        }
        if (best.size() == maxRoutes && meters >= best.get(maxRoutes - 1).getTotalMeters()) {
            return;                                              // base case 3 (prune)
        }
        for (Edge e : graph.neighbors(current)) {
            int next = e.getTo();
            if (visited[next] || next == avoid) {
                continue;
            }
            visited[next] = true;                                // choose
            currentPath[length] = next;
            explore(next, length + 1, meters + e.getMeters());   // explore (recursive case)
            visited[next] = false;                               // unchoose (backtrack)
        }
    }

    /** Keeps only the best maxRoutes routes, in ascending order of distance. */
    private void save(int length, double meters) {
        DoublyLinkedList<Location> path = new DoublyLinkedList<>();
        for (int i = 0; i < length; i++) {
            path.addLast(graph.getLocation(currentPath[i]));
        }
        RouteResult route = RouteResult.found(path, meters, "Backtracking", length);
        int position = best.size();
        while (position > 0 && best.get(position - 1).getTotalMeters() > meters) {
            position--;
        }
        if (position < maxRoutes) {
            best.insert(position, route);
            if (best.size() > maxRoutes) {
                best.removeLast();
            }
        }
    }

    public long getRecursiveCalls() {
        return recursiveCalls;
    }
}
