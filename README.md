# Binary Search Tree Visualizer

A Java desktop application for exploring the operations and structure of a **Binary Search Tree (BST)**. It combines a console-based menu with a live Java Swing visualization, allowing users to modify a tree, run common and advanced BST queries, and import or export data through text files.

> This is a three-person university team project. My main contribution focused on implementing most of the BST algorithms and the tree visualization interface.

## Features

- **Insert & delete:** insert one key or a sequence of keys, delete a key, or clear the tree.
- **Search & relationships:** search for a key; inspect its parent and children; find its predecessor and successor.
- **Tree information:** find minimum and maximum values; display preorder, inorder, postorder, and level-order traversals; calculate node count, height, leaf count, internal-node count, and nodes at a selected level.
- **Advanced BST queries:** find the k-th smallest key, search for keys in an inclusive range, and find the Lowest Common Ancestor (LCA) of two keys.
- **File I/O:** import whitespace-separated tokens from a text file and export traversals and tree metrics to a text file.
- **Visualization:** view the current tree in a separate Swing window, with selected nodes highlighted after relevant operations.

See the [User Guide](docs/USER_GUIDE.md) for menu details and [Architecture](docs/ARCHITECTURE.md) for the code structure.

## Screenshots / Demo

### Application Overview

![Application overview showing the console menu and Swing BST visualization](images/Overview.png)

*Main console menu alongside the live Java Swing window displaying the current Binary Search Tree.*

### Insert Node

![Inserting node 20 into the Binary Search Tree](images/InsertDemo.png)

*Inserting a new key (`20`) via the console menu and immediately updating the visual tree structure.*

### Search & Node Highlighting

![Searching for node 15 and highlighting it in the tree](images/SearchHighlight.png)

*Searching for a target key (`15`) and highlighting the matched node directly in the Swing window.*

### Delete Node

![Deleting root node 10 and updating tree links](images/DeleteDemo.png)

*Deleting a key (`10`) and restructuring the tree links in real time using its in-order successor (`13`).*

### Tree Traversals

![Displaying Preorder, Inorder, Postorder, and Level-order traversals](images/Traversal.png)

*Printing Pre-order, In-order, Post-order, and Level-order traversal sequences for the current tree.*

## Tech Stack

- Java
- Java Swing / AWT
- Apache Ant
- Apache NetBeans project structure

No external runtime libraries or database are required.

## Requirements

- JDK 8 or later
- Apache Ant for command-line builds
- Apache NetBeans is optional

The project is configured with Java 8 source and target compatibility. A newer JDK can be used, although it may print compatibility warnings.

## Getting Started

### Run with Apache NetBeans

1. Download or clone this repository.
2. In NetBeans, choose **File → Open Project** and select the directory containing `build.xml` and `nbproject/`.
3. Build the project, then run `BSTree.Main`.
4. Use the console menu to operate on the BST. The visualization opens in a separate window.

### Build and run from the command line

Run from the project root:

```bash
ant clean jar
java -jar dist/BinarySearchTreeVisualizer.jar
```

## Quick Example

The repository includes `bst_data.txt` as sample input:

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

Start the application, choose menu option **17**, and enter `bst_data.txt` when prompted from the project root. Valid integer tokens not already present are inserted; invalid tokens and duplicate values are skipped.

Choose menu option **18** to export traversals and metrics to a text file.

## Project Structure

```text
BinarySearchTreeVisualizer/
├── docs/
│   ├── ARCHITECTURE.md
│   └── USER_GUIDE.md
├── nbproject/                 # NetBeans project configuration
├── src/BSTree/
│   ├── Main.java              # Console menu and application entry point
│   ├── BinarySearchTree.java  # BST data structure and operations
│   ├── Node.java              # BST node
│   ├── TreePanel.java         # Swing drawing panel
│   └── TreeWindow.java        # Visualization window
├── bst_data.txt               # Sample import data
├── bst_export.txt             # Example output from export (option 18)
├── build.xml                  # Apache Ant build script
├── manifest.mf
└── .gitignore
```

## Limitations / Notes

- This is a standard, unbalanced BST; it does not automatically rebalance itself. Sorted input can produce a highly skewed tree.
- The application is intended for learning and visualization, not as a self-balancing production tree implementation.
- Commands are entered in the console while the tree is displayed in its own window.

## Team Project

Developed by a team of three students as a university project. The project demonstrates data-structure implementation, algorithmic queries, file handling, and Java desktop UI development.

## License

This project was developed for educational and portfolio purposes.
