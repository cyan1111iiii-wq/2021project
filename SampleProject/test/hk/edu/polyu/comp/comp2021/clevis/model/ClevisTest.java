package hk.edu.polyu.comp.comp2021.clevis.model;
import hk.edu.polyu.comp.comp2021.clevis.controller.CommandProcessor;
import hk.edu.polyu.comp.comp2021.clevis.controller.Logger;
import hk.edu.polyu.comp.comp2021.clevis.model.ShapeManager;
import hk.edu.polyu.comp.comp2021.clevis.model.Shape;
import org.junit.Before;
import org.junit.jupiter.api.*;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

public class ClevisTest {

    private ShapeManager shapeManager;
    private CommandProcessor processor;
    private Logger logger;

    @BeforeEach
    public void setUp() throws IOException {
        shapeManager = new ShapeManager();
        logger = new LoggerMock();
        processor = new CommandProcessor(shapeManager, logger);
    }

    @AfterEach
    public void tearDown() {
        logger.close();
    }

    @Test
    public void testRectangleCommand() {
        assertTrue(processor.processCommand("rectangle rect1 0 0 10 5"));
        Shape shape = shapeManager.getShape("rect1");
        assertNotNull(shape);
        assertEquals("Rectangle", shape.getClass().getSimpleName());
    }

    @Test
    public void testLineCommand() {
        assertTrue(processor.processCommand("line line1 0 0 5 5"));
        Shape shape = shapeManager.getShape("line1");
        assertNotNull(shape);
        assertEquals("Line", shape.getClass().getSimpleName());
    }

    @Test
    public void testCircleCommand() {
        assertTrue(processor.processCommand("circle circle1 5 5 3"));
        Shape shape = shapeManager.getShape("circle1");
        assertNotNull(shape);
        assertEquals("Circle", shape.getClass().getSimpleName());
    }

    @Test
    public void testSquareCommand() {
        assertTrue(processor.processCommand("square square1 1 1 4"));
        Shape shape = shapeManager.getShape("square1");
        assertNotNull(shape);
        assertEquals("Square", shape.getClass().getSimpleName());
    }

    @Test
    public void testGroupAndUngroup() {
        processor.processCommand("rectangle r1 0 0 2 2");
        processor.processCommand("circle c1 1 1 1");
        assertTrue(processor.processCommand("group g1 r1 c1"));
        assertNotNull(shapeManager.getShape("g1"));
        assertNull(shapeManager.getShape("r1"));
        assertNull(shapeManager.getShape("c1"));

        assertTrue(processor.processCommand("ungroup g1"));
        assertNull(shapeManager.getShape("g1"));
        assertNotNull(shapeManager.getShape("r1"));
        assertNotNull(shapeManager.getShape("c1"));
    }

    @Test
    public void testDelete() {
        processor.processCommand("circle c2 0 0 1");
        assertNotNull(shapeManager.getShape("c2"));
        assertTrue(processor.processCommand("delete c2"));
        assertNull(shapeManager.getShape("c2"));
    }

    @Test
    public void testMove() {
        processor.processCommand("rectangle r2 0 0 2 2");
        Shape shape = shapeManager.getShape("r2");
        assertNotNull(shape);
        double[] bbBefore = shape.getBoundingBox();
        assertTrue(processor.processCommand("move r2 5 5"));
        double[] bbAfter = shape.getBoundingBox();
        assertEquals(bbBefore[0] + 5, bbAfter[0], 0.001);
        assertEquals(bbBefore[1] + 5, bbAfter[1], 0.001);
    }

    @Test
    public void testBoundingBox() {
        processor.processCommand("rectangle r3 0 0 2 2");
        assertTrue(processor.processCommand("boundingbox r3"));
    }

    @Test
    public void testShapeAt() {
        processor.processCommand("circle c3 5 5 3");
        assertTrue(processor.processCommand("shapeAt 5 5"));
    }

    @Test
    public void testIntersect() {
        processor.processCommand("rectangle r4 0 0 2 2");
        processor.processCommand("rectangle r5 1 1 2 2");
        assertTrue(processor.processCommand("intersect r4 r5"));
    }

    @Test
    public void testListAndListAll() {
        processor.processCommand("rectangle r6 0 0 2 2");
        assertTrue(processor.processCommand("list r6"));
        assertTrue(processor.processCommand("listall"));
    }

    @Test
    public void testQuit() {
        assertFalse(processor.processCommand("quit"));
    }

    private static class LoggerMock extends Logger {
        public LoggerMock() throws IOException {
            super("dummy.html", "dummy.txt");
        }
        @Override
        public void log(String command) {

        }
        @Override
        public void close() {

        }
    }
}
