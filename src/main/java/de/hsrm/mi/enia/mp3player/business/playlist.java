
package de.hsrm.mi.enia.mp3player.business;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.io.BufferedReader;
import java.io.FileReader;
import java.nio.file.Path;
import com.mpatric.mp3agic.*;
import java.util.List;


public class playlist {

    String name;
    LocalDate erstell_datum;
    String cover_filename;
    ArrayList<track> tracks;

    public playlist(String name) {
        this.name = name;
        this.erstell_datum = LocalDate.now();
        this.tracks = new ArrayList<>();
    }

    public void addTrack(track track) {
        tracks.add(track);
    }

    public String getName() {
        return name;
    }

    public LocalDate getErstell_datum() {
        return erstell_datum;
    }

    public track getFirstTrack() {
        return tracks.isEmpty() ? null : tracks.get(0);
    }

    public List<track> getTracks() {
        return Collections.unmodifiableList(tracks);
    }
 

    public void getplaylistm3u(String filename) {
        try (BufferedReader br = new BufferedReader(
                new FileReader(Path.of(filename).toAbsolutePath().toFile()))) {
            Path playlistPath = Path.of(filename).toAbsolutePath();
            String line;
            while ((line = br.readLine()) != null) {
                if (line.endsWith(".mp3")) {
                    Path trackPath = playlistPath.getParent().resolve(line).normalize();
                    System.out.println("Found mp3 file: " + trackPath);
                    Mp3File mp3 = new Mp3File(trackPath.toString());
                    if (mp3.hasId3v2Tag() || mp3.hasId3v1Tag()) {
                        ID3v1 id3Tag = mp3.hasId3v2Tag() ? mp3.getId3v2Tag() : mp3.getId3v1Tag();
                        String title = id3Tag.getTitle();
                        String album = id3Tag.getAlbum();
                        String interpret = id3Tag.getArtist();
                        long length = mp3.getLengthInSeconds();
                        long lengthInMilliseconds = mp3.getLengthInMilliseconds();
                        byte[] albumImage = mp3.hasId3v2Tag() ? mp3.getId3v2Tag().getAlbumImage() : null;
                        track newTrack = new track(title, length, album, interpret, trackPath.toString(), albumImage,
                                lengthInMilliseconds);
                        tracks.add(newTrack);
                    } else {
                        System.out.println("No ID3v1 tag found for file: " + line);
                    }
                }
            }
        } catch (Exception e) {
            System.out.println("Error reading file: " + e.getMessage());
        }
    }
}
