package com.rehabracer;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import static com.rehabracer.Ui.*;
class HistoryPanel extends ScaledImagePanel {
    HistoryPanel(GameFrame frame) {
        super(frame.menuBg);
        setLayout(new GridBagLayout());
        JPanel box = translucentBox();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.add(label("HISTÓRICO", 34, Color.WHITE));
        box.add(Box.createVerticalStrut(12));
        List<String> entries = frame.scoreStore.readAll();
        if (entries.isEmpty()) box.add(label("Nenhuma pontuação registrada ainda.", 20, Color.WHITE));
        else for (String s : entries) box.add(label(s, 17, Color.WHITE));
        box.add(Box.createVerticalStrut(18));
        JButton back = darkButton("VOLTAR");
        back.addActionListener(e -> frame.showMenu());
        back.setAlignmentX(Component.CENTER_ALIGNMENT);
        box.add(back);
        add(box);
    }
}
