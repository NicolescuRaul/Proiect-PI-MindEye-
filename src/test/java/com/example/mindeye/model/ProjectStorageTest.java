package com.example.mindeye.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Teste pentru {@link ProjectStorage}: salvarea si incarcarea proiectelor din fisiere text.
 * <p>
 * {@code @TempDir} creeaza un folder temporar pentru fiecare test si il sterge la final,
 * ca testele sa nu lase fisiere in urma.
 */
class ProjectStorageTest {

    @TempDir
    Path tempDir;

    private final ProjectStorage storage = new ProjectStorage();

    @Test
    void saveThenLoadGivesSameShapes() throws IOException {
        DesignProject original = new DesignProject();
        original.addShape(new DesignShape(ShapeType.RECTANGLE, 50, 50, 120, 80, "#6495ED"));
        original.addShape(new DesignShape(ShapeType.CIRCLE, 150.5, 100, 100, 100, "#8B0000"));
        Path file = tempDir.resolve("proiect.txt");

        storage.save(original, file);
        DesignProject loaded = storage.load(file);

        assertEquals(2, loaded.getShapes().size());
        for (int i = 0; i < 2; i++) {
            DesignShape expected = original.getShapes().get(i);
            DesignShape actual = loaded.getShapes().get(i);
            assertEquals(expected.getType(), actual.getType());
            assertEquals(expected.getX(), actual.getX());
            assertEquals(expected.getY(), actual.getY());
            assertEquals(expected.getWidth(), actual.getWidth());
            assertEquals(expected.getHeight(), actual.getHeight());
            assertEquals(expected.getColorHex(), actual.getColorHex());
        }
    }

    @Test
    void saveWritesHeaderAndOneLinePerShape() throws IOException {
        DesignProject p = new DesignProject();
        p.addShape(new DesignShape(ShapeType.RECTANGLE, 1, 2, 3, 4, "#ABCDEF"));
        Path file = tempDir.resolve("proiect.txt");

        storage.save(p, file);

        assertEquals(List.of("MINDEYE 1", "RECTANGLE;1.0;2.0;3.0;4.0;#ABCDEF"), Files.readAllLines(file));
    }

    @Test
    void emptyProjectCanBeSavedAndLoaded() throws IOException {
        Path file = tempDir.resolve("gol.txt");

        storage.save(new DesignProject(), file);

        assertTrue(storage.load(file).getShapes().isEmpty());
    }

    @Test
    void loadRejectsFileWithoutHeader() throws IOException {
        Path file = tempDir.resolve("altceva.txt");
        Files.writeString(file, "lista de cumparaturi\n");

        assertThrows(IOException.class, () -> storage.load(file));
    }

    @Test
    void loadReportsBadLine() throws IOException {
        Path file = tempDir.resolve("stricat.txt");
        Files.writeString(file, "MINDEYE 1\nRECTANGLE;1;2;3;4;#000000\nTRIANGLE;1;2;3;4;#000000\n");

        IOException e = assertThrows(IOException.class, () -> storage.load(file));
        assertTrue(e.getMessage().contains("Linia 3"));
    }

    @Test
    void loadMissingFileThrows() {
        assertThrows(IOException.class, () -> storage.load(tempDir.resolve("nu-exista.txt")));
    }
}
