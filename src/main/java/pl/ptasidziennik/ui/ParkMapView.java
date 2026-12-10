package pl.ptasidziennik.ui;

import java.util.Set;
import java.util.function.Consumer;

import javafx.css.PseudoClass;
import javafx.scene.Group;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.CubicCurve;
import javafx.scene.shape.Ellipse;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.StrokeLineCap;
import pl.ptasidziennik.game.ObservationPoint;
import pl.ptasidziennik.game.ParkWalk;

import static pl.ptasidziennik.game.ParkWalk.HEIGHT;
import static pl.ptasidziennik.game.ParkWalk.WIDTH;

final class ParkMapView extends Pane {
    private static final int STEP = 10;
    private static final PseudoClass NEAR = PseudoClass.getPseudoClass("near");
    private final ParkWalk walk;
    private final Consumer<ObservationPoint> openPoint;
    private final Group player = createPlayer();
    private final Circle zone = new Circle(ParkWalk.POND_X, ParkWalk.POND_Y, ParkWalk.ZONE_RADIUS);

    ParkMapView(ParkWalk walk, Set<ObservationPoint> completed, Consumer<ObservationPoint> openPoint) {
        this.walk = walk;
        this.openPoint = openPoint;
        setMinSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);
        setPrefSize(WIDTH, HEIGHT);

        Rectangle park = new Rectangle(WIDTH, HEIGHT, Color.web("#e5eddb"));
        park.setArcWidth(24);
        park.setArcHeight(24);

        Ellipse grove = new Ellipse(561, 119, 124, 77);
        grove.setFill(Color.web("#d4e4cb"));
        Ellipse bank = new Ellipse(184, 197, 138, 106);
        bank.setFill(Color.web("#d2e3cc"));
        Ellipse pond = new Ellipse(165, 187, 91, 62);
        pond.setRotate(-15);
        pond.setFill(Color.web("#94c4c0"));
        pond.setStroke(Color.web("#78aba8"));
        pond.setStrokeWidth(2);

        CubicCurve path = new CubicCurve(233, 289, 352, 278, 461, 104, 626, 91);
        path.setFill(null);
        path.setStroke(Color.web("#faf0d7"));
        path.setStrokeWidth(28);
        path.setStrokeLineCap(StrokeLineCap.ROUND);

        getChildren().addAll(park, grove, bank, pond, path);
        getChildren().addAll(waterLine(111, 174), waterLine(142, 189), waterLine(113, 204));
        addTrees(new int[][] {
                {58, 95}, {102, 74}, {272, 75}, {303, 108}, {58, 270}, {94, 291},
                {336, 66}, {443, 81}, {496, 68}, {563, 60}, {625, 49}, {665, 80},
                {650, 144}, {614, 184}, {544, 201}, {504, 234}, {650, 262}, {589, 281}
        });
        zone.getStyleClass().add("pond-zone");
        Label pondLabel = new Label(pointLabel(ObservationPoint.STAW, completed));
        pondLabel.getStyleClass().add("pond-label");
        pondLabel.relocate(182, 180);

        Button avenue = new Button(pointLabel(ObservationPoint.ALEJA, completed));
        avenue.getStyleClass().add("map-pin");
        avenue.relocate(448, 119);
        avenue.setOnAction(event -> openPoint.accept(ObservationPoint.ALEJA));

        getChildren().addAll(zone, pondLabel, avenue, player);
        updatePosition();
    }

    void handleKeyPressed(KeyEvent event) {
        if (event.isShortcutDown() || event.isAltDown()) {
            return;
        }
        boolean entered;
        switch (event.getCode()) {
            case W, UP -> entered = walk.moveBy(0, -STEP);
            case A, LEFT -> entered = walk.moveBy(-STEP, 0);
            case S, DOWN -> entered = walk.moveBy(0, STEP);
            case D, RIGHT -> entered = walk.moveBy(STEP, 0);
            default -> { return; }
        }
        event.consume();
        updatePosition();
        if (entered) {
            openPoint.accept(ObservationPoint.STAW);
        }
    }

    private void updatePosition() {
        player.setTranslateX(walk.x());
        player.setTranslateY(walk.y());
        zone.pseudoClassStateChanged(NEAR, walk.isNearPond());
    }

    private Group createPlayer() {
        Circle background = new Circle(ParkWalk.PLAYER_RADIUS, Color.WHITE);
        Color ink = Color.web("#193f32");
        Rectangle boots = new Rectangle(-7, 7, 14, 6);
        boots.setFill(ink);
        Rectangle jacket = new Rectangle(-9, -1, 18, 12);
        jacket.setArcWidth(8);
        jacket.setArcHeight(8);
        jacket.setFill(Color.web("#ed9e34"));
        Circle face = new Circle(0, -5, 6, Color.web("#f4c394"));
        Ellipse hat = new Ellipse(0, -10, 7, 4);
        hat.setFill(ink);
        Rectangle brim = new Rectangle(-10, -10, 20, 3);
        brim.setFill(ink);
        Group marker = new Group(background, boots, jacket, face, hat, brim,
                new Circle(-2, -4, 1, ink), new Circle(2, -4, 1, ink));
        marker.getStyleClass().add("player");
        marker.setManaged(false);
        marker.setMouseTransparent(true);
        return marker;
    }

    private void addTrees(int[][] coordinates) {
        for (int[] coordinate : coordinates) {
            double x = coordinate[0];
            double y = coordinate[1];
            Circle shadow = new Circle(x + 2, y + 3, 14, Color.web("#bbd2ae"));
            Circle crown = new Circle(x, y, 13, Color.web("#9ebd91"));
            Circle highlight = new Circle(x - 3, y - 3, 7, Color.web("#adca9f"));
            getChildren().addAll(shadow, crown, highlight);
        }
    }

    private Line waterLine(double x, double y) {
        Line ripple = new Line(x, y, x + 24, y);
        ripple.setStroke(Color.web("#cee4d9"));
        ripple.setStrokeWidth(2);
        ripple.setStrokeLineCap(StrokeLineCap.ROUND);
        return ripple;
    }

    private String pointLabel(ObservationPoint point, Set<ObservationPoint> completed) {
        return completed.contains(point) ? point.displayName() + " ✓" : point.displayName();
    }
}
