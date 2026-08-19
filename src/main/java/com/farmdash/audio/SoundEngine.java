package com.farmdash.audio;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SoundEngine {
    private static final int SAMPLE_RATE = 22050;
    private final ExecutorService soundPool = Executors.newCachedThreadPool();
    private boolean soundEnabled = true;
    private Clip bgmClip;

    public SoundEngine() {
        startBgmLoop();
    }

    private void playBuffer(byte[] buffer) {
        if (!soundEnabled) return;
        soundPool.submit(() -> {
            try {
                AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, false, false);
                Clip clip = AudioSystem.getClip();
                clip.open(format, buffer, 0, buffer.length);
                FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                gainControl.setValue(-6.0f); // pleasant volume
                clip.start();
            } catch (Exception ignored) {}
        });
    }

    public void playCluck() {
        int length = (int) (SAMPLE_RATE * 0.15); // 150ms
        byte[] buffer = new byte[length];
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double freq = 450 + 200 * Math.sin(t * 80) - (t * 1200);
            buffer[i] = (byte) (Math.sin(2 * Math.PI * freq * t) * 90 * Math.exp(-t * 12));
        }
        playBuffer(buffer);
    }

    public void playEggCollect(int combo) {
        int length = (int) (SAMPLE_RATE * 0.12);
        byte[] buffer = new byte[length];
        double baseFreq = 523.25 * Math.pow(1.12246, Math.min(12, combo % 12)); // C5, D5, E5...
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            buffer[i] = (byte) (Math.sin(2 * Math.PI * baseFreq * t) * 110 * Math.exp(-t * 15));
        }
        playBuffer(buffer);
    }

    public void playJump() {
        int length = (int) (SAMPLE_RATE * 0.20);
        byte[] buffer = new byte[length];
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double freq = 200 + (t * 2200); // upward sweep
            buffer[i] = (byte) (Math.sin(2 * Math.PI * freq * t) * 85 * Math.exp(-t * 6));
        }
        playBuffer(buffer);
    }

    public void playPowerup() {
        int length = (int) (SAMPLE_RATE * 0.40);
        byte[] buffer = new byte[length];
        double[] freqs = {523.25, 659.25, 783.99, 1046.50}; // C5, E5, G5, C6 arpeggio
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            int noteIndex = Math.min(3, (int) (t / 0.10));
            double freq = freqs[noteIndex];
            buffer[i] = (byte) (Math.sin(2 * Math.PI * freq * t) * 95 * Math.exp(-(t % 0.10) * 12));
        }
        playBuffer(buffer);
    }

    public void playCrash() {
        int length = (int) (SAMPLE_RATE * 0.35);
        byte[] buffer = new byte[length];
        java.util.Random rand = new java.util.Random();
        for (int i = 0; i < length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double noise = (rand.nextDouble() - 0.5) * 180;
            double thud = Math.sin(2 * Math.PI * 90 * t) * 100;
            buffer[i] = (byte) ((noise * 0.6 + thud * 0.4) * Math.exp(-t * 8));
        }
        playBuffer(buffer);
    }

    private void startBgmLoop() {
        soundPool.submit(() -> {
            try {
                int length = SAMPLE_RATE * 8; // 8 second background melody loop
                byte[] buffer = new byte[length];

                double[] bassNotes = {130.81, 196.00, 220.00, 174.61}; // C3, G3, A3, F3
                double[] melodyNotes = {
                    523.25, 659.25, 783.99, 880.00, 783.99, 659.25, 523.25, 587.33,
                    659.25, 783.99, 1046.50, 880.00, 783.99, 659.25, 587.33, 523.25
                };

                for (int i = 0; i < length; i++) {
                    double t = (double) i / SAMPLE_RATE;

                    // 1. Walking Bassline
                    int bassIdx = ((int) (t * 2)) % bassNotes.length;
                    double bassFreq = bassNotes[bassIdx];
                    double bassWave = Math.sin(2 * Math.PI * bassFreq * t) * 35;

                    // 2. Offbeat Chord Stabs
                    int beatIndex = (int) (t * 4);
                    double chordWave = 0;
                    if (beatIndex % 2 == 1) {
                        double root = bassNotes[bassIdx] * 2;
                        chordWave = (Math.sin(2 * Math.PI * root * t) + Math.sin(2 * Math.PI * root * 1.25 * t)) * 18;
                    }

                    // 3. Cheerful Lead Whistle Melody
                    int melIdx = ((int) (t * 4)) % melodyNotes.length;
                    double melFreq = melodyNotes[melIdx];
                    double melEnv = Math.exp(-(t % 0.25) * 8); // Plucked envelope
                    double leadWave = Math.sin(2 * Math.PI * melFreq * t) * 30 * melEnv;

                    // 4. Rhythm Percussion Ticks
                    double perc = (Math.sin(t * 1200) * (Math.random() - 0.5) > 0.3 ? 12 : 0);

                    double sum = bassWave + chordWave + leadWave + perc;
                    buffer[i] = (byte) Math.max(-128, Math.min(127, sum));
                }

                AudioFormat format = new AudioFormat(SAMPLE_RATE, 8, 1, false, false);
                bgmClip = AudioSystem.getClip();
                bgmClip.open(format, buffer, 0, buffer.length);
                FloatControl gainControl = (FloatControl) bgmClip.getControl(FloatControl.Type.MASTER_GAIN);
                gainControl.setValue(-10.0f);
                bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            } catch (Exception ignored) {}
        });
    }

    public void cleanup() {
        if (bgmClip != null) {
            bgmClip.stop();
            bgmClip.close();
        }
        soundPool.shutdown();
    }
}
