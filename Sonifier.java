package sortlab;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.SourceDataLine;
import java.util.HashMap;
import java.util.Random;

/**
 * Module 6 - User Interface & Control Layer
 * Sound: plays a short tone matching the element being processed.
 */

class Sonifier {

    static final float RATE = 22050f;

    SourceDataLine line;
    boolean failed = false;
    final java.util.HashMap<Integer, byte[]> cache = new java.util.HashMap<>();

    void play(double ratio, int millis, boolean penguin) {

        if (failed) {
            return;
        }

        try {
            if (line == null) {
                AudioFormat format = new AudioFormat(RATE, 16, 1, true, false);
                line = AudioSystem.getSourceDataLine(format);
                line.open(format, 8192);
                line.start();
            }

            int bucket = (int) Math.round(Math.max(0, Math.min(1, ratio)) * 31);
            int length = penguin ? Math.max(45, Math.min(90, millis)) : millis;
            int key = (penguin ? 1 << 20 : 0) | (length << 6) | bucket;

            // Every sound is built once and reused, so a step costs no allocation.
            byte[] buffer = cache.get(key);
            if (buffer == null) {
                buffer = penguin ? penguinCall(bucket / 31.0, length) : tone(bucket / 31.0, length);
                cache.put(key, buffer);
            }

            // Never block the animation thread waiting for the sound card.
            if (line.available() >= buffer.length) {
                line.write(buffer, 0, buffer.length);
            }

        } catch (Exception | Error unavailable) {
            failed = true;
        }
    }

    static byte[] tone(double ratio, int millis) {
        int samples = (int) (RATE / 1000.0 * millis);
        byte[] buffer = new byte[samples * 2];
        double frequency = 180 + ratio * 1100;

        for (int i = 0; i < samples; i++) {
            double envelope = Math.min(1.0, Math.min(i / 120.0, (samples - i) / 120.0));
            short value = (short) (Math.sin(2 * Math.PI * frequency * i / RATE) * 8000 * envelope);
            buffer[2 * i] = (byte) (value & 0xff);
            buffer[2 * i + 1] = (byte) ((value >> 8) & 0xff);
        }
        return buffer;
    }

    /** A short falling "wak": swept pitch + vibrato + harmonics + a little rasp. */
    static byte[] penguinCall(double ratio, int millis) {
        int samples = (int) (RATE / 1000.0 * millis);
        byte[] buffer = new byte[samples * 2];
        Random noise = new Random(7);
        double base = 380 + ratio * 620;
        double phase = 0;

        for (int i = 0; i < samples; i++) {
            double t = i / (double) samples;
            double vibrato = 1 + 0.04 * Math.sin(2 * Math.PI * 35 * t * millis / 1000.0);
            double frequency = base * (1.35 - 0.45 * t) * vibrato;
            phase += 2 * Math.PI * frequency / RATE;
            double wave = Math.sin(phase) + 0.5 * Math.sin(2 * phase) + 0.3 * Math.sin(3 * phase)
                    + (noise.nextDouble() - 0.5) * 0.25;
            double envelope = Math.min(1.0, t / 0.08) * Math.exp(-3.0 * t);
            short value = (short) (wave / 1.8 * 9000 * envelope);
            buffer[2 * i] = (byte) (value & 0xff);
            buffer[2 * i + 1] = (byte) ((value >> 8) & 0xff);
        }
        return buffer;
    }
}
