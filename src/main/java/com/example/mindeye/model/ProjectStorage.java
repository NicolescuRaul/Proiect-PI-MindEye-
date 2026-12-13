package com.example.mindeye.model;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Salveaza si incarca proiecte MindEye in fisiere text.
 * <p>
 * Formatul fisierului: prima linie este antetul {@value #HEADER}, apoi cate o
 * linie pentru fiecare forma, cu campurile separate prin {@code ;}:
 * <pre>
 * MINDEYE 1
 * RECTANGLE;50.0;50.0;120.0;80.0;#6495ED
 * CIRCLE;150.0;100.0;100.0;100.0;#8B0000
 * </pre>
 * Ordinea campurilor: tip, x, y, latime, inaltime, culoare.
 */
public class ProjectStorage {

    /** Prima linie din orice fisier de proiect MindEye. */
    public static final String HEADER = "MINDEYE 1";

    private static final String SEPARATOR = ";";

    /** Creeaza un obiect care poate salva si incarca proiecte. */
    public ProjectStorage() {
    }

    /**
     * Scrie proiectul intr-un fisier text. Daca fisierul exista, este suprascris.
     *
     * @param project proiectul de salvat
     * @param file    fisierul destinatie
     * @throws IOException daca fisierul nu poate fi scris
     */
    public void save(DesignProject project, Path file) throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (DesignShape s : project.getShapes()) {
            lines.add(String.join(SEPARATOR,
                    s.getType().name(),
                    String.valueOf(s.getX()),
                    String.valueOf(s.getY()),
                    String.valueOf(s.getWidth()),
                    String.valueOf(s.getHeight()),
                    s.getColorHex()));
        }
        Files.write(file, lines, StandardCharsets.UTF_8);
    }

    /**
     * Citeste un proiect dintr-un fisier text salvat cu {@link #save}.
     * Liniile goale sunt ignorate.
     *
     * @param file fisierul de citit
     * @return proiectul citit
     * @throws IOException daca fisierul nu poate fi citit sau nu are formatul corect;
     *                     mesajul spune la ce linie este problema
     */
    public DesignProject load(Path file) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        if (lines.isEmpty() || !lines.get(0).trim().equals(HEADER)) {
            throw new IOException("Fisierul nu este un proiect MindEye");
        }

        DesignProject project = new DesignProject();
        for (int i = 1; i < lines.size(); i++) {
            String line = lines.get(i).trim();
            if (line.isEmpty()) {
                continue;
            }
            try {
                project.addShape(parseShape(line));
            } catch (IllegalArgumentException e) {
                // NumberFormatException este si ea o IllegalArgumentException
                throw new IOException("Linia " + (i + 1) + " este invalida: " + e.getMessage(), e);
            }
        }
        return project;
    }

    private DesignShape parseShape(String line) {
        String[] parts = line.split(SEPARATOR);
        if (parts.length != 6) {
            throw new IllegalArgumentException("trebuie 6 campuri, am gasit " + parts.length);
        }
        return new DesignShape(
                ShapeType.valueOf(parts[0]),
                Double.parseDouble(parts[1]),
                Double.parseDouble(parts[2]),
                Double.parseDouble(parts[3]),
                Double.parseDouble(parts[4]),
                parts[5]);
    }
}
