package pl.ptasidziennik.ui;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;

import javafx.application.Application;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.css.PseudoClass;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import pl.ptasidziennik.game.BirdSpecies;
import pl.ptasidziennik.game.IdentificationService;
import pl.ptasidziennik.game.ObservationPoint;
import pl.ptasidziennik.game.ParkWalk;
import pl.ptasidziennik.journal.CsvJournal;
import pl.ptasidziennik.journal.Observation;

public final class PtasiDziennikApp extends Application {
    private static final PseudoClass CORRECT = PseudoClass.getPseudoClass("correct");

    private final IdentificationService identification = new IdentificationService();
    private final CsvJournal journal = new CsvJournal(Path.of("data", "obserwacje.csv"));
    private final Set<ObservationPoint> completed = EnumSet.noneOf(ObservationPoint.class);

    private ScrollPane viewport;
    private ParkWalk walk;
    private ParkMapView activeMap;

    @Override
    public void start(Stage stage) {
        viewport = new ScrollPane();
        viewport.setFitToWidth(true);
        viewport.setFitToHeight(true);
        viewport.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Scene scene = new Scene(viewport, 980, 720);
        scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
            if (activeMap != null) {
                activeMap.handleKeyPressed(event);
            }
        });
        scene.getStylesheets().add(getClass().getResource("/field-journal.css").toExternalForm());
        stage.setTitle("Ptasi Dziennik");
        stage.setMinWidth(820);
        stage.setMinHeight(640);
        stage.setScene(scene);
        showMenu();
        stage.show();
    }

    private void showMenu() {
        HBox actions = new HBox(12,
                button("Nowa wyprawa", "primary-button", this::showTerrainSelection),
                button("Dziennik Terenowy", "secondary-button", this::showJournal));
        VBox menu = new VBox(18,
                label("Ptasi Dziennik", "hero-title"),
                label("Rusz na parkowe ścieżki i rozpoznawaj ptaki po wyglądzie i miejscu obserwacji.", "description"),
                actions);
        menu.setAlignment(Pos.CENTER_LEFT);
        menu.getStyleClass().add("menu-panel");
        menu.setMaxHeight(VBox.USE_PREF_SIZE);
        show(menu, Pos.CENTER);
    }

    private void showTerrainSelection() {
        ChoiceBox<String> locations = new ChoiceBox<>(FXCollections.observableArrayList(ObservationPoint.PARK));
        locations.getSelectionModel().selectFirst();
        locations.setAccessibleText("Teren wyprawy");
        locations.setPrefWidth(300);
        Button start = button("Rozpocznij wyprawę", "primary-button", () -> {
            walk = new ParkWalk();
            completed.clear();
            showMap();
        });
        VBox screen = new VBox(18,
                button("← Menu", "back-button", this::showMenu),
                label("Wybierz teren", "screen-title"), locations, start);
        show(screen, Pos.TOP_CENTER);
    }

    private void showMap() {
        ParkMapView map = new ParkMapView(walk, completed, this::showObservation);
        VBox screen = new VBox(18,
                button("← Menu", "back-button", this::showMenu),
                label(ObservationPoint.PARK, "screen-title"),
                label("Poruszaj się strzałkami lub WASD. Wejdź w krąg przy stawie lub kliknij „Aleja lipowa”.", "description"),
                map,
                label("Ukończone punkty: " + completed.size() + " z " + ObservationPoint.values().length, "status"));
        show(screen, Pos.TOP_CENTER);
        activeMap = map;
    }

    private void showObservation(ObservationPoint point) {
        HBox answers = new HBox(10);
        Label feedbackTitle = label("", "section-title");
        Label feedbackText = label("", "body-text");
        VBox feedback = new VBox(5, feedbackTitle, feedbackText);
        feedback.getStyleClass().add("feedback");
        feedback.managedProperty().bind(feedback.visibleProperty());
        feedback.setVisible(false);

        for (BirdSpecies species : point.choices()) {
            answers.getChildren().add(answerButton(species, () -> {
                IdentificationService.Result result = identification.identify(point, species);
                feedbackTitle.setText(result.correct() ? "Poprawna identyfikacja" : "Błędna odpowiedź · spróbuj ponownie");
                feedbackText.setText(result.explanation());
                feedback.pseudoClassStateChanged(CORRECT, result.correct());
                feedback.setVisible(true);
                if (result.correct()) {
                    try {
                        journal.append(new Observation(LocalDate.now(),
                                ObservationPoint.PARK + " – " + point.displayName(), species.displayName()));
                        completed.add(point);
                        answers.setDisable(true);
                        feedbackTitle.setText("Poprawna identyfikacja · zapisano w dzienniku");
                    } catch (IOException error) {
                        feedback.pseudoClassStateChanged(CORRECT, false);
                        feedbackTitle.setText("Poprawna identyfikacja · błąd zapisu");
                        feedbackText.setText(result.explanation()
                                + " Sprawdź dostęp do pliku data/obserwacje.csv i wybierz gatunek ponownie.");
                        System.err.println("Błąd zapisu dziennika: " + error);
                    }
                }
            }));
        }

        if (completed.contains(point)) {
            feedbackTitle.setText("Punkt ukończony");
            feedbackText.setText(point.correctSpecies().displayName() + ". " + point.explanation());
            feedback.pseudoClassStateChanged(CORRECT, true);
            feedback.setVisible(true);
            answers.setDisable(true);
        }

        HBox navigation = new HBox(10,
                button("Wróć na mapę", "back-button", this::showMap),
                button("Menu", "back-button", this::showMenu));
        VBox screen = new VBox(14, navigation, label(point.displayName(), "screen-title"));
        if (point == ObservationPoint.STAW) {
            screen.getChildren().addAll(label(point.appearance(), "description"),
                    label("Które zdjęcie pasuje do opisu?", "section-title"));
        } else {
            screen.getChildren().addAll(clue("Miejsce obserwacji", point.habitat()),
                    clue("Wygląd ptaka", point.appearance()), label("Jaki to gatunek?", "section-title"));
        }
        screen.getChildren().addAll(answers, feedback);
        show(screen, Pos.TOP_CENTER);
    }

    private Button answerButton(BirdSpecies species, Runnable action) {
        return switch (species) {
            case KRZYZOWKA -> photoButton("/images/krzyzowka.jpg", "Ptak z zieloną głową i żółtym dziobem", action);
            case LYSKA -> photoButton("/images/lyska.jpg", "Ciemny ptak z białym dziobem", action);
            default -> button(species.displayName(), "choice-button", action);
        };
    }

    private Button photoButton(String resource, String description, Runnable action) {
        Image photo = new Image(getClass().getResource(resource).toExternalForm());
        ImageView view = new ImageView(photo);
        view.setFitWidth(340);
        view.setPreserveRatio(true);
        view.setSmooth(true);
        Button choice = button("", "photo-choice", action);
        choice.setAccessibleText(description);
        choice.setGraphic(view);
        return choice;
    }

    private void showJournal() {
        VBox screen = new VBox(18,
                button("← Menu", "back-button", this::showMenu),
                label("Dziennik Terenowy", "screen-title"));
        try {
            List<Observation> saved = journal.load();
            TableView<Observation> table = new TableView<>(FXCollections.observableArrayList(saved.reversed()));
            table.setAccessibleText("Zapisane obserwacje terenowe");
            table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
            table.setPlaceholder(label("Dziennik jest pusty. Poprawnie rozpoznaj ptaka podczas wyprawy.", "description"));
            table.setPrefHeight(384);
            table.getColumns().add(column("Data", observation -> observation.date().toString(), 125));
            table.getColumns().add(column("Miejsce", Observation::place, 386));
            table.getColumns().add(column("Gatunek", Observation::species, 156));
            screen.getChildren().add(table);
        } catch (IOException error) {
            screen.getChildren().add(label("Nie można wczytać dziennika. Sprawdź plik data/obserwacje.csv.", "description"));
            System.err.println("Błąd odczytu dziennika: " + error);
        }
        show(screen, Pos.TOP_CENTER);
    }

    private TableColumn<Observation, String> column(String heading, Function<Observation, String> value,
                                                    double width) {
        TableColumn<Observation, String> column = new TableColumn<>(heading);
        column.setPrefWidth(width);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        return column;
    }

    private VBox clue(String heading, String text) {
        VBox clue = new VBox(4, label(heading, "section-title"), label(text, "body-text"));
        clue.getStyleClass().add("clue");
        return clue;
    }

    private void show(VBox screen, Pos position) {
        activeMap = null;
        screen.setMaxWidth(720);
        StackPane shell = new StackPane(screen);
        shell.getStyleClass().add("shell");
        StackPane.setAlignment(screen, position);
        viewport.setContent(shell);
        viewport.setVvalue(0);
    }

    private Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        label.setWrapText(true);
        return label;
    }

    private Button button(String text, String style, Runnable action) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        button.setOnAction(event -> action.run());
        return button;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
