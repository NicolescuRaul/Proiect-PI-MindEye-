package com.example.mindeye.model;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/**
 * Un proiect MindEye: lista tuturor formelor de pe suprafata de lucru.
 * <p>
 * Ordinea din lista este ordinea de desenare: formele adaugate mai tarziu
 * apar deasupra celor mai vechi.
 */
public class DesignProject {

    private final List<DesignShape> shapes = new ArrayList<>();

    /** Creeaza un proiect nou, fara nicio forma. */
    public DesignProject() {
    }

    /**
     * Adauga o forma in proiect.
     *
     * @param shape forma de adaugat
     * @throws IllegalArgumentException daca forma este {@code null}
     */
    public void addShape(DesignShape shape) {
        if (shape == null) {
            throw new IllegalArgumentException("Forma nu poate fi null");
        }
        shapes.add(shape);
    }

    /**
     * Sterge din proiect formele date (de exemplu, toate formele selectate).
     *
     * @param toRemove formele de sters
     */
    public void removeShapes(Collection<DesignShape> toRemove) {
        shapes.removeAll(toRemove);
    }

    /**
     * Gaseste formele atinse de o zona dreptunghiulara (selectia multipla).
     *
     * @param x      x-ul coltului din stanga sus al zonei
     * @param y      y-ul coltului din stanga sus al zonei
     * @param width  latimea zonei
     * @param height inaltimea zonei
     * @return formele care se suprapun cu zona, in ordinea din proiect
     */
    public List<DesignShape> shapesInArea(double x, double y, double width, double height) {
        List<DesignShape> result = new ArrayList<>();
        for (DesignShape s : shapes) {
            if (s.intersects(x, y, width, height)) {
                result.add(s);
            }
        }
        return result;
    }

    /** Sterge toate formele (proiect nou, gol). */
    public void clear() {
        shapes.clear();
    }

    /**
     * Intoarce formele proiectului. Lista nu poate fi modificata direct;
     * pentru modificari se folosesc {@link #addShape} si {@link #removeShapes}.
     *
     * @return lista formelor, doar pentru citire
     */
    public List<DesignShape> getShapes() {
        return Collections.unmodifiableList(shapes);
    }
}
