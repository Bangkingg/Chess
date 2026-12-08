package chess;

import java.io.File;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

class Music {

    private String calmPath1 = "src/main/java/chess/audio/calm1.aifc";
    private String calmPath2 = "src/main/java/chess/audio/calm2.aifc";
    private String intensePath1 = "src/main/java/chess/audio/intense1.aifc";
    private String intensePath2 = "src/main/java/chess/audio/intense2.aifc";
    private String mikuPath = "src/main/java/chess/audio/mew_boss.aifc";

    private Clip clip;

    public void Play(String filePath) {
        
        if (filePath == null) {
            return;
        }

        stop();

        new Thread(() -> {
            try {
                File file = new File(filePath);
                AudioInputStream audioStream = AudioSystem.getAudioInputStream(file);
                clip = AudioSystem.getClip();
                clip.open(audioStream);
                clip.loop(Clip.LOOP_CONTINUOUSLY);
                clip.start();
            } catch (Exception e) {
                System.err.println("Playback error: " + e.getMessage());
            }
        }).start();
    }

    public void calmPlay1() {
        Play(calmPath1);
    }

    public void calmPlay2() {
        Play(calmPath2);
    }

    public void intensePlay1() {
        Play(intensePath1);
    }

    public void intensePlay2() {
        Play(intensePath2);
    }

    public void mikuPlay() {
        Play(mikuPath);
    }

    public void stop() {
        if (clip != null) {
            clip.stop();
            clip.close();
            clip = null;
        }

    }
}
