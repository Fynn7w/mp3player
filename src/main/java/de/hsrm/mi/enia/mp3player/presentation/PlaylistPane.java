package de.hsrm.mi.enia.mp3player.presentation;
import java.util.List;
import java.util.function.Consumer;

import de.hsrm.mi.enia.mp3player.business.track;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

public class PlaylistPane extends VBox {
    private final ObservableList<track> tracks;
    private final ListView<track> trackListView;

    public PlaylistPane(List<track> trackList, Consumer<track> trackSelectedListener) {
        tracks = FXCollections.observableList(trackList);
        trackListView = new ListView<>(tracks);
        trackListView.setPrefWidth(300);
        trackListView.setPrefHeight(510);
        trackListView.setMaxHeight(Double.MAX_VALUE);
        VBox.setVgrow(trackListView, Priority.ALWAYS);

        trackListView.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldTrack, newTrack) -> {
                    if (newTrack != null) {
                        trackSelectedListener.accept(newTrack);
                    }
                });

        Label heading = new Label("Playlist");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        setAlignment(Pos.TOP_CENTER);
        setPadding(new Insets(10));
        setSpacing(8);
        setPrefWidth(300);
        setPrefHeight(560);
        setMaxHeight(Double.MAX_VALUE);
        setStyle("-fx-background-color: #e9e3df;");
        getChildren().addAll(heading, trackListView);
    }

    public void selectTrack(track track) {
        trackListView.getSelectionModel().select(track);
    }
}
