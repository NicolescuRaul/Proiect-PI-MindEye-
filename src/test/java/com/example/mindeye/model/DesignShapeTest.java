package com.example.mindeye.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste pentru {@link DesignShape}: creare, mutare, culoare si selectie cu zona.
 */
class DesignShapeTest {

    @Test
    void constructorSavesAllValues() {
        DesignShape s = new DesignShape(ShapeType.RECTANGLE, 10, 20, 120, 80, "#6495ed");

        assertEquals(ShapeType.RECTANGLE, s.getType());
        assertEquals(10, s.getX());
        assertEquals(20, s.getY());
        assertEquals(120, s.getWidth());
        assertEquals(80, s.getHeight());
        assertEquals("#6495ED", s.getColorHex()); // literele sunt aduse la majuscule
    }

    @Test
    void constructorRejectsNonPositiveSize() {
        assertThrows(IllegalArgumentException.class,
                () -> new DesignShape(ShapeType.CIRCLE, 0, 0, 0, 50, "#000000"));
        assertThrows(IllegalArgumentException.class,
                () -> new DesignShape(ShapeType.CIRCLE, 0, 0, 50, -1, "#000000"));
    }

    @Test
    void constructorRejectsMissingType() {
        assertThrows(IllegalArgumentException.class,
                () -> new DesignShape(null, 0, 0, 10, 10, "#000000"));
    }

    @Test
    void moveByChangesPosition() {
        DesignShape s = new DesignShape(ShapeType.CIRCLE, 100, 100, 50, 50, "#000000");

        s.moveBy(30, -20);

        assertEquals(130, s.getX());
        assertEquals(80, s.getY());
    }

    @Test
    void setColorAcceptsValidHex() {
        DesignShape s = new DesignShape(ShapeType.RECTANGLE, 0, 0, 10, 10, "#000000");

        s.setColor("#ff8800");

        assertEquals("#FF8800", s.getColorHex());
    }

    @Test
    void setColorRejectsInvalidText() {
        DesignShape s = new DesignShape(ShapeType.RECTANGLE, 0, 0, 10, 10, "#000000");

        assertThrows(IllegalArgumentException.class, () -> s.setColor("rosu"));
        assertThrows(IllegalArgumentException.class, () -> s.setColor("#12345"));
        assertThrows(IllegalArgumentException.class, () -> s.setColor(null));
        assertEquals("#000000", s.getColorHex()); // culoarea veche ramane neschimbata
    }

    @Test
    void intersectsDetectsOverlap() {
        DesignShape s = new DesignShape(ShapeType.RECTANGLE, 50, 50, 100, 100, "#000000");

        assertTrue(s.intersects(0, 0, 60, 60));      // atinge coltul din stanga sus
        assertTrue(s.intersects(70, 70, 10, 10));    // zona complet in interior
        assertFalse(s.intersects(200, 200, 50, 50)); // zona departe
        assertFalse(s.intersects(0, 0, 50, 50));     // doar se ating marginile, fara suprapunere
    }
}
