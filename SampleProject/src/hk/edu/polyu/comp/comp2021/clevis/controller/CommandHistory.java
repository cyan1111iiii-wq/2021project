package hk.edu.polyu.comp.comp2021.clevis.controller;

import hk.edu.polyu.comp.comp2021.clevis.model.Shape;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class CommandHistory {
    private Stack<List<Shape>> undoStack = new Stack<>();
    private Stack<List<Shape>> redoStack = new Stack<>();
    private static final int MAX_HISTORY = 20;

    public CommandHistory() {
        saveInitialState();
    }

    public void saveInitialState() {
        undoStack.clear();
        redoStack.clear();
        undoStack.push(new ArrayList<>());
    }

    public void saveState(List<Shape> shapes, String command) {
        if (!isUndoableCommand(command)) {
            return;
        }

        List<Shape> snapshot = createSnapshot(shapes);

        undoStack.push(snapshot);
        redoStack.clear();


        if (undoStack.size() > MAX_HISTORY) {
            undoStack.remove(0);
        }
    }

    public List<Shape> undo() {

        if (undoStack.size() < 2) {
            return null;
        }


        List<Shape> currentState = undoStack.pop();
        redoStack.push(currentState);


        return undoStack.peek();
    }

    public List<Shape> redo() {
        if (redoStack.isEmpty()) {
            return null;
        }


        List<Shape> nextState = redoStack.pop();
        undoStack.push(nextState);

        return nextState;
    }

    public boolean canUndo() {
        return undoStack.size() > 1;
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public String getUndoInfo() {
        return String.format("Undo: %d available, Redo: %d available",
                Math.max(0, undoStack.size() - 1), redoStack.size());
    }

    public void clear() {
        undoStack.clear();
        redoStack.clear();
        saveInitialState();
    }

    private List<Shape> createSnapshot(List<Shape> shapes) {

        return new ArrayList<>(shapes);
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