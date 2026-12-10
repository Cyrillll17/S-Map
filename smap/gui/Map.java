package smap.gui;

import smap.ds.DoublyLinkedList;
import smap.ds.DynamicArray;
import smap.model.Location;
import smap.model.RouteResult;
import smap.service.CampusService;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Campus Map and Directions screen.
 * Button events only read the selections and call CampusService (Dijkstra, BFS,
 * or backtracking). The returned route is stored in a DoublyLinkedList so the
 * user can step forward and backward through it.
 */
class Map extends ScreenPanel {

    private static final String NONE = "(none)";

    final JComboBox<Location> startBox = new JComboBox<>();
    final JComboBox<Location> goalBox = new JComboBox<>();
    final JComboBox<Object> avoidBox = new JComboBox<>();
    final JRadioButton shortestRadio = new JRadioButton("Shortest distance (Dijkstra)", true);
    final JRadioButton fewestRadio = new JRadioButton("Fewest stops (BFS)");
    final JButton directionsButton = Theme.primary("Get Directions");
    final JButton alternativesButton = Theme.button("Alternative Routes");
    final JButton prevButton = Theme.button("◀ Previous Step");
    final JButton nextButton = Theme.button("Next Step ▶");
    final JTextArea output = new JTextArea(12, 30);
    final JLabel stepLabel = new JLabel(" ");
    final CampusMapCanvas canvas;

    private final CampusService campus;
    private RouteResult lastRoute;
    private DoublyLinkedList.Node<Location> stepNode;
    private int stepNumber;

    Map(Dashboard dashboard) {
        super(dashboard, "CAMPUS MAP AND DIRECTIONS");
        campus = dashboard.getContext().campus;
        canvas = new CampusMapCanvas(campus.getGraph());

        DynamicArray<Location> choices = campus.selectableLocations();
        for (Location loc : choices) {
            startBox.addItem(loc);
            goalBox.addItem(loc);
        }
        if (goalBox.getItemCount() > 1) {
            goalBox.setSelectedIndex(1);   // start = Main Gate, destination = first numbered place
        }
        avoidBox.addItem(NONE);
        for (Location loc : campus.getGraph().getVertices()) {
            avoidBox.addItem(loc);
        }
        ButtonGroup group = new ButtonGroup();
        group.add(shortestRadio);
        group.add(fewestRadio);
        shortestRadio.setOpaque(false);
        fewestRadio.setOpaque(false);

        JPanel controls = new JPanel(new GridBagLayout());
        controls.setBackground(Theme.LIGHT);
        controls.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0; c.gridy = 0; c.fill = GridBagConstraints.HORIZONTAL; c.weightx = 1;
        c.insets = new Insets(3, 3, 3, 3);
        controls.add(Theme.label("Starting point:"), c); c.gridy++;
        controls.add(startBox, c); c.gridy++;
        controls.add(Theme.label("Destination:"), c); c.gridy++;
        controls.add(goalBox, c); c.gridy++;
        controls.add(Theme.label("Avoid (closed area, optional):"), c); c.gridy++;
        controls.add(avoidBox, c); c.gridy++;
        controls.add(shortestRadio, c); c.gridy++;
        controls.add(fewestRadio, c); c.gridy++;
        JPanel row1 = new JPanel(new java.awt.GridLayout(1, 2, 6, 0));
        row1.setOpaque(false);
        row1.add(directionsButton);
        row1.add(alternativesButton);
        controls.add(row1, c); c.gridy++;
        JPanel row2 = new JPanel(new java.awt.GridLayout(1, 2, 6, 0));
        row2.setOpaque(false);
        row2.add(prevButton);
        row2.add(nextButton);
        controls.add(row2, c); c.gridy++;
        stepLabel.setFont(Theme.BODY);
        controls.add(stepLabel, c); c.gridy++;
        output.setEditable(false);
        output.setLineWrap(true);
        output.setWrapStyleWord(true);
        output.setFont(Theme.BODY);
        c.weighty = 1; c.fill = GridBagConstraints.BOTH;
        controls.add(new JScrollPane(output), c);

        JPanel center = new JPanel(new BorderLayout(8, 0));
        center.setBackground(Theme.LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(8, 8, 0, 8));
        center.add(canvas, BorderLayout.WEST);
        center.add(controls, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        directionsButton.addActionListener(e -> getDirections());
        alternativesButton.addActionListener(e -> showAlternatives());
        nextButton.addActionListener(e -> step(true));
        prevButton.addActionListener(e -> step(false));
        updateStepButtons();
    }

    private String selectedId(JComboBox<?> box) {
        Object item = box.getSelectedItem();
        return item instanceof Location ? ((Location) item).getId() : null;
    }

    /** "Get Directions": calls Dijkstra or BFS through CampusService. */
    void getDirections() {
        String start = selectedId(startBox);
        String goal = selectedId(goalBox);
        String avoid = selectedId(avoidBox);
        CampusService.RouteMode mode = fewestRadio.isSelected()
                ? CampusService.RouteMode.FEWEST_STOPS : CampusService.RouteMode.SHORTEST_DISTANCE;
        RouteResult result = campus.route(start, goal, avoid, mode);
        lastRoute = result;
        if (!result.isFound()) {
            output.setText(result.getMessage());
            canvas.showRoute(null, null, campus.getGraph().getLocation(avoid == null ? "" : avoid));
            stepNode = null;
            stepLabel.setText(" ");
            updateStepButtons();
            dashboard.getContext().notifier.warning("No Route", result.getMessage());
            return;
        }
        output.setText("Method: " + result.getAlgorithm() + "\n"
                + "Route: " + result.getPath().toForwardString(" → ") + "\n\n"
                + campus.directionsText(result));
        output.setCaretPosition(0);
        stepNode = result.getPath().getHeadNode();
        stepNumber = 1;
        refreshStep(avoid);
    }

    /** "Alternative Routes": calls the recursive backtracking finder. */
    void showAlternatives() {
        String start = selectedId(startBox);
        String goal = selectedId(goalBox);
        String avoid = selectedId(avoidBox);
        DynamicArray<RouteResult> routes = campus.alternativeRoutes(start, goal, avoid);
        if (routes.isEmpty()) {
            output.setText("No alternative route is available for the selected places.");
            dashboard.getContext().notifier.warning("No Route", "No alternative route is available.");
            return;
        }
        StringBuilder sb = new StringBuilder("Alternative routes (recursive backtracking, best "
                + routes.size() + "):\n\n");
        int i = 1;
        for (RouteResult r : routes) {
            sb.append("Route ").append(i++).append(" - about ").append(Math.round(r.getTotalMeters()))
                    .append(" m, ").append(r.getStops()).append(" segment(s):\n")
                    .append(r.getPath().toForwardString(" → ")).append("\n\n");
        }
        output.setText(sb.toString());
        output.setCaretPosition(0);
        lastRoute = routes.get(0);
        stepNode = lastRoute.getPath().getHeadNode();
        stepNumber = 1;
        refreshStep(avoid);
    }

    /** Moves along the doubly linked list: next = forward link, previous = backward link. */
    void step(boolean forward) {
        if (stepNode == null) {
            return;
        }
        DoublyLinkedList.Node<Location> target = forward ? stepNode.getNext() : stepNode.getPrev();
        if (target == null) {
            return;
        }
        stepNode = target;
        stepNumber += forward ? 1 : -1;
        refreshStep(selectedId(avoidBox));
    }

    private void refreshStep(String avoid) {
        canvas.showRoute(lastRoute.getPath(), stepNode.getValue(),
                avoid == null ? null : campus.getGraph().getLocation(avoid));
        stepLabel.setText("Step " + stepNumber + " of " + lastRoute.getPath().size() + ": "
                + stepNode.getValue().getName());
        updateStepButtons();
    }

    private void updateStepButtons() {
        prevButton.setEnabled(stepNode != null && stepNode.getPrev() != null);
        nextButton.setEnabled(stepNode != null && stepNode.getNext() != null);
    }

    /** Pre-selects a destination (called from the Directory and Service screens). */
    void selectDestination(String locationId) {
        for (int i = 0; i < goalBox.getItemCount(); i++) {
            if (goalBox.getItemAt(i).getId().equalsIgnoreCase(locationId)) {
                goalBox.setSelectedIndex(i);
                return;
            }
        }
    }

    RouteResult getLastRoute() {
        return lastRoute;
    }
}
