package game2D;

import java.io.*;
import javax.sound.sampled.*;

public class Sound extends Thread {
    String filename;    // The name of the file to play
    public boolean finished;   // A flag showing that the thread has finished
    private static boolean isMuted = false;  // Static flag for mute state
    private FilterType filterType;  // Type of filter to apply

    // Enum to specify filter type
    public enum FilterType {
        NONE, REVERSE, ECHO, PLAY_FAST, PLAY_SLOW, FADE
    }

    public Sound(String fname) {
        this(fname, FilterType.NONE);
    }

    public Sound(String fname, FilterType filterType) {
        filename = fname;
        this.filterType = filterType;
        finished = false;
    }

    public void run() {
        if (!isMuted) {  // Only play if not muted
            try {
                File file = new File(filename);
                AudioInputStream stream = AudioSystem.getAudioInputStream(file);

                // Apply the selected filter
                switch (filterType) {
                    case REVERSE:
                        stream = new ReverseFilterStream(stream);
                        break;
                    case ECHO:
                        stream = new EchoFilterStream(stream);
                        break;
                    case PLAY_FAST:
                        stream = new PlayFilterStream(stream, 1.5f); // 1.5x speed
                        break;
                    case PLAY_SLOW:
                        stream = new PlayFilterStream(stream, 0.5f); // 0.5x speed
                        break;
                    case FADE:
                        stream = new FadeFilterStream(stream);
                        break;
                    case NONE:
                    default:
                        break;
                }

                AudioFormat format = stream.getFormat();
                DataLine.Info info = new DataLine.Info(Clip.class, format);
                Clip clip = (Clip) AudioSystem.getLine(info);
                clip.open(stream);
                clip.start();
                Thread.sleep(100);
                while (clip.isRunning()) { Thread.sleep(100); }
                clip.close();
                stream.close();
            } catch (Exception e) {
                e.printStackTrace();  // Print errors for debugging
            }
        }
        finished = true;
    }

    // Static methods to control mute state
    public static void setMuted(boolean muted) {
        isMuted = muted;
    }

    public static boolean isMuted() {
        return isMuted;
    }
}