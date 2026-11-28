import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.LinkedList;
import java.util.Queue;

/**
 * TreeStorage.java
 * 
 * Course: Data Structures (CSM228)
 * Project: Self-Learning "20 Questions" Game (Everyday Objects Edition)
 * 
 * DATA STRUCTURE & ALGORITHM CONCEPT: DFS Preorder Tree Persistence
 * -----------------------------------------------------------------
 * File persistence serializes and deserializes the binary decision tree.
 * 
 * WHY PREORDER DFS (Depth-First Search)?
 *  - Preorder order: Process Root -> Process Left Subtree (YES) -> Process Right Subtree (NO).
 *  - We prefix each line with:
 *      "Q:" for Question (Internal) nodes.
 *      "A:" for Answer / Guess (Leaf) nodes.
 * 
 * VIVA EXAM QUESTION & PROOF:
 *  Q: "Can a binary tree be uniquely reconstructed from only its preorder traversal?"
 *  A: In arbitrary binary trees, preorder alone is ambiguous unless null markers or
 *     inorder traversal is provided. HOWEVER, in a FULL BINARY TREE where every internal
 *     node has exactly 2 children and every leaf has 0 children, having an explicit tag
 *     ('Q:' vs 'A:') makes the preorder serialization 100% UNAMBIGUOUS.
 *     When 'A:' is encountered, the algorithm immediately knows it is a base case (leaf)
 *     and stops branching for that subtree!
 * 
 * TIME & SPACE COMPLEXITY:
 *  - Save (Serialization)   : O(N) time, O(h) recursion stack space.
 *  - Load (Deserialization) : O(N) time, O(N) queue memory.
 */
public class TreeStorage {

    // Default persistence filename stored in the project working directory
    public static final String DEFAULT_FILE_NAME = "knowledge_base.txt";

    // Prefixes distinguishing node types in storage
    private static final String QUESTION_PREFIX = "Q:";
    private static final String ANSWER_PREFIX = "A:";

    // =========================================================================
    // SAVE TREE (SERIALIZATION VIA PREORDER DFS)
    // =========================================================================

    /**
     * Saves the entire binary decision tree to a text file using Preorder DFS traversal.
     * 
     * @param root     The root node of the binary decision tree.
     * @param fileName The target file path.
     * @return true if save succeeded, false otherwise.
     */
    public static boolean saveTree(Node root, String fileName) {
        if (root == null) {
            System.err.println("  [Error: Cannot save an empty tree!]");
            return false;
        }

        try (PrintWriter writer = new PrintWriter(new BufferedWriter(new FileWriter(fileName)))) {
            savePreorderRecursive(root, writer);
            return true;
        } catch (IOException e) {
            System.err.println("  [Error saving tree to file '" + fileName + "': " + e.getMessage() + "]");
            return false;
        }
    }

    /**
     * Recursive DFS Preorder helper:
     * 1. Visit current node (write Q: or A:).
     * 2. Recursively visit left child (yesBranch).
     * 3. Recursively visit right child (noBranch).
     */
    private static void savePreorderRecursive(Node node, PrintWriter writer) {
        if (node == null) return;

        if (node.isLeaf()) {
            // Base Case: Leaf node holds an answer
            writer.println(ANSWER_PREFIX + node.data.trim());
        } else {
            // Internal Node: Holds a decision question
            writer.println(QUESTION_PREFIX + node.data.trim());
            // Recurse Left (YES branch)
            savePreorderRecursive(node.yesBranch, writer);
            // Recurse Right (NO branch)
            savePreorderRecursive(node.noBranch, writer);
        }
    }

    // =========================================================================
    // LOAD TREE (DESERIALIZATION VIA PREORDER RECONSTRUCTION)
    // =========================================================================

    /**
     * Reconstructs the binary decision tree from a text file.
     * If the file does not exist or is empty, returns null so the caller can
     * generate the default starter knowledge base.
     * 
     * @param fileName The file path to load from.
     * @return The root Node of the reconstructed tree, or null if file not found.
     */
    public static Node loadTree(String fileName) {
        File file = new File(fileName);
        if (!file.exists() || file.length() == 0) {
            return null; // Signals Main to generate starter tree
        }

        Queue<String> linesQueue = new LinkedList<>();

        // Read all serialized lines sequentially into a FIFO Queue (O(N) time)
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.isEmpty()) {
                    linesQueue.add(line);
                }
            }
        } catch (IOException e) {
            System.err.println("  [Error reading knowledge base: " + e.getMessage() + "]");
            return null;
        }

        if (linesQueue.isEmpty()) {
            return null;
        }

        // Reconstruct the exact tree structure from the preorder queue
        return loadPreorderRecursive(linesQueue);
    }

    /**
     * Recursive Preorder Reconstruction helper:
     * Dequeues the next record and reconstructs the subtree.
     * 
     * @param queue FIFO queue holding serialized preorder lines.
     * @return Reconstructed Node with its full left and right subtrees attached.
     */
    private static Node loadPreorderRecursive(Queue<String> queue) {
        if (queue == null || queue.isEmpty()) {
            return null;
        }

        String line = queue.poll();

        if (line.startsWith(ANSWER_PREFIX)) {
            // Base Case: Leaf node (Answer object)
            String objectName = line.substring(ANSWER_PREFIX.length()).trim();
            return new Node(objectName);
        } else if (line.startsWith(QUESTION_PREFIX)) {
            // Internal Node: Question node with two children
            String questionText = line.substring(QUESTION_PREFIX.length()).trim();

            // Next element in queue corresponds to the root of the YES subtree
            Node yesChild = loadPreorderRecursive(queue);

            // Following elements correspond to the root of the NO subtree
            Node noChild = loadPreorderRecursive(queue);

            return new Node(questionText, yesChild, noChild);
        } else {
            // Fallback for unexpected or corrupted line formatting
            return new Node(line);
        }
    }
}
