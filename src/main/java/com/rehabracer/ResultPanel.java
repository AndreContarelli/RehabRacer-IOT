package com.rehabracer;

import javax.swing.*;
import java.awt.*;

import static com.rehabracer.Ui.*;
class ResultPanel extends ScaledImagePanel {
    ResultPanel(GameFrame frame, int score, boolean win, Phase phase) {
        super(frame.menuBg);
        setLayout(new GridBagLayout());
        JPanel box = translucentBox();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(label(win ? "FASE CONCLUÍDA!" : "FIM DE JOGO", 34, Color.WHITE));
        if (win && frame.trophyImg != null) {
            box.add(Box.createVerticalStrut(8));
            box.add(trophyLabel(frame));
        }
        box.add(Box.createVerticalStrut(12));
        box.add(label("Pontuação: " + score, 24, Color.WHITE));
        box.add(label("Jogador: " + frame.playerName, 20, Color.WHITE));
        box.add(Box.createVerticalStrut(20));
        JButton again = darkButton("JOGAR NOVAMENTE");
        JButton menu = darkButton("MENU PRINCIPAL");
        again.addActionListener(e -> frame.startGame(phase));
        menu.addActionListener(e -> frame.showMenu());
        again.setAlignmentX(Component.CENTER_ALIGNMENT);
        menu.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(again);
        box.add(Box.createVerticalStrut(10));
        box.add(menu);
        add(box);
    }

    JLabel trophyLabel(GameFrame frame) {
        int imgW = 190;
        int imgH = (int)(imgW * (frame.trophyImg.getHeight() / (double) frame.trophyImg.getWidth()));
        Image scaled = frame.trophyImg.getScaledInstance(imgW, imgH, Image.SCALE_SMOOTH);
        JLabel trophy = new JLabel(new ImageIcon(scaled));
        trophy.setAlignmentX(Component.CENTER_ALIGNMENT);
        return trophy;
    }
}
