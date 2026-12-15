# Architecture

## Overview

The application is a Java desktop program organized around a Binary Search Tree data structure. It uses a console-driven controller for user input and a separate Swing window for visualization. Apache Ant and NetBeans project metadata define the build.

```text
User
 │
 ▼
Main.java  ───────────────► Console menu / input handling
 │
 ├────────────────────────► BinarySearchTree.java
 │                                  │
 │                                  ▼
 │                                Node.java
 │
 └────────────────────────► TreeWindow.java
                                    │
                                    ▼
                                TreePanel.java
                                    │
                                    ▼
                             Java Swing / AWT

BinarySearchTree.java ─────► Text-file import / export
```

## Main components

### `Main.java`

- Contains the `main` entry point and numbered console menu.
- Reads and validates user input for menu commands.
- Calls BST operations and prints their results.
- Creates and updates the visualization window through Swing's Event Dispatch Thread (EDT).

### `BinarySearchTree.java`

- Owns the root reference and implements BST operations.
- Provides insertion, deletion, search, parent/child relationship queries, predecessor/successor, minimum/maximum, traversals, and tree metrics.
- Implements k-th smallest, range search, and Lowest Common Ancestor (LCA) queries.
- Imports keys from a text file and exports traversal/metric reports.

### `Node.java`

- Represents one tree node.
- Stores an integer key and references to left and right child nodes.
- Provides getters for the key and child references.

### `TreeWindow.java`

- Creates a separate `JFrame` containing a scrollable tree panel.
- Provides the method used to display the window and update the highlighted key.

### `TreePanel.java`

- Extends `JPanel` and renders the tree using Java 2D drawing operations.
- Computes node positions using an inorder-based layout and depth-based vertical placement.
- Draws connecting edges and circular nodes, with optional highlighting.

## Application flow

1. `Main.main` creates a `BinarySearchTree` instance.
2. The visualization window is initialized and shown.
3. The console menu accepts a command and any required values or file paths.
4. `Main` invokes the corresponding method on `BinarySearchTree`.
5. The result is printed to the console; operations that change or identify a node refresh the visualization and may highlight a key.
6. The user can continue until choosing **19. Exit**.

## Build configuration

- `build.xml` is the Apache Ant build script.
- `nbproject/` contains Apache NetBeans project configuration.
- `manifest.mf` identifies the application entry point for the generated JAR.
- The configured main class is `BSTree.Main`.
- The project uses Java 8 source and target compatibility and has no declared external classpath dependencies.

Build from the project root:

```bash
ant clean jar
```

The generated executable JAR is `dist/BinarySearchTreeVisualizer.jar`.

## Design notes and constraints

- The core data structure is a standard, unbalanced BST; it is not an AVL tree or Red-Black tree.
- The model and UI are separate classes, but the console application coordinates their updates.
- Swing UI work is scheduled on the EDT. This does not by itself establish a general thread-safe model contract for arbitrary concurrent callers.
- Iterative implementations are used for operations and visualization paths that would otherwise be vulnerable to deep-recursion stack exhaustion on skewed trees.
