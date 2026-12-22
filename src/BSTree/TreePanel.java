package BSTree;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;

/**
 * Displays a Binary Search Tree using circles and connecting lines.
 */
public class TreePanel extends JPanel {

    private static final long serialVersionUID = 1L;

    private static final int DIAMETER = 40;
    private static final int H_STEP = 50;
    private static final int V_STEP = 75;
    private static final int MARGIN = 40;

    private final transient BinarySearchTree tree;
    private Integer highlightKey = null;
    private Integer parentKey = null;
    private Integer leftChildKey = null;
    private Integer rightChildKey = null;

    private final transient Map<Node, Point> positions = new HashMap<Node, Point>();
    private int column;

    /**
     * Creates a panel for displaying the given tree.
     *
     * @param tree the binary search tree
     */
    public TreePanel(BinarySearchTree tree) {
        this.tree = tree;
        setBackground(Color.WHITE);
    }

    /**
     * Sets the key to highlight.
     *
     * @param key the key to highlight, or null
     */
    public void setHighlight(Integer key) {
        this.highlightKey = key;
        this.parentKey = null;
        this.leftChildKey = null;
        this.rightChildKey = null;
    }

    /**
     * Sets the target node, its parent, and its children to highlight with
     * distinct colors (blue for target, orange for parent, green for children).
     *
     * @param key the target key to highlight, or null
     * @param parentKey the parent key to highlight, or null
     * @param leftKey the left child key to highlight, or null
     * @param rightKey the right child key to highlight, or null
     */
    public void setHighlightRelations(Integer key, Integer parentKey, Integer leftKey, Integer rightKey) {
        this.highlightKey = key;
        this.parentKey = parentKey;
        this.leftChildKey = leftKey;
        this.rightChildKey = rightKey;
    }

    /**
     * Returns the preferred size based on the tree dimensions.
     *
     * @return the preferred panel size
     */
    @Override
    public Dimension getPreferredSize() {
        int n = Math.max(tree.countNodes(), 1);
        int h = Math.max(tree.height(), 1);
        int width = 2 * MARGIN + (n - 1) * H_STEP + DIAMETER;
        int height = 2 * MARGIN + (h - 1) * V_STEP + DIAMETER;
        return new Dimension(Math.max(width, 600), Math.max(height, 300));
    }

    /**
     * Paints the tree on the panel.
     *
     * @param g the graphics context
     */
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        Node root = tree.getRoot();
        if (root == null) {
            g2.setFont(new Font("SansSerif", Font.PLAIN, 18));
            g2.setColor(Color.GRAY);
            g2.drawString("The tree is empty.", MARGIN, MARGIN + 20);
            return;
        }

        // Calculate the position of each node
        positions.clear();
        column = 0;
        layout(root, 0);

        // Center the tree if the panel is wider than the tree
        int treeWidth = 2 * MARGIN + (tree.countNodes() - 1) * H_STEP + DIAMETER;
        int offsetX = Math.max(0, (getWidth() - treeWidth) / 2);
        g2.translate(offsetX, 0);

        // Draw edges before drawing nodes
        g2.setStroke(new BasicStroke(1.5f));
        drawEdges(g2, root);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        drawNodes(g2, root);
    }

    /**
     * Calculates node positions using inorder traversal.
     *
     * @param node the current node
     * @param depth the current depth
     */
    private void layout(Node node, int depth) {
        class Visit {

            final Node node;
            final int depth;

            Visit(Node n, int d) {
                node = n;
                depth = d;
            }
        }
        java.util.Deque<Visit> stack = new java.util.ArrayDeque<>();
        Node current = node;
        int currentDepth = depth;
        while (current != null || !stack.isEmpty()) {
            while (current != null) {
                stack.push(new Visit(current, currentDepth));
                current = current.left;
                currentDepth++;
            }
            Visit visit = stack.pop();
            int x = MARGIN + column * H_STEP + DIAMETER / 2;
            int y = MARGIN + visit.depth * V_STEP + DIAMETER / 2;
            positions.put(visit.node, new Point(x, y));
            column++;
            current = visit.node.right;
            currentDepth = visit.depth + 1;
        }
    }

    /**
     * Draws lines connecting each node to its children.
     *
     * @param g2 the graphics context
     * @param node the current node
     */
    private void drawEdges(Graphics2D g2, Node node) {
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>();
        stack.push(node);
        g2.setColor(new Color(100, 120, 135));
        while (!stack.isEmpty()) {
            Node current = stack.pop();
            Point parent = positions.get(current);
            if (current.left != null) {
                Point child = positions.get(current.left);
                g2.drawLine(parent.x, parent.y, child.x, child.y);
                stack.push(current.left);
            }
            if (current.right != null) {
                Point child = positions.get(current.right);
                g2.drawLine(parent.x, parent.y, child.x, child.y);
                stack.push(current.right);
            }
        }
    }

    /**
     * Draws nodes as circles with their key values.
     *
     * @param g2 the graphics context
     * @param node the current node
     */
    private void drawNodes(Graphics2D g2, Node node) {
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>();
        stack.push(node);
        while (!stack.isEmpty()) {
            Node current = stack.pop();
            Point p = positions.get(current);
            int x = p.x - DIAMETER / 2, y = p.y - DIAMETER / 2;
            Color fillColor = Color.WHITE;
            Color textColor = new Color(60, 60, 60);

            if (highlightKey != null && highlightKey.intValue() == current.key) {
                fillColor = new Color(0, 51, 255);      // Bule: Find node
                textColor = Color.WHITE;
            } else if (parentKey != null && parentKey.intValue() == current.key) {
                fillColor = new Color(255, 152, 0);     // Orange: Parent node
                textColor = Color.WHITE;
            } else if ((leftChildKey != null && leftChildKey.intValue() == current.key)
                    || (rightChildKey != null && rightChildKey.intValue() == current.key)) {
                fillColor = new Color(46, 175, 80);     // Green: 2 childs node
                textColor = Color.WHITE;
            }

            g2.setColor(fillColor);
            g2.fillOval(x, y, DIAMETER, DIAMETER);
            g2.setColor(new Color(100, 120, 135));
            g2.drawOval(x, y, DIAMETER, DIAMETER);
            g2.setColor(textColor);

            String text = String.valueOf(current.key);
            FontMetrics fm = g2.getFontMetrics();
            int tx = p.x - fm.stringWidth(text) / 2;
            int ty = p.y + (fm.getAscent() - fm.getDescent()) / 2;
            g2.drawString(text, tx, ty);
            if (current.right != null) {
                stack.push(current.right);
            }
            if (current.left != null) {
                stack.push(current.left);
            }
        }
    }
}
