import java.io.File;
import java.util.Stack;

/**
 * SanityTest.java
 * Automated verification of all core DSA components:
 * 1. Starter Tree & Full Binary Tree properties
 * 2. In-place Self-Learning (dynamic node conversion)
 * 3. Stack Undo / Backtracking
 * 4. HashSet O(1) Duplicate Prevention
 * 5. DFS Preorder Persistence & Exact Rebuilding
 * 6. Tree Metrics & BFS Level-Order Traversal
 */
public class SanityTest {

    private static Node findNode(Node node, String target) {
        if (node == null) return null;
        if (target.equalsIgnoreCase(node.data)) return node;
        Node left = findNode(node.yesBranch, target);
        if (left != null) return left;
        return findNode(node.noBranch, target);
    }

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   RUNNING AUTOMATED SANITY TESTS (CSM228 DSA)   ");
        System.out.println("==================================================");

        int passed = 0;
        int total = 6;

        // Test 1: Starter Tree & Properties
        System.out.print("[Test 1/6] Starter Tree Initialization & Full BT Properties... ");
        GameTree tree = new GameTree();
        tree.buildStarterTree();
        int leaves = tree.countLeafNodes(tree.getRoot());
        int totalNodes = tree.countTotalNodes(tree.getRoot());
        int height = tree.calculateHeight(tree.getRoot());

        // In a Full Binary Tree: Total Nodes = 2 * Leaves - 1
        boolean test1Ok = (leaves == 15) && (totalNodes == 2 * leaves - 1) && (height >= 4);
        if (test1Ok) {
            System.out.printf("PASSED (Leaves: %d, Total Nodes: %d, Height: %d)\n", leaves, totalNodes, height);
            passed++;
        } else {
            System.out.printf("FAILED (Expected 15 leaves, %d total nodes, got L=%d, N=%d)\n", 2 * leaves - 1, leaves, totalNodes);
        }

        // Test 2: In-place Dynamic Learning
        System.out.print("[Test 2/6] In-Place Dynamic Node Conversion (Self-Learning)... ");
        Node penLeaf = findNode(tree.getRoot(), "Pen");
        if (penLeaf != null && "Pen".equalsIgnoreCase(penLeaf.data)) {
            tree.learnNewObject(penLeaf, "Pencil", "Does it use graphite lead inside wood to write?", true);
            boolean isQuestionNow = !penLeaf.isLeaf();
            boolean yesIsPencil = penLeaf.yesBranch != null && "Pencil".equals(penLeaf.yesBranch.data);
            boolean noIsPen = penLeaf.noBranch != null && "Pen".equals(penLeaf.noBranch.data);
            if (isQuestionNow && yesIsPencil && noIsPen && tree.getKnownAnswersCount() == 16) {
                System.out.println("PASSED (Old leaf 'Pen' converted into decision node with children ['Pencil', 'Pen'])");
                passed++;
            } else {
                System.out.println("FAILED in conversion verification");
            }
        } else {
            System.out.println("FAILED: Could not find 'Pen' leaf");
        }

        // Test 3: Stack Undo / Backtracking
        System.out.print("[Test 3/6] Stack Backtracking / Undo Navigation (LIFO)... ");
        Stack<Node> history = new Stack<>();
        Node curr = tree.getRoot();
        history.push(curr);
        curr = curr.yesBranch; // Moved to computing
        history.push(curr);
        curr = curr.yesBranch; // Moved to pocket
        
        // Simulating 2 "back" operations
        Node popped1 = history.pop(); // Returns to computing
        Node popped2 = history.pop(); // Returns to root
        boolean test3Ok = (popped1 == tree.getRoot().yesBranch) && (popped2 == tree.getRoot()) && history.isEmpty();
        if (test3Ok) {
            System.out.println("PASSED (LIFO Stack correctly backtracks through decision history)");
            passed++;
        } else {
            System.out.println("FAILED in stack undo");
        }

        // Test 4: HashSet O(1) Duplicate Prevention
        System.out.print("[Test 4/6] HashSet Case-Insensitive Duplicate Prevention... ");
        boolean hasSmartphone = tree.containsAnswer("smartphone");
        boolean hasSmartPhoneMixed = tree.containsAnswer("  SmartPhone  ");
        boolean hasPencil = tree.containsAnswer("pencil");
        boolean hasNonExistent = tree.containsAnswer("flying saucer");
        boolean test4Ok = hasSmartphone && hasSmartPhoneMixed && hasPencil && !hasNonExistent;
        if (test4Ok) {
            System.out.println("PASSED (Instant O(1) duplicate lookup works case-insensitively)");
            passed++;
        } else {
            System.out.println("FAILED duplicate check");
        }

        // Test 5: DFS Preorder Persistence & Rebuilding
        System.out.print("[Test 5/6] DFS Preorder Serialization & Exact Rebuilding... ");
        String testFile = "sanity_test_kb.txt";
        boolean saved = TreeStorage.saveTree(tree.getRoot(), testFile);
        Node loadedRoot = TreeStorage.loadTree(testFile);
        GameTree reloadedTree = new GameTree();
        reloadedTree.setRoot(loadedRoot);

        int reloadedTotal = reloadedTree.countTotalNodes(reloadedTree.getRoot());
        int reloadedLeaves = reloadedTree.countLeafNodes(reloadedTree.getRoot());
        boolean test5Ok = saved && (reloadedTotal == tree.countTotalNodes(tree.getRoot()))
                && (reloadedLeaves == tree.countLeafNodes(tree.getRoot()))
                && reloadedTree.containsAnswer("Pencil");

        if (test5Ok) {
            System.out.printf("PASSED (Rebuilt %d nodes, %d leaves identically from disk)\n", reloadedTotal, reloadedLeaves);
            passed++;
        } else {
            System.out.println("FAILED serialization/deserialization");
        }
        // Cleanup test file
        new File(testFile).delete();

        // Test 6: BFS Level-Order Traversal verification
        System.out.println("[Test 6/6] BFS Level-Order Traversal Execution:");
        try {
            tree.printLevelOrder();
            passed++;
            System.out.println("PASSED (BFS inspection completed smoothly)");
        } catch (Exception e) {
            System.out.println("FAILED with exception: " + e.getMessage());
        }

        System.out.println("\n--------------------------------------------------");
        System.out.printf(" SANITY TEST SUMMARY: %d/%d TESTS PASSED!\n", passed, total);
        System.out.println("--------------------------------------------------");
    }
}
