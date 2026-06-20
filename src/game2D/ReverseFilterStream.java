package game2D;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioFormat;
import java.io.ByteArrayInputStream;
import java.io.IOException;

public class ReverseFilterStream extends AudioInputStream {
    private byte[] reversedData;
	private ByteArrayInputStream stream;

    public ReverseFilterStream(AudioInputStream source) throws IOException {
        super(new ByteArrayInputStream(new byte[0]), source.getFormat(), source.getFrameLength());
        byte[] originalData = source.readAllBytes();
        reversedData = new byte[originalData.length];
        
        // Reverse the byte array
        for (int i = 0; i < originalData.length; i++) {
            reversedData[i] = originalData[originalData.length - 1 - i];
        }
        this.stream = new ByteArrayInputStream(reversedData);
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