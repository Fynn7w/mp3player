package de.hsrm.mi.enia.mp3player.business;

public class controller {

    public controller(){};

    public static void run_controller(){
        //System.out.println("Playing: totehosen.mp3");
        playlist myPlaylist = new playlist("My Playlist");
        myPlaylist.getplaylistm3u("playlist.m3u");
        mp3player player = new mp3player();
        //print playlist songs
        int n = 0; 
        for (track t : myPlaylist.tracks) {
            System.out.println("number ; " + n++);
            System.out.println("Title: " + t.getTitle());
            System.out.println("Length: " + t.getLength());
            System.out.println("Album: " + t.getAlbum());
            System.out.println("Interpret: " + t.getInterpret());
            System.out.println("Filename: " + t.getFilename());
            System.out.println();
        }

        String input = "";
        int song_choice = 0;
        while (!input.equals("exit")) {
            System.out.println("Enter command (play, pause, volume, exit): ");
            input = System.console().readLine();
            if (input.equals("play")) {
                System.out.println("Enter song number to play: ");
                song_choice = Integer.parseInt(System.console().readLine());
                track t = myPlaylist.tracks.get(song_choice);
                player.play(t.getFilename());
            } else if (input.equals("pause")) {
                player.pause();
            } else if (input.equals("volume")) {
                System.out.println("Enter volume (0.0 - 1.0): ");
                float volume = Float.parseFloat(System.console().readLine());
                player.set_volume(volume);
            } else if (input.equals("next")) {
                song_choice++;
                if (song_choice >= myPlaylist.tracks.size()) {
                    song_choice = 0;
                }
                track t = myPlaylist.tracks.get(song_choice);
                player.play(t.getFilename());
            } else {
                System.out.println("Invalid command.");
            }
        }
    }
}
