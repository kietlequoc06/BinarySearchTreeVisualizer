package BSTree;

import java.awt.Color;
import java.awt.Dimension;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.SwingUtilities;

/**
 * Main application window that combines an embedded interactive console panel
 * in the upper pane and a scrollable Binary Search Tree visualization in the
 * lower pane.
 */
public class TreeWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private final TreePanel panel;
    private final ConsolePanel console = new ConsolePanel();
    private final JSplitPane split;
    private boolean shown = false;

    /**
     * Creates a window for displaying the console interface and tree visualization.
     *
     * @param tree the binary search tree to visualize
     */
    public TreeWindow(BinarySearchTree tree) {
        super("Binary Search Tree");
        panel = new TreePanel(tree);

        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JScrollPane treeScroll = new JScrollPane(panel);
        treeScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(150, 150, 150)));

        split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, console, treeScroll);
        split.setResizeWeight(0.5);
        split.setContinuousLayout(true);
        split.setBorder(null);
        split.setDividerSize(3);
        add(split);

        setMinimumSize(new Dimension(900, 600));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
    }

    /**
     * Displays the window on first invocation and refreshes the tree panel.
     *
     * @param highlightKey the key to highlight, or {@code null} if no node should be highlighted
     */
    public void showTree(final Integer highlightKey) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                panel.setHighlight(highlightKey);
                if (!shown) {
                    shown = true;
                    setVisible(true);
                    split.setDividerLocation(0.5);
                    console.focusInput();
                }
                panel.revalidate();
                panel.repaint();
            }
        });
    }

    /**
     * Updates the tree window and highlights the target node along with its
     * parent and children.
     *
     * @param highlightKey the target key to highlight, or null
     * @param parentKey the parent key to highlight, or null
     * @param leftKey the left child key to highlight, or null
     * @param rightKey the right child key to highlight, or null
     */
    public void showTreeRelations(final Integer highlightKey, final Integer parentKey,
            final Integer leftKey, final Integer rightKey) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                panel.setHighlightRelations(highlightKey, parentKey, leftKey, rightKey);
                if (!shown) {
                    shown = true;
                    setVisible(true);
                    split.setDividerLocation(0.5);
                    console.focusInput();
                }
                panel.revalidate();
                panel.repaint();
            }
        });
    }

    /**
     * Returns the embedded console panel used to redirect standard I/O streams.
     *
     * @return the embedded {@link ConsolePanel}
     */
    public ConsolePanel getConsole() {
        return console;
    }

    /**
     * Updates the text displayed in the fixed menu area.
     *
     * @param text the menu text to display
     */
    public void setMenuText(final String text) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                console.setMenu(text);
            }
        });
    }
}
