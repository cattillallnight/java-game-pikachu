package com.pikapika.view;

import javax.swing.*;
import java.awt.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import com.pikapika.utils.AudioPlayer;

public class SettingDialog extends JDialog {
    private JSlider volumeSlider;
    private JLabel lbCurrentScore;
    private JLabel lbHighScore;
    private AudioPlayer bgMusicPlayer;

    public SettingDialog(JFrame parent, int currentScore, int highScore, int volume, AudioPlayer bgMusicPlayer) {
        super(parent, "Cài đặt", true);
        this.bgMusicPlayer = bgMusicPlayer;
        setLayout(new GridLayout(4, 1, 10, 10));
        setSize(350, 220);
        setLocationRelativeTo(parent);

        lbCurrentScore = new JLabel("Điểm hiện tại: " + currentScore);
        lbHighScore = new JLabel("Điểm cao nhất: " + highScore);

        volumeSlider = new JSlider(0, 100, volume);
        volumeSlider.setMajorTickSpacing(20);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        JLabel lbVolume = new JLabel("Âm lượng nhạc:");

        // Thay đổi âm lượng ngay khi kéo
        volumeSlider.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                int v = volumeSlider.getValue();
                if (bgMusicPlayer != null) {
                    bgMusicPlayer.setVolume(v);
                }
            }
        });

        add(lbCurrentScore);
        add(lbHighScore);
        add(lbVolume);
        add(volumeSlider);
    }

    public int getVolume() {
        return volumeSlider.getValue();
    }
}