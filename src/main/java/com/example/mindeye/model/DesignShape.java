package com.example.mindeye.model;

/**
 * O forma de pe suprafata de lucru, descrisa independent de interfata grafica.
 * <p>
 * Pozitia si dimensiunea sunt date de dreptunghiul care incadreaza forma
 * (coltul din stanga sus {@code x, y}, plus {@code width} si {@code height}).
 * Pentru un cerc, acest dreptunghi este un patrat, iar raza este {@code width / 2}.
 * Culoarea este pastrata ca text hexazecimal, de exemplu {@code "#6495ED"}.
 */
public class DesignShape {

    private final ShapeType type;
    private double x;
    private double y;
    private final double width;
    private final double height;
    private String colorHex;

    /**
     * Creeaza o forma noua.
     *
     * @param type     tipul formei (dreptunghi sau cerc)
     * @param x        coordonata x a coltului din stanga sus
     * @param y        coordonata y a coltului din stanga sus
     * @param width    latimea, strict pozitiva
     * @param height   inaltimea, strict pozitiva
     * @param colorHex culoarea in format {@code #RRGGBB}
     * @throws IllegalArgumentException daca tipul lipseste, dimensiunile nu sunt
     *                                  pozitive sau culoarea nu e valida
     */
    public DesignShape(ShapeType type, double x, double y, double width, double height, String colorHex) {
        if (type == null) {
            throw new IllegalArgumentException("Tipul formei lipseste");
        }
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Latimea si inaltimea trebuie sa fie pozitive");
        }
        this.type = type;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.colorHex = normalizeColor(colorHex);
    }

    /**
     * Muta forma cu o anumita distanta.
     *
     * @param dx cu cat se muta pe orizontala (negativ = spre stanga)
     * @param dy cu cat se muta pe verticala (negativ = in sus)
     */
    public void moveBy(double dx, double dy) {
        x += dx;
        y += dy;
    }

    /**
     * Schimba culoarea formei.
     *
     * @param colorHex culoarea noua in format {@code #RRGGBB}, de exemplu {@code "#FF0000"}
     * @throws IllegalArgumentException daca textul nu este o culoare hex valida
     */
    public void setColor(String colorHex) {
        this.colorHex = normalizeColor(colorHex);
    }

    /** Verifica formatul {@code #RRGGBB} si intoarce culoarea cu litere mari. */
    private static String normalizeColor(String colorHex) {
        if (colorHex == null || !colorHex.matches("#[0-9A-Fa-f]{6}")) {
            throw new IllegalArgumentException("Culoare invalida: " + colorHex);
        }
        return colorHex.toUpperCase();
    }

    /**
     * Verifica daca forma atinge (se suprapune macar partial cu) o zona dreptunghiulara.
     * Folosita la selectia multipla cu mouse-ul.
     *
     * @param areaX      x-ul coltului din stanga sus al zonei
     * @param areaY      y-ul coltului din stanga sus al zonei
     * @param areaWidth  latimea zonei
     * @param areaHeight inaltimea zonei
     * @return {@code true} daca forma si zona se suprapun
     */
    public boolean intersects(double areaX, double areaY, double areaWidth, double areaHeight) {
        return x < areaX + areaWidth
                && x + width > areaX
                && y < areaY + areaHeight
                && y + height > areaY;
    }

    /**
     * Intoarce tipul formei.
     *
     * @return tipul formei
     */
    public ShapeType getType() {
        return type;
    }

    /**
     * Intoarce coordonata x a coltului din stanga sus.
     *
     * @return coordonata x a coltului din stanga sus
     */
    public double getX() {
        return x;
    }

    /**
     * Intoarce coordonata y a coltului din stanga sus.
     *
     * @return coordonata y a coltului din stanga sus
     */
    public double getY() {
        return y;
    }

    /**
     * Intoarce latimea formei.
     *
     * @return latimea formei
     */
    public double getWidth() {
        return width;
    }

    /**
     * Intoarce inaltimea formei.
     *
     * @return inaltimea formei
     */
    public double getHeight() {
        return height;
    }

    /**
     * Intoarce culoarea in format {@code #RRGGBB}, cu litere mari.
     *
     * @return culoarea in format {@code #RRGGBB}, cu litere mari
     */
    public String getColorHex() {
        return colorHex;
    }
}
