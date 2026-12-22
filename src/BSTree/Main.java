package BSTree;

import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.Scanner;
import javax.swing.SwingUtilities;

/**
 * Main class: handles the menu and user input/output.
 */
public class Main {

    // [EDIT] Không khởi tạo ở đây, phải đợi System.in được chuyển hướng (xem initWindow)
    private static Scanner sc;

    // [NEW] Chức năng đầu / cuối của từng module (chỉ số 1..5, ô 0 bỏ trống)
    private static final int[] MODULE_FIRST = {0, 1, 5, 9, 14, 17};
    private static final int[] MODULE_LAST = {0, 4, 8, 13, 16, 18};

    // Tree visualization window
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

        int choice = 0;                      // [EDIT] gán sẵn 0
        int module = 0;                      // [NEW] 0 = màn hình chọn module, 1..5 = đang trong module
        do {
            if (module == 0) {
                // ===== [NEW] MÀN HÌNH CHỌN MODULE =====
                showMenu(getModuleMenuText());
                module = readModule();                // 1..5, hoặc 6 = Exit
                clearScreen();
                if (module != 6) {
                    continue;                         // vào module -> quay lại đầu vòng lặp
                }
                choice = 19;                          // chọn Exit -> chạy xuống case 19
            } else {
                // ===== [NEW] TRONG MODULE: menu chức năng + chọn chức năng =====
                showMenu(getFunctionMenuText(module));
                choice = readFunction();              // -1 = người dùng nhấn Enter (quay lại)
                clearScreen();                        // xóa kết quả của chức năng trước
                if (choice == -1) {
                    module = 0;                       // Enter lần 2 -> ra chọn module
                    choice = 0;
                    showTree(tree, null);             // bỏ tô sáng node cũ
                    continue;
                }
                if (choice < MODULE_FIRST[module] || choice > MODULE_LAST[module]) {
                    System.out.println("Invalid choice. Please pick a function of this module.");
                    choice = 0;
                    continue;
                }
            }
            showTree(tree, null);

            switch (choice) {          // <- giữ nguyên, các case 1..19 không đụng tới

                // ==================== Module 1: Insert & Delete ====================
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

                // ==================== Module 2: Search & Query ====================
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

                // ==================== Module 3: Traversal & Metrics ====================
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

                // ==================== Module 4: Advanced Algorithms ====================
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

                // ==================== Module 5: File I/O ====================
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
                    System.out.println(
                            "Invalid choice. Please enter a number from 1 to 19.");
            }
            // [NEW] Chạy xong chức năng: GIỮ NGUYÊN kết quả trên màn hình, dặn người dùng
            if (choice != 19) {
                System.out.println();
                System.out.println(">> Press Enter once: choose another function of this module.");
                System.out.println(">> Press Enter twice: back to module selection.");
                sc.nextLine();                        // chờ Enter lần 1
            }
        } while (choice != 19);
    }

    /**
     * Displays the tree in a separate window.
     *
     * @param tree the binary search tree
     * @param highlightKey the key to highlight, or null
     */
    private static void showTree(final BinarySearchTree tree, final Integer highlightKey) {
        if (window == null) {      // [EDIT] trước là GraphicsEnvironment.isHeadless()
            tree.display();
            return;
        }

        // Create and update Swing components on the Event Dispatch Thread.
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {

                window.showTree(highlightKey);
            }
        });
    }

    // [NEW] Tạo cửa sổ + chuyển System.in/out. Gọi 1 lần ở đầu main()
    private static void initWindow(final BinarySearchTree tree) {
        if (GraphicsEnvironment.isHeadless()) {
            sc = new Scanner(System.in);
            return;
        }

        try {
            // Tạo cửa sổ trên luồng giao diện và ĐỢI tạo xong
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
        System.setOut(console.getOut());      // println -> khung OUTPUT
        System.setIn(console.getIn());        // Scanner <- gõ trong khung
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

// [NEW] Xóa màn hình output
    private static void clearScreen() {
        if (window != null) {
            window.getConsole().clear();
        } else {
            System.out.println();
        }
    }

    // [EDIT] Trước là printMenu() in ra console, giờ trả về chuỗi để đưa vào khung MENU
    private static String getMenuText() {
        StringBuilder sb = new StringBuilder();
        sb.append("================ BINARY SEARCH TREE MENU ================\n");
        sb.append("--- [Module 1: Insert & Delete] ---\n");
        sb.append("1. Insert a value\n");
        sb.append("2. Insert a sequence of values\n");
        sb.append("3. Delete a value\n");
        sb.append("4. Delete the whole tree\n");
        sb.append("\n");
        sb.append("--- [Module 2: Search & Query] ---\n");
        sb.append("5. Find a node\n");
        sb.append("6. Find parent / child\n");
        sb.append("7. Find successor / predecessor\n");
        sb.append("8. Find minimum / maximum\n");
        sb.append("\n");
        sb.append("--- [Module 3: Traversal & Metrics] ---\n");
        sb.append("9. Traverse the tree (Pre, In, Post, Level-order)\n");
        sb.append("10. Count total nodes and height\n");
        sb.append("11. Count leaf nodes\n");
        sb.append("12. Count internal nodes\n");
        sb.append("13. Count nodes at a specific level\n");
        sb.append("\n");
        sb.append("--- [Module 4: Advanced Algorithms] ---\n");
        sb.append("14. Find the k-th smallest element\n");
        sb.append("15. Find nodes in range [L, R]\n");
        sb.append("16. Find Lowest Common Ancestor (LCA)\n");
        sb.append("\n");
        sb.append("--- [Module 5: File I/O] ---\n");
        sb.append("17. Import tree data from a text file (.txt)\n");
        sb.append("18. Export tree traversals to a text file (.txt)\n");
        sb.append("\n");
        sb.append("---------------------------------------------------------\n");
        sb.append("19. Exit\n");
        sb.append("=========================================================\n");
        return sb.toString();
    }

    // [NEW] Đưa menu vào khung menu cố định (hoặc in ra console nếu không có cửa sổ)
    private static void showMenu(String text) {
        if (window != null) {
            window.setMenuText(text);
        } else {
            System.out.println(text);
        }
    }

// [NEW] Menu chọn module
    private static String getModuleMenuText() {
        return "================ SELECT A MODULE ================\n"
                + "1. Module 1: Insert & Delete\n"
                + "2. Module 2: Search & Query\n"
                + "3. Module 3: Traversal & Metrics\n"
                + "4. Module 4: Advanced Algorithms\n"
                + "5. Module 5: File I/O\n"
                + "6. Exit\n"
                + "=================================================";
    }

// [NEW] Menu chức năng của từng module
    private static String getFunctionMenuText(int module) {
        StringBuilder sb = new StringBuilder();
        switch (module) {
            case 1:
                sb.append("=========== MODULE 1: Insert & Delete ===========\n");
                sb.append("1. Insert a value\n");
                sb.append("2. Insert a sequence of values\n");
                sb.append("3. Delete a value\n");
                sb.append("4. Delete the whole tree\n");
                break;
            case 2:
                sb.append("=========== MODULE 2: Search & Query ===========\n");
                sb.append("5. Find a node\n");
                sb.append("6. Find parent / child\n");
                sb.append("7. Find successor / predecessor\n");
                sb.append("8. Find minimum / maximum\n");
                break;
            case 3:
                sb.append("======== MODULE 3: Traversal & Metrics ========\n");
                sb.append("9. Traverse the tree (Pre, In, Post, Level-order)\n");
                sb.append("10. Count total nodes and height\n");
                sb.append("11. Count leaf nodes\n");
                sb.append("12. Count internal nodes\n");
                sb.append("13. Count nodes at a specific level\n");
                break;
            case 4:
                sb.append("======== MODULE 4: Advanced Algorithms ========\n");
                sb.append("14. Find the k-th smallest element\n");
                sb.append("15. Find nodes in range [L, R]\n");
                sb.append("16. Find Lowest Common Ancestor (LCA)\n");
                break;
            default:
                sb.append("============== MODULE 5: File I/O ==============\n");
                sb.append("17. Import tree data from a text file (.txt)\n");
                sb.append("18. Export tree traversals to a text file (.txt)\n");
        }
        sb.append("================================================");
        return sb.toString();
    }

// [NEW] Đọc module: 1..5 hoặc 6 (Exit)
    private static int readModule() {
        int m;
        do {
            m = readInt("Select module (1-5, 6 = Exit): ");
            if (m < 1 || m > 6) {
                System.out.println("Please choose a number from 1 to 6.");
            }
        } while (m < 1 || m > 6);
        return m;
    }

// [NEW] Đọc chức năng trong module. Nhấn Enter (để trống) trả về -1 = quay lại chọn module
    private static int readFunction() {
        while (true) {
            System.out.print("Choice (or just press Enter to go back to modules): ");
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
