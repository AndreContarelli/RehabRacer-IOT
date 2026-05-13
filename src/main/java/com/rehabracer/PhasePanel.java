package com.rehabracer;

import javax.swing.*;
import java.awt.*;

import static com.rehabracer.Ui.*;
class PhasePanel extends ScaledImagePanel {
    PhasePanel(GameFrame frame) {
        super(frame.menuBg);
        setLayout(new GridBagLayout());
        JPanel box = translucentBox();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(label("SELECIONAR FASE", 34, Color.WHITE));
        box.add(Box.createVerticalStrut(16));
        JButton f1 = darkButton("FASE 1 - RIO CALMO");
        JButton f2 = darkButton("FASE 2 - CORREDEIRAS");
        JButton f3 = darkButton("FASE 3 - TEMPESTADE");
        JButton back = darkButton("VOLTAR");
        f1.addActionListener(e -> frame.startGame(Phase.CALM));
        f2.addActionListener(e -> frame.startGame(Phase.RAPIDS));
        f3.addActionListener(e -> frame.startGame(Phase.STORM));
        back.addActionListener(e -> frame.showMenu());
        for (JButton b : new JButton[]{f1, f2, f3, back}) {
            b.setAlignmentX(Component.CENTER_ALIGNMENT);
            box.add(b);
            box.add(Box.createVerticalStrut(10));
        }
        add(box);
    }
}
