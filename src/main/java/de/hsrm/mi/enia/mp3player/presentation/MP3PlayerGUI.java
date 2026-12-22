package de.hsrm.mi.enia.mp3player.presentation;
import de.hsrm.mi.enia.mp3player.business.mp3player;
import de.hsrm.mi.enia.mp3player.business.playlist;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

/**
 * Hauptfenster für PlayerGUI, bettet die PlayerView
 * als erste Hauptsicht zur Steuerung des Players ein.
 */
public class MP3PlayerGUI extends Application {
	private mp3player player;
	
	@Override
	public void init() {

	}
	
	@Override
	public void start(Stage primaryStage) throws Exception {
		playlist musicPlaylist = new playlist("My Playlist");
		musicPlaylist.getplaylistm3u("music/playlist.m3u");
		player = new mp3player();
		PlayerPane playerPane = new PlayerPane(musicPlaylist.getTracks(), player);
		PlaylistPane playlistPane = new PlaylistPane(musicPlaylist.getTracks(),
				selectedTrack -> playerPane.playTrack(selectedTrack));
		playerPane.setTrackChangeListener(selectedTrack -> playlistPane.selectTrack(selectedTrack));

		Tab playerTab = new Tab("Aktueller Song", playerPane);
		playerTab.setClosable(false);

		Tab playlistTab = new Tab("Playlist", playlistPane);
		playlistTab.setClosable(false);

		TabPane tabPane = new TabPane(playerTab, playlistTab);
		tabPane.setPrefSize(450, 560);
		tabPane.setStyle("-fx-background-color: #f6f1ef;");

		primaryStage.setTitle("MP3 Player");
		primaryStage.setResizable(false);
		primaryStage.setScene(new Scene(tabPane, 450, 560));
		primaryStage.show();
	}
	
	@Override
	public void stop() {
		if (player != null) {
			player.stop();
		}
	}

}
