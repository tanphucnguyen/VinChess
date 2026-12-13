package main;

import java.net.URL;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.Clip;

public class Sound {
    
    private Clip clip;
    private URL[] soundURL = new URL[7];

    public Sound() {
        // Load all sound effect files into the array
        soundURL[0] = getClass().getResource("/sound/move.wav");      // Normal move + undo move
        soundURL[1] = getClass().getResource("/sound/capture.wav");   // Piece capture
        soundURL[2] = getClass().getResource("/sound/check.wav");     // Check
        soundURL[3] = getClass().getResource("/sound/gameover.wav");  // Checkmate / game over
        soundURL[4] = getClass().getResource("/sound/stalemate.wav"); // Draw by stalemate
        soundURL[5] = getClass().getResource("/sound/reset.wav");     // Reset / new game
        soundURL[6] = getClass().getResource("/sound/promote.wav");   // Pawn promotion
    }

    public void setFile(int i) {
        try {
            // Load the selected audio file and prepare it for playback
            if (soundURL[i] != null) {
                AudioInputStream ais = AudioSystem.getAudioInputStream(soundURL[i]);
                clip = AudioSystem.getClip();
                clip.open(ais);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void play() {
        // Play the currently loaded sound effect
        if (clip != null) {
            clip.setFramePosition(0); // Restart from the beginning for repeated playback
            clip.start();
        }
    }
}