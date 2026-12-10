package smap.model;

/** A walkable connection from one location to another. Weight = estimated walking distance in meters. */
public class Edge {

    private final int to;          // index of the neighbor vertex
    private final double meters;

    public Edge(int to, double meters) {
        this.to = to;
        this.meters = meters;
    }

    public int getTo() { return to; }
    public double getMeters() { return meters; }
}
