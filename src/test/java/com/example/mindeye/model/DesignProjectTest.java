package com.example.mindeye.model;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste pentru {@link DesignProject}: adaugare, stergere, selectie multipla.
 */
class DesignProjectTest {

    private DesignShape rect(double x, double y) {
        return new DesignShape(ShapeType.RECTANGLE, x, y, 50, 50, "#000000");
    }

    @Test
    void newProjectIsEmpty() {
        assertTrue(new DesignProject().getShapes().isEmpty());
    }

    @Test
    void addShapeKeepsOrder() {
        DesignProject p = new DesignProject();
        DesignShape a = rect(0, 0);
        DesignShape b = rect(100, 100);

        p.addShape(a);
        p.addShape(b);

        assertEquals(List.of(a, b), p.getShapes());
    }

    @Test
    void addShapeRejectsNull() {
        assertThrows(IllegalArgumentException.class, () -> new DesignProject().addShape(null));
    }

    @Test
    void removeShapesDeletesOnlyGivenShapes() {
        DesignProject p = new DesignProject();
        DesignShape a = rect(0, 0);
        DesignShape b = rect(100, 100);
        DesignShape c = rect(200, 200);
        p.addShape(a);
        p.addShape(b);
        p.addShape(c);

        p.removeShapes(List.of(a, c));

        assertEquals(List.of(b), p.getShapes());
    }

    @Test
    void shapesInAreaReturnsOnlyTouchedShapes() {
        DesignProject p = new DesignProject();
        DesignShape a = rect(0, 0);
        DesignShape b = rect(100, 100);
        DesignShape c = rect(400, 400);
        p.addShape(a);
        p.addShape(b);
        p.addShape(c);

        List<DesignShape> found = p.shapesInArea(10, 10, 120, 120);

        assertEquals(List.of(a, b), found);
    }

    @Test
    void clearRemovesEverything() {
        DesignProject p = new DesignProject();
        p.addShape(rect(0, 0));

        p.clear();

        assertTrue(p.getShapes().isEmpty());
    }

    @Test
    void getShapesCannotBeModifiedFromOutside() {
        DesignProject p = new DesignProject();

        assertThrows(UnsupportedOperationException.class, () -> p.getShapes().add(rect(0, 0)));
    }
}
