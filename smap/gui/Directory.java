package smap.gui;

import smap.ds.CampusTree;
import smap.ds.HashTable;
import smap.model.DirectoryEntry;
import smap.service.CampusService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.JTree;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.TreePath;
import java.awt.BorderLayout;
import java.awt.GridLayout;

/**
 * Campus Directory screen.
 * - Search box -> HashTable lookup (exact) or keyword scan (suggestions).
 * - Tree view  -> built from the group's CampusTree by a recursive method.
 * - Recent searches -> the group's DynamicArray.
 */
class Directory extends ScreenPanel {

    final JTextField searchField = new JTextField(24);
    final JButton searchButton = Theme.primary("Search");
    final JButton navigateButton = Theme.button("Show Route to This Place");
    final JTextArea resultArea = new JTextArea(7, 30);
    final DefaultListModel<DirectoryEntry> suggestionModel = new DefaultListModel<>();
    final JList<DirectoryEntry> suggestionList = new JList<>(suggestionModel);
    final DefaultListModel<String> historyModel = new DefaultListModel<>();
    final JLabel hashStats = new JLabel(" ");
    final JLabel treeStats = new JLabel(" ");
    final JTree treeView;

    private final CampusService campus;
    private String selectedLocationId;

    Directory(Dashboard dashboard) {
        super(dashboard, "CAMPUS DIRECTORY");
        campus = dashboard.getContext().campus;
        treeView = new JTree(toSwingNode(campus.getTree().getRoot()));
        for (int i = 0; i < treeView.getRowCount(); i++) {
            treeView.expandRow(i);
        }

        JPanel searchRow = new JPanel();
        searchRow.setBackground(Theme.LIGHT);
        searchRow.add(Theme.label("Building, facility, or office:"));
        searchRow.add(searchField);
        searchRow.add(searchButton);
        searchRow.add(navigateButton);

        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        resultArea.setFont(Theme.BODY);

        JPanel left = new JPanel(new BorderLayout(0, 6));
        left.setBackground(Theme.LIGHT);
        left.add(titled(new JScrollPane(resultArea), "Search result"), BorderLayout.NORTH);
        JPanel lists = new JPanel(new GridLayout(1, 2, 6, 0));
        lists.setOpaque(false);
        lists.add(titled(new JScrollPane(suggestionList), "Suggestions (keyword scan)"));
        lists.add(titled(new JScrollPane(new JList<>(historyModel)), "Recent searches (dynamic array)"));
        left.add(lists, BorderLayout.CENTER);
        JPanel stats = new JPanel(new GridLayout(2, 1));
        stats.setOpaque(false);
        hashStats.setFont(Theme.SMALL);
        treeStats.setFont(Theme.SMALL);
        stats.add(hashStats);
        stats.add(treeStats);
        left.add(stats, BorderLayout.SOUTH);

        JPanel center = new JPanel(new GridLayout(1, 2, 8, 0));
        center.setBackground(Theme.LIGHT);
        center.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));
        center.add(left);
        center.add(titled(new JScrollPane(treeView), "Campus hierarchy (general tree)"));

        JPanel body = new JPanel(new BorderLayout());
        body.setBackground(Theme.LIGHT);
        body.add(searchRow, BorderLayout.NORTH);
        body.add(center, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

        searchButton.addActionListener(e -> runSearch());
        searchField.addActionListener(e -> runSearch());
        navigateButton.addActionListener(e -> navigate());
        suggestionList.addListSelectionListener(e -> {
            DirectoryEntry entry = suggestionList.getSelectedValue();
            if (entry != null && !e.getValueIsAdjusting()) {
                showEntry(entry);
            }
        });
        treeView.addTreeSelectionListener(e -> treeSelected(e.getPath()));
        navigateButton.setEnabled(false);
    }

    private static JPanel titled(java.awt.Component c, String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createTitledBorder(title));
        p.add(c);
        return p;
    }

    /** Recursively converts the custom tree into Swing tree nodes for display. */
    private static DefaultMutableTreeNode toSwingNode(CampusTree.TreeNode node) {
        DefaultMutableTreeNode swingNode = new DefaultMutableTreeNode(node);
        for (CampusTree.TreeNode child : node.getChildren()) {
            swingNode.add(toSwingNode(child));
        }
        return swingNode;
    }

    void runSearch() {
        CampusService.SearchResult result = campus.search(searchField.getText());
        suggestionModel.clear();
        if (result.isExactMatch()) {
            showEntry(result.getMatch());
            resultArea.append("\n\nHash lookup: key \"" + HashTable.normalize(searchField.getText())
                    + "\" -> bucket " + result.getBucket() + " (" + result.getChainLength()
                    + " entr" + (result.getChainLength() == 1 ? "y" : "ies") + " in this bucket).");
        } else {
            resultArea.setText(result.getMessage());
            for (DirectoryEntry e : result.getSuggestions()) {
                suggestionModel.addElement(e);
            }
            selectedLocationId = null;
            navigateButton.setEnabled(false);
            if (result.getSuggestions().isEmpty()) {
                dashboard.getContext().notifier.warning("Not Found", result.getMessage());
            }
        }
        refreshSideInfo();
    }

    private void showEntry(DirectoryEntry entry) {
        StringBuilder sb = new StringBuilder();
        sb.append(entry.getName()).append(" (").append(entry.getType()).append(")\n");
        sb.append("Location: ").append(entry.getTreeNode() == null
                ? campus.getTree().getRoot().getName() + " > " + entry.getName()
                : CampusTree.pathOf(entry.getTreeNode()));
        if (!entry.getFloor().isEmpty()) {
            sb.append("\nFloor: ").append(entry.getFloor());
        }
        resultArea.setText(sb.toString());
        selectedLocationId = entry.getLocationId();
        navigateButton.setEnabled(true);
    }

    private void treeSelected(TreePath path) {
        if (path == null) {
            return;
        }
        Object user = ((DefaultMutableTreeNode) path.getLastPathComponent()).getUserObject();
        CampusTree.TreeNode node = (CampusTree.TreeNode) user;
        resultArea.setText(node.getName() + " (" + node.getType() + ")\nPath: " + CampusTree.pathOf(node));
        selectedLocationId = node.getLocationId();
        navigateButton.setEnabled(selectedLocationId != null);
    }

    void navigate() {
        if (selectedLocationId != null) {
            dashboard.openMapTo(selectedLocationId);
        }
    }

    private void refreshSideInfo() {
        historyModel.clear();
        for (int i = campus.getSearchHistory().size() - 1; i >= 0; i--) {   // most recent first
            historyModel.addElement(campus.getSearchHistory().get(i));
        }
        HashTable<DirectoryEntry> index = campus.getDirectoryIndex();
        hashStats.setText(String.format("Hash index: %d keys | %d buckets | load factor %.2f | collisions %d | rehashes %d | longest chain %d",
                index.size(), index.capacity(), index.loadFactor(), index.getCollisionCount(),
                index.getRehashCount(), index.longestChain()));
        treeStats.setText("Campus tree: " + campus.getTree().size() + " nodes | height " + campus.getTree().height()
                + " | offices " + campus.getTree().offices().size());
    }

    @Override
    void onShow() {
        refreshSideInfo();
    }
}
