import java.io.File;

/**
 * KBGenerator.java
 * 
 * Course: Data Structures (CSM228)
 * Project: Self-Learning "20 Questions" Game (Everyday Objects Edition)
 * 
 * PURPOSE:
 * Programmatically constructs a balanced, 100-everyday-object Binary Decision Tree
 * and serializes it to `knowledge_base.txt` using TreeStorage (DFS Preorder).
 * 
 * MATHEMATICAL TREE PROPERTIES (VIVA HIGHLIGHT):
 *  - Total Leaf Objects (L)       : 100
 *  - Total Decision Questions (I) : 99 (L - 1)
 *  - Total Nodes in Tree (N)      : 199 (2L - 1)
 *  - Maximum Depth / Tree Height  : ~8-10 levels
 *  - Average Search Cost          : O(log2(100)) ≈ 7 questions!
 */
public class KBGenerator {

    public static void main(String[] args) {
        System.out.println("==========================================================================");
        System.out.println("   KNOWLEDGE BASE GENERATOR: 100 EVERYDAY OBJECTS (CSM228 DSA PROJECT)   ");
        System.out.println("==========================================================================");
        System.out.println("  Constructing balanced 100-object Binary Decision Tree in memory...");

        Node root = build100ObjectTree();

        // Count nodes and leaves to verify mathematical exactness
        GameTree tree = new GameTree();
        tree.setRoot(root);

        int leaves = tree.countLeafNodes(root);
        int totalNodes = tree.countTotalNodes(root);
        int questions = totalNodes - leaves;
        int height = tree.calculateHeight(root);

        System.out.println("\n  ------------------------------------------------------------------------");
        System.out.println("  TREE VERIFICATION REPORT:");
        System.out.printf("   * Total Objects (Leaves)     : %d\n", leaves);
        System.out.printf("   * Total Decision Questions   : %d\n", questions);
        System.out.printf("   * Total Nodes in Tree        : %d\n", totalNodes);
        System.out.printf("   * Tree Height / Max Depth    : %d levels\n", height);
        System.out.printf("   * Theoretical Full BT Match  : %s (N = 2L - 1 -> %d == %d)\n",
                (totalNodes == 2 * leaves - 1 ? "PERFECT MATCH!" : "MISMATCH"),
                totalNodes, (2 * leaves - 1));
        System.out.println("  ------------------------------------------------------------------------");

        String outputFile = TreeStorage.DEFAULT_FILE_NAME;
        boolean saved = TreeStorage.saveTree(root, outputFile);

        if (saved) {
            System.out.printf("  [SUCCESS] 100-object knowledge base generated and saved to '%s'!\n", outputFile);
            System.out.println("  You can now run 'java Main' to play with the full 100-object dataset.\n");
        } else {
            System.err.println("  [ERROR] Failed to save knowledge base to disk!");
        }
        System.out.println("==========================================================================");
    }

    /**
     * Constructs the full 100-object Binary Decision Tree.
     * 50 Electronic Objects (Left) + 50 Non-Electronic Objects (Right) = 100 Objects.
     */
    public static Node build100ObjectTree() {
        Node electronicSubtree = buildElectronicSubtree(); // 50 items
        Node nonElectronicSubtree = buildNonElectronicSubtree(); // 50 items

        return new Node("Does it require electricity or batteries to work?",
                electronicSubtree,
                nonElectronicSubtree);
    }

    // =========================================================================
    // SUBTREE 1: ELECTRONIC & BATTERY-POWERED OBJECTS (50 ITEMS)
    // =========================================================================
    private static Node buildElectronicSubtree() {
        Node portableSubtree = buildPortableElectronics(); // 25 items
        Node stationarySubtree = buildStationaryElectronics(); // 25 items

        return new Node("Is it portable enough to carry in a pocket, bag, or wear on your body?",
                portableSubtree,
                stationarySubtree);
    }

    // 25 Portable Personal Devices & Audio
    private static Node buildPortableElectronics() {
        // Wearable / Audio (12 items)
        Node earbudsVsHeadphones = new Node("Are they small in-ear buds without a connecting headband?",
                new Node("Wireless Earbuds"),
                new Node("Over-Ear Headphones"));

        Node watchVsBand = new Node("Does it have a full color touchscreen with smartwatch apps?",
                new Node("Smartwatch"),
                new Node("Fitness Tracker Band"));

        Node glassesVsCam = new Node("Is it worn over the eyes like standard eyeglasses?",
                new Node("Smart Glasses"),
                new Node("Body Camera"));

        Node wristVsBody = new Node("Is it worn around the wrist?",
                watchVsBand,
                glassesVsCam);

        Node audioVsOtherWearable = new Node("Do you wear it on or in your ears for listening to audio?",
                earbudsVsHeadphones,
                wristVsBody);

        Node toothbrushVsShaver = new Node("Do you use it to brush your teeth?",
                new Node("Electric Toothbrush"),
                new Node("Electric Shaver"));

        Node cameraVsWalkie = new Node("Is it used to take digital photographs through a camera lens?",
                new Node("Digital Camera"),
                new Node("Walkie-Talkie Radio"));

        Node lightVsCamera = new Node("Does it emit a beam of light to illuminate dark areas?",
                new Node("Flashlight"),
                cameraVsWalkie);

        Node groomingVsUtility = new Node("Is it a handheld personal hygiene or grooming tool?",
                toothbrushVsShaver,
                lightVsCamera);

        Node wearableGroup = new Node("Do you wear it on your body or use it for personal grooming / lighting?",
                audioVsOtherWearable,
                groomingVsUtility); // 12 items

        // Handheld Computing & Portable Accessories (13 items)
        Node ereaderVsTablet = new Node("Is it an E-Ink tablet primarily designed for reading digital books?",
                new Node("Kindle E-Reader"),
                new Node("iPad or Tablet"));

        Node consoleVsRecorder = new Node("Is it a dedicated portable handheld video game console?",
                new Node("Nintendo Switch"),
                new Node("Digital Voice Recorder"));

        Node screenLargeVsGaming = new Node("Is it primarily used for reading or multimedia tasks?",
                ereaderVsTablet,
                consoleVsRecorder);

        Node phoneVsScreen = new Node("Can it make cellular phone calls and easily slide into a pocket?",
                new Node("Smartphone"),
                screenLargeVsGaming);

        Node flashDriveVsHardDrive = new Node("Is it a small thumb-sized flash drive plugged directly into a USB slot?",
                new Node("USB Flash Drive"),
                new Node("Portable External Hard Drive"));

        Node mouseVsStorage = new Node("Is it a handheld computer mouse moved across a mousepad?",
                new Node("Wireless Computer Mouse"),
                flashDriveVsHardDrive);

        Node speakerVsCalculator = new Node("Is it a portable speaker that plays music via Bluetooth?",
                new Node("Bluetooth Speaker"),
                new Node("Pocket Calculator"));

        Node fanVsPresenter = new Node("Is it a handheld motorized mini fan that blows air?",
                new Node("Portable Handheld Fan"),
                new Node("Wireless Presenter Clicker"));

        Node soundVsMisc = new Node("Does it produce audio or perform arithmetic calculations?",
                speakerVsCalculator,
                fanVsPresenter);

        Node powerBankVsOthers = new Node("Is it a rechargeable battery pack used to recharge phones on the go?",
                new Node("Power Bank"),
                soundVsMisc);

        Node computingVsAccessories = new Node("Does it have an interactive display screen for software or media?",
                phoneVsScreen,
                new Node("Is it used for computer data storage or computer pointing input?",
                        mouseVsStorage,
                        powerBankVsOthers)); // 13 items

        return new Node("Do you wear it on your body or use it for personal hygiene / illumination?",
                wearableGroup,
                computingVsAccessories); // 12 + 13 = 25 items
    }

    // 25 Stationary / Home & Kitchen Electronics
    private static Node buildStationaryElectronics() {
        // Kitchen Electrical Appliances (13 items)
        Node microwaveVsAirFryer = new Node("Does it use microwave radiation to heat food in seconds or minutes?",
                new Node("Microwave Oven"),
                new Node("Air Fryer"));

        Node toasterVsOven = new Node("Is it used to toast sliced bread until browned and crispy?",
                new Node("Bread Toaster"),
                new Node("Kitchen Baking Oven"));

        Node cookerVsSlowCooker = new Node("Is it used to steam and cook white or brown rice automatically?",
                new Node("Electric Rice Cooker"),
                new Node("Slow Cooker Crockpot"));

        Node heatAppliance = new Node("Does it heat or bake dry food items?",
                toasterVsOven,
                cookerVsSlowCooker);

        Node cookingGroup = new Node("Does it heat food quickly using microwaves or rapid hot air?",
                microwaveVsAirFryer,
                heatAppliance);

        Node fridgeVsDishwasher = new Node("Is it a tall cooling appliance used to preserve perishables and milk?",
                new Node("Refrigerator"),
                new Node("Kitchen Dishwasher"));

        Node kettleVsCoffee = new Node("Does it rapidly boil plain water in a countertop pitcher?",
                new Node("Electric Kettle"),
                new Node("Coffee Maker Machine"));

        Node blenderVsProcessor = new Node("Does it have high-speed spinning blades to blend fruit smoothies?",
                new Node("Kitchen Blender"),
                new Node("Food Processor"));

        Node waffleVsSandwich = new Node("Does it have patterned grid plates to bake breakfast waffles?",
                new Node("Waffle Maker"),
                new Node("Electric Sandwich Press"));

        Node drinkPrep = new Node("Is it used to heat or boil liquids for tea or coffee?",
                kettleVsCoffee,
                new Node("Does it chop, puree, or blend ingredients with rotating blades?",
                        blenderVsProcessor,
                        waffleVsSandwich));

        Node kitchenGroup = new Node("Is it a large cooling or automated washing appliance?",
                fridgeVsDishwasher,
                drinkPrep);

        Node kitchenSubtree = new Node("Is it primarily used for heating, cooking, or baking food?",
                cookingGroup,
                kitchenGroup); // 13 items

        // Living Room, Study & Home Utility Electronics (12 items)
        Node laptopVsMonitor = new Node("Is it a foldable clamshell computer with built-in keyboard and screen?",
                new Node("Laptop Computer"),
                new Node("Desktop Computer Monitor"));

        Node tvVsConsole = new Node("Is it a large flat-screen display mounted on a wall for watching television?",
                new Node("Television"),
                new Node("Video Game Console"));

        Node keyboardVsTower = new Node("Is it a standalone board with letter keys used for typing?",
                new Node("Computer Keyboard"),
                new Node("Desktop PC Tower"));

        Node screenEntertainment = new Node("Is it a personal computer or computer monitor?",
                laptopVsMonitor,
                new Node("Is it a large living room television or gaming console?",
                        tvVsConsole,
                        keyboardVsTower));

        Node vacuumVsIron = new Node("Does it use powerful suction to clean carpets and floors?",
                new Node("Vacuum Cleaner"),
                new Node("Clothes Steam Iron"));

        Node hairDryerVsLamp = new Node("Does it blow hot air to dry wet hair after bathing?",
                new Node("Hair Dryer"),
                new Node("Electric Desk Lamp"));

        Node fanVsHeater = new Node("Does it rotate motorized blades to blow cool circulating air in a room?",
                new Node("Electric Table Fan"),
                new Node("Space Room Heater"));

        Node printerVsPaperShredder = new Node("Does it print digital documents and photos onto paper with ink?",
                new Node("Office Paper Printer"),
                fanVsHeater);

        Node homeUtility = new Node("Is it used for cleaning floors or smoothing fabric wrinkles?",
                vacuumVsIron,
                new Node("Is it a personal hair dryer or a desk reading lamp?",
                        hairDryerVsLamp,
                        printerVsPaperShredder));

        return new Node("Is it primarily used in the kitchen for food, cooking, or beverages?",
                kitchenSubtree,
                new Node("Is it a computer, display, or entertainment workstation device?",
                        screenEntertainment,
                        homeUtility)); // 13 + 12 = 25 items
    }

    // =========================================================================
    // SUBTREE 2: NON-ELECTRONIC EVERYDAY OBJECTS (50 ITEMS)
    // =========================================================================
    private static Node buildNonElectronicSubtree() {
        Node wearablesAndBags = buildWearablesAndBags(); // 25 items
        Node stationeryAndHome = buildStationeryAndHome(); // 25 items

        return new Node("Is it an item of clothing, personal accessory, or something you wear or carry?",
                wearablesAndBags,
                stationeryAndHome);
    }

    // 25 Wearables, Bags & Travel Accessories
    private static Node buildWearablesAndBags() {
        // Bags & Cases (12 items)
        Node backpackVsSuitcase = new Node("Do you wear it on your back using two shoulder straps?",
                new Node("Backpack"),
                new Node("Rolling Luggage Suitcase"));

        Node walletVsHandbag = new Node("Is it a small folding pocket item used for cash, bank cards, and ID?",
                new Node("Pocket Wallet"),
                new Node("Women's Handbag"));

        Node toteVsPencilCase = new Node("Is it a large open-top cloth shoulder bag for shopping or groceries?",
                new Node("Canvas Tote Bag"),
                new Node("Zippered Pencil Case"));

        Node lunchBagVsDuffel = new Node("Is it an insulated bag used to pack food for lunch?",
                new Node("Insulated Lunch Bag"),
                new Node("Gym Duffel Bag"));

        Node fannyPackVsBriefcase = new Node("Is it worn strapped around the waist or across the chest?",
                new Node("Fanny Pack"),
                new Node("Leather Briefcase"));

        Node drawstringVsLuggageTag = new Node("Is it a small soft cloth pouch closed with a drawstring?",
                new Node("Drawstring Jewelry Pouch"),
                new Node("Luggage Identification Tag"));

        Node bagBranchA = new Node("Is it a backpack or a large wheeled travel suitcase?",
                backpackVsSuitcase,
                new Node("Is it a small pocket wallet or a handheld purse?",
                        walletVsHandbag,
                        toteVsPencilCase));

        Node bagBranchB = new Node("Is it used for carrying sports gear or packing packed lunch?",
                lunchBagVsDuffel,
                new Node("Is it a waist pack or formal business briefcase?",
                        fannyPackVsBriefcase,
                        drawstringVsLuggageTag));

        Node bagsGroup = new Node("Is it a bag, case, or container used to transport personal belongings?",
                bagBranchA,
                bagBranchB); // 12 items

        // Garments, Footwear & Jewelry (13 items)
        Node sunglassesVsEyeglasses = new Node("Are the optical lenses darkly tinted to shield eyes from bright sun?",
                new Node("Sunglasses"),
                new Node("Prescription Eyeglasses"));

        Node capVsBeanie = new Node("Does it have a stiff curved front brim to shade your face?",
                new Node("Baseball Cap"),
                new Node("Winter Beanie Hat"));

        Node gogglesVsHeadwear = new Node("Are they watertight goggles worn over the eyes when swimming?",
                new Node("Swimming Goggles"),
                capVsBeanie);

        Node headwearGroup = new Node("Is it eyewear worn directly over the eyes?",
                sunglassesVsEyeglasses,
                gogglesVsHeadwear);

        Node ringVsNecklace = new Node("Is it a circular metal band worn on a finger?",
                new Node("Finger Ring"),
                new Node("Necklace Chain"));

        Node beltVsScarf = new Node("Is it worn around the waist of trousers to keep pants in place?",
                new Node("Leather Belt"),
                new Node("Winter Neck Scarf"));

        Node glovesVsShoes = new Node("Is it worn over your hands to keep fingers warm in winter?",
                new Node("Pair of Winter Gloves"),
                new Node("Pair of Running Shoes"));

        Node slippersVsTie = new Node("Is it soft indoor footwear worn casually around the house?",
                new Node("Pair of House Slippers"),
                new Node("Formal Necktie"));

        Node footwearVsAcc = new Node("Is it worn on your hands or outdoor shoes?",
                glovesVsShoes,
                slippersVsTie);

        Node jewelryVsClothing = new Node("Is it ornamental jewelry worn on a finger or around the neck?",
                ringVsNecklace,
                new Node("Is it a waist belt or a knitted winter neck scarf?",
                        beltVsScarf,
                        footwearVsAcc));

        return new Node("Is it a bag or luggage carrier used to hold items on the go?",
                bagsGroup,
                new Node("Is it worn on your head, face, or eyes?",
                        headwearGroup,
                        jewelryVsClothing)); // 12 + 13 = 25 items
    }

    // 25 Stationery, Study, Kitchenware, Furniture & Utilities
    private static Node buildStationeryAndHome() {
        // Stationery & Office Tools (12 items)
        Node penVsMarker = new Node("Is it a standard ballpoint pen with a small rolling ball tip?",
                new Node("Ballpoint Pen"),
                new Node("Permanent Whiteboard Marker"));

        Node pencilVsHighlighter = new Node("Does it contain a graphite lead core encased in wood that can be erased?",
                new Node("Wooden Pencil"),
                new Node("Fluorescent Text Highlighter"));

        Node writingTools = new Node("Does it use liquid ink to write?",
                penVsMarker,
                pencilVsHighlighter);

        Node scissorsVsEraser = new Node("Does it have two sharp pivot blades used to cut paper or cloth?",
                new Node("Pair of Scissors"),
                new Node("Rubber Pencil Eraser"));

        Node rulerVsStapler = new Node("Is it a flat marked straight-edge bar used to measure centimeters or inches?",
                new Node("Measuring Ruler"),
                new Node("Office Paper Stapler"));

        Node paperclipVsTape = new Node("Is it a small bent wire clip used to temporarily hold sheets together?",
                new Node("Metal Paperclip"),
                new Node("Adhesive Tape Dispenser"));

        Node stickyNotesVsNotebook = new Node("Is it a pad of small colored paper sheets with a re-stickable adhesive strip?",
                new Node("Sticky Notes Pad"),
                new Node("Spiral Bound Notebook"));

        Node stationeryTools = new Node("Is it a measuring ruler or a spring-loaded paper stapler?",
                rulerVsStapler,
                new Node("Is it a paperclip or a sticky adhesive tape dispenser?",
                        paperclipVsTape,
                        stickyNotesVsNotebook));

        Node stationerySubtree = new Node("Is it primarily a writing, drawing, or highlighting instrument?",
                writingTools,
                new Node("Is it cutting scissors or a rubber pencil eraser?",
                        scissorsVsEraser,
                        stationeryTools)); // 12 items

        // Dining, Furniture & Household Utilities (13 items)
        Node mugVsWaterBottle = new Node("Is it a ceramic cup with a handle used for drinking hot coffee or tea?",
                new Node("Coffee Mug"),
                new Node("Reusable Water Bottle"));

        Node glassVsPlate = new Node("Is it an elegant stemware glass used for drinking wine?",
                new Node("Wine Glass"),
                new Node("Ceramic Dinner Plate"));

        Node bowlVsFork = new Node("Is it a deep curved dish used for soup or cereal?",
                new Node("Soup Bowl"),
                new Node("Stainless Steel Fork"));

        Node diningGroup = new Node("Is it a coffee mug or a portable water bottle?",
                mugVsWaterBottle,
                new Node("Is it an elegant stemware wine glass?",
                        new Node("Wine Glass"),
                        new Node("Is it a flat circular dinner plate?",
                                new Node("Ceramic Dinner Plate"),
                                bowlVsFork))); // 6 items

        Node chairVsSofa = new Node("Is it a single-person seat with four legs and an upright backrest?",
                new Node("Dining Chair"),
                new Node("Living Room Sofa Couch"));

        Node umbrellaVsKeys = new Node("Do you hold it open overhead outdoors to shield yourself from rain?",
                new Node("Rain Umbrella"),
                new Node("Set of House Keys"));

        Node pillowVsSoap = new Node("Is it a soft stuffed cushion on which you rest your head while sleeping?",
                new Node("Bed Pillow"),
                new Node("Bar of Bath Soap"));

        Node furnitureAndUtility = new Node("Is it a piece of furniture you sit on (chair or sofa)?",
                chairVsSofa,
                new Node("Is it a rain umbrella or a set of metal door keys?",
                        umbrellaVsKeys,
                        pillowVsSoap)); // 6 items

        return new Node("Is it a stationery, study, paper, or writing instrument?",
                stationerySubtree,
                new Node("Is it used for eating, drinking, or serving food?",
                        diningGroup,
                        furnitureAndUtility)); // 13 + 12 = 25 items
    }
}
