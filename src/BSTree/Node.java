package BSTree;

/**
 * Represents a node in a Binary Search Tree.
 */
public class Node {

    int key;
    Node left;
    Node right;

    /**
     * Creates a node with the given key.
     *
     * @param key the value of the node
     */
    public Node(int key) {
        this.key = key;
        this.left = null;
        this.right = null;
    }

    /**
     * Returns the key of the node.
     *
     * @return the key
     */
    public int getKey() {
        return key;
    }

    /**
     * Returns the left child.
     *
     * @return the left child node
     */
    public Node getLeft() {
        return left;
    }

    /**
     * Returns the right child.
     *
     * @return the right child node
     */
    public Node getRight() {
        return right;
    }
}
