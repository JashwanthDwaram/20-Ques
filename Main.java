import java.util.Scanner;
import java.util.Stack;

/**
 * Main.java
 * 
 * Course: Data Structures (CSM228)
 * Project: Self-Learning "20 Questions" Game (Everyday Objects Edition)
 * 
 * SYSTEM ARCHITECTURE & DSA VIVA GUIDE:
 * --------------------------------------
 * 1. Node.java:
 *    - Binary Tree Node storing `data`, `yesBranch` (left), and `noBranch` (right).
 *    - Leaves = Guesses. Internal Nodes = Questions.
 * 
 * 2. GameTree.java:
 *    - Manages decision tree operations, starter dataset (15 balanced objects),
 *      O(1) in-place self-learning node conversion, O(N) BFS level-order inspector,
 *      O(1) HashSet duplicate prevention, and tree metrics.
 * 
 * 3. TreeStorage.java:
 *    - Uses Depth-First Search (DFS) Preorder traversal to persist and reconstruct
 *      the tree to/from `knowledge_base.txt`.
 * 
 * 4. Main.java:
 *    - Robust, crash-proof CLI menu and game controller using Stack for O(1) Undo.
 */
public class Main {

    private static final String PERSISTENCE_FILE = TreeStorage.DEFAULT_FILE_NAME;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        GameTree gameTree = new GameTree();

        // -------------------------------------------------------------
        // INITIALIZATION: Load from knowledge_base.txt or build starter
        // -------------------------------------------------------------
        System.out.println("==========================================================================");
        System.out.println("       WELCOME TO THE 20 QUESTIONS AI GAME (CSM228 DSA PROJECT)          ");
        System.out.println("                Theme: Common Everyday Objects                           ");
        System.out.println("==========================================================================");

        Node loadedRoot = TreeStorage.loadTree(PERSISTENCE_FILE);
        if (loadedRoot != null) {
            gameTree.setRoot(loadedRoot);
            System.out.printf("  [Memory Loaded]: Knowledge base restored from '%s' (%d objects known).\n",
                    PERSISTENCE_FILE, gameTree.getKnownAnswersCount());
        } else {
            System.out.println("  [Starter Mode]: No existing memory found. Building starter knowledge base...");
            gameTree.buildStarterTree();
            TreeStorage.saveTree(gameTree.getRoot(), PERSISTENCE_FILE);
            System.out.printf("  [Starter Initialized]: 15 balanced everyday objects loaded and saved to '%s'.\n",
                    PERSISTENCE_FILE);
        }

        // -------------------------------------------------------------
        // MAIN CLI MENU LOOP
        // -------------------------------------------------------------
        boolean running = true;
        while (running) {
            printMainMenu();
            int choice = readMenuChoice(scanner, 1, 5);

            switch (choice) {
                case 1:
                    playGameRound(scanner, gameTree);
                    break;
                case 2:
                    gameTree.printLevelOrder();
                    break;
                case 3:
                    gameTree.printTreeStats();
                    break;
                case 4:
                    resetKnowledgeBase(scanner, gameTree);
                    break;
                case 5:
                    System.out.println("\n  Saving latest knowledge base to disk...");
                    TreeStorage.saveTree(gameTree.getRoot(), PERSISTENCE_FILE);
                    System.out.println("  Thank you for playing 20 Questions! Goodbye.\n");
                    running = false;
                    break;
                default:
                    System.out.println("  Invalid option. Please choose between 1 and 5.");
            }
        }

        scanner.close();
    }

    // =========================================================================
    // MENU DISPLAY
    // =========================================================================

    private static void printMainMenu() {
        System.out.println("\n==========================================================================");
        System.out.println("                               MAIN MENU                                  ");
        System.out.println("==========================================================================");
        System.out.println("  [1] Play 20 Questions (Think of an everyday object!)");
        System.out.println("  [2] Inspect Knowledge Tree (BFS Level-by-Level Live Inspector)");
        System.out.println("  [3] View Tree Statistics & Big-O Complexity View");
        System.out.println("  [4] Reset Knowledge Base to Default Starter Data");
        System.out.println("  [5] Save & Exit");
        System.out.println("--------------------------------------------------------------------------");
        System.out.print("  Enter your choice (1-5): ");
    }

    // =========================================================================
    // CORE GAMEPLAY LOOP (WITH STACK UNDO / BACKTRACKING)
    // =========================================================================

    /**
     * Conducts a single game round.
     * 
     * DATA STRUCTURE HIGHLIGHT - STACK FOR UNDO:
     * - As the player navigates the tree, every visited question node is pushed
     *   onto a `Stack<Node> historyStack`.
     * - If the player types "back" or "b", the top node is popped from the stack,
     *   instantly reverting the game state to the previous decision.
     * - Time Complexity of Undo: O(1) push and O(1) pop.
     */
    private static void playGameRound(Scanner scanner, GameTree gameTree) {
        System.out.println("\n==========================================================================");
        System.out.println("                  NEW ROUND: THINK OF AN EVERYDAY OBJECT                  ");
        System.out.println("==========================================================================");
        System.out.println("  Think of any common household, desk, or personal everyday item.");
        System.out.println("  (Examples: smartphone, coffee mug, backpack, umbrella, keys, chair...)");
        System.out.println("  Instructions: Reply with 'yes' ('y') or 'no' ('n').");
        System.out.println("                Type 'back' ('b') at any time to undo your last answer!");
        System.out.println("--------------------------------------------------------------------------");

        Node curr = gameTree.getRoot();
        if (curr == null) {
            System.out.println("  Error: Tree is empty. Initializing starter tree...");
            curr = gameTree.buildStarterTree();
        }

        // LIFO Stack to remember visited decision nodes for undo/backtracking
        Stack<Node> historyStack = new Stack<>();

        // Loop until we reach a leaf node (guess)
        while (curr != null) {
            if (!curr.isLeaf()) {
                // Internal Question Node
                System.out.printf("\n  [Question]: %s\n  Your answer (yes/no/back): ", curr.data);
                String input = scanner.nextLine().trim().toLowerCase();

                if (input.equals("back") || input.equals("b")) {
                    if (historyStack.isEmpty()) {
                        System.out.println("  [!] You are at the root question! You cannot go back any further.");
                    } else {
                        curr = historyStack.pop();
                        System.out.println("  [<< UNDO] Reverted back to previous question.");
                    }
                } else if (input.equals("yes") || input.equals("y")) {
                    historyStack.push(curr);
                    curr = curr.yesBranch;
                } else if (input.equals("no") || input.equals("n")) {
                    historyStack.push(curr);
                    curr = curr.noBranch;
                } else {
                    System.out.println("  [!] Invalid input! Please enter 'yes' ('y'), 'no' ('n'), or 'back' ('b').");
                }
            } else {
                // Leaf Node: The AI's guess
                System.out.printf("\n  [AI Guess]: Are you thinking of a \"%s\"?\n  Your answer (yes/no/back): ", curr.data);
                String input = scanner.nextLine().trim().toLowerCase();

                if (input.equals("back") || input.equals("b")) {
                    if (historyStack.isEmpty()) {
                        System.out.println("  [!] Cannot go back further.");
                    } else {
                        curr = historyStack.pop();
                        System.out.println("  [<< UNDO] Reverted back to previous question.");
                    }
                    // Continue the loop to allow re-answering the previous question
                    continue;
                } else if (input.equals("yes") || input.equals("y")) {
                    System.out.println("\n  [WIN] HOORAY! I guessed it correctly! The AI wins this round!");
                    break;
                } else if (input.equals("no") || input.equals("n")) {
                    System.out.println("\n  [LOST] I give up! You outsmarted me!");
                    handleLearningPhase(scanner, gameTree, curr);
                    break;
                } else {
                    System.out.println("  [!] Invalid input! Please enter 'yes' ('y'), 'no' ('n'), or 'back' ('b').");
                }
            }
        }
    }

    // =========================================================================
    // LEARNING PHASE (DYNAMIC TREE EXPANSION & DUPLICATE CHECK)
    // =========================================================================

    /**
     * Prompts the user to teach the AI a new object and updates the knowledge tree.
     */
    private static void handleLearningPhase(Scanner scanner, GameTree gameTree, Node failedLeaf) {
        System.out.println("\n--------------------------------------------------------------------------");
        System.out.println("                     SELF-LEARNING KNOWLEDGE EXPANSION                    ");
        System.out.println("--------------------------------------------------------------------------");
        System.out.println("  Help me learn your object so I can guess it in future games!");

        // Step 1: Prompt for the correct object name
        String newObject;
        while (true) {
            System.out.print("\n  1. What everyday object were you thinking of?\n  > ");
            newObject = scanner.nextLine().trim();

            if (newObject.isEmpty()) {
                System.out.println("  [!] Object name cannot be empty. Please enter a valid everyday object.");
                continue;
            }

            // DATA STRUCTURE HIGHLIGHT - HASHSET DUPLICATE DETECTION (O(1) Average Lookup)
            if (gameTree.containsAnswer(newObject)) {
                System.out.printf("  [!] DUPLICATE DETECTED: I already know about \"%s\" in my database!\n", newObject);
                System.out.println("     (DSA Note: HashSet checked this in O(1) time).");
                System.out.println("     Did you answer one of the earlier questions differently, or would you");
                System.out.println("     like to give a more specific name (e.g. 'Fountain Pen' instead of 'Pen')?");
                System.out.print("     Try again with a more specific name? (yes/no): ");
                String retry = scanner.nextLine().trim().toLowerCase();
                if (retry.equals("no") || retry.equals("n")) {
                    System.out.println("  Learning cancelled for duplicate item.");
                    return;
                }
            } else {
                break; // Valid, unique object
            }
        }

        // Step 2: Prompt for a distinguishing question
        String newQuestion;
        while (true) {
            System.out.printf("\n  2. Please provide a YES/NO question that distinguishes a \"%s\"\n     from a \"%s\":\n  > ",
                    newObject, failedLeaf.data);
            newQuestion = scanner.nextLine().trim();

            if (newQuestion.isEmpty()) {
                System.out.println("  [!] Question cannot be empty. Please try again.");
                continue;
            }
            if (!newQuestion.endsWith("?")) {
                newQuestion += "?";
            }
            break;
        }

        // Step 3: Prompt for the correct answer to the question for the new object
        boolean isYesForNew;
        while (true) {
            System.out.printf("\n  3. For a \"%s\", what is the correct answer to that question? (yes/no):\n  > ", newObject);
            String ans = scanner.nextLine().trim().toLowerCase();
            if (ans.equals("yes") || ans.equals("y")) {
                isYesForNew = true;
                break;
            } else if (ans.equals("no") || ans.equals("n")) {
                isYesForNew = false;
                break;
            } else {
                System.out.println("  [!] Invalid input! Please enter 'yes' ('y') or 'no' ('n').");
            }
        }

        // Step 4: Dynamically convert leaf node in-place
        gameTree.learnNewObject(failedLeaf, newObject, newQuestion, isYesForNew);

        // Step 5: Persist updated tree to file immediately
        boolean saved = TreeStorage.saveTree(gameTree.getRoot(), PERSISTENCE_FILE);

        System.out.println("\n--------------------------------------------------------------------------");
        System.out.printf("  [SUCCESS] I have learned about \"%s\"!\n", newObject);
        if (saved) {
            System.out.printf("  [SAVED] Memory updated and auto-saved to '%s'.\n", PERSISTENCE_FILE);
        }
        System.out.printf("  Total known objects in database: %d\n", gameTree.getKnownAnswersCount());
        System.out.println("--------------------------------------------------------------------------");
    }

    // =========================================================================
    // RESET KNOWLEDGE BASE
    // =========================================================================

    private static void resetKnowledgeBase(Scanner scanner, GameTree gameTree) {
        System.out.print("\n  [!] Are you sure you want to reset the knowledge base to the default\n     15 starter objects? (yes/no): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (confirm.equals("yes") || confirm.equals("y")) {
            gameTree.buildStarterTree();
            TreeStorage.saveTree(gameTree.getRoot(), PERSISTENCE_FILE);
            System.out.println("  [SUCCESS] Knowledge base successfully reset to 15 starter objects and saved!");
        } else {
            System.out.println("  Reset operation cancelled.");
        }
    }

    // =========================================================================
    // INPUT UTILITIES (CRASH-PROOF)
    // =========================================================================

    /**
     * Reads a valid menu integer within [min, max] without throwing exceptions.
     */
    private static int readMenuChoice(Scanner scanner, int min, int max) {
        while (true) {
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                System.out.printf("  Please enter a choice between %d and %d: ", min, max);
                continue;
            }
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) {
                    return val;
                } else {
                    System.out.printf("  Choice out of range! Enter a number between %d and %d: ", min, max);
                }
            } catch (NumberFormatException e) {
                System.out.printf("  Invalid input! Please enter a numeric choice (%d-%d): ", min, max);
            }
        }
    }
}
