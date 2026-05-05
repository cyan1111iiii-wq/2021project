package hk.edu.polyu.comp.comp2021.clevis.controller;

import hk.edu.polyu.comp.comp2021.clevis.model.*;
import java.util.Arrays;
import java.util.List;

public class CommandProcessor {
    private ShapeManager shapeManager;
    private Logger logger;
    private CommandHistory commandHistory;

    public CommandProcessor(ShapeManager shapeManager, Logger logger) {
        this.shapeManager = shapeManager;
        this.logger = logger;
        this.commandHistory = new CommandHistory();
        commandHistory.saveState(shapeManager.getAllShapes(), "initial");
    }

    public boolean processCommand(String commandLine) {
        logger.log(commandLine);
        String[] tokens = commandLine.trim().split("\\s+");
        if (tokens.length == 0) return true;

        String cmd = tokens[0].toLowerCase();
        try {
            switch (cmd) {
                case "undo":
                    return handleUndo();
                case "redo":
                    return handleRedo();
                default:
                    boolean success = processRegularCommand(tokens, cmd, commandLine);
                    if (success && isUndoableCommand(cmd)) {
                        commandHistory.saveState(shapeManager.getAllShapes(), commandLine);
                    }
                    return success;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format. Please check your input.");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return true;
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            return true;
        }
    }

    private boolean processRegularCommand(String[] tokens, String cmd, String commandLine) {
        try {
            switch (cmd) {
                case "delete":
                    return handleDelete(tokens);
                case "rectangle":
                    return handleRectangle(tokens);
                case "line":
                    return handleLine(tokens);
                case "circle":
                    return handleCircle(tokens);
                case "square":
                    return handleSquare(tokens);
                case "group":
                    return handleGroup(tokens);
                case "ungroup":
                    return handleUngroup(tokens);
                case "move":
                    return handleMove(tokens);
                case "boundingbox":
                    handleBoundingBox(tokens);
                    return true;
                case "shapeat":
                    handleShapeAt(tokens);
                    return true;
                case "intersect":
                    handleIntersect(tokens);
                    return true;
                case "list":
                    handleList(tokens);
                    return true;
                case "listall":
                    handleListAll();
                    return true;
                case "quit":
                    System.out.println("Exiting Clevis...");
                    return false;
                default:
                    System.out.println("Error: Unknown command '" + cmd + "'");
                    return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in command '" + cmd + "'. Please check your input.");
            return true;
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            return true;
        } catch (Exception e) {
            System.out.println("Error processing command '" + cmd + "': " + e.getMessage());
            return true;
        }
    }

    private boolean handleUndo() {
        List<Shape> previousShapes = commandHistory.undo();
        if (previousShapes != null) {
            shapeManager.restoreState(previousShapes);
            System.out.println("✓ Undo successful. " + commandHistory.getUndoInfo());
            return true;
        } else {
            System.out.println("Error: Nothing to undo. " + commandHistory.getUndoInfo());
            return true;
        }
    }

    private boolean handleRedo() {
        List<Shape> nextShapes = commandHistory.redo();
        if (nextShapes != null) {
            shapeManager.restoreState(nextShapes);
            System.out.println("✓ Redo successful. " + commandHistory.getUndoInfo());
            return true;
        } else {
            System.out.println("Error: Nothing to redo. " + commandHistory.getUndoInfo());
            return true;
        }
    }

    private boolean handleDelete(String[] tokens) {
        if (tokens.length != 2) {
            System.out.println("Error: Invalid arguments for 'delete' command.");
            System.out.println("Usage: delete <shapeName>");
            return false;
        }
        String deleteName = tokens[1];
        boolean deleteSuccess = shapeManager.deleteShape(deleteName);
        if (!deleteSuccess) {
            System.out.printf("Error: Shape '%s' not found. Delete failed.%n", deleteName);
            return false;
        } else {
            System.out.printf("✓ Shape '%s' deleted successfully.%n", deleteName);
            return true;
        }
    }

    private boolean handleRectangle(String[] tokens) {
        if (tokens.length != 6) {
            System.out.println("Error: Invalid arguments for 'rectangle' command.");
            System.out.println("Usage: rectangle <name> <x> <y> <width> <height>");
            return false;
        }
        try {
            String rName = tokens[1];
            double rx = Double.parseDouble(tokens[2]);
            double ry = Double.parseDouble(tokens[3]);
            double rw = Double.parseDouble(tokens[4]);
            double rh = Double.parseDouble(tokens[5]);
            if (rw <= 0 || rh <= 0) {
                System.out.println("Error: Width and height must be positive numbers.");
                return false;
            }
            Rectangle rect = new Rectangle(rName, rx, ry, rw, rh);
            if (!shapeManager.addShape(rect)) {
                System.out.println("Error: Shape name '" + rName + "' already exists.");
                return false;
            } else {
                System.out.printf("✓ Rectangle '%s' created successfully.%n", rName);
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in rectangle command.");
            System.out.println("Usage: rectangle <name> <x> <y> <width> <height>");
            return false;
        }
    }

    private boolean handleLine(String[] tokens) {
        if (tokens.length != 6) {
            System.out.println("Error: Invalid arguments for 'line' command.");
            System.out.println("Usage: line <name> <x1> <y1> <x2> <y2>");
            return false;
        }
        try {
            String lName = tokens[1];
            double x1 = Double.parseDouble(tokens[2]);
            double y1 = Double.parseDouble(tokens[3]);
            double x2 = Double.parseDouble(tokens[4]);
            double y2 = Double.parseDouble(tokens[5]);
            Line line = new Line(lName, x1, y1, x2, y2);
            if(!shapeManager.addShape(line)) {
                System.out.println("Error: Shape name '" + lName + "' already exists.");
                return false;
            } else {
                System.out.printf("✓ Line '%s' created successfully.%n", lName);
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in line command.");
            System.out.println("Usage: line <name> <x1> <y1> <x2> <y2>");
            return false;
        }
    }

    private boolean handleCircle(String[] tokens) {
        if (tokens.length != 5) {
            System.out.println("Error: Invalid arguments for 'circle' command.");
            System.out.println("Usage: circle <name> <x> <y> <radius>");
            return false;
        }
        try {
            String cName = tokens[1];
            double cx = Double.parseDouble(tokens[2]);
            double cy = Double.parseDouble(tokens[3]);
            double cr = Double.parseDouble(tokens[4]);
            if (cr <= 0) {
                System.out.println("Error: Radius must be a positive number.");
                return false;
            }
            Circle circle = new Circle(cName, cx, cy, cr);
            if (!shapeManager.addShape(circle)) {
                System.out.println("Error: Shape name '" + cName + "' already exists.");
                return false;
            } else {
                System.out.printf("✓ Circle '%s' created successfully.%n", cName);
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in circle command.");
            System.out.println("Usage: circle <name> <x> <y> <radius>");
            return false;
        }
    }

    private boolean handleSquare(String[] tokens) {
        if (tokens.length != 5) {
            System.out.println("Error: Invalid arguments for 'square' command.");
            System.out.println("Usage: square <name> <x> <y> <sideLength>");
            return false;
        }
        try {
            String sName = tokens[1];
            double sx = Double.parseDouble(tokens[2]);
            double sy = Double.parseDouble(tokens[3]);
            double sl = Double.parseDouble(tokens[4]);
            if (sl <= 0) {
                System.out.println("Error: Side length must be a positive number.");
                return false;
            }
            Square square = new Square(sName, sx, sy, sl);
            if (!shapeManager.addShape(square)) {
                System.out.println("Error: Shape name '" + sName + "' already exists.");
                return false;
            } else {
                System.out.printf("✓ Square '%s' created successfully.%n", sName);
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in square command.");
            System.out.println("Usage: square <name> <x> <y> <sideLength>");
            return false;
        }
    }

    private boolean handleGroup(String[] tokens) {
        if (tokens.length < 3) {
            System.out.println("Error: Invalid arguments for 'group' command.");
            System.out.println("Usage: group <groupName> <shape1> <shape2> ...");
            return false;
        }
        String gName = tokens[1];
        List<String> tokensList = Arrays.asList(tokens);
        List<String> members = tokensList.subList(2, tokens.length);
        if (!shapeManager.groupShapes(gName, members)) {
            System.out.println("Error: Grouping failed. Check if shapes exist and group name is unique.");
            return false;
        } else {
            System.out.printf("✓ Group '%s' created successfully.%n", gName);
            return true;
        }
    }

    private boolean handleUngroup(String[] tokens) {
        if (tokens.length != 2) {
            System.out.println("Error: Invalid arguments for 'ungroup' command.");
            System.out.println("Usage: ungroup <groupName>");
            return false;
        }
        String ugName = tokens[1];
        if (!shapeManager.ungroupShape(ugName)) {
            System.out.println("Error: Ungrouping failed. Check if group exists.");
            return false;
        } else {
            System.out.printf("✓ Group '%s' ungrouped successfully.%n", ugName);
            return true;
        }
    }

    private boolean handleMove(String[] tokens) {
        if (tokens.length != 4) {
            System.out.println("Error: Invalid arguments for 'move' command.");
            System.out.println("Usage: move <shapeName> <dx> <dy>");
            return false;
        }
        try {
            String mName = tokens[1];
            double dx = Double.parseDouble(tokens[2]);
            double dy = Double.parseDouble(tokens[3]);
            Shape mShape = shapeManager.getShape(mName);
            if (mShape == null) {
                System.out.println("Error: Shape '" + mName + "' not found.");
                return false;
            } else {
                mShape.move(dx, dy);
                System.out.printf("✓ Shape '%s' moved successfully.%n", mName);
                return true;
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in move command.");
            System.out.println("Usage: move <shapeName> <dx> <dy>");
            return false;
        }
    }

    private void handleBoundingBox(String[] tokens) {
        if (tokens.length != 2) {
            System.out.println("Error: Invalid arguments for 'boundingbox' command.");
            System.out.println("Usage: boundingbox <shapeName>");
            return;
        }
        String bbName = tokens[1];
        Shape bbShape = shapeManager.getShape(bbName);
        if (bbShape == null) {
            System.out.println("Error: Shape '" + bbName + "' not found.");
        } else {
            double[] bb = bbShape.getBoundingBox();
            System.out.printf("Bounding box: (%.2f, %.2f) width=%.2f height=%.2f%n",
                    bb[0], bb[1], bb[2], bb[3]);
        }
    }

    private void handleShapeAt(String[] tokens) {
        if (tokens.length != 3) {
            System.out.println("Error: Invalid arguments for 'shapeAt' command.");
            System.out.println("Usage: shapeAt <x> <y>");
            return;
        }
        try {
            double px = Double.parseDouble(tokens[1]);
            double py = Double.parseDouble(tokens[2]);
            Shape topShape = shapeManager.shapeAt(px, py);
            if (topShape == null) {
                System.out.printf("No shape at (%.2f, %.2f).%n", px, py);
            } else {
                System.out.printf("Top shape: %s%n", topShape.getName());
            }
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid number format in shapeAt command.");
            System.out.println("Usage: shapeAt <x> <y>");
        }
    }

    private void handleIntersect(String[] tokens) {
        if (tokens.length != 3) {
            System.out.println("Error: Invalid arguments for 'intersect' command.");
            System.out.println("Usage: intersect <shape1> <shape2>");
            return;
        }
        String n1 = tokens[1];
        String n2 = tokens[2];
        Shape s1 = shapeManager.getShape(n1);
        Shape s2 = shapeManager.getShape(n2);
        if (s1 == null || s2 == null) {
            System.out.println("Error: One or both shapes not found.");
        } else {
            boolean intersect = s1.intersects(s2);
            System.out.printf("Shapes %s intersect.%n", intersect ? "DO" : "DO NOT");
        }
    }

    private void handleList(String[] tokens) {
        if (tokens.length != 2) {
            System.out.println("Error: Invalid arguments for 'list' command.");
            System.out.println("Usage: list <shapeName>");
            return;
        }
        String listName = tokens[1];
        Shape listShape = shapeManager.getShape(listName);
        if (listShape == null) {
            System.out.println("Error: Shape '" + listName + "' not found.");
        } else {
            System.out.println(listShape.getInfo());
        }
    }

    private void handleListAll() {
        List<Shape> allShapes = shapeManager.getAllShapes();
        if (allShapes.isEmpty()) {
            System.out.println("No shapes in the system.");
        } else {
            System.out.println("All shapes (newest first):");
            for (int i = allShapes.size() - 1; i >= 0; i--) {
                System.out.println(allShapes.get(i).getInfo());
            }
        }
    }

    private boolean isUndoableCommand(String command) {
        if (command == null || command.trim().isEmpty()) {
            return false;
        }

        String cmd = command.trim().split("\\s+")[0].toLowerCase();

        String[] nonUndoableCommands = {
                "boundingbox", "intersect", "list", "listall",
                "quit", "undo", "redo", "help", "menu", "shapeat"
        };

        for (String nonUndoable : nonUndoableCommands) {
            if (cmd.equals(nonUndoable)) {
                return false;
            }
        }
        return true;
    }
}