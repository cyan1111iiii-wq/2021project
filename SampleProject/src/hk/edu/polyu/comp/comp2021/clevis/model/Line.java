package hk.edu.polyu.comp.comp2021.clevis.model;

public class Line extends Shape {
    private double x1, y1, x2, y2;

    public Line(String name, double x1, double y1, double x2, double y2) {
        super(name);
        this.x1 = x1;
        this.y1 = y1;
        this.x2 = x2;
        this.y2 = y2;
    }

    @Override
    public double[] getBoundingBox() {
        double minX = Math.min(x1, x2);
        double minY = Math.min(y1, y2);
        double width = Math.abs(x2 - x1);
        double height = Math.abs(y2 - y1);
        return new double[]{minX, minY, width, height};
    }

    @Override
    public void move(double dx, double dy) {
        x1 += dx;
        y1 += dy;
        x2 += dx;
        y2 += dy;
    }

    @Override
    public boolean coversPoint(double px, double py) {
        // Calculate distance from point to line segment
        double lineLength = Math.sqrt(Math.pow(x2 - x1, 2) + Math.pow(y2 - y1, 2));
        if (lineLength == 0) {
            return Math.sqrt(Math.pow(px - x1, 2) + Math.pow(py - y1, 2)) < 0.05;
        }

        double t = ((px - x1) * (x2 - x1) + (py - y1) * (y2 - y1)) / (lineLength * lineLength);
        t = Math.max(0, Math.min(1, t));

        double projX = x1 + t * (x2 - x1);
        double projY = y1 + t * (y2 - y1);

        double distance = Math.sqrt(Math.pow(px - projX, 2) + Math.pow(py - projY, 2));
        return distance < 0.05;
    }

    @Override
    public boolean intersects(Shape other) {
        if (other instanceof Rectangle) {
            return ((Rectangle) other).intersectsLine(x1, y1, x2, y2);
        }
        // For other shape types, use bounding box intersection as fallback
        return super.intersects(other);
    }

    @Override
    public String getInfo() {
        return String.format("Line %s: start = (%.2f, %.2f), end = (%.2f, %.2f)",
                getName(), x1, y1, x2, y2);
    }

    public double getX1() { return x1; }
    public double getY1() { return y1; }
    public double getX2() { return x2; }
    public double getY2() { return y2; }
}