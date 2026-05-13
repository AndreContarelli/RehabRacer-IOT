package com.rehabracer;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
class ScaledImagePanel extends JPanel {
    final BufferedImage bg;
    ScaledImagePanel(BufferedImage bg) {
        this.bg = bg;
        setOpaque(true);
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        if (bg != null) g2.drawImage(bg, 0, 0, getWidth(), getHeight(), null);
        else {
            g2.setColor(Color.BLACK);
            g2.fillRect(0, 0, getWidth(), getHeight());
        }
        g2.dispose();
    }
}
