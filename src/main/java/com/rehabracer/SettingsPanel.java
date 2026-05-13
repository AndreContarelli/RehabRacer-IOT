package com.rehabracer;

import javax.swing.*;
import java.awt.*;



import static com.rehabracer.Ui.*;
class SettingsPanel extends ScaledImagePanel {
    SettingsPanel(GameFrame frame) {
        super(frame.menuBg);
        setLayout(new GridBagLayout());

        JPanel box = translucentBox();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));

        JLabel title = label("CONFIGURAÇÕES", 34, Color.WHITE);
        box.add(title);
        box.add(Box.createVerticalStrut(18));

        JLabel volumeLabel = label("Volume da música: " + frame.musicVolume + "%", 22, Color.WHITE);
        JSlider volumeSlider = new JSlider(0, 100, frame.musicVolume);
        volumeSlider.setMaximumSize(new Dimension(460, 55));
        volumeSlider.setOpaque(true);
        volumeSlider.setBackground(new Color(20, 20, 20, 220));
        volumeSlider.setMajorTickSpacing(25);
        volumeSlider.setMinorTickSpacing(5);
        volumeSlider.setPaintTicks(true);
        volumeSlider.setPaintLabels(true);
        volumeSlider.setForeground(Color.WHITE);
        volumeSlider.addChangeListener(e -> {
            int value = volumeSlider.getValue();
            volumeLabel.setText("Volume da música: " + value + "%");
            frame.setMusicVolume(value);
        });

        JCheckBox muteBox = new JCheckBox("Mutar música");
        muteBox.setFont(new Font("Arial", Font.BOLD, 22));
        muteBox.setForeground(Color.WHITE);
        muteBox.setOpaque(false);
        muteBox.setSelected(frame.musicMuted);
        muteBox.setAlignmentX(Component.CENTER_ALIGNMENT);
        muteBox.addActionListener(e -> frame.setMusicMuted(muteBox.isSelected()));

        JButton back = darkButton("VOLTAR");
        back.addActionListener(e -> frame.showMenu());
        back.setAlignmentX(Component.CENTER_ALIGNMENT);

        volumeLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        volumeSlider.setAlignmentX(Component.CENTER_ALIGNMENT);

        box.add(volumeLabel);
        box.add(Box.createVerticalStrut(8));
        box.add(volumeSlider);
        box.add(Box.createVerticalStrut(16));
        box.add(muteBox);
        box.add(Box.createVerticalStrut(22));
        box.add(back);

        add(box);
    }
}
