package de.hsrm.mi.enia.mp3player.business;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import de.hsrm.mi.eibo.simpleplayer.SimpleAudioPlayer;
import de.hsrm.mi.eibo.simpleplayer.SimpleMinim;

public class mp3player {
    
    private final SimpleMinim minim;
    private volatile SimpleAudioPlayer player;
    private final List<PlaybackListener> listeners = new CopyOnWriteArrayList<>();
    private volatile boolean running = true;
    private volatile boolean pauseRequested;
    private volatile Thread positionThread;

    public interface PlaybackListener {
        void changed(int position, int length, boolean playing, boolean ended);
    }

    public mp3player() {
        minim = new SimpleMinim(true);
        startPositionThread();
    }

    public void play(String filename){
        if (player != null) {
            player.pause();
        }
        pauseRequested = false;
        player = minim.loadMP3File(filename);
        player.play();
    }

    public void pause(){
        pauseRequested = true;
        if (player != null) {
            player.pause();
        }
    }

    public void resume(){
        pauseRequested = false;
        if (player != null) {
            player.play();
        }
    }

    public void set_volume(float volume){
        if (player != null) {
            player.setGain(volume);
        }
    }

    public int getPosition() {
        return player == null ? 0 : player.position();
    }

    public int getLength() {
        return player == null ? 0 : player.length();
    }

    public boolean isPlaying() {
        return player != null && player.isPlaying();
    }

    public void seek(int position) {
        if (player != null) {
            player.cue(position);
        }
    }

    public void addPlaybackListener(PlaybackListener listener) {
        listeners.add(listener);
    }

    public void stop() {
        running = false;
        pauseRequested = true;
        if (player != null) {
            player.pause();
        }
        if (positionThread != null) {
            positionThread.interrupt();
        }
    }

    private void startPositionThread() {
        positionThread = new Thread(() -> {
            boolean wasPlaying = false;
            boolean endedHandled = false;

            while (running) {
                SimpleAudioPlayer currentPlayer = player;
                int position = currentPlayer == null ? 0 : currentPlayer.position();
                int length = currentPlayer == null ? 0 : currentPlayer.length();
                boolean playing = currentPlayer != null && currentPlayer.isPlaying();

                boolean ended = false;
                if (playing) {
                    wasPlaying = true;
                    endedHandled = false;
                } else if (wasPlaying && !pauseRequested && length > 0 && position >= length - 100
                        && !endedHandled) {
                    ended = true;
                    endedHandled = true;
                    wasPlaying = false;
                }

                for (PlaybackListener listener : listeners) {
                    listener.changed(position, length, playing, ended);
                }

                try {
                    Thread.sleep(250);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        });
        positionThread.setDaemon(true);
        positionThread.setName("MP3 playback listener");
        positionThread.start();
    }
}
