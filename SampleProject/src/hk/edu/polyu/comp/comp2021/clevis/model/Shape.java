package hk.edu.polyu.comp.comp2021.clevis.model;

public abstract class Shape {
    protected String name;

    public Shape(String name) {
        this.name = name;
    }

    public abstract double[] getBoundingBox();

    public abstract void move(double dx, double dy);

    public abstract boolean coversPoint(double x, double y);

    public boolean intersects(Shape other) {
        double[] bb1 = this.getBoundingBox();
        double[] bb2 = other.getBoundingBox();
        return !(bb1[0] + bb1[2] <= bb2[0] || bb2[0] + bb2[2] <= bb1[0] || bb1[1] + bb1[3] <= bb2[1] || bb2[1] + bb2[3] <= bb1[1]);
    }

    public abstract String getInfo();

    public String getName() {
        return name;
    }
}
