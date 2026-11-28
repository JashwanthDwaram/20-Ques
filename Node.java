/**
 * Node.java
 * 
 * Course: Data Structures (CSM228)
 * Project: Self-Learning "20 Questions" Game (Everyday Objects Edition)
 * 
 * DATA STRUCTURE CONCEPT: Custom Binary Tree Node
 * ------------------------------------------------
 * In a Binary Decision Tree:
 *  1. Every Internal (Non-Leaf) Node represents a Yes/No Question.
 *     - If the player answers "YES", traversal follows the `yesBranch` (left child).
 *     - If the player answers "NO",  traversal follows the `noBranch`  (right child).
 *  2. Every Leaf Node represents a Guess / Final Answer.
 *     - A leaf has no children (both `yesBranch` and `noBranch` are null).
 * 
 * VIVA NOTE:
 *  - Memory Complexity: Each node stores one String reference and two child references,
 *    giving O(1) space per node and O(N) space for the entire tree of N nodes.
 *  - Full Binary Tree Property: Every internal question node has exactly two children.
 */
public class Node {
    // The text content: either a question (e.g., "Does it use electricity?")
    // or an object guess (e.g., "Smartphone").
    public String data;

    // Pointer to the left child, followed when the answer is "YES"
    public Node yesBranch;

    // Pointer to the right child, followed when the answer is "NO"
    public Node noBranch;

    /**
     * Constructor for creating a Leaf Node (an object guess).
     * Both child branches are initialized to null.
     * 
     * @param data The name of the everyday object guess.
     */
    public Node(String data) {
        this.data = data;
        this.yesBranch = null;
        this.noBranch = null;
    }

    /**
     * Constructor for creating an Internal Node (a question node) with children.
     * 
     * @param data      The distinguishing yes/no question.
     * @param yesBranch Subtree to follow if the answer is "YES".
     * @param noBranch  Subtree to follow if the answer is "NO".
     */
    public Node(String data, Node yesBranch, Node noBranch) {
        this.data = data;
        this.yesBranch = yesBranch;
        this.noBranch = noBranch;
    }

    /**
     * Helper method to determine if this node is a leaf (terminal answer).
     * In our game, leaves are object guesses and internal nodes are questions.
     * 
     * @return true if both branches are null, false otherwise.
     */
    public boolean isLeaf() {
        return (this.yesBranch == null && this.noBranch == null);
    }

    @Override
    public String toString() {
        return isLeaf() ? "[Leaf/Guess: " + data + "]" : "[Question: " + data + "]";
    }
}
