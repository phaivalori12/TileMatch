package tilematch.util;

import java.io.File;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineEvent;

public class SoundManager {
    private static Clip bgmClip;
    private static boolean muted = false;

    public static void playBGM(float volumeDb) {
        if (muted) {
            return;
        }

        // Jika BGM sudah berjalan, cukup ubah volumenya tanpa mengulang dari awal
        if (bgmClip != null && bgmClip.isRunning()) {
            setClipVolume(bgmClip, volumeDb);
            return;
        }

        stopBGM();

        File file = new File("assets/sounds/bgm.wav");
        if (!file.exists()) {
            return;
        }

        try {
            AudioInputStream rawStream = AudioSystem.getAudioInputStream(file);
            AudioInputStream pcmStream = toPcm16(rawStream);
            bgmClip = AudioSystem.getClip();
            bgmClip.open(pcmStream);
            setClipVolume(bgmClip, volumeDb);
            bgmClip.loop(Clip.LOOP_CONTINUOUSLY);
            bgmClip.start();
        } catch (Exception e) {
            System.err.println("Gagal memutar BGM: " + e.getMessage());
        }
    }

    public static void stopBGM() {
        if (bgmClip != null) {
            try {
                bgmClip.stop();
                bgmClip.close();
            } catch (Exception e) {
                // Abaikan
            }
            bgmClip = null;
        }
    }

    // SFX dijalankan di thread terpisah supaya klik tombol tidak menunggu proses buka file audio
    public static void playSFX(String fileName) {
        if (muted) {
            return;
        }
        Thread t = new Thread(new SfxTask(fileName), "sfx-thread");
        t.setDaemon(true); // tidak menahan aplikasi saat ditutup
        t.start();
    }

    // Tugas yang dijalankan di thread terpisah
    private static class SfxTask implements Runnable {
        private final String fileName;

        SfxTask(String fileName) {
            this.fileName = fileName;
        }

        @Override
        public void run() {
            File file = new File("assets/sounds/" + fileName);
            if (!file.exists()) {
                return;
            }
            try {
                AudioInputStream rawStream = AudioSystem.getAudioInputStream(file);
                AudioInputStream pcmStream = toPcm16(rawStream);
                Clip clip = AudioSystem.getClip();
                clip.open(pcmStream);
                setClipVolume(clip, -6.0f);
                clip.addLineListener(event -> {
                    if (event.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception e) {
                System.err.println("Gagal memutar SFX (" + fileName + "): " + e.getMessage());
            }
        }
    }

    private static AudioInputStream toPcm16(AudioInputStream source) {
        AudioFormat baseFormat = source.getFormat();
        if (baseFormat.getEncoding() == AudioFormat.Encoding.PCM_SIGNED && baseFormat.getSampleSizeInBits() == 16) {
            return source;
        }
        AudioFormat decodedFormat = new AudioFormat(
            AudioFormat.Encoding.PCM_SIGNED,
            baseFormat.getSampleRate(),
            16,
            baseFormat.getChannels(),
            baseFormat.getChannels() * 2,
            baseFormat.getSampleRate(),
            false
        );
        return AudioSystem.getAudioInputStream(decodedFormat, source);
    }

    private static void setClipVolume(Clip clip, float volumeDb) {
        if (clip != null && clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float clamped = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), volumeDb));
            gain.setValue(clamped);
        }
    }

    public static void setMuted(boolean isMuted) {
        muted = isMuted;
        if (muted) {
            stopBGM();
        }
    }

    public static boolean isMuted() {
        return muted;
    }
}