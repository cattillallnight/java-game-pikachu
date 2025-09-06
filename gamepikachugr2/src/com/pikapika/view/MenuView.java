package com.pikapika.view;

import static com.pikapika.utils.Utils.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;

/**
 * Created by anonymousjp on 5/20/17.
 */
public class MenuView extends JpanelBackground implements ActionListener {

    public final static int TYPE_EASY = 0;
    public final static int TYPE_MEDIUM = 1;
    public final static int TYPE_HARD = 2;
    private JButton btEasy;
    private JButton btMedium;
    private JButton btHard;
    private JButton btSetting;
    private JButton btQuit;
    private JButton btGuide;    // Nút hướng dẫn chơi
    private JButton btAbout;    // Nút giới thiệu thành viên
    private OnClickMenuListener onClickMenuListener;

    public MenuView(String backgroundPath) {
        super(backgroundPath);
        setVisible(false);
        initUI();
    }

    private void initUI() {
        btGuide = new JButton("Hướng dẫn chơi");
        btAbout = new JButton("Giới thiệu thành viên");
        btEasy = new JButton();
        btMedium = new JButton();
        btHard = new JButton();
        btSetting = new JButton();
        btQuit = new JButton();

        btEasy.setText(BT_EASY);
        btMedium.setText(BT_MEDIUM);
        btHard.setText(BT_HARD);
        btSetting.setText(BT_SETTING);
        btQuit.setText(BT_QUIT);

        // Màu sắc cho từng nút
        Color[] colors = {
            new Color(76, 175, 80),    // Xanh lá
            new Color(33, 150, 243),   // Xanh dương
            new Color(255, 152, 0),    // Cam
            new Color(156, 39, 176),   // Tím
            new Color(244, 67, 54),    // Đỏ
            new Color(255, 193, 7),    // Vàng
            new Color(121, 85, 72)     // Nâu
        };
        JButton[] buttons = {btEasy, btMedium, btHard, btSetting, btQuit, btGuide, btAbout};
        String[] tooltips = {
            "Chế độ dễ", "Chế độ trung bình", "Chế độ khó", "Cài đặt", "Thoát game", "Xem hướng dẫn chơi", "Giới thiệu thành viên"
        };
        for (int i = 0; i < buttons.length; i++) {
            JButton btn = buttons[i];
            btn.setBackground(colors[i]);
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 18));
            btn.setFocusPainted(false);
            btn.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
            btn.setToolTipText(tooltips[i]);
            btn.addActionListener(this);
        }

        // Panel nền mờ
        JPanel blurPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setColor(new Color(255,255,255,180));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 40, 40);
                g2.dispose();
            }
        };
        blurPanel.setOpaque(false);
        blurPanel.setLayout(new BoxLayout(blurPanel, BoxLayout.Y_AXIS));
        blurPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));
        blurPanel.setMaximumSize(new Dimension(420, 600));
        blurPanel.setPreferredSize(new Dimension(340, 420));
        blurPanel.setMinimumSize(new Dimension(260, 320));

        // Thêm nút vào blurPanel
        for (JButton btn : buttons) {
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            blurPanel.add(btn);
            blurPanel.add(Box.createVerticalStrut(14));
        }
        blurPanel.add(Box.createVerticalGlue());

        // Căn giữa blurPanel trong MenuView
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 1.0;
        gbc.anchor = GridBagConstraints.CENTER;
        gbc.fill = GridBagConstraints.NONE;
        add(blurPanel, gbc);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        switch (e.getActionCommand()) {
            case BT_EASY:
                if (onClickMenuListener != null) {
                    onClickMenuListener.onNewGameClicked(TYPE_EASY);
                }
                break;
            case BT_MEDIUM:
                if (onClickMenuListener != null) {
                    onClickMenuListener.onNewGameClicked(TYPE_MEDIUM);
                }
                break;
            case BT_HARD:
                if (onClickMenuListener != null) {
                    onClickMenuListener.onNewGameClicked(TYPE_HARD);
                }
                break;
            case BT_SETTING:
                if (onClickMenuListener != null) {
                    onClickMenuListener.onSettingClicked();
                }
                break;
            case BT_QUIT:
                if (onClickMenuListener != null) {
                    onClickMenuListener.onQuitClicked();
                }
                break;
            case "Hướng dẫn chơi":
                if (onClickMenuListener != null) {
                    onClickMenuListener.onGuideClicked();
                }
                break;
            case "Giới thiệu thành viên":
                if (onClickMenuListener != null) {
                    onClickMenuListener.onAboutClicked();
                }
                break;
            default:
                break;
        }
    }

    public interface OnClickMenuListener {
        void onNewGameClicked(int type);
        void onSettingClicked();
        void onQuitClicked();
        void onGuideClicked();
        void onAboutClicked();
    }

    public void setOnClickMenuListener(OnClickMenuListener onClickMenuListener) {
        this.onClickMenuListener = onClickMenuListener;
    }
}