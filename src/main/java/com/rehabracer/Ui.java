package com.rehabracer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

final class Ui {
    private Ui() {}
    static JButton darkButton(String text) {
        JButton b = new JButton(text);
        b.setFont(new Font("Arial", Font.BOLD, 22));
        b.setFocusPainted(false);
        b.setForeground(Color.WHITE);
        b.setBackground(new Color(0,0,0,180));
        b.setOpaque(true);
        b.setBorder(new EmptyBorder(10, 25, 10, 25));
        b.setMaximumSize(new Dimension(540, 54));
        b.setPreferredSize(new Dimension(540, 54));
        b.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { b.setBackground(Color.YELLOW); b.setForeground(Color.BLACK); }
            @Override public void mouseExited(MouseEvent e) { b.setBackground(new Color(0,0,0,180)); b.setForeground(Color.WHITE); }
        });
        return b;
    }
    static JLabel label(String text, int size, Color color) {
        JLabel l = new JLabel(text, SwingConstants.CENTER);
        l.setFont(new Font("Arial", Font.BOLD, size));
        l.setForeground(color);
        l.setAlignmentX(Component.CENTER_ALIGNMENT);
        return l;
    }
    static JPanel translucentBox() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(28, 36, 28, 36));
        JPanel wrapper = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setColor(new Color(0,0,0,145));
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),24,24));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        wrapper.setOpaque(false);
        wrapper.add(p);
        return wrapper;
    }
}
