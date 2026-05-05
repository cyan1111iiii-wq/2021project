package hk.edu.polyu.comp.comp2021.clevis.gui;

import hk.edu.polyu.comp.comp2021.clevis.controller.CommandProcessor;
import hk.edu.polyu.comp.comp2021.clevis.model.*;
import hk.edu.polyu.comp.comp2021.clevis.model.Rectangle;
import hk.edu.polyu.comp.comp2021.clevis.model.Circle;
import hk.edu.polyu.comp.comp2021.clevis.model.Line;
import hk.edu.polyu.comp.comp2021.clevis.model.Square;
import hk.edu.polyu.comp.comp2021.clevis.model.GroupShape;
import hk.edu.polyu.comp.comp2021.clevis.model.Shape;
import hk.edu.polyu.comp.comp2021.clevis.model.ShapeManager;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

public class ClevisGUI extends JFrame {
    private ShapeManager shapeManager;
    private CommandProcessor commandProcessor;
    private DrawingPanel drawingPanel;
    private JTextField commandField;
    private JTextArea outputArea;
    private double scale = 1.0;
    private double offsetX = 0;
    private double offsetY = 0;
    private Point lastPoint;

    public ClevisGUI(ShapeManager shapeManager, CommandProcessor commandProcessor) {
        this.shapeManager = shapeManager;
        this.commandProcessor = commandProcessor;
        setEnglishButtons();
        initializeGUI();
    }

    private void setEnglishButtons() {
        UIManager.put("OptionPane.okButtonText", "OK");
        UIManager.put("OptionPane.cancelButtonText", "Cancel");
        UIManager.put("OptionPane.yesButtonText", "Yes");
        UIManager.put("OptionPane.noButtonText", "No");
    }

    private void initializeGUI() {
        setTitle("Clevis - Vector Graphics Software");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        createMenuBar();

        JSplitPane mainSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplitPane.setDividerLocation(800);

        drawingPanel = new DrawingPanel();
        JScrollPane drawingScrollPane = new JScrollPane(drawingPanel);
        drawingScrollPane.setPreferredSize(new Dimension(800, 600));

        JPanel controlPanel = createControlPanel();

        mainSplitPane.setLeftComponent(drawingScrollPane);
        mainSplitPane.setRightComponent(controlPanel);

        add(mainSplitPane);

        setupMouseEvents();

        setVisible(true);

        outputArea.append("GUI initialized successfully!\n");
        outputArea.append("Try: rectangle re1 100 100 50 50\n");
        outputArea.setCaretPosition(outputArea.getDocument().getLength());
    }

    private void createMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> {
            System.out.println("GUI: Exit requested");
            dispose();
        });
        fileMenu.add(exitItem);

        JMenu createMenu = new JMenu("Create");
        String[] createItems = {
                "Rectangle...", "Line...", "Circle...", "Square..."
        };
        for (String item : createItems) {
            JMenuItem menuItem = new JMenuItem(item);
            menuItem.addActionListener(new CreateMenuListener(item));
            createMenu.add(menuItem);
        }

        JMenu editMenu = new JMenu("Edit");
        String[] editItems = {
                "Move...", "Delete...", "Undo", "Redo"
        };
        for (String item : editItems) {
            JMenuItem menuItem = new JMenuItem(item);
            menuItem.addActionListener(new EditMenuListener(item));
            editMenu.add(menuItem);
        }

        JMenu groupMenu = new JMenu("Group");
        JMenuItem groupItem = new JMenuItem("Group Shapes...");
        JMenuItem ungroupItem = new JMenuItem("Ungroup Shape...");
        groupItem.addActionListener(e -> showGroupDialog());
        ungroupItem.addActionListener(e -> showUngroupDialog());
        groupMenu.add(groupItem);
        groupMenu.add(ungroupItem);

        JMenu viewMenu = new JMenu("View");
        String[] viewItems = {
                "Zoom In", "Zoom Out", "Reset View", "List All Shapes", "Help"
        };
        for (String item : viewItems) {
            JMenuItem menuItem = new JMenuItem(item);
            menuItem.addActionListener(new ViewMenuListener(item));
            viewMenu.add(menuItem);
        }

        JMenu queryMenu = new JMenu("Query");
        String[] queryItems = {
                "Bounding Box...", "Shape at Point...", "Check Intersection..."
        };
        for (String item : queryItems) {
            JMenuItem menuItem = new JMenuItem(item);
            menuItem.addActionListener(new QueryMenuListener(item));
            queryMenu.add(menuItem);
        }

        menuBar.add(fileMenu);
        menuBar.add(createMenu);
        menuBar.add(editMenu);
        menuBar.add(groupMenu);
        menuBar.add(viewMenu);
        menuBar.add(queryMenu);

        setJMenuBar(menuBar);
    }

    private JPanel createControlPanel() {
        JPanel controlPanel = new JPanel(new BorderLayout());

        JPanel commandPanel = new JPanel(new BorderLayout());
        commandPanel.setBorder(BorderFactory.createTitledBorder("Command Input"));

        commandField = new JTextField();
        JButton executeButton = new JButton("Execute");

        commandPanel.add(commandField, BorderLayout.CENTER);
        commandPanel.add(executeButton, BorderLayout.EAST);

        outputArea = new JTextArea();
        outputArea.setEditable(false);
        outputArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane outputScrollPane = new JScrollPane(outputArea);
        outputScrollPane.setBorder(BorderFactory.createTitledBorder("Output"));
        outputScrollPane.setPreferredSize(new Dimension(400, 200));

        JPanel quickCommandPanel = createQuickCommandPanel();

        controlPanel.add(commandPanel, BorderLayout.NORTH);
        controlPanel.add(quickCommandPanel, BorderLayout.CENTER);
        controlPanel.add(outputScrollPane, BorderLayout.SOUTH);

        executeButton.addActionListener(e -> {
            System.out.println("Execute button clicked");
            executeCommand();
        });
        commandField.addActionListener(e -> {
            System.out.println("Enter key pressed in command field");
            executeCommand();
        });

        return controlPanel;
    }

    private JPanel createQuickCommandPanel() {
        JPanel quickPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        quickPanel.setBorder(BorderFactory.createTitledBorder("Quick Actions"));

        String[] shapeButtons = {
                "📐 Rectangle", "📏 Line", "⭕ Circle", "🔲 Square",
                "👥 Group", "🔄 Move", "🗑️ Delete", "📋 List All",
                "↶ Undo", "↷ Redo", "❓ Help", "🔧 Test"
        };

        for (String label : shapeButtons) {
            JButton button = new JButton(label);
            button.addActionListener(new QuickButtonListener(label));
            quickPanel.add(button);
        }

        return quickPanel;
    }

    private void executeCommand() {
        String command = commandField.getText().trim();
        System.out.println("GUI: Executing command: " + command);

        if (!command.isEmpty()) {
            outputArea.append("> " + command + "\n");

            try {
                boolean continueRunning = commandProcessor.processCommand(command);

                if (command.equals("quit")) {
                    outputArea.append("Exiting Clevis...\n");
                    dispose();
                    return;
                }

                String output = getCommandOutput(command);
                outputArea.append(output + "\n");

                outputArea.append("\n");
                outputArea.setCaretPosition(outputArea.getDocument().getLength());
                commandField.setText("");

                drawingPanel.repaint();
                System.out.println("GUI: Command processed, repainting canvas");

            } catch (Exception e) {

                outputArea.append("Error: " + e.getMessage() + "\n");
                outputArea.append("Please check your command format and try again.\n\n");
                outputArea.setCaretPosition(outputArea.getDocument().getLength());
                System.out.println("GUI: Command execution error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private String getCommandOutput(String command) {
        if (command.startsWith("rectangle") || command.startsWith("circle") ||
                command.startsWith("line") || command.startsWith("square")) {
            return "✓ Shape creation command processed - check canvas for results";
        } else if (command.startsWith("move")) {
            return "✓ Move command processed";
        } else if (command.startsWith("delete")) {
            return "✓ Delete command processed";
        } else if (command.equals("undo")) {
            return "✓ Undo command processed";
        } else if (command.equals("redo")) {
            return "✓ Redo command processed";
        } else if (command.equals("listAll")) {
            return "✓ List all command processed";
        } else if (command.startsWith("group")) {
            return "✓ Group command processed";
        } else if (command.startsWith("ungroup")) {
            return "✓ Ungroup command processed";
        } else if (command.startsWith("boundingbox")) {
            return "✓ Bounding box query processed";
        } else if (command.startsWith("shapeAt")) {
            return "✓ Shape at point query processed";
        } else if (command.startsWith("intersect")) {
            return "✓ Intersection check processed";
        } else if (command.startsWith("list ")) {
            return "✓ List shape query processed";
        }
        return "Command executed: " + command;
    }

    private class CreateMenuListener implements ActionListener {
        private String itemName;

        public CreateMenuListener(String itemName) {
            this.itemName = itemName;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            System.out.println("Menu item clicked: " + itemName);
            switch (itemName) {
                case "Rectangle...":
                    showInputDialog("Create Rectangle", "Enter: name x y width height\nExample: rect1 100 100 50 30", "rectangle");
                    break;
                case "Line...":
                    showInputDialog("Create Line", "Enter: name x1 y1 x2 y2\n(x1,y1=start point, x2,y2=end point)\nExample: line1 50 50 150 150", "line");
                    break;
                case "Circle...":
                    showInputDialog("Create Circle", "Enter: name x y radius\nExample: circle1 100 100 25", "circle");
                    break;
                case "Square...":
                    showInputDialog("Create Square", "Enter: name x y sideLength\nExample: square1 80 80 40", "square");
                    break;
            }
        }
    }

    private class EditMenuListener implements ActionListener {
        private String itemName;

        public EditMenuListener(String itemName) {
            this.itemName = itemName;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            System.out.println("Menu item clicked: " + itemName);
            switch (itemName) {
                case "Move...":
                    showInputDialog("Move Shape", "Enter: shapeName dx dy\nExample: rect1 10 5", "move");
                    break;
                case "Delete...":
                    showInputDialog("Delete Shape", "Enter: shapeName\nExample: rect1", "delete");
                    break;
                case "Undo":
                    executeCommand("undo");
                    break;
                case "Redo":
                    executeCommand("redo");
                    break;
            }
        }
    }

    private class ViewMenuListener implements ActionListener {
        private String itemName;

        public ViewMenuListener(String itemName) {
            this.itemName = itemName;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            System.out.println("Menu item clicked: " + itemName);
            switch (itemName) {
                case "Zoom In":
                    scale *= 1.2;
                    drawingPanel.repaint();
                    outputArea.append("Zoomed in to: " + String.format("%.2f", scale) + "\n");
                    break;
                case "Zoom Out":
                    scale /= 1.2;
                    drawingPanel.repaint();
                    outputArea.append("Zoomed out to: " + String.format("%.2f", scale) + "\n");
                    break;
                case "Reset View":
                    scale = 1.0;
                    offsetX = 0;
                    offsetY = 0;
                    drawingPanel.repaint();
                    outputArea.append("View reset\n");
                    break;
                case "List All Shapes":
                    executeCommand("listAll");
                    break;
                case "Help":
                    showHelpDialog();
                    break;
            }
        }
    }

    private class QueryMenuListener implements ActionListener {
        private String itemName;

        public QueryMenuListener(String itemName) {
            this.itemName = itemName;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            System.out.println("Menu item clicked: " + itemName);
            switch (itemName) {
                case "Bounding Box...":
                    showInputDialog("Bounding Box", "Enter: shapeName\nExample: circle1", "boundingbox");
                    break;
                case "Shape at Point...":
                    showInputDialog("Shape at Point", "Enter: x y\nExample: 120 120", "shapeAt");
                    break;
                case "Check Intersection...":
                    showInputDialog("Check Intersection", "Enter: shape1 shape2\nExample: rect1 circle1", "intersect");
                    break;
            }
        }
    }

    private class QuickButtonListener implements ActionListener {
        private String buttonLabel;

        public QuickButtonListener(String buttonLabel) {
            this.buttonLabel = buttonLabel;
        }

        @Override
        public void actionPerformed(ActionEvent e) {
            System.out.println("Quick button clicked: " + buttonLabel);
            switch (buttonLabel) {
                case "📐 Rectangle":
                    showInputDialog("Create Rectangle", "Enter: name x y width height\nExample: rect1 100 100 50 30", "rectangle");
                    break;
                case "📏 Line":
                    showInputDialog("Create Line", "Enter: name x1 y1 x2 y2\n(x1,y1=start point, x2,y2=end point)\nExample: line1 50 50 150 150", "line");
                    break;
                case "⭕ Circle":
                    showInputDialog("Create Circle", "Enter: name x y radius\nExample: circle1 100 100 25", "circle");
                    break;
                case "🔲 Square":
                    showInputDialog("Create Square", "Enter: name x y sideLength\nExample: square1 80 80 40", "square");
                    break;
                case "👥 Group":
                    showGroupDialog();
                    break;
                case "🔄 Move":
                    showInputDialog("Move Shape", "Enter: shapeName dx dy\nExample: rect1 10 5", "move");
                    break;
                case "🗑️ Delete":
                    showInputDialog("Delete Shape", "Enter: shapeName\nExample: rect1", "delete");
                    break;
                case "📋 List All":
                    executeCommand("listAll");
                    break;
                case "↶ Undo":
                    executeCommand("undo");
                    break;
                case "↷ Redo":
                    executeCommand("redo");
                    break;
                case "❓ Help":
                    showHelpDialog();
                    break;
                case "🔧 Test":
                    outputArea.append("TEST: Quick button working!\n");
                    outputArea.append("Shapes in manager: " + shapeManager.getAllShapes().size() + "\n");
                    drawingPanel.repaint();
                    break;
            }
        }
    }

    private void showInputDialog(String title, String message, String commandPrefix) {
        String input = JOptionPane.showInputDialog(this, message, title, JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            executeCommand(commandPrefix + " " + input.trim());
        }
    }

    private void showGroupDialog() {
        String input = JOptionPane.showInputDialog(this,
                "Enter group name and shape names:\nFormat: groupName shape1 shape2 ...\nExample: myGroup rect1 circle1 line1",
                "Group Shapes", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            executeCommand("group " + input.trim());
        }
    }

    private void showUngroupDialog() {
        String input = JOptionPane.showInputDialog(this,
                "Enter group name to ungroup:\nExample: myGroup",
                "Ungroup Shape", JOptionPane.QUESTION_MESSAGE);
        if (input != null && !input.trim().isEmpty()) {
            executeCommand("ungroup " + input.trim());
        }
    }

    private void showHelpDialog() {
        String helpText = """
            📋 Clevis GUI Help
            
            🎯 How to Use:
            • Use menus at the top for all operations
            • Click quick action buttons for common tasks
            • Type commands directly in the input field
            • Drag the canvas to pan, use zoom buttons to zoom
            
            📐 Create Shapes:
            Rectangle: name x y width height
            Line: name x1 y1 x2 y2 (x1,y1=start, x2,y2=end)
            Circle: name x y radius
            Square: name x y sideLength
            
            🔄 Transform:
            Move: shapeName dx dy
            Delete: shapeName
            Undo/Redo: Use buttons or menus
            
            👥 Grouping:
            Group: groupName shape1 shape2 ...
            Ungroup: groupName
            
            🔍 Query:
            Bounding Box: shapeName
            Shape at Point: x y
            Intersection: shape1 shape2
            
            📋 List:
            List: shapeName
            List All: (no parameters)
            """;
        JOptionPane.showMessageDialog(this, helpText, "Help - Clevis GUI", JOptionPane.INFORMATION_MESSAGE);
    }

    private void executeCommand(String command) {
        commandField.setText(command);
        executeCommand();
    }

    private void setupMouseEvents() {
        drawingPanel.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                lastPoint = e.getPoint();
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                if (lastPoint != null && e.getPoint().equals(lastPoint)) {
                    double x = (e.getX() - offsetX) / scale;
                    double y = (e.getY() - offsetY) / scale;
                    Shape shape = shapeManager.shapeAt(x, y);
                    if (shape != null) {
                        outputArea.append("Selected: " + shape.getInfo() + "\n");
                        outputArea.setCaretPosition(outputArea.getDocument().getLength());
                    }
                }
                lastPoint = null;
            }
        });

        drawingPanel.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (lastPoint != null) {
                    int dx = e.getX() - lastPoint.x;
                    int dy = e.getY() - lastPoint.y;
                    offsetX += dx;
                    offsetY += dy;
                    lastPoint = e.getPoint();
                    drawingPanel.repaint();
                }
            }
        });

        drawingPanel.addMouseWheelListener(e -> {
            int rotation = e.getWheelRotation();
            if (rotation < 0) {
                scale *= 1.1;
            } else {
                scale /= 1.1;
            }
            drawingPanel.repaint();
        });
    }

    private class DrawingPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;

            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            g2d.translate(offsetX, offsetY);
            g2d.scale(scale, scale);

            drawGrid(g2d);
            drawRealShapes(g2d);
            drawInfo(g2d);
        }

        private void drawGrid(Graphics2D g2d) {
            g2d.setColor(Color.LIGHT_GRAY);
            int gridSize = 50;

            for (int x = -1000; x <= 1000; x += gridSize) {
                g2d.drawLine(x, -1000, x, 1000);
            }
            for (int y = -1000; y <= 1000; y += gridSize) {
                g2d.drawLine(-1000, y, 1000, y);
            }

            g2d.setColor(Color.BLACK);
            g2d.drawLine(-1000, 0, 1000, 0);
            g2d.drawLine(0, -1000, 0, 1000);
        }

        private void drawRealShapes(Graphics2D g2d) {
            List<Shape> shapes = shapeManager.getAllShapes();
            System.out.println("Drawing " + shapes.size() + " shapes");

            for (int i = 0; i < shapes.size(); i++) {
                Shape shape = shapes.get(i);
                drawRealShape(g2d, shape, i);
            }
        }

        private void drawRealShape(Graphics2D g2d, Shape shape, int index) {
            Color[] colors = {Color.RED, Color.BLUE, Color.GREEN, Color.ORANGE,
                    Color.MAGENTA, Color.CYAN, Color.PINK, Color.YELLOW};
            g2d.setColor(colors[index % colors.length]);
            g2d.setStroke(new BasicStroke(2));

            if (shape instanceof Rectangle) {
                Rectangle rect = (Rectangle) shape;
                g2d.drawRect((int)rect.getX(), (int)rect.getY(),
                        (int)rect.getWidth(), (int)rect.getHeight());
                System.out.println("Drawing rectangle: " + rect.getName() + " at " + rect.getX() + "," + rect.getY());

            } else if (shape instanceof Circle) {
                Circle circle = (Circle) shape;
                int radius = (int)circle.getRadius();
                int x = (int)(circle.getCenterX() - radius);
                int y = (int)(circle.getCenterY() - radius);
                g2d.drawOval(x, y, radius * 2, radius * 2);
                System.out.println("Drawing circle: " + circle.getName());

            } else if (shape instanceof Line) {
                Line line = (Line) shape;
                g2d.drawLine((int)line.getX1(), (int)line.getY1(),
                        (int)line.getX2(), (int)line.getY2());
                System.out.println("Drawing line: " + line.getName());

            } else if (shape instanceof Square) {
                Square square = (Square) shape;
                g2d.drawRect((int)square.getX(), (int)square.getY(),
                        (int)square.getSideLength(), (int)square.getSideLength());
                System.out.println("Drawing square: " + square.getName());

            } else if (shape instanceof GroupShape) {
                double[] bbox = shape.getBoundingBox();
                g2d.setColor(Color.GRAY);
                g2d.setStroke(new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                        0, new float[]{5}, 0));
                g2d.drawRect((int)bbox[0], (int)bbox[1], (int)bbox[2], (int)bbox[3]);
                g2d.setStroke(new BasicStroke(2));
                System.out.println("Drawing group: " + shape.getName());
            } else {
                double[] bbox = shape.getBoundingBox();
                g2d.drawRect((int)bbox[0], (int)bbox[1], (int)bbox[2], (int)bbox[3]);
                System.out.println("Drawing unknown shape: " + shape.getName());
            }

            g2d.setColor(Color.BLACK);
            double[] bbox = shape.getBoundingBox();
            g2d.drawString(shape.getName(), (int)bbox[0], (int)bbox[1] - 5);
        }

        private void drawInfo(Graphics2D g2d) {
            g2d.setColor(Color.BLACK);
            g2d.drawString(String.format("Scale: %.2f | Offset: (%.1f, %.1f) | Shapes: %d",
                    scale, offsetX, offsetY, shapeManager.getAllShapes().size()), 10, 20);
        }

        @Override
        public Dimension getPreferredSize() {
            return new Dimension(2000, 2000);
        }
    }
}