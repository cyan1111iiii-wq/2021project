package hk.edu.polyu.comp.comp2021.clevis.model;

public class Square extends Rectangle {

    public Square(String name, double x, double y, double sideLength) {
        super(name, x, y, sideLength, sideLength);
    }

    @Override
    public String getInfo() {
        return String.format("Square \"%s\": top-left=(%.2f, %.2f), side=%.2f", getName(), getX(), getY(), getWidth());
    }

    public double getSideLength() {
        return getWidth();
    }

    @Override
    public String toString() {
        return getInfo();
    }

    public double getArea() {
        double side = getWidth();
        return side * side;
    }

    public Rectangle toRectangle() {
        return this;
    }

    public double getPerimeter() {
        return 4 * getWidth();
    }

    public double getX() {
        return super.getX();
    }

    public double getY() {
        return super.getY();
    }
}