package com.pikapika.utils;

import javax.sound.sampled.*;
import java.net.URL;

public class AudioPlayer {

    private Clip clip;

    public void playSound(String fileName, boolean loop) {
        try {
            URL url = getClass().getResource(fileName);
            AudioInputStream audioIn = AudioSystem.getAudioInputStream(url);
            clip = AudioSystem.getClip();
            clip.open(audioIn);
            if (loop) {
                clip.loop(Clip.LOOP_CONTINUOUSLY);
            } else {
                clip.start();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public void stop() {
        if (clip != null && clip.isRunning()) {
            clip.stop();
        }
    }

    public void setVolume(int volume) {
        if (clip != null && clip.isOpen()) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            int safeVolume = Math.max(1, Math.min(volume, 100)); // Tránh log(0)
            float dB = (float) (Math.log(safeVolume / 100.0) * 20.0);
            // Giới hạn dB không nhỏ hơn giá trị tối thiểu cho phép
            dB = Math.max(dB, gainControl.getMinimum());
            gainControl.setValue(dB);
        }
    }

    public int getVolume() {
        if (clip != null) {
            FloatControl gainControl = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            float dB = gainControl.getValue();
            int volume = (int) Math.round(Math.pow(10.0, dB / 20.0) * 100);
            return volume;
        }
        return 100;
    }
}
