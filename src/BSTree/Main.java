package BSTree;

import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.Scanner;
import javax.swing.SwingUtilities;

/**
 * Main class: handles the menu and user input/output.
 */
public class Main {

    private static Scanner sc;

    private static final int[] MODULE_OFFSET = {0, 0, 4, 8, 13, 16};
    private static final int[] MODULE_SIZE = {0, 4, 4, 5, 3, 2};

    private static TreeWindow window = null;

    /**
     * Starts the Binary Search Tree program.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        BinarySearchTree tree = new BinarySearchTree();
        initWindow(tree);
        showTree(tree, null);

        int choice = 0;
        int module = 0;
        do {
            if (module == 0) {
                showMenu(getModuleMenuText());
                module = readModule();
                clearScreen();
                if (module != 6) {
                    continue;
                }
                choice = 19;
            } else {
                showMenu(getFunctionMenuText(module));
                int localChoice = readFunction(MODULE_SIZE[module]);
                clearScreen();
                if (localChoice == -1) {
                    module = 0;
                    choice = 0;
                    showTree(tree, null);
                    continue;
                }
                if (localChoice < 1 || localChoice > MODULE_SIZE[module]) {
                    System.out.println("Invalid choice. Please enter a number from 1 to "
                            + MODULE_SIZE[module] + ".");
                    choice = 0;
                    continue;
                }
                choice = MODULE_OFFSET[module] + localChoice;
            }
            showTree(tree, null);

            switch (choice) {

                // ==================== Insert & Delete ====================
                case 1: {
                    Integer addKey = readIntOrCancel(
                            "Enter a value to insert (C to cancel): ");

                    if (addKey == null) {
                        System.out.println("Insert operation cancelled.");
                        break;
                    }

                    if (tree.insert(addKey)) {
                        System.out.println("Inserted " + addKey + ".");
                        showTree(tree, null);
                    } else {
                        System.out.println("Value " + addKey
                                + " already exists. Nothing was added.");
                    }
                    break;
                }

                case 2: {
                    int[] values = readIntSequenceOrCancel(
                            "Enter values separated by spaces (C to cancel): ");

                    if (values == null) {
                        System.out.println("Insert sequence operation cancelled.");
                        break;
                    }

                    int inserted = tree.insertSequence(values);
                    int skipped = values.length - inserted;

                    System.out.println("Inserted " + inserted + " value(s).");

                    if (skipped > 0) {
                        System.out.println("Skipped " + skipped
                                + " duplicate value(s).");
                    }

                    if (inserted > 0) {
                        showTree(tree, null);
                    }
                    break;
                }

                case 3: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer delKey = readIntOrCancel(
                            "Enter a value to delete (C to cancel): ");

                    if (delKey == null) {
                        System.out.println("Delete operation cancelled.");
                        break;
                    }

                    if (tree.delete(delKey)) {
                        System.out.println("Deleted " + delKey + ".");
                        showTree(tree, null);
                    } else {
                        System.out.println("Value " + delKey
                                + " is not in the tree.");
                    }
                    break;
                }

                case 4:
                    if (tree.isEmpty()) {
                        System.out.println("The tree is already empty.");
                    } else {
                        tree.clear();
                        System.out.println("The whole tree has been cleared.");
                        showTree(tree, null);
                    }
                    break;

                // ==================== Search & Query ====================
                case 5: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer findKey = readIntOrCancel(
                            "Enter a value to find (C to cancel): ");

                    if (findKey == null) {
                        System.out.println("Find operation cancelled.");
                        break;
                    }

                    boolean found = tree.search(findKey) != null;

                    System.out.println(found
                            ? "Found " + findKey + " in the tree."
                            : "Value " + findKey + " was not found in the tree.");

                    showTree(tree, found ? findKey : null);
                    break;
                }

                case 6: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer key = readIntOrCancel(
                            "Enter a node value to find parent/child (C to cancel): ");

                    if (key == null) {
                        System.out.println("Find parent/child operation cancelled.");
                        break;
                    }

                    Node node = tree.search(key);
                    if (node == null) {
                        System.out.println("Value " + key + " was not found in the tree.");
                    } else {
                        Node parent = tree.findParent(key);
                        System.out.println("Node        : " + node.key);
                        System.out.println("Parent      : " + (parent != null ? parent.key : "None (Root node)"));
                        System.out.println("Left child  : " + (node.left != null ? node.left.key : "None"));
                        System.out.println("Right child : " + (node.right != null ? node.right.key : "None"));
                        System.out.println("Right child : " + (node.right != null ? node.right.key : "None"));
                        System.out.println("Highlight   : Blue = Node | Orange = Parent | Green = Child");

                        Integer pKey = (parent != null) ? parent.key : null;
                        Integer lKey = (node.left != null) ? node.left.key : null;
                        Integer rKey = (node.right != null) ? node.right.key : null;
                        showTreeRelations(tree, key, pKey, lKey, rKey);

                    }
                    break;
                }

                case 7: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer key = readIntOrCancel(
                            "Enter a node value to find successor/predecessor (C to cancel): ");

                    if (key == null) {
                        System.out.println("Find successor/predecessor operation cancelled.");
                        break;
                    }

                    if (tree.search(key) == null) {
                        System.out.println("Value " + key + " was not found in the tree.");
                    } else {
                        Node pred = tree.findPredecessor(key);
                        Node succ = tree.findSuccessor(key);
                        System.out.println("Node        : " + key);
                        System.out.println("Predecessor : " + (pred != null ? pred.key : "None"));
                        System.out.println("Successor   : " + (succ != null ? succ.key : "None"));
                        showTree(tree, key);
                    }
                    break;
                }

                case 8:
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                    } else {
                        System.out.println("Minimum: " + tree.min());
                        System.out.println("Maximum: " + tree.max());
                    }
                    break;

                // ==================== Traversal & Metrics ====================
                case 9:
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                    } else {
                        System.out.println("Preorder   (NLR): " + tree.preOrder());
                        System.out.println("Inorder    (LNR): " + tree.inOrder());
                        System.out.println("Postorder  (LRN): " + tree.postOrder());
                        System.out.println("Level-order     : " + tree.levelOrder());
                    }
                    break;

                case 10:
                    System.out.println("Total Nodes : " + tree.countNodes());
                    System.out.println("Height      : " + tree.height());
                    break;

                case 11:
                    System.out.println("Leaf Nodes     : " + tree.countLeafNodes());
                    break;

                case 12:
                    System.out.println("Internal Nodes : " + tree.countInternalNodes());
                    break;

                case 13: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer level = readIntOrCancel(
                            "Enter level to count (root is at level 1, C to cancel): ");

                    if (level == null) {
                        System.out.println("Count nodes at level operation cancelled.");
                        break;
                    }

                    if (level < 1) {
                        System.out.println("Level must be greater than or equal to 1.");
                        break;
                    }

                    int count = tree.countNodesAtLevel(level);
                    System.out.println("Nodes at level " + level + " : " + count);
                    if (count > 0) {
                        List<Integer> nodes = tree.getNodesAtLevel(level);
                        StringBuilder sb = new StringBuilder();
                        for (int k : nodes) {
                            sb.append(k).append(' ');
                        }
                        System.out.println("Values at level " + level + ": " + sb.toString().trim());
                    }
                    break;
                }

                // ==================== Advanced Algorithms ====================
                case 14: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    int total = tree.countNodes();
                    Integer k = readIntOrCancel(
                            "Enter k (1 to " + total + ", C to cancel): ");

                    if (k == null) {
                        System.out.println("Find k-th smallest element operation cancelled.");
                        break;
                    }

                    if (k < 1 || k > total) {
                        System.out.println("Invalid rank k. Must be between 1 and " + total + ".");
                        break;
                    }

                    Node kth = tree.findKthSmallest(k);
                    System.out.println("The " + k + "-th smallest element is: " + kth.key);
                    showTree(tree, kth.key);
                    break;
                }

                case 15: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer low = readIntOrCancel("Enter lower bound L (C to cancel): ");
                    if (low == null) {
                        System.out.println("Range search operation cancelled.");
                        break;
                    }

                    Integer high = readIntOrCancel("Enter upper bound R (C to cancel): ");
                    if (high == null) {
                        System.out.println("Range search operation cancelled.");
                        break;
                    }

                    if (low > high) {
                        System.out.println("Notice: L (" + low + ") > R (" + high
                                + "). Swapping bounds to [" + high + ", " + low + "].");
                        int temp = low;
                        low = high;
                        high = temp;
                    }

                    List<Integer> inRange = tree.rangeSearch(low, high);
                    System.out.println("Nodes in range [" + low + ", " + high
                            + "] (" + inRange.size() + " found):");
                    if (inRange.isEmpty()) {
                        System.out.println("No nodes found in this range.");
                    } else {
                        StringBuilder sb = new StringBuilder();
                        for (int val : inRange) {
                            sb.append(val).append(' ');
                        }
                        System.out.println("Values : " + sb.toString().trim());
                    }
                    break;
                }

                case 16: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty.");
                        break;
                    }

                    Integer n1 = readIntOrCancel("Enter first node value n1 (C to cancel): ");
                    if (n1 == null) {
                        System.out.println("Find LCA operation cancelled.");
                        break;
                    }

                    Integer n2 = readIntOrCancel("Enter second node value n2 (C to cancel): ");
                    if (n2 == null) {
                        System.out.println("Find LCA operation cancelled.");
                        break;
                    }

                    boolean found1 = tree.search(n1) != null;
                    boolean found2 = tree.search(n2) != null;

                    if (!found1 && !found2) {
                        System.out.println("Both values " + n1 + " and " + n2 + " were not found in the tree.");
                        break;
                    }
                    if (!found1) {
                        System.out.println("Value " + n1 + " was not found in the tree.");
                        break;
                    }
                    if (!found2) {
                        System.out.println("Value " + n2 + " was not found in the tree.");
                        break;
                    }

                    Node lca = tree.findLCA(n1, n2);
                    System.out.println("Lowest Common Ancestor (LCA) of " + n1 + " and " + n2 + " is: " + lca.key);
                    showTree(tree, lca.key);
                    break;
                }

                // ==================== File I/O ====================
                case 17: {
                    System.out.print("Enter file path (press Enter for 'bst_data.txt', C to cancel): ");
                    String path = sc.nextLine().trim();

                    if (path.equalsIgnoreCase("C")) {
                        System.out.println("Import operation cancelled.");
                        break;
                    }

                    if (path.isEmpty()) {
                        path = "bst_data.txt";
                    }

                    try {
                        int[] result = tree.importFromFile(path);
                        System.out.println("Imported " + result[0] + " value(s) from '" + path + "'.");
                        if (result[1] > 0) {
                            System.out.println("Skipped " + result[1] + " duplicate value(s).");
                        }
                        if (result[0] > 0) {
                            showTree(tree, null);
                        }
                    } catch (Exception e) {
                        System.out.println("Failed to import: " + e.getMessage());
                    }
                    break;
                }

                case 18: {
                    if (tree.isEmpty()) {
                        System.out.println("The tree is empty. Nothing to export.");
                        break;
                    }

                    System.out.print("Enter export file path (press Enter for 'bst_export.txt', C to cancel): ");
                    String path = sc.nextLine().trim();

                    if (path.equalsIgnoreCase("C")) {
                        System.out.println("Export operation cancelled.");
                        break;
                    }

                    if (path.isEmpty()) {
                        path = "bst_export.txt";
                    }

                    try {
                        tree.exportTraversalsToFile(path);
                        System.out.println("Successfully exported tree traversals to '" + path + "'.");
                    } catch (Exception e) {
                        System.out.println("Failed to export: " + e.getMessage());
                    }
                    break;
                }

                // ==================== Exit ====================
                case 19:
                    if (!GraphicsEnvironment.isHeadless()) {
                        SwingUtilities.invokeLater(new Runnable() {
                            @Override
                            public void run() {
                                if (window != null) {
                                    window.dispose();
                                }
                            }
                        });
                    }
                    System.out.println("Goodbye.");
                    break;

                default:
                    System.out.println("Invalid choice.");
            }
            if (choice != 19) {
                System.out.println();
                System.out.println(">> Press Enter once: choose another function in this menu.");
                System.out.println(">> Press Enter twice: back to main menu.");
                sc.nextLine();
            }
        } while (choice != 19);
    }

    /**
     * Displays the tree in the visualization window or prints it to the console
     * when running in headless mode.
     *
     * @param tree the binary search tree
     * @param highlightKey the key to highlight, or {@code null} if none
     */
    private static void showTree(final BinarySearchTree tree, final Integer highlightKey) {
        if (window == null) {
            tree.display();
            return;
        }

        // Update Swing components on the Event Dispatch Thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                window.showTree(highlightKey);
            }
        });
    }

    /**
     * Initializes the GUI window and redirects standard input and output streams
     * to the embedded console panel. Falls back to standard system input when
     * running in headless mode.
     *
     * @param tree the binary search tree to visualize
     */
    private static void initWindow(final BinarySearchTree tree) {
        if (GraphicsEnvironment.isHeadless()) {
            sc = new Scanner(System.in);
            return;
        }

        try {
            SwingUtilities.invokeAndWait(new Runnable() {
                @Override
                public void run() {
                    window = new TreeWindow(tree);
                }
            });
        } catch (Exception e) {
            throw new RuntimeException("Cannot create window", e);
        }

        ConsolePanel console = window.getConsole();
        System.setOut(console.getOut());
        System.setIn(console.getIn());
        sc = new Scanner(System.in, "UTF-8");
    }

    /**
     * Displays the tree window with distinct highlights for the target node,
     * its parent, and its children.
     *
     * @param tree the binary search tree
     * @param highlightKey the target key to highlight, or null
     * @param parentKey the parent key to highlight, or null
     * @param leftKey the left child key to highlight, or null
     * @param rightKey the right child key to highlight, or null
     */
    private static void showTreeRelations(final BinarySearchTree tree, final Integer highlightKey,
            final Integer parentKey, final Integer leftKey, final Integer rightKey) {
        if (window == null) {
            tree.display();
            return;
        }
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                window.showTreeRelations(highlightKey, parentKey, leftKey, rightKey);
            }
        });
    }

     * Clears the console output area.
     */
    private static void clearScreen() {
        if (window != null) {
            window.getConsole().clear();
        } else {
            System.out.println();
        }
    }

    /**
     * Displays the given menu text in the fixed menu panel, or prints it to the
     * console when running in headless mode.
     *
     * @param text the formatted menu text to display
     */
    private static void showMenu(String text) {
        if (window != null) {
            window.setMenuText(text);
        } else {
            System.out.println(text);
        }
    }

    /**
     * Builds the main category selection menu text.
     *
     * @return the formatted main menu string
     */
    private static String getModuleMenuText() {
        return "================ BINARY SEARCH TREE MENU ================\n"
                + "1. Insert & Delete\n"
                + "2. Search & Query\n"
                + "3. Traversal & Metrics\n"
                + "4. Advanced Algorithms\n"
                + "5. File I/O\n"
                + "6. Exit\n"
                + "=========================================================";
    }

    /**
     * Builds the function sub-menu text for the selected category.
     *
     * @param module the selected category index (1 to 5)
     * @return the formatted sub-menu string
     */
    private static String getFunctionMenuText(int module) {
        StringBuilder sb = new StringBuilder();
        switch (module) {
            case 1:
                sb.append("==================== Insert & Delete ====================\n");
                sb.append("1. Insert a value\n");
                sb.append("2. Insert a sequence of values\n");
                sb.append("3. Delete a value\n");
                sb.append("4. Delete the whole tree\n");
                break;
            case 2:
                sb.append("==================== Search & Query =====================\n");
                sb.append("1. Find a node\n");
                sb.append("2. Find parent / child\n");
                sb.append("3. Find successor / predecessor\n");
                sb.append("4. Find minimum / maximum\n");
                break;
            case 3:
                sb.append("================== Traversal & Metrics ==================\n");
                sb.append("1. Traverse the tree (Pre, In, Post, Level-order)\n");
                sb.append("2. Count total nodes and height\n");
                sb.append("3. Count leaf nodes\n");
                sb.append("4. Count internal nodes\n");
                sb.append("5. Count nodes at a specific level\n");
                break;
            case 4:
                sb.append("================== Advanced Algorithms ==================\n");
                sb.append("1. Find the k-th smallest element\n");
                sb.append("2. Find nodes in range [L, R]\n");
                sb.append("3. Find Lowest Common Ancestor (LCA)\n");
                break;
            default:
                sb.append("======================= File I/O ========================\n");
                sb.append("1. Import tree data from a text file (.txt)\n");
                sb.append("2. Export tree traversals to a text file (.txt)\n");
        }
        sb.append("=========================================================");
        return sb.toString();
    }

    /**
     * Reads and validates the user's main menu selection.
     *
     * @return the selected option from 1 to 5, or 6 to exit
     */
    private static int readModule() {
        int m;
        do {
            m = readInt("Select an option: ");
            if (m < 1 || m > 6) {
                System.out.println("Please choose a number from 1 to 6.");
            }
        } while (m < 1 || m > 6);
        return m;
    }

    /**
     * Reads a function choice within the active sub-menu. Pressing Enter on an
     * empty line returns {@code -1} to navigate back to the main menu.
     *
     * @param maxChoice the highest valid choice number in the current sub-menu
     * @return the entered integer choice, or {@code -1} to go back
     */
    private static int readFunction(int maxChoice) {
        while (true) {
            System.out.print("Choice (1-" + maxChoice + ", or press Enter to go back): ");
            String line = sc.nextLine().trim();
            if (line.isEmpty()) {
                return -1;
            }
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads an integer from the user.
     *
     * @param prompt the input message
     * @return the entered integer
     */
    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();

            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid integer.");
            }
        }
    }

    /**
     * Reads an integer or cancels the current operation.
     *
     * @param prompt the input message
     * @return the entered integer, or null if cancelled
     */
    private static Integer readIntOrCancel(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();

            if (line.equalsIgnoreCase("C")) {
                return null;
            }

            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println(
                        "Please enter a valid integer or C to cancel.");
            }
        }
    }

    /**
     * Reads and validates a sequence of integers.
     *
     * @param prompt the input message
     * @return the integer array, or null if cancelled
     */
    private static int[] readIntSequenceOrCancel(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = sc.nextLine().trim();

            if (line.equalsIgnoreCase("C")) {
                return null;
            }

            // Accept only integers separated by spaces.
            if (!line.matches("[+-]?\\d+(\\s+[+-]?\\d+)*")) {
                System.out.println(
                        "Invalid format. Enter integers separated by spaces.");
                continue;
            }

            String[] parts = line.split("\\s+");
            int[] values = new int[parts.length];

            try {
                for (int i = 0; i < parts.length; i++) {
                    values[i] = Integer.parseInt(parts[i]);
                }

                return values;
            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid integer. Please enter values within the integer range.");
            }
        }
    }
}
