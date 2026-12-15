# User Guide

This guide describes the console menu in `BSTree.Main` and the accompanying Swing tree window.

## 1. Start the application

From the project root:

```bash
ant clean jar
java -jar dist/BinarySearchTreeVisualizer.jar
```

Alternatively, open the project in Apache NetBeans and run `BSTree.Main`.

The application prints a numbered menu in the console and opens a separate window for the tree visualization. Enter a menu number in the console and follow the prompts. Integer inputs must be valid 32-bit integers.

## 2. Menu reference

| Option | Operation | Description |
|---:|---|---|
| 1 | Insert a value | Insert one key. Duplicate keys are not inserted. |
| 2 | Insert a sequence | Insert multiple keys in one operation. |
| 3 | Delete a value | Delete the selected key if it exists. |
| 4 | Delete the whole tree | Clear all nodes. |
| 5 | Find a node | Search for a key and highlight it when found. |
| 6 | Find parent / child | Display the selected node's parent, left child, and right child. |
| 7 | Find successor / predecessor | Display the in-order successor and predecessor of a key. |
| 8 | Find minimum / maximum | Display the smallest and largest keys. |
| 9 | Traverse the tree | Display preorder, inorder, postorder, and level-order traversals. |
| 10 | Count nodes and height | Display total node count and tree height. |
| 11 | Count leaf nodes | Display the number of nodes with no children. |
| 12 | Count internal nodes | Display the number of nodes with at least one child. |
| 13 | Count nodes at a level | Count nodes at the requested level and display their values. |
| 14 | Find k-th smallest | Find the key at the requested 1-based sorted position. |
| 15 | Range search | Find keys in the inclusive range `[L, R]`. |
| 16 | Find LCA | Find the Lowest Common Ancestor of two keys that exist in the tree. |
| 17 | Import from text file | Read whitespace-separated tokens and insert valid, non-duplicate integers. |
| 18 | Export to text file | Write traversals and tree metrics to a text file. |
| 19 | Exit | Close the application. |

## 3. Import data

1. Prepare a plain text file containing integer values separated by spaces, tabs, or newlines.
2. Choose menu option **17**.
3. Enter the file path. Relative paths are resolved from the application's current working directory; `bst_data.txt` is a sample when running from the project root.
4. The application reports inserted and skipped values. A token is skipped if it is not a valid integer token or if its value is already in the BST.

Example:

```text
10
5
3
1
7
15
13
17
```

Importing the same file again skips values already present because duplicate keys are rejected.

## 4. Export data

1. Choose menu option **18**.
2. Enter the destination path.
3. The output contains preorder, inorder, postorder, and level-order traversals, followed by total nodes, height, leaf nodes, and internal nodes.

The export is a report of the current tree; it does not preserve the exact original insertion history.

## 5. Understanding the visualization

The Swing window displays each key as a node and draws lines to its left and right children. The layout places nodes according to an inorder-based horizontal ordering and their depth. Operations that identify a particular key can highlight that node.

Use the console for input and commands. The visualization window is for viewing the current tree, not direct mouse-based editing.

## 6. BST behavior

- Keys are unique; inserting an existing key does not create another node.
- Inorder traversal of a valid BST returns keys in ascending order.
- The tree is not self-balancing. Insertion order affects its shape and height.
- The k-th smallest operation uses a 1-based rank: `k = 1` means the minimum key.
- Range search includes both endpoints.
- LCA is meaningful for keys present in the tree; the application reports when either key is missing.
