package game2D;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class FadeFilterStream extends AudioInputStream {
    private byte[] fadedData;
	private ByteArrayInputStream stream;

    public FadeFilterStream(AudioInputStream source) throws IOException {
        super(new ByteArrayInputStream(new byte[0]), source.getFormat(), source.getFrameLength());
        byte[] originalData = source.readAllBytes();
        fadedData = new byte[originalData.length];
        int fadeLength = originalData.length / 4; // Fade in/out over first and last quarter

        for (int i = 0; i < originalData.length; i++) {
            float amplitude;
            if (i < fadeLength) {
                // Fade in
                amplitude = (float) i / fadeLength;
            } else if (i > originalData.length - fadeLength) {
                // Fade out
                amplitude = (float) (originalData.length - i) / fadeLength;
            } else {
                amplitude = 1.0f;
            }
            fadedData[i] = (byte) (originalData[i] * amplitude);
        }
        this.stream = new ByteArrayInputStream(fadedData);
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