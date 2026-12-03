package com.example.tictactoe;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/**
 * Synthesizes all game sound effects at runtime (no audio asset files needed).
 * Uses a 16-bit mono PCM AudioTrack and simple sine-wave notes with soft
 * attack/release envelopes to avoid clicks.
 */
public class SoundManager {

    private static final int SAMPLE_RATE = 44100;

    /** Short, friendly blip for placing a mark. */
    public void playMove() {
        play(new double[]{700}, 85, 0.55f);
    }

    /** Ascending victory fanfare (C5–E5–G5–C6). */
    public void playWin() {
        play(new double[]{523.25, 659.25, 783.99, 1046.50}, 155, 0.70f);
    }

    /** Descending low tone when you lose to the computer. */
    public void playLose() {
        play(new double[]{392.00, 329.63, 261.63}, 190, 0.70f);
    }

    /** Neutral double-beep for a draw. */
    public void playDraw() {
        play(new double[]{440.0, 440.0}, 110, 0.55f);
    }

    private void play(double[] freqs, int noteMs, float volume) {
        int gapMs = 40;
        int totalMs = 0;
        for (int i = 0; i < freqs.length; i++) {
            totalMs += noteMs + gapMs;
        }
        int sampleCount = totalMs * SAMPLE_RATE / 1000;
        short[] buf = new short[sampleCount];
        int pos = 0;
        for (double f : freqs) {
            renderNote(buf, pos, f, noteMs, volume);
            pos += (noteMs + gapMs) * SAMPLE_RATE / 1000;
        }
        playBuffer(buf);
    }

    private void renderNote(short[] buf, int start, double freq, int ms, float volume) {
        int count = ms * SAMPLE_RATE / 1000;
        int attack = Math.max(1, count / 40);
        int release = Math.max(1, count / 10);
        for (int i = 0; i < count && start + i < buf.length; i++) {
            double t = (double) i / SAMPLE_RATE;
            double env = 1.0;
            if (i < attack) {
                env = (double) i / attack;
            } else if (i > count - release) {
                env = (double) (count - i) / release;
            }
            double v = Math.sin(2 * Math.PI * freq * t) * volume * env;
            buf[start + i] = (short) (v * Short.MAX_VALUE);
        }
    }

    private void playBuffer(final short[] data) {
        new Thread(() -> {
            try {
                AudioTrack track = new AudioTrack.Builder()
                        .setAudioAttributes(new AudioAttributes.Builder()
                                .setUsage(AudioAttributes.USAGE_GAME)
                                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build())
                        .setAudioFormat(new AudioFormat.Builder()
                                .setSampleRate(SAMPLE_RATE)
                                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                                .build())
                        .setTransferMode(AudioTrack.MODE_STATIC)
                        .setBufferSizeInBytes(data.length * 2)
                        .build();

                track.write(data, 0, data.length);
                track.play();

                long playMs = (long) (data.length / (double) SAMPLE_RATE * 1000) + 80;
                Thread.sleep(playMs);
                track.release();
            } catch (Exception ignored) {
            }
        }).start();
    }
}
