package smap.model;

import smap.ds.CampusTree;

/** One searchable item of the campus directory (a building, facility, or office). */
public class DirectoryEntry {

    private final String name;
    private final String type;          // "Building", "Facility", "Gate", or "Office"
    private final String buildingName;
    private final String floor;         // empty for buildings
    private final String locationId;    // graph vertex used for routing
    private final CampusTree.TreeNode treeNode;

    public DirectoryEntry(String name, String type, String buildingName, String floor,
                          String locationId, CampusTree.TreeNode treeNode) {
        this.name = name;
        this.type = type;
        this.buildingName = buildingName;
        this.floor = floor;
        this.locationId = locationId;
        this.treeNode = treeNode;
    }

    public String getName() { return name; }
    public String getType() { return type; }
    public String getBuildingName() { return buildingName; }
    public String getFloor() { return floor; }
    public String getLocationId() { return locationId; }
    public CampusTree.TreeNode getTreeNode() { return treeNode; }

    @Override
    public String toString() {
        return name;
    }
}
