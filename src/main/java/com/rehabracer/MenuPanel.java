package com.rehabracer;

import java.awt.*;
import java.awt.event.*;
/**
 * Menu principal com opções visíveis e clicáveis.
 *
 * A imagem menu.png continua sendo usada como fundo completo. As opções
 * são desenhadas por cima, na posição do print de referência: abaixo da
 * logo, no lado esquerdo da tela. Isso evita o problema anterior em que
 * só havia áreas invisíveis clicáveis.
 */
class MenuPanel extends ScaledImagePanel {
    final GameFrame frame;
    int hovered = -1;
    final String[] labels = {
            "▶  INICIAR JOGO",
            "⚑  SELECIONAR FASE",
            "▮  HISTÓRICO",
            "?  COMO JOGAR",
            "⚙  CONFIGURAÇÕES",
            "↪  SAIR"
    };

    MenuPanel(GameFrame frame) {
        super(frame.menuBg);
        this.frame = frame;
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        addMouseMotionListener(new MouseMotionAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int old = hovered;
                hovered = buttonAt(e.getX(), e.getY(), getWidth(), getHeight());
                if (old != hovered) repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override public void mouseExited(MouseEvent e) {
                hovered = -1;
                repaint();
            }

            @Override public void mouseClicked(MouseEvent e) {
                int item = buttonAt(e.getX(), e.getY(), getWidth(), getHeight());
                if (item == 0) frame.startGame(Phase.FREE);
                else if (item == 1) frame.showPhaseSelect();
                else if (item == 2) frame.showHistory();
                else if (item == 3) frame.showHowToPlay();
                else if (item == 4) frame.showSettings();
                else if (item == 5) frame.dispose();
            }
        });
    }

    Rectangle buttonRect(int index, int w, int h) {
        int bw = (int)(w * 0.37);
        int bh = Math.max(38, (int)(h * 0.078));
        int bx = (int)(w * 0.065);
        int firstY = (int)(h * 0.405);
        int gap = Math.max(8, (int)(h * 0.018));
        int by = firstY + index * (bh + gap);
        return new Rectangle(bx, by, bw, bh);
    }

    int buttonAt(int mx, int my, int w, int h) {
        for (int i = 0; i < labels.length; i++) {
            if (buttonRect(i, w, h).contains(mx, my)) return i;
        }
        return -1;
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();

        for (int i = 0; i < labels.length; i++) {
            Rectangle r = buttonRect(i, w, h);
            boolean over = i == hovered;

            g2.setColor(over ? new Color(245, 190, 0, 235) : new Color(0, 0, 0, 150));
            g2.fillRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            g2.setStroke(new BasicStroke(Math.max(2f, w / 500f)));
            g2.setColor(new Color(225, 145, 0, 230));
            g2.drawRoundRect(r.x, r.y, r.width, r.height, 10, 10);

            int fontSize = Math.max(18, (int)(h * 0.038));
            g2.setFont(new Font("Arial", Font.BOLD, fontSize));
            FontMetrics fm = g2.getFontMetrics();
            g2.setColor(over ? Color.BLACK : new Color(235, 225, 205));
            int tx = r.x + (int)(r.width * 0.08);
            int ty = r.y + (r.height - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(labels[i], tx, ty);
        }

        g2.dispose();
    }
}
