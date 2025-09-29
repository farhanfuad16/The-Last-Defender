package Ui;

import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

/**
 * Central audio controller for menu and board music.
 * Looks for resources at /audio/menu.mp3 and /audio/board.mp3.
 * If files are missing, playback is skipped gracefully.
 */
public class AudioManager {

    private static final AudioManager INSTANCE = new AudioManager();
    public static AudioManager get() { return INSTANCE; }

    private MediaPlayer menuPlayer;
    private MediaPlayer boardPlayer;
    private boolean enabled = true;

    private AudioManager() { }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        if (!enabled) stopAll();
    }

    public boolean isEnabled() { return enabled; }

    public void playMenuLoop() {
        if (!enabled) return;
        ensureMenuPlayer();
        if (boardPlayer != null) boardPlayer.stop();
        if (menuPlayer != null) {
            menuPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            menuPlayer.play();
        }
    }

    public void playBoardLoop() {
        if (!enabled) return;
        ensureBoardPlayer();
        if (menuPlayer != null) menuPlayer.stop();
        if (boardPlayer != null) {
            boardPlayer.setCycleCount(MediaPlayer.INDEFINITE);
            boardPlayer.play();
        }
    }

    public void stopAll() {
        if (menuPlayer != null) menuPlayer.stop();
        if (boardPlayer != null) boardPlayer.stop();
    }

    private void ensureMenuPlayer() {
        if (menuPlayer != null) return;
        var url = getClass().getResource("/audio/menu.mp3");
        if (url == null) return; // No audio bundled; skip gracefully
        menuPlayer = new MediaPlayer(new Media(url.toExternalForm()));
    }

    private void ensureBoardPlayer() {
        if (boardPlayer != null) return;
        var url = getClass().getResource("/audio/board.mp3");
        if (url == null) return;
        boardPlayer = new MediaPlayer(new Media(url.toExternalForm()));
    }
}


