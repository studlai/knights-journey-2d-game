
// First, add these imports at the top of your file
import javax.sound.midi.*;
import java.io.File;
import java.io.IOException;

// Add this class to handle MIDI background music
class BackgroundMusic implements Runnable {
    private Sequencer sequencer;
    private boolean isPlaying = false;
    private String filePath;
    private boolean looping = true;
    
    public BackgroundMusic(String filePath) {
        this.filePath = filePath;
    }
    
    @Override
    public void run() {
        try {
            File midiFile = new File(filePath);
            Sequence sequence = MidiSystem.getSequence(midiFile);
            sequencer = MidiSystem.getSequencer();
            sequencer.open();
            sequencer.setSequence(sequence);
            
            if (looping) {
                sequencer.setLoopCount(Sequencer.LOOP_CONTINUOUSLY);
            }
            
            sequencer.start();
            isPlaying = true;
            
            // Keep thread alive while music is playing
            while (isPlaying && sequencer.isRunning()) {
                try {
                    Thread.sleep(1000); // Check status every second
                } catch (InterruptedException e) {
                    stop();
                    break;
                }
            }
        } catch (InvalidMidiDataException | IOException | MidiUnavailableException e) {
            System.err.println("Error playing background music: " + e.getMessage());
        }
    }
    
    public void stop() {
        isPlaying = false;
        if (sequencer != null && sequencer.isOpen()) {
            sequencer.stop();
            sequencer.close();
        }
    }
    
    public void setVolume(float volume) {
        if (sequencer != null && sequencer.isOpen()) {
            try {
                // Get synthesizer and master gain control
                Synthesizer synthesizer = MidiSystem.getSynthesizer();
                synthesizer.open();
                
                javax.sound.midi.MidiChannel[] channels = synthesizer.getChannels();
                
                // Set volume for all channels
                for (int i = 0; i < channels.length; i++) {
                    if (channels[i] != null) {
                        channels[i].controlChange(7, (int)(volume * 127.0f));
                    }
                }
            } catch (MidiUnavailableException e) {
                System.err.println("Error setting volume: " + e.getMessage());
            }
        }
    }
    
    public boolean isPlaying() {
        return isPlaying && sequencer != null && sequencer.isRunning();
    }
    
    public void setLooping(boolean loop) {
        this.looping = loop;
        if (sequencer != null && sequencer.isOpen()) {
            sequencer.setLoopCount(loop ? Sequencer.LOOP_CONTINUOUSLY : 0);
        }
    }
}