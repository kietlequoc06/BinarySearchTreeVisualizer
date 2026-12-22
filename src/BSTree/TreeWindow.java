package BSTree;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 * Displays the Binary Search Tree in a separate window.
 */
public class TreeWindow extends JFrame {

    private static final long serialVersionUID = 1L;

    private final TreePanel panel;

    private final ConsolePanel console = new ConsolePanel();   // [NEW]
    private final JTextArea menuArea = new JTextArea();        // [NEW]
    private final JSplitPane split;                            // [NEW]
    private boolean shown = false;                             // [NEW]

    /**
     * Creates a window for displaying the tree.
     *
     * @param tree the binary search tree
     */
    public TreeWindow(BinarySearchTree tree) {
        super("Binary Search Tree");
        panel = new TreePanel(tree);

        setDefaultCloseOperation(EXIT_ON_CLOSE); //DISPOSE_ON_CLOSE->EXIT_ON_CLOSE

        // [NEW] Nửa dưới: cây
        JScrollPane treeScroll = new JScrollPane(panel);
        treeScroll.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(150, 150, 150)));

        // [NEW] Chia dọc: trên = menu + console, dưới = cây
        split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, console, treeScroll);  // [EDIT] top -> console
        split.setResizeWeight(0.5);                                              // [EDIT]
        split.setContinuousLayout(true);
        split.setBorder(null);                                                   // [NEW]
        split.setDividerSize(3);
        add(split);
        //setSize(900, 520);

        // [EDIT] Mặc định phóng to toàn màn hình
        setMinimumSize(new Dimension(900, 600));
        setSize(1280, 800);                      // kích thước khi bấm "thu nhỏ"
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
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
                //setVisible(true);
                // [EDIT] Chỉ mở cửa sổ ở lần đầu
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
     * [NEW] Cho Main lấy console để chuyển hướng System.in / System.out.
     */
    public ConsolePanel getConsole() {
        return console;
    }

    /**
     * [NEW] Ghi nội dung menu vào khung MENU.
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
