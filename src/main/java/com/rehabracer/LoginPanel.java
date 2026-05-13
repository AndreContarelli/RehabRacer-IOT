package com.rehabracer;

import javax.swing.*;
import java.awt.*;

import static com.rehabracer.Ui.*;
class LoginPanel extends ScaledImagePanel {
    LoginPanel(GameFrame frame) {
        super(frame.menuBg);
        setLayout(new GridBagLayout());
        JPanel box = translucentBox();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel title = label("DIGITE SEU NOME", 30, Color.WHITE);
        JTextField field = new JTextField(18);
        field.setMaximumSize(new Dimension(420, 48));
        field.setFont(new Font("Arial", Font.BOLD, 24));
        field.setHorizontalAlignment(JTextField.CENTER);
        JButton enter = darkButton("ENTRAR");
        enter.addActionListener(e -> {
            String text = field.getText().trim();
            frame.playerName = text.isEmpty() ? "Jogador" : text;
            frame.showMenu();
        });
        field.addActionListener(e -> enter.doClick());
        box.add(title);
        box.add(Box.createVerticalStrut(18));
        box.add(field);
        box.add(Box.createVerticalStrut(18));
        box.add(enter);
        add(box);
        SwingUtilities.invokeLater(field::requestFocusInWindow);
    }
}
