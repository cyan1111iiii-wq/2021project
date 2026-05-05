package hk.edu.polyu.comp.comp2021.clevis.model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class ShapeManager {
    private LinkedHashMap<String, Shape> shapes = new LinkedHashMap<>();

    public boolean addShape(Shape shape) {
        if (shapes.containsKey(shape.getName())) {
            return false;
        }
        shapes.put(shape.getName(), shape);
        return true;
    }

    public Shape getShape(String name) {
        return shapes.get(name);
    }

    public boolean deleteShape(String name) {
        Shape shape = shapes.get(name);
        if (shape == null) return false;

        if (shape instanceof GroupShape) {
            GroupShape group = (GroupShape) shape;
            for (Shape s : group.getComponents()) {
                deleteShape(s.getName());
            }
        }
        shapes.remove(name);
        return true;
    }

    public boolean groupShapes(String groupName, List<String> memberNames) {
        if (shapes.containsKey(groupName)) return false;
        List<Shape> members = new ArrayList<>();
        for (String n : memberNames) {
            Shape s = shapes.get(n);
            if (s == null) return false;
            members.add(s);
        }
        GroupShape group = new GroupShape(groupName, members);
        for (String n : memberNames) {
            shapes.remove(n);
        }
        shapes.put(groupName, group);
        return true;
    }

    public boolean ungroupShape(String groupName) {
        Shape shape = shapes.get(groupName);
        if (!(shape instanceof GroupShape)) return false;
        GroupShape group = (GroupShape) shape;
        shapes.remove(groupName);
        for (Shape s : group.getComponents()) {
            shapes.put(s.getName(), s);
        }
        return true;
    }

    public List<Shape> getAllShapes() {
        return new ArrayList<>(shapes.values());
    }

    public Shape shapeAt(double x, double y) {
        List<Shape> all = getAllShapes();
        for (int i = all.size() - 1; i >= 0; i--) {
            if (all.get(i).coversPoint(x, y)) {
                return all.get(i);
            }
        }
        return null;
    }

    public void restoreState(List<Shape> shapesList) {
        shapes.clear();
        for (Shape shape : shapesList) {
            shapes.put(shape.getName(), shape);
        }
    }

    public List<Shape> getAllShapesCopy() {
        return new ArrayList<>(shapes.values());
    }

    public void clear() {
        shapes.clear();
    }
}