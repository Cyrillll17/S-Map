package smap.service;

import smap.algo.AlternativeRouteFinder;
import smap.algo.RouteFinder;
import smap.ds.CampusGraph;
import smap.ds.CampusTree;
import smap.ds.DoublyLinkedList;
import smap.ds.DynamicArray;
import smap.ds.HashTable;
import smap.model.DirectoryEntry;
import smap.model.Location;
import smap.model.RouteResult;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Application logic for campus navigation and the campus directory.
 * The GUI calls these methods; no algorithm is written inside a button event.
 */
public class CampusService {

    public static final int HISTORY_LIMIT = 10;

    public enum RouteMode { SHORTEST_DISTANCE, FEWEST_STOPS }

    private final CampusGraph graph = new CampusGraph();
    private final CampusTree tree = new CampusTree("UNO-R Main Campus");
    private final HashTable<DirectoryEntry> directoryIndex = new HashTable<>();
    private final DynamicArray<String> searchHistory = new DynamicArray<>();
    private final HashTable<DirectoryEntry> officeByCategory = new HashTable<>();
    private DynamicArray<String> loadWarnings = new DynamicArray<>();

    /** Result of a directory search. */
    public static final class SearchResult {
        private final DirectoryEntry match;
        private final DynamicArray<DirectoryEntry> suggestions;
        private final String message;
        private final int bucket;
        private final int chainLength;

        SearchResult(DirectoryEntry match, DynamicArray<DirectoryEntry> suggestions, String message,
                     int bucket, int chainLength) {
            this.match = match;
            this.suggestions = suggestions;
            this.message = message;
            this.bucket = bucket;
            this.chainLength = chainLength;
        }

        public boolean isExactMatch() { return match != null; }
        public DirectoryEntry getMatch() { return match; }
        public DynamicArray<DirectoryEntry> getSuggestions() { return suggestions; }
        public String getMessage() { return message; }
        public int getBucket() { return bucket; }
        public int getChainLength() { return chainLength; }
    }

    /** Loads the three CSV files from a data folder. */
    public static CampusService load(Path dataFolder) throws IOException {
        CampusService service = new CampusService();
        CampusDataLoader loader = new CampusDataLoader();
        loader.loadLocations(dataFolder.resolve("locations.csv"), service.graph);
        loader.loadPaths(dataFolder.resolve("paths.csv"), service.graph);
        for (Location loc : service.graph.getVertices()) {          // every place on the map is a building node
            if (loc.isSelectable()) {
                service.tree.addChild(service.tree.getRoot(), loc.getName(), CampusTree.NodeType.BUILDING, loc.getId());
            }
        }
        DynamicArray<CampusDataLoader.OfficeRow> rows =
                loader.loadDirectory(dataFolder.resolve("directory.csv"), service.graph, service.tree);
        service.buildIndex(rows);
        service.loadWarnings = loader.getWarnings();
        return service;
    }

    /** Puts every selectable location and every office (plus aliases) in the hash table. */
    private void buildIndex(DynamicArray<CampusDataLoader.OfficeRow> rows) {
        for (Location loc : graph.getVertices()) {
            if (!loc.isSelectable()) {
                continue;
            }
            CampusTree.TreeNode node = tree.getRoot().findChild(loc.getName());
            String type = loc.getKind() == Location.Kind.GATE ? "Gate"
                    : loc.getKind() == Location.Kind.FACILITY ? "Facility" : "Building";
            directoryIndex.put(loc.getName(), new DirectoryEntry(loc.getName(), type, loc.getName(), "",
                    loc.getId(), node));
        }
        for (CampusDataLoader.OfficeRow row : rows) {
            Location building = graph.getLocation(row.buildingId);
            CampusTree.TreeNode buildingNode = tree.getRoot().findChild(building.getName());
            CampusTree.TreeNode officeNode = buildingNode.findChild(row.floor).findChild(row.office);
            DirectoryEntry entry = new DirectoryEntry(row.office, "Office", building.getName(), row.floor,
                    building.getId(), officeNode);
            directoryIndex.put(row.office, entry);
            for (String alias : row.aliases) {
                if (!alias.trim().isEmpty() && !directoryIndex.containsKey(alias)) {
                    directoryIndex.put(alias, entry);
                }
            }
            if (!row.category.isEmpty()) {
                officeByCategory.put(row.category, entry);
            }
        }
    }

    /**
     * Directory search.
     * 1) exact lookup in the hash table (expected O(1));
     * 2) if there is no exact match, a linear keyword scan over all keys (O(n * m)) for suggestions.
     */
    public SearchResult search(String query) {
        String q = HashTable.normalize(query);
        if (q.isEmpty()) {
            return new SearchResult(null, new DynamicArray<>(), "Please type a building, facility, or office to search.", -1, 0);
        }
        recordSearch(q);
        DirectoryEntry exact = directoryIndex.get(q);
        int bucket = directoryIndex.bucketIndex(q);
        int chain = directoryIndex.chainLength(q);
        if (exact != null) {
            return new SearchResult(exact, new DynamicArray<>(), "Found: " + exact.getName(), bucket, chain);
        }
        DynamicArray<DirectoryEntry> suggestions = new DynamicArray<>();
        for (String key : directoryIndex.keys()) {
            if (key.contains(q)) {
                DirectoryEntry e = directoryIndex.get(key);
                if (!suggestions.contains(e)) {
                    suggestions.add(e);
                }
            }
        }
        String message = suggestions.isEmpty()
                ? "No building, facility, or office matches \"" + query.trim() + "\"."
                : "No exact match. Did you mean one of these?";
        return new SearchResult(null, suggestions, message, bucket, chain);
    }

    /** Keeps the 10 most recent searches in the DynamicArray (most recent last). */
    private void recordSearch(String q) {
        int existing = searchHistory.indexOf(q);
        if (existing >= 0) {
            searchHistory.removeAt(existing);       // O(n) shift
        }
        searchHistory.add(q);                       // amortized O(1)
        if (searchHistory.size() > HISTORY_LIMIT) {
            searchHistory.removeAt(0);
        }
    }

    public RouteResult route(String startId, String goalId, String avoidId, RouteMode mode) {
        return mode == RouteMode.FEWEST_STOPS
                ? RouteFinder.fewestStops(graph, startId, goalId, avoidId)
                : RouteFinder.dijkstra(graph, startId, goalId, avoidId);
    }

    public DynamicArray<RouteResult> alternativeRoutes(String startId, String goalId, String avoidId) {
        return new AlternativeRouteFinder(graph, 3, graph.vertexCount()).find(startId, goalId, avoidId);
    }

    /** Turns a computed route into numbered walking directions. O(k) for k steps. */
    public String directionsText(RouteResult result) {
        if (!result.isFound()) {
            return result.getMessage();
        }
        DoublyLinkedList<Location> path = result.getPath();
        if (path.size() == 1) {
            return "You are already at " + path.getFirst().getName() + ".";
        }
        StringBuilder sb = new StringBuilder();
        int step = 1;
        DoublyLinkedList.Node<Location> node = path.getHeadNode();
        sb.append(step++).append(". Start at ").append(node.getValue().getName()).append(".\n");
        while (node.getNext() != null) {
            Location from = node.getValue();
            Location to = node.getNext().getValue();
            double meters = graph.distanceBetween(graph.indexOf(from.getId()), graph.indexOf(to.getId()));
            sb.append(step++).append(". Walk about ").append(Math.round(meters)).append(" m to ")
                    .append(to.getName()).append(".\n");
            node = node.getNext();
        }
        sb.append("Arrive at ").append(path.getLast().getName()).append(". Total: about ")
                .append(Math.round(result.getTotalMeters())).append(" m, ")
                .append(result.getStops()).append(" walkway segment(s).");
        return sb.toString();
    }

    /** Office that handles a service category (from directory.csv). */
    public DirectoryEntry officeForCategory(String category) {
        return officeByCategory.get(category);
    }

    /** Locations that can be chosen as start or destination (junctions excluded). */
    public DynamicArray<Location> selectableLocations() {
        DynamicArray<Location> list = new DynamicArray<>();
        for (Location loc : graph.getVertices()) {
            if (loc.isSelectable()) {
                list.add(loc);
            }
        }
        return list;
    }

    public CampusGraph getGraph() { return graph; }
    public CampusTree getTree() { return tree; }
    public HashTable<DirectoryEntry> getDirectoryIndex() { return directoryIndex; }
    public DynamicArray<String> getSearchHistory() { return searchHistory; }
    public DynamicArray<String> getLoadWarnings() { return loadWarnings; }
}
