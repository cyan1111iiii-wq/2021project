package hk.edu.polyu.comp.comp2021.clevis.model;

import java.util.Random;

public class Circle extends Shape {
    private double radius;
    private double centerX;
    private double centerY;

    public Circle(String name, double centerX, double centerY, double radius) {
        super(name);
        this.centerX = centerX;
        this.centerY = centerY;
        this.radius = radius;
    }

    @Override
    public double[] getBoundingBox() {
        double minX = centerX - radius;
        double minY = centerY - radius;
        double width = 2 * radius;
        double height = 2 * radius;
        return new double[]{minX, minY, width, height};
    }

    @Override
    public void move(double dx, double dy) {
        centerX += dx;
        centerY += dy;
    }

    @Override
    public boolean coversPoint(double px, double py) {
        double distance = Math.sqrt(Math.pow(px - centerX, 2) + Math.pow(py - centerY, 2));
        return distance <= radius + 0.0001;
    }

    @Override
    public boolean intersects(Shape other) {
        if (this == other) return false;

        double[] otherBox = other.getBoundingBox();
        double otherX = otherBox[0];
        double otherY = otherBox[1];
        double otherWidth = otherBox[2];
        double otherHeight = otherBox[3];

        double thisLeft = centerX - radius;
        double thisTop = centerY - radius;
        double thisRight = centerX + radius;
        double thisBottom = centerY + radius;

        double otherLeft = otherX;
        double otherTop = otherY;
        double otherRight = otherX + otherWidth;
        double otherBottom = otherY + otherHeight;

        if (thisRight < otherLeft || thisLeft > otherRight || thisBottom < otherTop || thisTop > otherBottom) {
            return false;
        }
        return true;
    }

    @Override
    public String getInfo() {
        return String.format("Circle %s:center = (%.2f, %.2f), radius = %.2f", getName(), centerX, centerY, radius);
    }

    public double getCenterX() {
        return centerX;
    }

    public double getCenterY() {
        return centerY;
    }

    public double getRadius() {
        return radius;
    }
}
