package de.hsrm.mi.enia.mp3player.presentation;
import java.io.ByteArrayInputStream;
import java.util.List;

import de.hsrm.mi.enia.mp3player.business.mp3player;
import de.hsrm.mi.enia.mp3player.business.track;
import javafx.animation.Animation;
import javafx.animation.Interpolator;
import javafx.animation.RotateTransition;
import javafx.application.Platform;
import javafx.beans.property.DoubleProperty;
import javafx.beans.property.SimpleDoubleProperty;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.util.Duration;



public class PlayerPane extends VBox {
    private static final double CASE_VIEWPORT_TOP = 1810;
    private static final double CASE_VIEWPORT_BOTTOM = 8080;

    public PlayerPane(List<track> tracks, mp3player player) {
        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(1));
        setSpacing(1);
        setPrefSize(450, 560);
        setStyle("-fx-background-color: linear-gradient(to bottom, #eeebe7, #f6f1ef);");

        StackPane coverPane = new StackPane();
        coverPane.setAlignment(Pos.TOP_CENTER);
        var caseUrl = getClass().getResource("/images/CDHuelle.png");
        if (caseUrl == null) {
            throw new IllegalStateException("Bild nicht gefunden: /images/CDHuelle.png");
        }
        Image caseImage = new Image(caseUrl.toExternalForm());
        ImageView caseView = new ImageView(caseImage);
        caseView.setViewport(new Rectangle2D(0, CASE_VIEWPORT_TOP, caseImage.getWidth(),
                CASE_VIEWPORT_BOTTOM - CASE_VIEWPORT_TOP));
        caseView.fitWidthProperty().bind(widthProperty().subtract(getPadding().getLeft() + getPadding().getRight()));
        caseView.setFitHeight(0);
        caseView.setPreserveRatio(true);
        coverPane.getChildren().add(caseView);

        StackPane disc = new StackPane();
        disc.prefWidthProperty().bind(caseView.fitWidthProperty().multiply(0.72));
        disc.prefHeightProperty().bind(disc.prefWidthProperty());
        disc.minWidthProperty().bind(disc.prefWidthProperty());
        disc.minHeightProperty().bind(disc.prefHeightProperty());
        disc.maxWidthProperty().bind(disc.prefWidthProperty());
        disc.maxHeightProperty().bind(disc.prefHeightProperty());
        StackPane.setAlignment(disc, Pos.CENTER);
        disc.translateXProperty().bind(caseView.fitWidthProperty().multiply(0.034));
        coverPane.getChildren().add(disc);
        disc.widthProperty().addListener((observable, oldValue, newValue) -> updateDiscClip(disc));
        disc.heightProperty().addListener((observable, oldValue, newValue) -> updateDiscClip(disc));

        RotateTransition rotateCover = new RotateTransition(Duration.seconds(8), disc);
        rotateCover.setByAngle(360);
        rotateCover.setCycleCount(Animation.INDEFINITE);
        rotateCover.setInterpolator(Interpolator.LINEAR);

        Label title = new Label();
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #370e04;");

        Label details = new Label();
        details.setStyle("-fx-font-size: 13px; -fx-text-fill: #b8bbcb;");

        int[] currentIndex = { tracks.isEmpty() ? -1 : 0 };
        updateTrackDisplay(tracks.isEmpty() ? null : tracks.get(currentIndex[0]), title, details, disc);

        Button playButton = new Button("▶");
        playButton.setAccessibleText("Wiedergabe");
        playButton.setPrefSize(42, 38);
        playButton.setStyle(
                "--button_radius: 0.75em;" +
                "--button_color: #e8e8e8;" +
                "--button_outline_color: #000000;" +
                "font-size: 17px;" +
                "font-weight: bold;" +
                "border: none;" +
                "cursor: pointer;" +
                "border-radius: var(--button_radius);" +
                "background: var(--button_outline_color)");

        final boolean[] isPlaying = { false };
        final boolean[] hasStarted = { false };
        Button previousButton = new Button("⏮");
        previousButton.setPrefSize(32, 28);
        previousButton.setStyle(
                "-fx-background-color: #4b261d;" +
                        "-fx-text-fill: #caa49a;" +
                        "-fx-font-size: 10px;" +
                        "-fx-background-radius: 14;" +
                        "-fx-padding: 6;" +
                        "-fx-cursor: hand;");
        Button nextButton = new Button("⏭");
        nextButton.setPrefSize(32, 28);
        nextButton.setStyle(
                "-fx-background-color: #4b261d;" +
                        "-fx-text-fill: #caa49a;" +
                        "-fx-font-size: 10px;" +
                        "-fx-background-radius: 14;" +
                        "-fx-padding: 6;" +
                        "-fx-cursor: hand;");
        previousButton.setOnAction(event -> skipTrack(-1, tracks, currentIndex, title, details, disc,
                player, playButton, isPlaying, hasStarted, rotateCover));
        nextButton.setOnAction(event -> skipTrack(1, tracks, currentIndex, title, details, disc,
                player, playButton, isPlaying, hasStarted, rotateCover));

        playButton.setOnAction(event -> {
            if (isPlaying[0]) {
                player.pause();
                rotateCover.pause();
                playButton.setText("▶");
                playButton.setAccessibleText("Fortsetzen");
            } else if (hasStarted[0]) {
                player.resume();
                rotateCover.play();
                playButton.setText("⏸");
                playButton.setAccessibleText("Pause");
            } else {
                if (currentIndex[0] >= 0) {
                    player.play(tracks.get(currentIndex[0]).getFilename());
                    hasStarted[0] = true;
                    rotateCover.play();
                    playButton.setText("⏸");
                    playButton.setAccessibleText("Pause");
                }
            }
            isPlaying[0] = hasStarted[0] && "⏸".equals(playButton.getText());
        });

        HBox playbackButtons = new HBox(12, previousButton, playButton, nextButton);
        playbackButtons.setAlignment(Pos.CENTER);

        Label elapsedTime = new Label("0:00");
        Label totalTime = new Label(
                formatTime(tracks.isEmpty() ? 0 : tracks.get(0).getLengthInMilliseconds()));
        elapsedTime.setStyle("-fx-text-fill: #4b261d; -fx-font-size: 10px;");
        totalTime.setStyle("-fx-text-fill: #4b261d; -fx-font-size: 10px;");
        DoubleProperty progressValue = new SimpleDoubleProperty(0);
        StackPane progress = new StackPane();
        progress.setMinSize(240, 4);
        progress.setPrefSize(240, 4);
        progress.setMaxSize(240, 4);
        progress.setStyle("-fx-background-color: #a97d6f; -fx-background-radius: 2; -fx-border-width: 0;");
        Rectangle progressFill = new Rectangle();
        progressFill.setStyle("-fx-fill: #d1c0bd;");
        progressFill.setArcWidth(4);
        progressFill.setArcHeight(4);
        progressFill.widthProperty().bind(progress.widthProperty().multiply(progressValue));
        progressFill.heightProperty().bind(progress.heightProperty());
        StackPane.setAlignment(progressFill, Pos.CENTER_LEFT);
        progress.getChildren().add(progressFill);

        HBox progressBox = new HBox(10, elapsedTime, progress, totalTime);
        progressBox.setAlignment(Pos.CENTER);
        player.addPlaybackListener((position, duration, playing, ended) ->
            Platform.runLater(() -> {
            if (duration > 0) {
                totalTime.setText(formatTime(duration));
            }
            if (duration > 0) {
                progressValue.set(Math.min(1.0, Math.max(0.0, position / (double) duration)));
            }
            elapsedTime.setText(formatTime(position));

            if (ended && isPlaying[0]) {
                skipTrack(1, tracks, currentIndex, title, details, disc, player, playButton,
                        isPlaying, hasStarted, rotateCover);
            }
            }));
        
        Label volumeIcon = new Label("🔊");
        volumeIcon.setAccessibleText("Lautstärke");
        volumeIcon.setStyle("-fx-font-size: 16px;");

        Slider volume = new Slider(-20, 6, -5);
        volume.setPrefWidth(160);
        volume.setPrefHeight(16);
        volume.setStyle("-fx-control-inner-background: #3a3d52;");
        volume.valueProperty()
                .addListener((observable, oldValue, newValue) -> player.set_volume(newValue.floatValue()));

        HBox volumeBox = new HBox(8, volumeIcon, volume);
        volumeBox.setAlignment(Pos.CENTER);

        VBox textBox = new VBox(0, title, details);
        textBox.setAlignment(Pos.CENTER);
        textBox.setPrefHeight(38);

        VBox controls = new VBox(5, textBox, playbackButtons, progressBox, volumeBox);
        controls.setAlignment(Pos.CENTER);
        controls.setMaxSize(420, 125);
        getChildren().addAll(coverPane, controls);
    }

    private void skipTrack(int direction, List<track> tracks, int[] currentIndex, Label title, Label details,
            StackPane disc, mp3player player, Button playButton, boolean[] isPlaying,
            boolean[] hasStarted, RotateTransition rotateCover) {
        if (tracks.isEmpty()) {
            return;
        }

        currentIndex[0] = (currentIndex[0] + direction + tracks.size()) % tracks.size();
        track selectedTrack = tracks.get(currentIndex[0]);
        updateTrackDisplay(selectedTrack, title, details, disc);
        player.play(selectedTrack.getFilename());
        isPlaying[0] = true;
        hasStarted[0] = true;
        playButton.setText("⏸");
        playButton.setAccessibleText("Pause");
        rotateCover.play();
    }

    private void updateTrackDisplay(track track, Label title, Label details, StackPane disc) {
        if (track == null) {
            title.setText("Keine Wiedergabeliste");
            details.setText("Lege einen MP3-Song in die Playlist");
            disc.getChildren().setAll(new Circle(24, javafx.scene.paint.Color.rgb(255, 255, 255, 0.18)));
            return;
        }

        title.setText(track.getTitle());
        details.setText(track.getInterpret() + "  -  " + track.getAlbum());
        byte[] imageData = track.getAlbumImage();
        if (imageData == null) {
            disc.getChildren().setAll(new Circle(24, javafx.scene.paint.Color.rgb(255, 255, 255, 0.18)));
            return;
        }

        Image albumImage = new Image(new ByteArrayInputStream(imageData));
        if (albumImage.isError()) {
            disc.getChildren().setAll(new Circle(24, javafx.scene.paint.Color.rgb(255, 255, 255, 0.18)));
            return;
        }

        ImageView albumCover = new ImageView(albumImage);
        albumCover.fitWidthProperty().bind(disc.prefWidthProperty());
        albumCover.fitHeightProperty().bind(disc.prefHeightProperty());
        albumCover.setPreserveRatio(false);
        StackPane.setAlignment(albumCover, Pos.CENTER);
        disc.getChildren().setAll(albumCover);
        updateDiscClip(disc);
    }

    private void updateDiscClip(StackPane disc) {
        if (disc.getChildren().isEmpty() || !(disc.getChildren().get(0) instanceof ImageView albumCover)) {
            return;
        }
        double diameter = Math.min(disc.getWidth(), disc.getHeight());
        if (diameter <= 0) {
            return;
        }

        double center = diameter / 2;
        Shape discClip = Shape.subtract(
                new Circle(center, center, center),
                new Circle(center, center, diameter * 0.07));
        albumCover.setClip(discClip);
    }

    private String formatTime(long milliseconds) {
        long totalSeconds = Math.max(0, milliseconds / 1000);
        return String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60);
    }
}