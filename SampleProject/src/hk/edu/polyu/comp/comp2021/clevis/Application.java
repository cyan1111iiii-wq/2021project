package hk.edu.polyu.comp.comp2021.clevis;

import hk.edu.polyu.comp.comp2021.clevis.controller.CommandProcessor;
import hk.edu.polyu.comp.comp2021.clevis.controller.Logger;
import hk.edu.polyu.comp.comp2021.clevis.gui.ClevisGUI;
import hk.edu.polyu.comp.comp2021.clevis.model.ShapeManager;

import javax.swing.*;
import java.util.Scanner;

public class Application {

    public static void main(String[] args){
        // Initialize and utilize the system
        if (args.length < 4) {
            System.out.println("Usage: java Application -html <htmlFile> -txt <txtFile>");
            System.out.println("Example: java Application -html log.html -txt log.txt");
            return;
        }

        String htmlFile = null, txtFile = null;
        for (int i = 0; i < args.length; i++) {
            if ("-html".equals(args[i]) && i + 1 < args.length) {
                htmlFile = args[i + 1];
                i++;
            }
            if ("-txt".equals(args[i]) && i + 1 < args.length) {
                txtFile = args[i + 1];
                i++;
            }
        }

        if (htmlFile == null || txtFile == null) {
            System.out.println("Both -html and -txt parameters are required.");
            return;
        }

        try {
            ShapeManager shapeManager = new ShapeManager();
            Logger logger = new Logger(htmlFile, txtFile);
            CommandProcessor processor = new CommandProcessor(shapeManager, logger);

            showWelcomeMessage();

            System.out.println("Welcome to Clevis - Command Line Vector Graphics Software!");
            System.out.println("Log files will be saved to: " + htmlFile + " and " + txtFile);

            System.out.println("\nSelect mode:");
            System.out.println("1. Command Line Interface (CLI)");
            System.out.println("2. Graphical User Interface (GUI)");
            System.out.print("Enter choice (1 or 2): ");

            Scanner scanner = new Scanner(System.in);
            String mode = scanner.nextLine().trim();

            if ("2".equals(mode)) {
                System.out.println("Starting GUI mode...");
                SwingUtilities.invokeLater(() -> {
                    new ClevisGUI(shapeManager, processor);
                });
                System.out.println("GUI started. You can now use the graphical interface.");
                System.out.println("The program will keep running until you close the GUI window.");

                // Keep the main thread alive for GUI
                try {
                    Thread.currentThread().join();
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            } else {
                if (!"1".equals(mode)) {
                    System.out.println("Invalid choice, defaulting to CLI mode.");
                }

                boolean running = true;
                while (running) {
                    showMainMenu();
                    System.out.print("\nPlease select an option (1-7): ");
                    String input = scanner.nextLine().trim();
                    running = processMenuSelection(input, scanner, processor);
                }
                scanner.close();
            }

            logger.close();
            System.out.println("Clevis terminated. Thank you for using!");

        } catch (Exception e) {
            System.err.println("Fatal error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void showWelcomeMessage() {
        System.out.println("==========================================");
        System.out.println("    Clevis - Vector Graphics Software");
        System.out.println("    Department of Computing, PolyU HK");
        System.out.println("    COMP2021 Object-Oriented Programming");
        System.out.println("==========================================");
    }

    private static void showMainMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("1. Create Shapes");
        System.out.println("2. Group Operations");
        System.out.println("3. Transform Shapes");
        System.out.println("4. Query Shapes");
        System.out.println("5. List Shapes");
        System.out.println("6. Help & Info");
        System.out.println("7. Exit");
    }

    private static boolean processMenuSelection(String selection, Scanner scanner, CommandProcessor processor) {
        switch (selection) {
            case "1":
                showCreateShapesMenu(scanner, processor);
                return true;
            case "2":
                showGroupOperationsMenu(scanner, processor);
                return true;
            case "3":
                showTransformShapesMenu(scanner, processor);
                return true;
            case "4":
                showQueryShapesMenu(scanner, processor);
                return true;
            case "5":
                showListShapesMenu(scanner, processor);
                return true;
            case "6":
                showHelpInfo();
                return true;
            case "7":
                System.out.println("Exiting Clevis...");
                return false;
            default:
                System.out.println("Invalid selection! Please enter a number between 1 and 7.");
                return true;
        }
    }

    private static void showCreateShapesMenu(Scanner scanner, CommandProcessor processor) {
        System.out.println("\n=== CREATE SHAPES ===");
        System.out.println("1. Rectangle   - rectangle <name> <x> <y> <width> <height>");
        System.out.println("2. Line        - line <name> <x1> <y1> <x2> <y2>");
        System.out.println("3. Circle      - circle <name> <x> <y> <radius>");
        System.out.println("4. Square      - square <name> <x> <y> <sideLength>");
        System.out.println("5. Back to Main Menu");

        System.out.print("Select shape type (1-5): ");
        String shapeType = scanner.nextLine().trim();

        switch (shapeType) {
            case "1":
                System.out.print("Enter rectangle parameters (name x y width height): ");
                String rectParams = scanner.nextLine().trim();
                processor.processCommand("rectangle " + rectParams);
                break;
            case "2":
                System.out.print("Enter line parameters (name x1 y1 x2 y2): ");
                String lineParams = scanner.nextLine().trim();
                processor.processCommand("line " + lineParams);
                break;
            case "3":
                System.out.print("Enter circle parameters (name x y radius): ");
                String circleParams = scanner.nextLine().trim();
                processor.processCommand("circle " + circleParams);
                break;
            case "4":
                System.out.print("Enter square parameters (name x y sideLength): ");
                String squareParams = scanner.nextLine().trim();
                processor.processCommand("square " + squareParams);
                break;
            case "5":
                break;
            default:
                System.out.println("Invalid selection!");
        }
    }

    private static void showGroupOperationsMenu(Scanner scanner, CommandProcessor processor) {
        System.out.println("\n=== GROUP OPERATIONS ===");
        System.out.println("1. Group Shapes   - group <groupName> <shape1> <shape2> ...");
        System.out.println("2. Ungroup Shape  - ungroup <groupName>");
        System.out.println("3. Back to Main Menu");

        System.out.print("Select operation (1-3): ");
        String operation = scanner.nextLine().trim();

        switch (operation) {
            case "1":
                System.out.print("Enter group parameters (groupName shape1 shape2 ...): ");
                String groupParams = scanner.nextLine().trim();
                processor.processCommand("group " + groupParams);
                break;
            case "2":
                System.out.print("Enter ungroup parameters (groupName): ");
                String ungroupParams = scanner.nextLine().trim();
                processor.processCommand("ungroup " + ungroupParams);
                break;
            case "3":
                break;
            default:
                System.out.println("Invalid selection!");
        }
    }

    private static void showTransformShapesMenu(Scanner scanner, CommandProcessor processor) {
        System.out.println("\n=== TRANSFORM SHAPES ===");
        System.out.println("1. Move Shape   - move <shapeName> <dx> <dy>");
        System.out.println("2. Delete Shape - delete <shapeName>");
        System.out.println("3. Undo         - undo last operation");
        System.out.println("4. Redo         - redo undone operation");
        System.out.println("5. Back to Main Menu");

        System.out.print("Select operation (1-5): ");
        String operation = scanner.nextLine().trim();

        switch (operation) {
            case "1":
                System.out.print("Enter move parameters (shapeName dx dy): ");
                String moveParams = scanner.nextLine().trim();
                processor.processCommand("move " + moveParams);
                break;
            case "2":
                System.out.print("Enter delete parameters (shapeName): ");
                String deleteParams = scanner.nextLine().trim();
                processor.processCommand("delete " + deleteParams);
                break;
            case "3":
                processor.processCommand("undo");
                break;
            case "4":
                processor.processCommand("redo");
                break;
            case "5":
                break;
            default:
                System.out.println("Invalid selection!");
        }
    }

    private static void showQueryShapesMenu(Scanner scanner, CommandProcessor processor) {
        System.out.println("\n=== QUERY SHAPES ===");
        System.out.println("1. Bounding Box    - boundingbox <shapeName>");
        System.out.println("2. Shape at Point  - shapeAt <x> <y>");
        System.out.println("3. Intersection    - intersect <shape1> <shape2>");
        System.out.println("4. Back to Main Menu");

        System.out.print("Select query (1-4): ");
        String query = scanner.nextLine().trim();

        switch (query) {
            case "1":
                System.out.print("Enter boundingbox parameters (shapeName): ");
                String bbParams = scanner.nextLine().trim();
                processor.processCommand("boundingbox " + bbParams);
                break;
            case "2":
                System.out.print("Enter shapeAt parameters (x y): ");
                String shapeAtParams = scanner.nextLine().trim();
                processor.processCommand("shapeAt " + shapeAtParams);
                break;
            case "3":
                System.out.print("Enter intersect parameters (shape1 shape2): ");
                String intersectParams = scanner.nextLine().trim();
                processor.processCommand("intersect " + intersectParams);
                break;
            case "4":
                break;
            default:
                System.out.println("Invalid selection!");
        }
    }

    private static void showListShapesMenu(Scanner scanner, CommandProcessor processor) {
        System.out.println("\n=== LIST SHAPES ===");
        System.out.println("1. List Specific Shape - list <shapeName>");
        System.out.println("2. List All Shapes     - listAll");
        System.out.println("3. Back to Main Menu");

        System.out.print("Select option (1-3): ");
        String option = scanner.nextLine().trim();

        switch (option) {
            case "1":
                System.out.print("Enter list parameters (shapeName): ");
                String listParams = scanner.nextLine().trim();
                processor.processCommand("list " + listParams);
                break;
            case "2":
                processor.processCommand("listAll");
                break;
            case "3":
                break;
            default:
                System.out.println("Invalid selection!");
        }
    }

    private static void showHelpInfo() {
        System.out.println("\n=== HELP & INFORMATION ===");
        System.out.println("Clevis - Command Line Vector Graphics Software");
        System.out.println("Usage Instructions:");
        System.out.println("- Select menu options by entering numbers 1-7");
        System.out.println("- Follow the prompts to enter command parameters");
        System.out.println("- All coordinates and dimensions are decimal numbers");
        System.out.println("- Shape names must be unique");
        System.out.println("- Commands are logged to HTML and TXT files");
        System.out.println("- Use 'undo' to revert last operation");
        System.out.println("- Use 'redo' to restore undone operation");
        System.out.println("\nSupported Commands:");
        System.out.println("• rectangle, line, circle, square - Create shapes");
        System.out.println("• group, ungroup - Group operations");
        System.out.println("• move, delete - Transform shapes");
        System.out.println("• boundingbox, shapeAt, intersect - Query shapes");
        System.out.println("• list, listAll - List shapes");
        System.out.println("• undo, redo - Undo/redo operations");
        System.out.println("• quit - Exit program");
        System.out.println("\nPress Enter to return to main menu...");
        try {
            System.in.read();
        } catch (Exception e) {
            // Ignore
        }
    }
}