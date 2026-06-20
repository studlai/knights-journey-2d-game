package game2D;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class EchoFilterStream extends AudioInputStream {
    private byte[] echoedData;
	private ByteArrayInputStream stream;
    private static final float ECHO_DELAY = 0.2f; // Delay in seconds
    private static final float ECHO_AMPLITUDE = 0.6f; // Echo volume (0.0 to 1.0)

    public EchoFilterStream(AudioInputStream source) throws IOException {
        super(new ByteArrayInputStream(new byte[0]), source.getFormat(), source.getFrameLength());
        byte[] originalData = source.readAllBytes();
        AudioFormat format = source.getFormat();
        int bytesPerFrame = format.getFrameSize();
        int sampleRate = (int) format.getSampleRate();
        int delaySamples = (int) (ECHO_DELAY * sampleRate) * bytesPerFrame;

        echoedData = new byte[originalData.length + delaySamples];
        System.arraycopy(originalData, 0, echoedData, 0, originalData.length);

        // Add echo
        for (int i = 0; i < originalData.length; i++) {
            int echoIndex = i + delaySamples;
            if (echoIndex < echoedData.length) {
                echoedData[echoIndex] = (byte) (echoedData[echoIndex] + (originalData[i] * ECHO_AMPLITUDE));
            }
        }
        this.stream = new ByteArrayInputStream(echoedData);
        this.frameLength = echoedData.length / bytesPerFrame;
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