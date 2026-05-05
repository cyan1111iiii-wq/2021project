package hk.edu.polyu.comp.comp2021.clevis.model;

import java.util.ArrayList;
import java.util.List;

public class GroupShape extends Shape {
    private List<Shape> components;

    public GroupShape(String name, List<Shape> components) {
        super(name);
        this.components = new ArrayList<>(components);
    }

    public List<Shape> getComponents() {
        return components;
    }

    @Override
    public double[] getBoundingBox() {
        if (components.isEmpty()) {
            return new double[]{0, 0, 0, 0};
        }
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE, maxY = Double.MIN_VALUE;
        for (Shape s : components) {
            double[] bb = s.getBoundingBox();
            minX = Math.min(minX, bb[0]);
            minY = Math.min(minY, bb[1]);
            maxX = Math.max(maxX, bb[0] + bb[2]);
            maxY = Math.max(maxY, bb[1] + bb[3]);
        }
        return new double[]{minX, minY, maxX - minX, maxY - minY};
    }

    @Override
    public void move(double dx, double dy) {
        for (Shape s : components) {
            s.move(dx, dy);
        }
    }

    @Override
    public boolean coversPoint(double x, double y) {
        for (Shape s : components) {
            if (s.coversPoint(x, y)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public String getInfo() {
        StringBuilder sb = new StringBuilder();
        sb.append("Group ").append(name).append(": contains [");
        for (Shape s : components) {
            sb.append(s.getName()).append(", ");
        }
        if (!components.isEmpty()) {
            sb.setLength(sb.length() - 2);
        }
        sb.append("]");
        return sb.toString();
    }

    @Override
    public boolean intersects(Shape other) {
        for (Shape component : components) {
            if (component.intersects(other)) {
                return true;
            }
        }
        return false;
    }
}
