package smap.gui;

import smap.ds.CampusGraph;
import smap.ds.DoublyLinkedList;
import smap.model.Edge;
import smap.model.Location;

import javax.swing.JPanel;
import javax.swing.ToolTipManager;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;

/**
 * Draws a simplified UNO-R campus map from the campus graph: each place is a plain
 * rectangle at its map position with its campus-map number, walkways are thin lines,
 * and the computed route is highlighted. Names appear only for the start, the
 * destination, and the current step (hover over a building to see its name).
 */
class CampusMapCanvas extends JPanel {

    private static final Color BACKGROUND = new Color(0xF6, 0xF7, 0xF4);
    private static final Color WALKWAY = new Color(0xC9, 0xCD, 0xC9);
    private static final Color BUILDING = new Color(0xA8, 0xC4, 0xE4);
    private static final Color FACILITY = new Color(0xBC, 0xDD, 0xAE);
    private static final Color MARKER = new Color(0x2F, 0x5F, 0x8F);
    private static final Color START = new Color(0x2E, 0x7D, 0x32);
    private static final Color ROUTE = new Color(0xE5, 0x39, 0x35);
    private static final Font MARK_FONT = new Font("SansSerif", Font.BOLD, 9);
    private static final Font LABEL_FONT = new Font("SansSerif", Font.BOLD, 11);
    private static final int MARGIN = 14;

    private final CampusGraph graph;
    private DoublyLinkedList<Location> route;
    private Location currentStep;
    private Location avoided;

    // map-to-screen transform, recomputed on every paint
    private double scale = 1;
    private double offsetX;
    private double offsetY;
    private int minX;
    private int minY;

    CampusMapCanvas(CampusGraph graph) {
        this.graph = graph;
        setPreferredSize(new Dimension(370, 600));
        setBackground(BACKGROUND);
        ToolTipManager.sharedInstance().registerComponent(this);
    }

    void showRoute(DoublyLinkedList<Location> route, Location currentStep, Location avoided) {
        this.route = route;
        this.currentStep = currentStep;
        this.avoided = avoided;
        repaint();
    }

    /** Fits the whole campus inside the panel. */
    private void computeTransform() {
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        minX = Integer.MAX_VALUE;
        minY = Integer.MAX_VALUE;
        for (Location loc : graph.getVertices()) {
            minX = Math.min(minX, loc.getX() - loc.getWidth() / 2);
            minY = Math.min(minY, loc.getY() - loc.getHeight() / 2);
            maxX = Math.max(maxX, loc.getX() + loc.getWidth() / 2);
            maxY = Math.max(maxY, loc.getY() + loc.getHeight() / 2);
        }
        double w = Math.max(1, maxX - minX);
        double h = Math.max(1, maxY - minY);
        int footer = 16;
        scale = Math.min((getWidth() - 2.0 * MARGIN) / w, (getHeight() - 2.0 * MARGIN - footer) / h);
        offsetX = (getWidth() - w * scale) / 2.0;
        offsetY = MARGIN;
    }

    private int sx(double mapX) {
        return (int) Math.round(offsetX + (mapX - minX) * scale);
    }

    private int sy(double mapY) {
        return (int) Math.round(offsetY + (mapY - minY) * scale);
    }

    private boolean onRoute(Location a, Location b) {
        if (route == null) {
            return false;
        }
        for (DoublyLinkedList.Node<Location> n = route.getHeadNode(); n != null && n.getNext() != null; n = n.getNext()) {
            Location x = n.getValue();
            Location y = n.getNext().getValue();
            if ((x == a && y == b) || (x == b && y == a)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g0) {
        super.paintComponent(g0);
        Graphics2D g = (Graphics2D) g0;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        computeTransform();
        Location first = route == null || route.isEmpty() ? null : route.getFirst();
        Location last = route == null || route.isEmpty() ? null : route.getLast();

        // 1. walkways (thin gray), route segments drawn later on top
        g.setStroke(new BasicStroke(2f));
        g.setColor(WALKWAY);
        for (int i = 0; i < graph.vertexCount(); i++) {
            Location a = graph.getLocation(i);
            for (Edge e : graph.neighbors(i)) {
                if (e.getTo() > i) {
                    Location b = graph.getLocation(e.getTo());
                    g.drawLine(sx(a.getX()), sy(a.getY()), sx(b.getX()), sy(b.getY()));
                }
            }
        }
        // 2. buildings as plain rectangles
        for (Location loc : graph.getVertices()) {
            if (loc.getKind() == Location.Kind.JUNCTION) {
                continue;
            }
            int w = Math.max(6, (int) Math.round(loc.getWidth() * scale));
            int h = Math.max(6, (int) Math.round(loc.getHeight() * scale));
            int x = sx(loc.getX()) - w / 2;
            int y = sy(loc.getY()) - h / 2;
            Color fill = loc.getKind() == Location.Kind.FACILITY ? FACILITY : BUILDING;
            if (loc.getKind() == Location.Kind.GATE) {
                fill = Theme.GREEN;
            }
            if (loc == first) {
                fill = START;
            } else if (loc == last) {
                fill = ROUTE;
            }
            if (loc == avoided) {
                fill = Color.LIGHT_GRAY;
            }
            g.setColor(fill);
            g.fillRect(x, y, w, h);
            g.setColor(fill.darker());
            g.setStroke(new BasicStroke(1f));
            g.drawRect(x, y, w, h);
        }
        // 3. computed route on top of the walkways
        g.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.setColor(ROUTE);
        if (route != null) {
            for (DoublyLinkedList.Node<Location> n = route.getHeadNode(); n != null && n.getNext() != null; n = n.getNext()) {
                Location a = n.getValue();
                Location b = n.getNext().getValue();
                g.drawLine(sx(a.getX()), sy(a.getY()), sx(b.getX()), sy(b.getY()));
            }
        }
        // 4. junction dots and number markers
        g.setFont(MARK_FONT);
        FontMetrics fm = g.getFontMetrics();
        for (Location loc : graph.getVertices()) {
            int cx = sx(loc.getX());
            int cy = sy(loc.getY());
            if (loc.getKind() == Location.Kind.JUNCTION) {
                g.setColor(loc == avoided ? Color.GRAY : new Color(0x8A, 0x8F, 0x8A));
                g.fillOval(cx - 3, cy - 3, 6, 6);
            } else if (!loc.getCode().isEmpty()) {
                g.setColor(loc == avoided ? Color.GRAY : MARKER);
                g.fillOval(cx - 9, cy - 9, 18, 18);
                g.setColor(Color.WHITE);
                g.drawString(loc.getCode(), cx - fm.stringWidth(loc.getCode()) / 2, cy + 3);
            }
            if (loc == avoided) {
                g.setColor(ROUTE);
                g.setStroke(new BasicStroke(2.5f));
                g.drawLine(cx - 7, cy - 7, cx + 7, cy + 7);
                g.drawLine(cx - 7, cy + 7, cx + 7, cy - 7);
            }
            if (loc == currentStep) {
                g.setColor(Theme.GOLD);
                g.setStroke(new BasicStroke(3f));
                g.drawOval(cx - 13, cy - 13, 26, 26);
            }
        }
        // 5. names only where they help: start, destination, current step
        if (first != null) {
            label(g, first, 14);                 // start: below the marker
        }
        if (last != null && last != first) {
            label(g, last, -32);                 // destination: above the marker
        }
        if (currentStep != null && currentStep != first && currentStep != last) {
            label(g, currentStep, -9);           // current step: beside the marker
        }
        g.setFont(Theme.SMALL);
        g.setColor(new Color(0x55, 0x55, 0x55));
        g.drawString("Numbers = UNO-R campus map. Hover for names.", 8, getHeight() - 6);
    }

    private void label(Graphics2D g, Location loc, int dy) {
        g.setFont(LABEL_FONT);
        FontMetrics fm = g.getFontMetrics();
        String text = loc.getName();
        int w = fm.stringWidth(text) + 10;
        int x = Math.max(2, Math.min(getWidth() - w - 2, sx(loc.getX()) + 12));
        int y = Math.max(2, Math.min(getHeight() - 40, sy(loc.getY()) + dy));
        g.setColor(new Color(255, 255, 255, 235));
        g.fillRoundRect(x, y, w, 18, 8, 8);
        g.setColor(new Color(0x33, 0x33, 0x33));
        g.setStroke(new BasicStroke(1f));
        g.drawRoundRect(x, y, w, 18, 8, 8);
        g.drawString(text, x + 5, y + 13);
    }

    /** Shows the name of the place under the mouse pointer. */
    @Override
    public String getToolTipText(MouseEvent e) {
        computeTransform();
        for (Location loc : graph.getVertices()) {
            int w = Math.max(10, (int) Math.round(loc.getWidth() * scale));
            int h = Math.max(10, (int) Math.round(loc.getHeight() * scale));
            if (Math.abs(e.getX() - sx(loc.getX())) <= w / 2 && Math.abs(e.getY() - sy(loc.getY())) <= h / 2) {
                return loc.getKind() == Location.Kind.JUNCTION ? loc.getName() : loc.toString();
            }
        }
        return null;
    }
}
