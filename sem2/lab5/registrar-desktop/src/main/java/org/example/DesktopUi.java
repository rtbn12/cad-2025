package org.example;

import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.Interpolator;
import javafx.animation.ParallelTransition;
import javafx.animation.RotateTransition;
import javafx.animation.ScaleTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

import java.util.Objects;
import java.util.stream.Collectors;
import java.util.stream.Stream;

final class DesktopUi {

    private DesktopUi() {
    }

    static Scene scene(Parent root, double width, double height) {
        Scene scene = new Scene(root, width, height);
        scene.getStylesheets().add(Objects.requireNonNull(DesktopUi.class.getResource("/login.css")).toExternalForm());
        scene.setFill(Color.web("#eef2f5"));
        return scene;
    }

    static Label label(String text, String... styles) {
        Label label = new Label(text);
        label.getStyleClass().addAll(styles);
        return label;
    }

    static Label wrappedLabel(String text, String... styles) {
        Label label = label(text, styles);
        label.setWrapText(true);
        return label;
    }

    static Button button(String text, String style) {
        Button button = new Button(text);
        button.getStyleClass().add(style);
        TranslateTransition hover = new TranslateTransition(Duration.millis(145), button);
        button.setOnMouseEntered(event -> {
            hover.setToY(-2);
            hover.playFromStart();
        });
        button.setOnMouseExited(event -> {
            hover.setToY(0);
            hover.playFromStart();
        });
        return button;
    }

    static VBox field(String caption, TextField input) {
        Label label = label(caption, "field-label");
        label.setLabelFor(input);
        input.setMaxWidth(Double.MAX_VALUE);
        return new VBox(7, label, input);
    }

    static Region spacer() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        return spacer;
    }

    static void enter(Node node, double delayMillis) {
        node.setOpacity(0);
        node.setTranslateY(10);
        FadeTransition fade = new FadeTransition(Duration.millis(300), node);
        fade.setToValue(1);
        TranslateTransition slide = new TranslateTransition(Duration.millis(340), node);
        slide.setToY(0);

        ParallelTransition entrance = new ParallelTransition(fade, slide);
        entrance.setDelay(Duration.millis(delayMillis));
        entrance.setInterpolator(Interpolator.EASE_OUT);
        entrance.play();
    }

    static HBox brand(boolean light) {
        Label name = label("Электронная регистратура", light ? "brand-light" : "brand-name");
        HBox brand = new HBox(11, medicalBadge("brand-mark", 17), name);
        brand.setAlignment(Pos.CENTER_LEFT);
        return brand;
    }

    static StackPane medicalBadge(String style, double size) {
        double armWidth = size / 3;
        Rectangle horizontal = new Rectangle(size, armWidth);
        Rectangle vertical = new Rectangle(armWidth, size);
        for (Rectangle arm : new Rectangle[]{horizontal, vertical}) {
            arm.setArcWidth(armWidth * 0.55);
            arm.setArcHeight(armWidth * 0.55);
            arm.getStyleClass().add("medical-arm");
        }
        StackPane badge = new StackPane(horizontal, vertical);
        badge.getStyleClass().add(style);
        badge.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        return badge;
    }

    static StackPane medicalOrbit() {
        Circle aura = new Circle(111);
        aura.getStyleClass().add("orbit-aura");
        Circle inner = new Circle(75);
        inner.getStyleClass().add("orbit-inner");
        Circle outer = new Circle(106);
        outer.getStyleClass().add("orbit-outer");
        outer.getStrokeDashArray().setAll(2.0, 7.0);

        Circle light = new Circle(0, -106, 4);
        light.getStyleClass().add("orbit-satellite");
        Circle dot = new Circle(106, 0, 3);
        dot.getStyleClass().add("orbit-satellite-alt");
        Circle opposite = new Circle(-106, 0, 2);
        opposite.getStyleClass().add("orbit-satellite-alt");
        Group orbit = new Group(outer, light, dot, opposite);

        StackPane center = medicalBadge("orbit-medal", 42);
        center.setRotate(-12);
        StackPane artwork = new StackPane(aura, inner, orbit, center);
        artwork.setMinHeight(224);
        artwork.setPrefHeight(248);
        artwork.setMouseTransparent(true);

        RotateTransition drift = new RotateTransition(Duration.seconds(38), orbit);
        drift.setByAngle(360);
        drift.setInterpolator(Interpolator.LINEAR);
        drift.setCycleCount(Animation.INDEFINITE);

        ScaleTransition glow = new ScaleTransition(Duration.seconds(4), aura);
        glow.setFromX(0.94);
        glow.setFromY(0.94);
        glow.setToX(1.07);
        glow.setToY(1.07);
        glow.setAutoReverse(true);
        glow.setCycleCount(Animation.INDEFINITE);

        ParallelTransition motion = new ParallelTransition(drift, glow);
        artwork.sceneProperty().addListener((observable, previousScene, nextScene) -> {
            if (nextScene == null) {
                motion.stop();
            } else {
                motion.play();
            }
        });
        return artwork;
    }

    static Group searchMark() {
        Circle lens = new Circle(0, 0, 7.2);
        Line handle = new Line(5.5, 5.5, 11, 11);
        lens.getStyleClass().add("search-stroke");
        handle.getStyleClass().add("search-stroke");
        return new Group(lens, handle);
    }

    static Image windowIcon() {
        Canvas canvas = new Canvas(64, 64);
        GraphicsContext painter = canvas.getGraphicsContext2D();
        painter.setFill(Color.web("#1a4f76"));
        painter.fillRoundRect(0, 0, 64, 64, 18, 18);
        painter.setFill(Color.web("#edf6fb"));
        painter.fillOval(9, 9, 46, 46);
        painter.setFill(Color.web("#2d9294"));
        painter.fillRoundRect(19, 28, 26, 8, 3, 3);
        painter.fillRoundRect(28, 19, 8, 26, 3, 3);
        SnapshotParameters parameters = new SnapshotParameters();
        parameters.setFill(Color.TRANSPARENT);
        return canvas.snapshot(parameters, null);
    }

    static String fullName(String lastName, String firstName, String middleName) {
        return Stream.of(lastName, firstName, middleName)
                .filter(part -> part != null && !part.isBlank())
                .collect(Collectors.joining(" "));
    }

    static StackPane avatar(String lastName, String firstName, String style) {
        String initials = Stream.of(lastName, firstName)
                .filter(part -> part != null && !part.isBlank())
                .map(part -> part.substring(0, 1))
                .collect(Collectors.joining());
        StackPane avatar = new StackPane(label(initials, "avatar-letters"));
        avatar.getStyleClass().addAll("avatar", style);
        avatar.setMinWidth(Region.USE_PREF_SIZE);
        avatar.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        avatar.setMouseTransparent(true);
        return avatar;
    }

    static final class Feedback extends HBox {

        private final Label message = wrappedLabel("", "feedback-message");
        private final ProgressIndicator spinner = new ProgressIndicator();
        private final Circle marker = new Circle(3.5);

        Feedback() {
            super(8);
            getStyleClass().add("feedback");
            setAlignment(Pos.CENTER_LEFT);
            spinner.setMinSize(15, 15);
            spinner.setPrefSize(15, 15);
            spinner.setMaxSize(15, 15);
            spinner.managedProperty().bind(spinner.visibleProperty());
            marker.getStyleClass().add("feedback-marker");
            marker.managedProperty().bind(marker.visibleProperty());
            getChildren().addAll(spinner, marker, message);
            clear();
        }

        void clear() {
            setVisible(false);
            spinner.setVisible(false);
            marker.setVisible(false);
            message.setText("");
        }

        void show(String tone, String text) {
            getStyleClass().setAll("feedback", tone);
            message.setText(text);
            boolean loading = "loading".equals(tone);
            spinner.setVisible(loading);
            marker.setVisible(!loading);
            setVisible(true);
        }
    }
}
