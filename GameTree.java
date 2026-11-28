import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

/**
 * GameTree.java
 * 
 * Course: Data Structures (CSM228)
 * Project: Self-Learning "20 Questions" Game (Everyday Objects Edition)
 * 
 * CORE DATA STRUCTURES & ALGORITHMS IMPLEMENTED:
 * -----------------------------------------------
 * 1. Binary Decision Tree:
 *    - Internal nodes = Yes/No questions.
 *    - Leaf nodes = Guess candidates (everyday objects).
 *    - Time Complexity for searching/navigating: O(h), where h is the tree height.
 *      In a balanced tree with N nodes, h ≈ log2(N), making navigation very fast!
 * 
 * 2. In-Place Dynamic Node Conversion (Self-Learning):
 *    - Converts a failed guess leaf node into an internal question node with 2 new leaves.
 *    - Time Complexity: O(1) pointer updates.
 * 
 * 3. Breadth-First Search (BFS) Level-Order Traversal:
 *    - Uses a FIFO Queue (Queue<QueueEntry>) to visit nodes level-by-level (depth 0, 1, 2...).
 *    - Time Complexity: O(N) to visit every node.
 *    - Space Complexity: O(W), where W is the maximum width of the tree.
 * 
 * 4. Hash Set (Duplicate Detection):
 *    - Maintains a Set<String> of all known objects (case-insensitive).
 *    - Provides O(1) average-time lookups to prevent duplicate object learning.
 */
public class GameTree {

    // The root node of the binary decision tree
    private Node root;

    // HashSet storing normalized (lowercase, trimmed) names of all known objects.
    // Provides instant O(1) lookup to ensure duplicate answers are never added.
    private final Set<String> knownAnswers;

    /**
     * Constructs a GameTree and initializes the duplicate-checking HashSet.
     */
    public GameTree() {
        this.root = null;
        this.knownAnswers = new HashSet<>();
    }

    /**
     * Returns the root node of the decision tree.
     */
    public Node getRoot() {
        return root;
    }

    /**
     * Sets the root node of the decision tree and rebuilds the known answers set.
     */
    public void setRoot(Node root) {
        this.root = root;
        rebuildKnownAnswers();
    }

    // =========================================================================
    // HASHSET (DUPLICATE DETECTION) OPERATIONS
    // =========================================================================

    /**
     * Helper to normalize strings for case-insensitive duplicate checks.
     */
    public static String normalize(String item) {
        if (item == null) return "";
        return item.trim().toLowerCase();
    }

    /**
     * Checks if an object already exists in the knowledge base.
     * Time Complexity: O(1) average time via hash table lookup.
     * 
     * @param answer The item name to check.
     * @return true if already known, false otherwise.
     */
    public boolean containsAnswer(String answer) {
        return knownAnswers.contains(normalize(answer));
    }

    /**
     * Adds an object to the known answers set.
     * Time Complexity: O(1) average time.
     */
    public void addAnswer(String answer) {
        if (answer != null && !answer.trim().isEmpty()) {
            knownAnswers.add(normalize(answer));
        }
    }

    /**
     * Rebuilds the `knownAnswers` HashSet by scanning all leaf nodes in the tree.
     * Called whenever a new tree is loaded or initialized.
     * Time Complexity: O(N) where N is the number of nodes in the tree.
     */
    public void rebuildKnownAnswers() {
        knownAnswers.clear();
        collectLeavesRecursive(root);
    }

    private void collectLeavesRecursive(Node node) {
        if (node == null) return;
        if (node.isLeaf()) {
            knownAnswers.add(normalize(node.data));
        } else {
            collectLeavesRecursive(node.yesBranch);
            collectLeavesRecursive(node.noBranch);
        }
    }

    public int getKnownAnswersCount() {
        return knownAnswers.size();
    }

    // =========================================================================
    // STARTER KNOWLEDGE BASE (15 BALANCED EVERYDAY OBJECTS)
    // =========================================================================

    /**
     * Constructs a balanced starter knowledge base of 15 common everyday objects.
     * Objects are divided by clear logical traits:
     *  - Electricity usage (Electronics vs. Non-Electronics)
     *  - Mobility / Body-worn / Portable vs. Stationary
     *  - Household purpose (Kitchen, Study/Desk, Personal care)
     * 
     * Full Binary Tree Property:
     *  - Leaves (L) = 15 objects
     *  - Internal Question Nodes (L - 1) = 14 questions
     *  - Total Nodes (2L - 1) = 29 nodes
     * 
     * @return The root of the starter tree.
     */
    public Node buildStarterTree() {
        // -------------------------------------------------------------
        // BRANCH 1: Electronics & Battery-Powered Items (6 items)
        // -------------------------------------------------------------

        // Computing / Communication
        Node pocketQ = new Node("Can it easily fit inside your pocket?",
                new Node("Smartphone"),
                new Node("Laptop"));

        // Body-worn Audio vs Timepiece
        Node audioQ = new Node("Do you wear it on or in your ears for audio?",
                new Node("Headphones"),
                new Node("Wristwatch"));

        // Kitchen vs Desk lighting
        Node applianceQ = new Node("Is it a kitchen appliance used to heat food quickly?",
                new Node("Microwave"),
                new Node("Desk Lamp"));

        Node wornQ = new Node("Do you wear it on your body?",
                audioQ,
                applianceQ);

        Node computingQ = new Node("Is it primarily used for computing or digital communication?",
                pocketQ,
                wornQ);

        // -------------------------------------------------------------
        // BRANCH 2: Non-Electronic Everyday Items (9 items)
        // -------------------------------------------------------------

        // Beverage containers
        Node ceramicQ = new Node("Is it typically made of ceramic and used for hot drinks?",
                new Node("Coffee Mug"),
                new Node("Water Bottle"));

        // Outdoor / Bags
        Node bagQ = new Node("Is it a bag worn on your back to carry belongings?",
                new Node("Backpack"),
                new Node("Umbrella"));

        // Study / Writing items
        Node pagesQ = new Node("Does it consist of bound printed paper pages for reading?",
                new Node("Book"),
                new Node("Pen"));

        // Small utility / Personal care items
        Node lockQ = new Node("Is it a small metal item used to lock or unlock doors?",
                new Node("Keys"),
                new Node("Toothbrush"));

        Node studyVsUtilityQ = new Node("Is it used for reading or writing?",
                pagesQ,
                lockQ);

        Node furnitureQ = new Node("Is it a piece of furniture designed for one person to sit on?",
                new Node("Chair"),
                studyVsUtilityQ);

        Node outdoorCarriedQ = new Node("Is it an item you carry to hold belongings or protect against weather?",
                bagQ,
                furnitureQ);

        Node beverageQ = new Node("Is it designed for drinking beverages?",
                ceramicQ,
                outdoorCarriedQ);

        // -------------------------------------------------------------
        // ROOT NODE: Splits all everyday objects by electricity
        // -------------------------------------------------------------
        this.root = new Node("Does it require electricity or batteries to work?",
                computingQ,
                beverageQ);

        rebuildKnownAnswers();
        return this.root;
    }

    // =========================================================================
    // SELF-LEARNING MECHANISM (DYNAMIC TREE EXPANSION)
    // =========================================================================

    /**
     * Dynamically expands the tree when the AI makes an incorrect guess at a leaf.
     * 
     * HOW IT WORKS (DSA Explanation for Viva):
     *  1. `leafNode` currently holds the AI's failed guess (e.g., "Pen").
     *  2. The user supplies:
     *     - `newObject`: The object they were thinking of (e.g., "Pencil").
     *     - `newQuestion`: A question distinguishing `newObject` from `leafNode.data`.
     *     - `isYesForNew`: Whether "yes" leads to `newObject` or the old object.
     *  3. We perform an IN-PLACE CONVERSION of the leaf node into an internal node:
     *     - Set `leafNode.data = newQuestion`.
     *     - Create two new leaf nodes for the two objects.
     *     - Attach them to `yesBranch` and `noBranch` according to `isYesForNew`.
     * 
     * Time Complexity: O(1) - Constant time pointer reconfiguration.
     * Space Complexity: O(1) - Only two new Node instances created.
     * 
     * @param leafNode     The leaf node where the AI failed.
     * @param newObject    The user's actual object.
     * @param newQuestion  The question that differentiates them.
     * @param isYesForNew  True if "yes" corresponds to newObject, false otherwise.
     */
    public void learnNewObject(Node leafNode, String newObject, String newQuestion, boolean isYesForNew) {
        if (leafNode == null) return;

        String oldObject = leafNode.data;

        // Ensure the question ends with a question mark
        String formattedQuestion = newQuestion.trim();
        if (!formattedQuestion.endsWith("?")) {
            formattedQuestion += "?";
        }

        // Create the new leaf nodes
        Node newNode = new Node(newObject.trim());
        Node oldNode = new Node(oldObject.trim());

        // Convert the old leaf into an internal question node
        leafNode.data = formattedQuestion;

        if (isYesForNew) {
            leafNode.yesBranch = newNode; // YES -> New Object
            leafNode.noBranch  = oldNode; // NO  -> Old Object
        } else {
            leafNode.yesBranch = oldNode; // YES -> Old Object
            leafNode.noBranch  = newNode; // NO  -> New Object
        }

        // Register new object in HashSet for duplicate prevention
        addAnswer(newObject);
    }

    // =========================================================================
    // BFS LEVEL-ORDER TRAVERSAL (LIVE TREE INSPECTOR)
    // =========================================================================

    /**
     * Helper class for BFS traversal to associate a Node with its depth level
     * and branch label (ROOT, YES, or NO).
     */
    private static class QueueItem {
        Node node;
        int depth;
        String branchLabel;

        QueueItem(Node node, int depth, String branchLabel) {
            this.node = node;
            this.depth = depth;
            this.branchLabel = branchLabel;
        }
    }

    /**
     * Prints the tree level-by-level using Breadth-First Search (BFS).
     * 
     * ALGORITHM EXPLANATION FOR VIVA:
     *  1. BFS uses a First-In-First-Out (FIFO) Queue.
     *  2. We enqueue the root node at Depth 0 with label "[ROOT]".
     *  3. While the queue is not empty:
     *     - Dequeue the front item.
     *     - Print its depth, branch tag, and whether it is a [Question] or [Leaf/Guess].
     *     - If the node has a `yesBranch`, enqueue it at `depth + 1` with label "[YES]".
     *     - If the node has a `noBranch`,  enqueue it at `depth + 1` with label "[NO]".
     * 
     * Time Complexity:  O(N) - Visits all N nodes exactly once.
     * Space Complexity: O(W) - Where W is the maximum number of nodes at any level.
     */
    public void printLevelOrder() {
        if (root == null) {
            System.out.println("  [Tree is empty! Please initialize or load a tree first.]");
            return;
        }

        Queue<QueueItem> queue = new LinkedList<>();
        queue.add(new QueueItem(root, 0, "[ROOT]"));

        int currentDepth = -1;

        System.out.println("==========================================================================");
        System.out.println("            BFS LEVEL-ORDER TREE INSPECTOR (QUEUE TRAVERSAL)              ");
        System.out.println("==========================================================================");

        while (!queue.isEmpty()) {
            QueueItem item = queue.poll();
            Node node = item.node;

            // Print depth level banner whenever we transition to a deeper level
            if (item.depth != currentDepth) {
                currentDepth = item.depth;
                System.out.println("\n--------------------------------------------------------------------------");
                System.out.printf(" >>> DEPTH LEVEL %d <<<\n", currentDepth);
                System.out.println("--------------------------------------------------------------------------");
            }

            // Print node details
            if (node.isLeaf()) {
                System.out.printf("  %-7s [LEAF / GUESS]    : \"%s\"\n", item.branchLabel, node.data);
            } else {
                System.out.printf("  %-7s [QUESTION NODE]   : \"%s\"\n", item.branchLabel, node.data);
            }

            // Enqueue left (YES) child
            if (node.yesBranch != null) {
                queue.add(new QueueItem(node.yesBranch, currentDepth + 1, "[YES]"));
            }

            // Enqueue right (NO) child
            if (node.noBranch != null) {
                queue.add(new QueueItem(node.noBranch, currentDepth + 1, "[NO ]"));
            }
        }

        System.out.println("\n==========================================================================");
        System.out.println(" End of Tree Inspector (BFS Queue Traversal Complete)");
        System.out.println("==========================================================================");
    }

    // =========================================================================
    // TREE METRICS & STATS CALCULATIONS (RECURSIVE DFS)
    // =========================================================================

    /**
     * Recursively counts total nodes in the tree.
     * Recurrence: Nodes(node) = 1 + Nodes(yes) + Nodes(no). Base case: null -> 0.
     * Time Complexity: O(N)
     */
    public int countTotalNodes(Node node) {
        if (node == null) return 0;
        return 1 + countTotalNodes(node.yesBranch) + countTotalNodes(node.noBranch);
    }

    /**
     * Recursively counts total leaf nodes (known answer objects).
     * Time Complexity: O(N)
     */
    public int countLeafNodes(Node node) {
        if (node == null) return 0;
        if (node.isLeaf()) return 1;
        return countLeafNodes(node.yesBranch) + countLeafNodes(node.noBranch);
    }

    /**
     * Calculates maximum tree height (number of levels from root to deepest leaf).
     * Recurrence: Height(node) = 1 + max(Height(yes), Height(no)). Base case: null -> 0.
     * Time Complexity: O(N)
     */
    public int calculateHeight(Node node) {
        if (node == null) return 0;
        return 1 + Math.max(calculateHeight(node.yesBranch), calculateHeight(node.noBranch));
    }

    /**
     * Displays comprehensive tree metrics and a Big-O complexity summary.
     */
    public void printTreeStats() {
        int totalNodes = countTotalNodes(root);
        int leafNodes = countLeafNodes(root);
        int internalQuestions = totalNodes - leafNodes;
        int height = calculateHeight(root);

        // Theoretical minimum height for a balanced binary tree with L leaves
        int optimalHeight = (int) Math.ceil(Math.log(leafNodes) / Math.log(2)) + 1;

        System.out.println("==========================================================================");
        System.out.println("                     KNOWLEDGE TREE STATISTICS VIEW                       ");
        System.out.println("==========================================================================");
        System.out.printf("  * Total Nodes in Tree          : %d\n", totalNodes);
        System.out.printf("  * Total Known Objects (Leaves) : %d\n", leafNodes);
        System.out.printf("  * Total Decision Questions     : %d\n", internalQuestions);
        System.out.printf("  * Current Tree Height (Depth)  : %d levels\n", height);
        System.out.printf("  * Optimal Theoretical Height   : %d levels (log2(Leaves) + 1)\n", optimalHeight);
        System.out.printf("  * Unique Answers in HashSet    : %d items\n", knownAnswers.size());
        System.out.println("--------------------------------------------------------------------------");
        System.out.println(" VIVA CHEAT SHEET: BIG-O TIME & SPACE COMPLEXITY ANALYSIS                ");
        System.out.println("--------------------------------------------------------------------------");
        System.out.println(" 1. Binary Tree Game Play (Decision Traversal):");
        System.out.println("    - Time Complexity : O(h), where h is tree height (O(log N) if balanced).");
        System.out.println("    - Space Complexity: O(1) pointer movements.");
        System.out.println();
        System.out.println(" 2. In-Place Self-Learning (Leaf Expansion):");
        System.out.println("    - Time Complexity : O(1) constant-time reference updates.");
        System.out.println("    - Space Complexity: O(1) creates exactly 2 new Node objects.");
        System.out.println();
        System.out.println(" 3. Undo / Backtracking with Stack (LIFO):");
        System.out.println("    - Time Complexity : O(1) for push() and pop().");
        System.out.println("    - Space Complexity: O(h) to store visited path from root to current node.");
        System.out.println();
        System.out.println(" 4. Duplicate Check with HashSet (Hash Table):");
        System.out.println("    - Time Complexity : O(1) average-time lookups and insertions.");
        System.out.println("    - Space Complexity: O(L), where L is the number of learned objects.");
        System.out.println();
        System.out.println(" 5. BFS Live Tree Inspector (FIFO Queue):");
        System.out.println("    - Time Complexity : O(N) visits every node once.");
        System.out.println("    - Space Complexity: O(W), where W is maximum tree width (up to N/2).");
        System.out.println();
        System.out.println(" 6. DFS File Persistence (Preorder Save/Load):");
        System.out.println("    - Time Complexity : O(N) linear scan to serialize/deserialize.");
        System.out.println("    - Space Complexity: O(h) call-stack recursion frames.");
        System.out.println("==========================================================================");
    }
}
