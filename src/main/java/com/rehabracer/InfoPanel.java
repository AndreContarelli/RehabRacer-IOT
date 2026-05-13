package com.rehabracer;

import javax.swing.*;
import java.awt.*;

import static com.rehabracer.Ui.*;
class InfoPanel extends ScaledImagePanel {
    InfoPanel(GameFrame frame, String title, String[] lines) {
        super(frame.menuBg);
        setLayout(new GridBagLayout());
        JPanel box = translucentBox();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(label(title, 34, Color.WHITE));
        box.add(Box.createVerticalStrut(18));
        for (String line : lines) {
            box.add(label(line, 19, Color.WHITE));
            box.add(Box.createVerticalStrut(8));
        }
        box.add(Box.createVerticalStrut(16));
        JButton back = darkButton("VOLTAR");
        back.addActionListener(e -> frame.showMenu());
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(back);
        add(box);
    }
}
