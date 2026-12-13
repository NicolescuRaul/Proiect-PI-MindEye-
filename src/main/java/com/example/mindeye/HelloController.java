package com.example.mindeye;

import com.example.mindeye.model.DesignProject;
import com.example.mindeye.model.DesignShape;
import com.example.mindeye.model.ProjectStorage;
import com.example.mindeye.model.ShapeType;
import javafx.fxml.FXML;
import javafx.geometry.Bounds;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ColorPicker;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.stage.FileChooser;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Controllerul ferestrei principale MindEye.
 * <p>
 * Leaga interfata grafica (butoane, suprafata de lucru, selectorul de culoare)
 * de model ({@link DesignProject}). Modelul este sursa adevarului: orice
 * modificare se face intai in model, apoi se actualizeaza desenul de pe ecran.
 */
public class HelloController {

    @FXML
    private Pane surface;

    @FXML
    private ColorPicker colorPicker;

    /** Datele desenului: toate formele, independent de ecran. */
    private DesignProject project = new DesignProject();

    /** Salveaza si incarca proiecte in fisiere text. */
    private final ProjectStorage storage = new ProjectStorage();

    /** Pentru fiecare forma din model, forma JavaFX care o deseneaza pe ecran. */
    private final Map<DesignShape, Shape> views = new HashMap<>();

    // formele selectate acum (lista goala = nimic selectat)
    private final List<DesignShape> selectedShapes = new ArrayList<>();

    // ultima pozitie a mouse-ului, folosita la mutare
    private double lastX, lastY;

    // punctul de unde a inceput dreptunghiul de selectie
    private double marqueeStartX, marqueeStartY;

    private final Button deleteButton = new Button("✕");
    private final Rectangle selectionFrame = new Rectangle();
    private final Rectangle marquee = new Rectangle();   // dreptunghiul albastru tras cu mouse-ul

    /**
     * Pregateste suprafata de lucru. Este apelata automat de JavaFX
     * dupa incarcarea fisierului FXML.
     */
    @FXML
    public void initialize() {
        colorPicker.setValue(Color.CORNFLOWERBLUE);

        // cadrul punctat din jurul selectiei
        selectionFrame.setFill(null);
        selectionFrame.setStroke(Color.DODGERBLUE);
        selectionFrame.setStrokeWidth(2);
        selectionFrame.getStrokeDashArray().addAll(6.0, 4.0);
        selectionFrame.setMouseTransparent(true);
        selectionFrame.setVisible(false);

        // dreptunghiul de selectie multipla (semi-transparent)
        marquee.setFill(Color.DODGERBLUE.deriveColor(0, 1, 1, 0.15));
        marquee.setStroke(Color.DODGERBLUE);
        marquee.setMouseTransparent(true);
        marquee.setVisible(false);

        // butonul de stergere
        deleteButton.setStyle("-fx-background-color: red; -fx-text-fill: white;");
        deleteButton.setVisible(false);
        deleteButton.setOnAction(e -> delete());

        surface.getChildren().addAll(selectionFrame, marquee, deleteButton);

        // apasare pe fundal: deselectam si incepem dreptunghiul de selectie
        surface.setOnMousePressed(e -> {
            if (e.getTarget() == surface) {
                deselect();
                marqueeStartX = e.getX();
                marqueeStartY = e.getY();
                marquee.setX(marqueeStartX);
                marquee.setY(marqueeStartY);
                marquee.setWidth(0);
                marquee.setHeight(0);
                marquee.toFront();
                marquee.setVisible(true);
            }
        });

        // tragere: dreptunghiul creste dupa mouse (in orice directie)
        surface.setOnMouseDragged(e -> {
            if (marquee.isVisible()) {
                marquee.setX(Math.min(marqueeStartX, e.getX()));
                marquee.setY(Math.min(marqueeStartY, e.getY()));
                marquee.setWidth(Math.abs(e.getX() - marqueeStartX));
                marquee.setHeight(Math.abs(e.getY() - marqueeStartY));
            }
        });

        // eliberare: modelul ne spune ce forme sunt atinse de dreptunghi
        surface.setOnMouseReleased(e -> {
            if (marquee.isVisible()) {
                marquee.setVisible(false);
                selectedShapes.clear();
                selectedShapes.addAll(project.shapesInArea(
                        marquee.getX(), marquee.getY(), marquee.getWidth(), marquee.getHeight()));
                updateSelectionUI();
            }
        });
    }

    /** Adauga un dreptunghi nou, in culoarea aleasa. */
    @FXML
    protected void addRectangle() {
        addShape(new DesignShape(ShapeType.RECTANGLE, 50, 50, 120, 80, toHex(colorPicker.getValue())));
    }

    /** Adauga un cerc nou, in culoarea aleasa. */
    @FXML
    protected void addCircle() {
        addShape(new DesignShape(ShapeType.CIRCLE, 150, 100, 100, 100, toHex(colorPicker.getValue())));
    }

    /** Sterge toate formele selectate. */
    @FXML
    protected void delete() {
        project.removeShapes(selectedShapes);
        for (DesignShape ds : selectedShapes) {
            surface.getChildren().remove(views.remove(ds));
        }
        deselect();
    }

    /** Aplica culoarea din selectorul de culoare pe toate formele selectate. */
    @FXML
    protected void changeColor() {
        for (DesignShape ds : selectedShapes) {
            ds.setColor(toHex(colorPicker.getValue()));
            refreshView(ds);
        }
    }

    /** Porneste un proiect nou, gol. */
    @FXML
    protected void newProject() {
        showProject(new DesignProject());
    }

    /** Salveaza proiectul intr-un fisier text ales de utilizator. */
    @FXML
    protected void saveProject() {
        File file = createFileChooser("Salveaza proiectul").showSaveDialog(surface.getScene().getWindow());
        if (file == null) {
            return; // utilizatorul a apasat Cancel
        }
        try {
            storage.save(project, file.toPath());
        } catch (IOException e) {
            showError("Nu am putut salva proiectul", e);
        }
    }

    /** Deschide un proiect salvat anterior. */
    @FXML
    protected void openProject() {
        File file = createFileChooser("Deschide un proiect").showOpenDialog(surface.getScene().getWindow());
        if (file == null) {
            return;
        }
        try {
            showProject(storage.load(file.toPath()));
        } catch (IOException e) {
            showError("Nu am putut deschide proiectul", e);
        }
    }

    //metode ajutatoare

    /** Adauga forma in model si o deseneaza pe ecran. */
    private void addShape(DesignShape ds) {
        project.addShape(ds);
        Shape view = createView(ds);
        views.put(ds, view);
        surface.getChildren().add(view);
    }

    /** Inlocuieste proiectul curent cu altul si redeseneaza tot. */
    private void showProject(DesignProject newProject) {
        deselect();
        surface.getChildren().removeAll(views.values());
        views.clear();
        project = newProject;
        for (DesignShape ds : project.getShapes()) {
            Shape view = createView(ds);
            views.put(ds, view);
            surface.getChildren().add(view);
        }
    }

    /** Creeaza forma JavaFX potrivita pentru o forma din model. */
    private Shape createView(DesignShape ds) {
        Shape view;
        if (ds.getType() == ShapeType.CIRCLE) {
            view = new Circle();
        } else {
            view = new Rectangle();
        }
        makeInteractive(ds, view);
        views.put(ds, view);
        refreshView(ds);
        return view;
    }

    /** Copiaza pozitia, dimensiunea si culoarea din model pe forma de pe ecran. */
    private void refreshView(DesignShape ds) {
        Shape view = views.get(ds);
        if (view instanceof Circle c) {
            c.setCenterX(ds.getX() + ds.getWidth() / 2);
            c.setCenterY(ds.getY() + ds.getHeight() / 2);
            c.setRadius(ds.getWidth() / 2);
        } else if (view instanceof Rectangle r) {
            r.setX(ds.getX());
            r.setY(ds.getY());
            r.setWidth(ds.getWidth());
            r.setHeight(ds.getHeight());
        }
        view.setFill(Color.web(ds.getColorHex()));
    }

    private void makeInteractive(DesignShape ds, Shape view) {
        view.setOnMousePressed(e -> {
            // daca forma nu e deja in selectie, o selectam doar pe ea;
            // daca e deja selectata, pastram toata selectia ca sa le mutam impreuna
            if (!selectedShapes.contains(ds)) {
                select(ds);
            }
            lastX = e.getSceneX();
            lastY = e.getSceneY();
        });
        view.setOnMouseDragged(e -> {
            double dx = e.getSceneX() - lastX;
            double dy = e.getSceneY() - lastY;
            for (DesignShape selected : selectedShapes) {
                selected.moveBy(dx, dy);
                refreshView(selected);
            }
            lastX = e.getSceneX();
            lastY = e.getSceneY();
            updateSelectionUI();
        });
    }

    private void select(DesignShape ds) {
        selectedShapes.clear();
        selectedShapes.add(ds);
        colorPicker.setValue(Color.web(ds.getColorHex()));
        updateSelectionUI();
    }

    private void deselect() {
        selectedShapes.clear();
        updateSelectionUI();
    }

    // pune cadrul si butonul X in jurul tuturor formelor selectate
    private void updateSelectionUI() {
        if (selectedShapes.isEmpty()) {
            selectionFrame.setVisible(false);
            deleteButton.setVisible(false);
            return;
        }

        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
        double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (DesignShape ds : selectedShapes) {
            Bounds b = views.get(ds).getBoundsInParent();
            minX = Math.min(minX, b.getMinX());
            minY = Math.min(minY, b.getMinY());
            maxX = Math.max(maxX, b.getMaxX());
            maxY = Math.max(maxY, b.getMaxY());
        }

        selectionFrame.setX(minX);
        selectionFrame.setY(minY);
        selectionFrame.setWidth(maxX - minX);
        selectionFrame.setHeight(maxY - minY);
        selectionFrame.toFront();
        selectionFrame.setVisible(true);

        deleteButton.setLayoutX(maxX - 12);
        deleteButton.setLayoutY(minY - 12);
        deleteButton.toFront();
        deleteButton.setVisible(true);
    }

    private FileChooser createFileChooser(String title) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Proiect MindEye (*.txt)", "*.txt"));
        return chooser;
    }

    private void showError(String message, Exception e) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Eroare");
        alert.setHeaderText(message);
        alert.setContentText(e.getMessage());
        alert.showAndWait();
    }

    /** Transforma o culoare JavaFX in text {@code #RRGGBB}. */
    private static String toHex(Color c) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(c.getRed() * 255),
                (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue() * 255));
    }
}
