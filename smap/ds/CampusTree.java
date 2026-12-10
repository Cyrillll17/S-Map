package smap.ds;

/**
 * Custom general tree (written by the group) for the campus hierarchy:
 *
 *   Campus (root) -> Building -> Floor -> Office or Facility
 *
 * A general tree is used instead of a binary search tree because a building can
 * have any number of floors and a floor can have any number of offices; the
 * order that matters is "what is inside what", not alphabetical order.
 *
 * Duplicate policy: two children of the SAME parent cannot have the same name
 * (case-insensitive). The same name may appear under different parents, for
 * example "Ground Floor" inside several buildings; such nodes are told apart by
 * their full path (Campus > Building > Floor > Office).
 *
 * Search, path finding, traversal, counting and height are all recursive.
 */
public class CampusTree {

    public enum NodeType { CAMPUS, BUILDING, FLOOR, OFFICE }

    /** A node of the tree. Children are kept in the group's DynamicArray. */
    public static final class TreeNode {
        private final String name;
        private final NodeType type;
        private final String locationId;   // graph vertex id of the building (for routing)
        private final DynamicArray<TreeNode> children = new DynamicArray<>();
        private TreeNode parent;

        private TreeNode(String name, NodeType type, String locationId) {
            this.name = name;
            this.type = type;
            this.locationId = locationId;
        }

        public String getName() {
            return name;
        }

        public NodeType getType() {
            return type;
        }

        public String getLocationId() {
            return locationId;
        }

        public TreeNode getParent() {
            return parent;
        }

        public DynamicArray<TreeNode> getChildren() {
            return children;
        }

        public TreeNode findChild(String childName) {
            for (TreeNode c : children) {
                if (c.name.equalsIgnoreCase(childName.trim())) {
                    return c;
                }
            }
            return null;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private TreeNode root;

    public CampusTree() {
    }

    public CampusTree(String rootName) {
        setRoot(rootName);
    }

    public void setRoot(String rootName) {
        root = new TreeNode(rootName.trim(), NodeType.CAMPUS, null);
    }

    public TreeNode getRoot() {
        return root;
    }

    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Inserts a child below a parent. O(c) to check duplicates among the c children.
     * @throws IllegalArgumentException on an empty name or a duplicate child name
     */
    public TreeNode addChild(TreeNode parent, String name, NodeType type, String locationId) {
        if (parent == null) {
            throw new IllegalArgumentException("Parent node is missing.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Node name must not be empty.");
        }
        if (parent.findChild(name) != null) {
            throw new IllegalArgumentException("Duplicate: \"" + name.trim()
                    + "\" already exists under \"" + parent.name + "\".");
        }
        TreeNode child = new TreeNode(name.trim(), type, locationId);
        child.parent = parent;
        parent.children.add(child);
        return child;
    }

    /**
     * Inserts a full path such as ["St. Augustine Hall", "Ground Floor", "Registrar's Office"],
     * reusing nodes that already exist. Used by the CSV loader.
     */
    public TreeNode addPath(String buildingName, String buildingId, String floor, String office) {
        if (root == null) {
            throw new IllegalStateException("The tree has no root.");
        }
        TreeNode building = root.findChild(buildingName);
        if (building == null) {
            building = addChild(root, buildingName, NodeType.BUILDING, buildingId);
        }
        TreeNode floorNode = building.findChild(floor);
        if (floorNode == null) {
            floorNode = addChild(building, floor, NodeType.FLOOR, buildingId);
        }
        return addChild(floorNode, office, NodeType.OFFICE, buildingId);
    }

    /** Recursive depth-first (preorder) search. O(n) worst case. */
    public TreeNode find(String name) {
        if (root == null || name == null || name.trim().isEmpty()) {
            return null;
        }
        return find(root, name.trim());
    }

    private TreeNode find(TreeNode node, String name) {
        if (node.name.equalsIgnoreCase(name)) {         // base case 1: found
            return node;
        }
        for (TreeNode child : node.children) {          // recursive case
            TreeNode result = find(child, name);
            if (result != null) {
                return result;
            }
        }
        return null;                                    // base case 2: leaf / not in this branch
    }

    /** Builds "Campus > Building > Floor > Office" by walking up the parent links. O(h). */
    public static String pathOf(TreeNode node) {
        if (node == null) {
            return "";
        }
        if (node.parent == null) {
            return node.name;
        }
        return pathOf(node.parent) + " > " + node.name;  // recursion on the parent
    }

    /** Recursive preorder traversal; each line is indented by depth. O(n). */
    public DynamicArray<String> preorder() {
        DynamicArray<String> lines = new DynamicArray<>();
        if (root != null) {
            preorder(root, 0, lines);
        }
        return lines;
    }

    private void preorder(TreeNode node, int depth, DynamicArray<String> out) {
        out.add("  ".repeat(depth) + node.name);
        for (TreeNode child : node.children) {
            preorder(child, depth + 1, out);
        }
    }

    /** Recursive node count. O(n). */
    public int size() {
        return root == null ? 0 : count(root);
    }

    private int count(TreeNode node) {
        int total = 1;
        for (TreeNode child : node.children) {
            total += count(child);
        }
        return total;
    }

    /** Recursive height (edges on the longest root-to-leaf path). Empty tree = -1. O(n). */
    public int height() {
        return root == null ? -1 : height(root);
    }

    private int height(TreeNode node) {
        int best = -1;
        for (TreeNode child : node.children) {
            best = Math.max(best, height(child));
        }
        return best + 1;
    }

    /** Collects every OFFICE node (leaf entries of the directory). O(n). */
    public DynamicArray<TreeNode> offices() {
        DynamicArray<TreeNode> list = new DynamicArray<>();
        if (root != null) {
            collectOffices(root, list);
        }
        return list;
    }

    private void collectOffices(TreeNode node, DynamicArray<TreeNode> out) {
        if (node.type == NodeType.OFFICE) {
            out.add(node);
        }
        for (TreeNode child : node.children) {
            collectOffices(child, out);
        }
    }
}
