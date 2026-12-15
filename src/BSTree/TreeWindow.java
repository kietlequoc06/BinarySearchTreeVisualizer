package BSTree;

import java.awt.Dimension;
import java.awt.Toolkit;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;

/**
 * Displays the Binary Search Tree in a separate window.
 */
public class TreeWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private final TreePanel panel;

    /**
     * Creates a window for displaying the tree.
     *
     * @param tree the binary search tree
     */
    public TreeWindow(BinarySearchTree tree) {
        super("Binary Search Tree");
        panel = new TreePanel(tree);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        add(new JScrollPane(panel));
        setSize(900, 520);

        // Position the window at the top-right corner of the screen
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        setLocation(Math.max(0, screen.width - getWidth() - 20), 40);

        // Keep the window from stealing focus
        setFocusableWindowState(false);
        setAlwaysOnTop(true);
    }

    /**
     * Displays the window and updates the tree.
     *
     * @param highlightKey the key to highlight, or null
     */
    public void showTree(final Integer highlightKey) {
        // Run Swing operations on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                panel.setHighlight(highlightKey);
                setVisible(true);
                panel.revalidate();
                panel.repaint();
            }
        });
    }
}
