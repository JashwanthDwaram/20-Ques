# 20 Questions AI Game (Everyday Objects Edition)
### Course Project: Data Structures (CSM228)

A "20 Questions" game in standard Java. It uses a binary decision tree that adds new questions and guesses when a guess is wrong, and saves the tree across runs using DFS preorder traversal.

---

## Quick Start (Compiling & Running)

No external libraries, build tools, Maven, or Gradle are required. Uses standard Java SE.

```bash
# 1. Compile all source files
javac *.java

# 2. Run the interactive game (auto-loads 100 objects)
java Main

# 3. (Optional) Run the automated 6-point sanity test suite
java SanityTest

# 4. (Optional) Regenerate the 100-object balanced knowledge base anytime
java KBGenerator
```

---

## Project Structure

The project is split into five main files:

1. [`Node.java`](file:///d:/DSA%20Project/Node.java):
   - Binary tree node storing `data` (`String`), `yesBranch` (`Node` left pointer), `noBranch` (`Node` right pointer), and an `isLeaf()` helper method.
   - Internal nodes store decision questions; leaf nodes store object guesses.

2. [`GameTree.java`](file:///d:/DSA%20Project/GameTree.java):
   - Core decision tree operations.
   - Pre-loaded with a balanced starter knowledge base of common everyday objects.
   - In-place node expansion (replaces a failed guess leaf with an internal question node and 2 new leaves).
   - Breadth-First Search (BFS) level-order live tree inspector using a FIFO `Queue`.
   - Case-insensitive $O(1)$ duplicate prevention using a `HashSet<String>`.
   - Tree statistics and metric calculations (node counts, leaf counts, height).

3. [`TreeStorage.java`](file:///d:/DSA%20Project/TreeStorage.java):
   - File persistence system saving and loading `knowledge_base.txt`.
   - Uses Depth-First Search (DFS) preorder traversal with `Q:` and `A:` record markers to uniquely serialize and deserialize the full binary tree.

4. [`Main.java`](file:///d:/DSA%20Project/Main.java):
   - Interactive CLI console menu.
   - Uses a `Stack<Node>` for Undo / Go Back at any question during gameplay.
   - Handles case-insensitive input (`yes/y`, `no/n`, `back/b`).

5. [`KBGenerator.java`](file:///d:/DSA%20Project/KBGenerator.java):
   - Generator utility that builds a balanced 100-object binary decision tree (199 nodes, 99 questions, 100 leaves) across 6 everyday categories and saves it to `knowledge_base.txt`.

---

## Data Structures & Algorithms (Viva Cheat Sheet)

| Feature / Operation | Data Structure Used | Time Complexity | Space Complexity | Viva Explanation |
| :--- | :--- | :--- | :--- | :--- |
| **Game Decision Traversal** | Binary Tree (Linked) | $O(h)$ ($O(\log N)$ balanced, $O(N)$ worst) | $O(1)$ pointers | Traversal follows `yesBranch` (left) or `noBranch` (right) down the height $h$ of the tree. |
| **Self-Learning (Node Expansion)** | In-Place Node Mutation | $O(1)$ | $O(1)$ | Mutates the failed leaf's `data` to the new question and attaches 2 new leaf nodes. |
| **Undo / Backtrack** | `java.util.Stack` | $O(1)$ push / pop | $O(h)$ | LIFO (Last-In-First-Out) property allows reverting to the immediately preceding question node. |
| **Duplicate Prevention** | `java.util.HashSet` | $O(1)$ average | $O(L)$ where $L$ = leaf count | Hash table lookup checks normalized item names instantly before learning a new object. |
| **Live Tree Inspection** | `java.util.Queue` (BFS) | $O(N)$ | $O(W)$ where $W$ = max level width | FIFO order processes depth $d$ before depth $d+1$, printing the tree level-by-level. |
| **File Persistence** | DFS Preorder (Recursion) | $O(N)$ | $O(h)$ recursion stack | Serializes Root $\rightarrow$ Left $\rightarrow$ Right with `Q:` and `A:` markers for unambiguous reconstruction. |

---

## Mathematical Full Binary Tree Property
In any full binary tree (where every question node has exactly two children and every guess is a leaf):
$$\text{Total Nodes } (N) = 2L - 1$$
$$\text{Internal Questions } (I) = L - 1$$
- For the starter tree of 15 leaves, $N = 2(15) - 1 = 29$ nodes and $I = 14$ questions.
- Adding 1 new object expands 1 leaf into 1 question + 2 leaves (net $+2$ nodes and $+1$ leaf), preserving this relationship ($16 \text{ leaves} \implies 31 \text{ nodes}$).

---

## Automated Sanity Test Suite
Run `java SanityTest` to execute all 6 automated validation tests:
- `[Test 1/6]` Starter Tree Initialization & Full Binary Tree properties.
- `[Test 2/6]` In-Place Dynamic Node Conversion (Self-Learning).
- `[Test 3/6]` Stack Backtracking / Undo Navigation (LIFO).
- `[Test 4/6]` HashSet Case-Insensitive Duplicate Prevention ($O(1)$).
- `[Test 5/6]` DFS Preorder Serialization & Exact Rebuilding from disk.
- `[Test 6/6]` BFS Level-Order Traversal Execution.
