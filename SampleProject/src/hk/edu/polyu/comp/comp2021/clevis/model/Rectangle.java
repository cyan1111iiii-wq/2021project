package hk.edu.polyu.comp.comp2021.clevis.model;

public class Rectangle extends Shape {

    private double x, y, width, height;

    public Rectangle(String name, double x, double y, double width, double height) {
        super(name);
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Width and height must be positive");
        }
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
    }

    @Override
    public double[] getBoundingBox() {
        return new double[]{x, y, width, height};
    }

    @Override
    public void move(double dx, double dy) {
        this.x += dx;
        this.y += dy;
    }

    @Override
    public boolean coversPoint(double px, double py) {
        double left = x;
        double right = x + width;
        double top = y;
        double bottom = y + height;

        if (px >= left && px <= right && py >= top && py <= y + bottom) {
            double disToLeft = px - left;
            double disToRight = right - px;
            double disToTop = py - top;
            double disToBottom = bottom - py;
            double minDist = Math.min(Math.min(disToLeft, disToRight), Math.min(disToTop, disToBottom));

            return minDist < 0.05;
        }

        double closestX = Math.max(left, Math.min(px, right));
        double closestY = Math.max(top, Math.min(py, bottom));
        double distance = Math.sqrt(Math.pow(px - closestX, 2) + Math.pow(py - closestY, 2));

        return distance < 0.05;
    }

    @Override
    public boolean intersects(Shape other) {
        if (other instanceof Rectangle) {
            Rectangle rect = (Rectangle) other;
            return !(x + width < rect.x || rect.x + rect.width < x || y + height < rect.y || rect.y + rect.height < y);
        } else if (other instanceof Circle) {
            Circle circle = (Circle) other;
            return circle.intersects(this);
        } else if (other instanceof Line) {
            Line line = (Line) other;
            return line.intersects(this);
        } else if (other instanceof Square) {
            Square square = (Square) other;
            return this.intersects(square.toRectangle());
        }
        return false;
    }

    @Override
    public String getInfo() {
        return String.format("Rectangle %s: top-left = (%.2f, %.2f), width = %.2f, height = %.2f", getName(), x, y, width, height);
    }

    public boolean intersectsLine(double x1, double y1, double x2, double y2) {
        // Check if line segment intersects with any of the rectangle's sides
        double left = x;
        double right = x + width;
        double top = y;
        double bottom = y + height;

        // Check if either endpoint is inside the rectangle
        if ((x1 >= left && x1 <= right && y1 >= top && y1 <= bottom) ||
                (x2 >= left && x2 <= right && y2 >= top && y2 <= bottom)) {
            return true;
        }

        return lineIntersectsLine(x1, y1, x2, y2, left, top, left, bottom) ||  // left side
                lineIntersectsLine(x1, y1, x2, y2, right, top, right, bottom) || // right side
                lineIntersectsLine(x1, y1, x2, y2, left, top, right, top) ||    // top side
                lineIntersectsLine(x1, y1, x2, y2, left, bottom, right, bottom); // bottom side
    }

    private boolean lineIntersectsLine(double x1, double y1, double x2, double y2,
                                       double x3, double y3, double x4, double y4) {

        double denom = (y4 - y3) * (x2 - x1) - (x4 - x3) * (y2 - y1);
        if (denom == 0) return false;

        double ua = ((x4 - x3) * (y1 - y3) - (y4 - y3) * (x1 - x3)) / denom;
        double ub = ((x2 - x1) * (y1 - y3) - (y2 - y1) * (x1 - x3)) / denom;

        return ua >= 0 && ua <= 1 && ub >= 0 && ub <= 1;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public double getRight() {
        return x + width;
    }

    public double getBottom() {
        return y + height;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Rectangle rectangle = (Rectangle) obj;
        return Double.compare(rectangle.x, x) == 0 &&
                Double.compare(rectangle.y, y) == 0 &&
                Double.compare(rectangle.width, width) == 0 &&
                Double.compare(rectangle.height, height) == 0 &&
                getName().equals(rectangle.getName());
    }

    @Override
    public int hashCode() {
        int result = 17;
        result = 31 * result + getName().hashCode();
        result = 31 * result + Double.hashCode(x);
        result = 31 * result + Double.hashCode(y);
        result = 31 * result + Double.hashCode(width);
        result = 31 * result + Double.hashCode(height);
        return result;
    }
}



