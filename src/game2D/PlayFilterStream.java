package game2D;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class PlayFilterStream extends AudioInputStream {
    private byte[] adjustedData;
    private float speedFactor; // > 1.0 for faster, < 1.0 for slower
	private ByteArrayInputStream stream;

    public PlayFilterStream(AudioInputStream source, float speedFactor) throws IOException {
        super(new ByteArrayInputStream(new byte[0]), source.getFormat(), source.getFrameLength());
        this.speedFactor = speedFactor;
        byte[] originalData = source.readAllBytes();
        int newLength = (int) (originalData.length / speedFactor);
        adjustedData = new byte[newLength];

        // Simple linear interpolation for speed adjustment
        for (int i = 0; i < newLength; i++) {
            int origIndex = (int) (i * speedFactor);
            if (origIndex < originalData.length) {
                adjustedData[i] = originalData[origIndex];
            }
        }
        this.stream = new ByteArrayInputStream(adjustedData);
        this.frameLength = newLength / source.getFormat().getFrameSize();
    }

    @Override
    public int read() throws IOException {
        return stream.read();
    }

    @Override
    public int read(byte[] b, int off, int len) throws IOException {
        return stream.read(b, off, len);
    }
}