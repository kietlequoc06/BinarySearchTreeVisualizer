package BSTree;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Scanner;

/**
 * Implements the Binary Search Tree operations. Left subtree keys are smaller
 * than the root key. Right subtree keys are greater than the root key.
 * Duplicate keys are not allowed.
 */
public class BinarySearchTree {

    private Node root;

    /**
     * Creates an empty binary search tree.
     */
    public BinarySearchTree() {
        root = null;
    }

    /**
     * Checks whether the tree is empty.
     *
     * @return true if the tree is empty
     */
    public boolean isEmpty() {
        return root == null;
    }

    /**
     * Returns the root node.
     *
     * @return the root node
     */
    public Node getRoot() {
        return root;
    }

    // ===================== 1. INSERT =====================
    /**
     * Inserts a new key into the tree using iteration.
     *
     * @param key the value to insert
     * @return true if inserted successfully, false if the key already exists
     */
    public boolean insert(int key) {
        Node newNode = new Node(key);
        if (root == null) {
            root = newNode;
            return true;
        }
        Node current = root;
        Node parent = null;
        while (current != null) {
            parent = current;
            if (key < current.key) {
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                return false;
            }
        }
        if (key < parent.key) {
            parent.left = newNode;
        } else {
            parent.right = newNode;
        }
        return true;
    }

    /**
     * Inserts multiple values into the tree. A null array is rejected.
     *
     * @param values the values to insert
     * @return the number of values inserted successfully
     * @throws IllegalArgumentException if values is null
     */
    public int insertSequence(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("Values must not be null.");
        }
        int inserted = 0;
        for (int value : values) {
            if (insert(value)) inserted++;
        }
        return inserted;
    }

    // ===================== 2. SEARCH & QUERY =====================
    /**
     * Searches for a key in the tree.
     *
     * @param key the value to search for
     * @return the node containing the key, or null if not found
     */
    public Node search(int key) {
        Node current = root;
        while (current != null) {
            if (key == current.key) {
                return current;
            }
            current = (key < current.key) ? current.left : current.right;
        }
        return null;
    }

    /**
     * Finds the parent node of the node with the given key.
     *
     * @param key the value of the child node
     * @return the parent node, or null if the key is the root or not found
     */
    public Node findParent(int key) {
        if (root == null || root.key == key) {
            return null;
        }
        Node current = root;
        Node parent = null;
        while (current != null) {
            if (key < current.key) {
                parent = current;
                current = current.left;
            } else if (key > current.key) {
                parent = current;
                current = current.right;
            } else {
                return parent;
            }
        }
        return null;
    }

    /**
     * Finds the in-order predecessor of the node with the given key.
     *
     * @param key the value to search for
     * @return the predecessor node, or null if it has no predecessor or key is not found
     */
    public Node findPredecessor(int key) {
        Node current = root;
        Node predecessor = null;

        while (current != null) {
            if (key > current.key) {
                predecessor = current;
                current = current.right;
            } else if (key < current.key) {
                current = current.left;
            } else {
                // Key found
                if (current.left != null) {
                    predecessor = findMax(current.left);
                }
                return predecessor;
            }
        }
        return null;
    }

    /**
     * Finds the in-order successor of the node with the given key.
     *
     * @param key the value to search for
     * @return the successor node, or null if it has no successor or key is not found
     */
    public Node findSuccessor(int key) {
        Node current = root;
        Node successor = null;

        while (current != null) {
            if (key < current.key) {
                successor = current;
                current = current.left;
            } else if (key > current.key) {
                current = current.right;
            } else {
                // Key found
                if (current.right != null) {
                    successor = findMin(current.right);
                }
                return successor;
            }
        }
        return null;
    }

    // ===================== 3. DELETE =====================
    /**
     * Deletes a key from the tree.
     *
     * @param key the value to delete
     * @return true if deleted successfully, false if the key does not exist
     */
    public boolean delete(int key) {
        Node parent = null;
        Node current = root;
        while (current != null && current.key != key) {
            parent = current;
            current = key < current.key ? current.left : current.right;
        }
        if (current == null) return false;

        if (current.left != null && current.right != null) {
            Node successorParent = current;
            Node successor = current.right;
            while (successor.left != null) {
                successorParent = successor;
                successor = successor.left;
            }
            current.key = successor.key;
            parent = successorParent;
            current = successor;
        }

        Node replacement = current.left != null ? current.left : current.right;
        if (parent == null) root = replacement;
        else if (parent.left == current) parent.left = replacement;
        else parent.right = replacement;
        return true;
    }

    // ===================== 4. DISPLAY TREE =====================
    /**
     * Displays the tree in a hierarchical format. Labels [L] and [R] indicate
     * left and right children.
     */
    public void display() {
        if (root == null) {
            System.out.println("The tree is empty.");
            return;
        }
        class Entry {
            final Node node; final String prefix; final boolean last; final String label;
            Entry(Node node, String prefix, boolean last, String label) {
                this.node=node; this.prefix=prefix; this.last=last; this.label=label;
            }
        }
        System.out.println(root.key);
        java.util.Deque<Entry> stack = new java.util.ArrayDeque<>();
        if (root.right != null) stack.push(new Entry(root.right, "", true, "[R] "));
        if (root.left != null) stack.push(new Entry(root.left, "", root.right == null, "[L] "));
        while (!stack.isEmpty()) {
            Entry e=stack.pop();
            System.out.println(e.prefix + (e.last ? "`-- " : "|-- ") + e.label + e.node.key);
            String childPrefix=e.prefix+(e.last ? "    " : "|   ");
            if (e.node.right != null) stack.push(new Entry(e.node.right, childPrefix, true, "[R] "));
            if (e.node.left != null) stack.push(new Entry(e.node.left, childPrefix, e.node.right == null, "[L] "));
        }
    }

    // ===================== 5. TREE TRAVERSAL =====================
    /**
     * Performs inorder traversal (Left - Node - Right).
     *
     * @return the keys in ascending order
     */
    public String inOrder() {
        StringBuilder sb = new StringBuilder();
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>();
        Node current = root;
        while (current != null || !stack.isEmpty()) {
            while (current != null) { stack.push(current); current = current.left; }
            current = stack.pop(); sb.append(current.key).append(' '); current = current.right;
        }
        return sb.toString().trim();
    }

    /**
     * Performs preorder traversal (Node - Left - Right).
     *
     * @return the keys in preorder
     */
    public String preOrder() {
        StringBuilder sb = new StringBuilder();
        if (root == null) return "";
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>(); stack.push(root);
        while (!stack.isEmpty()) {
            Node node=stack.pop(); sb.append(node.key).append(' ');
            if (node.right != null) stack.push(node.right);
            if (node.left != null) stack.push(node.left);
        }
        return sb.toString().trim();
    }

    /**
     * Performs postorder traversal (Left - Right - Node).
     *
     * @return the keys in postorder
     */
    public String postOrder() {
        StringBuilder sb = new StringBuilder();
        if (root == null) return "";
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>();
        java.util.Deque<Node> output = new java.util.ArrayDeque<>(); stack.push(root);
        while (!stack.isEmpty()) {
            Node node=stack.pop(); output.push(node);
            if (node.left != null) stack.push(node.left);
            if (node.right != null) stack.push(node.right);
        }
        while (!output.isEmpty()) sb.append(output.pop().key).append(' ');
        return sb.toString().trim();
    }

    /**
     * Performs level-order traversal using a queue (BFS).
     *
     * @return the keys in level-order
     */
    public String levelOrder() {
        if (root == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        Queue<Node> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            sb.append(node.key).append(' ');
            if (node.left != null) {
                queue.add(node.left);
            }
            if (node.right != null) {
                queue.add(node.right);
            }
        }
        return sb.toString().trim();
    }

    /**
     * Returns all keys in preorder traversal.
     *
     * @return a list of keys in preorder
     */
    public List<Integer> toPreOrderList() {
        List<Integer> result = new ArrayList<>();
        if (root == null) return result;
        java.util.Deque<Node> stack = new java.util.ArrayDeque<>(); stack.push(root);
        while (!stack.isEmpty()) {
            Node node=stack.pop(); result.add(node.key);
            if (node.right != null) stack.push(node.right);
            if (node.left != null) stack.push(node.left);
        }
        return result;
    }

    // ===================== 6. MINIMUM / MAXIMUM =====================
    /**
     * Finds the smallest key in the tree.
     *
     * @return the minimum key, or null if the tree is empty
     */
    public Integer min() {
        return root == null ? null : findMin(root).key;
    }

    /**
     * Finds the largest key in the tree.
     *
     * @return the maximum key, or null if the tree is empty
     */
    public Integer max() {
        return root == null ? null : findMax(root).key;
    }

    /**
     * Finds the node with the smallest key in a subtree.
     *
     * @param node the subtree root
     * @return the node with the smallest key
     */
    private Node findMin(Node node) {
        while (node.left != null) {
            node = node.left;
        }
        return node;
    }

    /**
     * Finds the node with the largest key in a subtree.
     *
     * @param node the subtree root
     * @return the node with the largest key
     */
    private Node findMax(Node node) {
        while (node.right != null) {
            node = node.right;
        }
        return node;
    }

    // ===================== 7. COUNT NODES / HEIGHT / METRICS =====================
    /**
     * Counts the total number of nodes in the tree.
     *
     * @return the number of nodes
     */
    public int countNodes() {
        if (root == null) return 0;
        int count=0; Queue<Node> queue=new LinkedList<>(); queue.add(root);
        while (!queue.isEmpty()) { Node n=queue.poll(); count++; if(n.left!=null)queue.add(n.left); if(n.right!=null)queue.add(n.right); }
        return count;
    }

    /**
     * Counts the internal nodes in the tree.
     *
     * @return the number of internal nodes
     */
    public int countInternalNodes() {
        if (root == null) return 0;
        int count=0; Queue<Node> queue=new LinkedList<>(); queue.add(root);
        while (!queue.isEmpty()) { Node n=queue.poll(); if(n.left!=null || n.right!=null)count++; if(n.left!=null)queue.add(n.left); if(n.right!=null)queue.add(n.right); }
        return count;
    }

    /**
     * Counts the leaf nodes in the tree.
     *
     * @return the number of leaf nodes
     */
    public int countLeafNodes() {
        if (root == null) return 0;
        int count=0; Queue<Node> queue=new LinkedList<>(); queue.add(root);
        while (!queue.isEmpty()) { Node n=queue.poll(); if(n.left==null && n.right==null)count++; if(n.left!=null)queue.add(n.left); if(n.right!=null)queue.add(n.right); }
        return count;
    }

    /**
     * Calculates the height of the tree. An empty tree has height 0. A tree
     * with one node has height 1.
     *
     * @return the height of the tree
     */
    public int height() {
        if (root == null) return 0;
        int height=0; Queue<Node> queue=new LinkedList<>(); queue.add(root);
        while (!queue.isEmpty()) { int levelSize=queue.size(); height++; for(int i=0;i<levelSize;i++){ Node n=queue.poll(); if(n.left!=null)queue.add(n.left); if(n.right!=null)queue.add(n.right); } }
        return height;
    }

    /**
     * Counts the number of nodes at a specific level in the tree (root is at level 1).
     *
     * @param level the level to count (1-based)
     * @return the number of nodes at the given level
     */
    public int countNodesAtLevel(int level) {
        if (root == null || level < 1) return 0;
        Queue<Node> queue=new LinkedList<>(); queue.add(root); int currentLevel=1;
        while (!queue.isEmpty()) { int size=queue.size(); if(currentLevel==level)return size; for(int i=0;i<size;i++){Node n=queue.poll();if(n.left!=null)queue.add(n.left);if(n.right!=null)queue.add(n.right);} currentLevel++; }
        return 0;
    }

    /**
     * Returns the keys of nodes at a specific level in the tree (root is at level 1).
     *
     * @param level the level (1-based)
     * @return a list of keys at the given level
     */
    public List<Integer> getNodesAtLevel(int level) {
        List<Integer> result=new ArrayList<>();
        if(root==null || level<1)return result;
        Queue<Node> queue=new LinkedList<>(); queue.add(root); int currentLevel=1;
        while(!queue.isEmpty()){int size=queue.size(); for(int i=0;i<size;i++){Node n=queue.poll();if(currentLevel==level)result.add(n.key);else{if(n.left!=null)queue.add(n.left);if(n.right!=null)queue.add(n.right);}} if(currentLevel==level)break; currentLevel++;}
        return result;
    }

    // ===================== 8. CLEAR TREE =====================
    /**
     * Removes all nodes from the tree.
     */
    public void clear() {
        root = null;
    }

    // ===================== 9. ADVANCED ALGORITHMS =====================
    /**
     * Finds the k-th smallest node in the tree (1-based index).
     *
     * @param k the rank (1 for minimum, n for maximum)
     * @return the k-th smallest node, or null if k is out of bounds
     */
    public Node findKthSmallest(int k) {
        if (k < 1) return null;
        java.util.Deque<Node> stack=new java.util.ArrayDeque<>(); Node current=root; int visited=0;
        while(current!=null || !stack.isEmpty()){
            while(current!=null){stack.push(current);current=current.left;}
            current=stack.pop(); if(++visited==k)return current; current=current.right;
        }
        return null;
    }

    /**
     * Finds all node keys in the tree within the inclusive range [low, high].
     *
     * @param low the lower bound
     * @param high the upper bound
     * @return a sorted list of keys within the range, or an empty list if low is greater than high
     */
    public List<Integer> rangeSearch(int low, int high) {
        List<Integer> result=new ArrayList<>();
        if(low>high || root==null)return result;
        java.util.Deque<Node> stack=new java.util.ArrayDeque<>(); Node current=root;
        while(current!=null || !stack.isEmpty()){
            while(current!=null){ if(current.key>=low){stack.push(current);current=current.left;} else current=current.right; }
            if(stack.isEmpty())break;
            Node node=stack.pop(); if(node.key>high)break; result.add(node.key); current=node.right;
        }
        return result;
    }

    /**
     * Finds the Lowest Common Ancestor (LCA) of two keys in the BST.
     *
     * @param n1 the first key
     * @param n2 the second key
     * @return the LCA node, or null if either key is not in the tree
     */
    public Node findLCA(int n1, int n2) {
        if (search(n1) == null || search(n2) == null) {
            return null;
        }

        Node current = root;
        while (current != null) {
            if (n1 < current.key && n2 < current.key) {
                current = current.left;
            } else if (n1 > current.key && n2 > current.key) {
                current = current.right;
            } else {
                return current;
            }
        }
        return null;
    }

    // ===================== 10. FILE I/O =====================
    /**
     * Imports keys from a text file into the BST.
     *
     * @param filePath the path of the text file
     * @return an array of two integers: [insertedCount, skippedCount]; skippedCount includes duplicates and invalid tokens
     * @throws IOException if an I/O error occurs
     */
    public int[] importFromFile(String filePath) throws IOException {
        File file = new File(filePath);
        if (!file.exists()) throw new FileNotFoundException("File not found: " + filePath);
        int inserted=0, skipped=0;
        try (Scanner fileScanner=new Scanner(file)) {
            while(fileScanner.hasNext()) {
                if(fileScanner.hasNextInt()) { if(insert(fileScanner.nextInt())) inserted++; else skipped++; }
                else { fileScanner.next(); skipped++; }
            }
        }
        return new int[]{inserted, skipped};
    }

    /**
     * Exports the tree traversals and metrics to a text file.
     *
     * @param filePath the path of the destination text file
     * @throws IOException if an I/O error occurs
     */
    public void exportTraversalsToFile(String filePath) throws IOException {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }

        try (PrintWriter writer = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(file), StandardCharsets.UTF_8))) {
            writer.println("================ BINARY SEARCH TREE EXPORT ================");
            writer.println("Preorder   (NLR): " + preOrder());
            writer.println("Inorder    (LNR): " + inOrder());
            writer.println("Postorder  (LRN): " + postOrder());
            writer.println("Level-order     : " + levelOrder());
            writer.println("---------------------------------------------------------");
            writer.println("Total Nodes     : " + countNodes());
            writer.println("Height          : " + height());
            writer.println("Leaf Nodes      : " + countLeafNodes());
            writer.println("Internal Nodes  : " + countInternalNodes());
            writer.println("=========================================================");
        }
    }
}
