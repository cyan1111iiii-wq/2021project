package hk.edu.polyu.comp.comp2021.clevis.model;

import java.util.LinkedHashMap;
import java.util.Map;

public class Clevis {

    private Map<String, Shape> shapes;

    public Clevis(){
        shapes = new LinkedHashMap<>();
    }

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

    public void listAllShapes() {
        for (Shape shape : shapes.values()) {
            System.out.println(shape.getInfo());
        }
    }

}
