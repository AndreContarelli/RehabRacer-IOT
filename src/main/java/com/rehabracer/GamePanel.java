package com.rehabracer;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import java.util.*;
class GamePanel extends JPanel implements ActionListener, KeyListener {
    final GameFrame frame;
    final Phase phase;
    final javax.swing.Timer timer = new javax.swing.Timer(16, this);
    final Random random = new Random();
    final java.util.List<Obstacle> obstacles = new ArrayList<>();
    static final double OBSTACLE_DENSITY = 0.90; // Exibe 10% menos obstaculos.
    static final Color BRAKE_BAR_COLOR = new Color(255, 80, 190);

    // Contagem inicial: exibe a mensagem por 3 segundos antes do jogo começar.
    final long countdownStart = System.currentTimeMillis();
    boolean countdownFinished = false;
    long peleIntroStart = 0;
    boolean peleIntroFinished = false;

    int score = 0;
    int life = 100;
    double cadence = 0;
    double brakeCadence = 0;
    boolean brakingMode = false;

    // Distância percorrida em metros. Avança com pedaladas e retrocede sem pedaladas.
    double distanceMeters = 0;

    // Tempo atual pedalando e recorde máximo de tempo pedalando sem parar.
    double currentPedalTime = 0;
    double bestPedalTime = 0;

    // Posição normalizada do barco: 0.0 a 1.0
    double boatX = 0.5;
    double boatY = 0.72;

    // Offset do fundo de água. Positivo/negativo controla o loop da água.
    double bgOffset = 0;

    long lastRockSpawn = 0;
    long toxicUntil = 0;
    double islandPushVelocity = 0;
    boolean islandPushing = false;
    boolean trophyFinale = false;
    long completionAnimationStart = 0;
    boolean completionAnimationActive = false;
    boolean left, right;

    GamePanel(GameFrame frame, Phase phase) {
        this.frame = frame;
        this.phase = phase;
        setFocusable(true);
        addKeyListener(this);
        timer.start();
        SwingUtilities.invokeLater(this::requestFocusInWindow);
    }

    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);

        int w = Math.max(1, getWidth());
        int h = Math.max(1, getHeight());

        drawScrollingWater(g2, w, h);

        boolean toxicActive = System.currentTimeMillis() < toxicUntil;
        for (Obstacle o : obstacles) {
            BufferedImage obstacleImg;
            if (o.type == ObstacleType.TROPHY) {
                obstacleImg = frame.trophyImg;
            } else if (o.type == ObstacleType.ISLAND) {
                obstacleImg = frame.islandImg;
            } else if (o.type == ObstacleType.BARREL) {
                obstacleImg = frame.barrelImg;
            } else {
                obstacleImg = toxicActive && frame.toxicRockImg != null ? frame.toxicRockImg : frame.rockImg;
            }

            if (obstacleImg != null) {
                g2.drawImage(obstacleImg, o.x, o.y, o.w, o.h, null);
            } else {
                g2.setColor(o.type == ObstacleType.TROPHY ? new Color(245, 200, 45) : (o.type == ObstacleType.ISLAND ? new Color(40, 150, 40) : (o.type == ObstacleType.BARREL ? new Color(80, 180, 30) : (toxicActive ? new Color(40, 210, 30) : new Color(130, 130, 130)))));
                g2.fillRoundRect(o.x, o.y, o.w, o.h, 20, 20);
            }
        }

        Rectangle boatRect = currentBoatRect();
        BufferedImage activeBoat = System.currentTimeMillis() < toxicUntil && frame.toxicBoatImg != null ? frame.toxicBoatImg : frame.boatImg;
        if (activeBoat != null) {
            g2.drawImage(activeBoat, boatRect.x, boatRect.y, boatRect.width, boatRect.height, null);
        } else {
            g2.setColor(Color.BLUE);
            g2.fillRoundRect(boatRect.x, boatRect.y, boatRect.width, boatRect.height, 20, 20);
        }

        g2.setFont(new Font("Arial", Font.BOLD, 20));
        g2.setColor(Color.WHITE);

        g2.drawString("Vida: " + life, 20, 30);
        g2.drawString("Pontos: " + score, 20, 60);
        String distanceText = phase.targetMeters > 0
                ? "Distância: " + (int)Math.max(0, distanceMeters) + " / " + phase.targetMeters + " m"
                : "Distância: " + (int)Math.max(0, distanceMeters) + " m";
        g2.drawString(distanceText, 20, 90);
        String cadenceText = brakingMode && brakeCadence > 1
                ? "Freio: " + (int) brakeCadence
                : "Cadência: " + (int) cadence;
        g2.drawString(cadenceText, 20, 120);

        String recordText = phase == Phase.FREE
                ? "MODO LIVRE | RECORDE: " + formatSeconds(bestPedalTime)
                : "RECORDE: " + formatSeconds(bestPedalTime);
        Font oldHudFont = g2.getFont();
        g2.setFont(new Font("Arial", Font.BOLD, Math.max(22, w / 48)));
        FontMetrics recordFm = g2.getFontMetrics();
        g2.drawString(recordText, (w - recordFm.stringWidth(recordText)) / 2, 34);
        g2.setFont(oldHudFont);

        g2.drawString("ESPAÇO/CIMA = avançar | BAIXO = frear | A/D ou SETAS = direção | ESC = finalizar", 20, h - 20);

        if (!countdownFinished) {
            drawCountdownOverlay(g2, w, h);
        } else if (!peleIntroFinished) {
            drawPeleIntroOverlay(g2, w, h);
        } else if (completionAnimationActive) {
            drawCompletionOverlay(g2, w, h);
        }

        // Barra visual de cadência
        int barX = Math.max(20, w - 250);
        int barY = 40;
        g2.setColor(Color.DARK_GRAY);
        g2.fillRect(barX, barY, 210, 20);

        boolean drawingBrake = brakingMode && brakeCadence > 1;
        double activeCadence = drawingBrake ? brakeCadence : cadence;
        Color barColor = drawingBrake ? BRAKE_BAR_COLOR : getCadenceColor();
        int fillW = (int)Math.min(210, activeCadence * 2.1);
        g2.setColor(barColor);
        if (drawingBrake) {
            g2.fillRect(barX + 210 - fillW, barY, fillW, 20);
        } else {
            g2.fillRect(barX, barY, fillW, 20);
        }
        g2.setColor(Color.WHITE);
        g2.drawRect(barX, barY, 210, 20);

        g2.dispose();
    }

    void drawCountdownOverlay(Graphics2D g2, int w, int h) {
        long elapsedMs = System.currentTimeMillis() - countdownStart;
        int remaining = 3 - (int)(elapsedMs / 1000);
        if (remaining < 1) remaining = 1;

        Composite oldComposite = g2.getComposite();
        Font oldFont = g2.getFont();
        Color oldColor = g2.getColor();

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.72f));
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, w, h);
        g2.setComposite(oldComposite);

        String message = "Ajude Neymar a trazer o Hexa";
        String count = String.valueOf(remaining);

        Font messageFont = new Font("Arial", Font.BOLD, Math.max(36, w / 22));
        Font countFont = new Font("Arial", Font.BOLD, Math.max(90, w / 7));

        g2.setFont(messageFont);
        FontMetrics fmMsg = g2.getFontMetrics();
        int msgX = (w - fmMsg.stringWidth(message)) / 2;
        int msgY = h / 2 - 70;

        g2.setColor(new Color(255, 215, 0));
        g2.drawString(message, msgX, msgY);

        g2.setFont(countFont);
        FontMetrics fmCount = g2.getFontMetrics();
        int countX = (w - fmCount.stringWidth(count)) / 2;
        int countY = h / 2 + 90;

        g2.setColor(Color.WHITE);
        g2.drawString(count, countX, countY);

        g2.setFont(oldFont);
        g2.setColor(oldColor);
    }

    void drawPeleIntroOverlay(Graphics2D g2, int w, int h) {
        if (peleIntroStart == 0) peleIntroStart = System.currentTimeMillis();
        drawAnimatedImageOverlay(g2, w, h, frame.peleImg, "Conquiste o hexa", peleIntroStart, 0.58f);
    }

    void drawCompletionOverlay(Graphics2D g2, int w, int h) {
        drawAnimatedImageOverlay(g2, w, h, frame.congratulationsImg, "", completionAnimationStart, 0.72f);
    }

    void drawAnimatedImageOverlay(Graphics2D g2, int w, int h, BufferedImage image, String msg, long startMs, float imageHeightRatio) {
        long elapsed = System.currentTimeMillis() - startMs;

        float alpha;
        if (elapsed < 700) {
            alpha = elapsed / 700f;
        } else if (elapsed > 2300) {
            alpha = Math.max(0f, (3000f - elapsed) / 700f);
        } else {
            alpha = 1f;
        }

        Composite oldComposite = g2.getComposite();
        Font oldFont = g2.getFont();
        Color oldColor = g2.getColor();

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.70f * alpha));
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, w, h);

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

        int imgH = (int)(h * imageHeightRatio);
        int imgW = imgH;
        if (image != null) {
            imgW = (int)(imgH * (image.getWidth() / (double) image.getHeight()));
        }

        int maxW = (int)(w * 0.92);
        if (imgW > maxW) {
            imgW = maxW;
            if (image != null) {
                imgH = (int)(imgW * (image.getHeight() / (double) image.getWidth()));
            }
        }

        double scalePulse = 0.88 + 0.12 * Math.min(1.0, elapsed / 700.0);
        imgW = (int)(imgW * scalePulse);
        imgH = (int)(imgH * scalePulse);

        int imgX = (w - imgW) / 2;
        int imgY = msg == null || msg.isEmpty() ? (h - imgH) / 2 : (int)(h * 0.12f);

        if (image != null) {
            g2.drawImage(image, imgX, imgY, imgW, imgH, null);
        }

        if (msg != null && !msg.isEmpty()) {
            Font msgFont = new Font("Arial", Font.BOLD, Math.max(24, w / 38));
            g2.setFont(msgFont);
            FontMetrics fm = g2.getFontMetrics();
            int msgX = (w - fm.stringWidth(msg)) / 2;
            int msgY = imgY + imgH + fm.getHeight() + 10;

            g2.setColor(new Color(255, 215, 0));
            g2.drawString(msg, msgX, msgY);
        }

        g2.setComposite(oldComposite);
        g2.setFont(oldFont);
        g2.setColor(oldColor);
    }

    String formatSeconds(double seconds) {
        return String.format(Locale.US, "%.1fs", seconds);
    }

    Color getCadenceColor() {
        if (cadence >= 70) return Color.GREEN;
        if (cadence >= 35) return Color.YELLOW;
        return Color.RED;
    }

    int pointsForCurrentCadenceAfterPedal() {
        if (cadence >= 100) return 25; // limite máximo da barra
        if (cadence >= 70) return 1;   // verde
        if (cadence >= 35) return 5;   // amarelo
        return 10;                     // vermelho
    }

    void drawScrollingWater(Graphics2D g2, int w, int h) {
        if (frame.waterBg == null) {
            g2.setColor(new Color(0, 70, 150));
            g2.fillRect(0, 0, w, h);
            return;
        }

        boolean isToxic = System.currentTimeMillis() < toxicUntil;

        BufferedImage bg1;
        BufferedImage bg2;

        if (isToxic) {
            // Durante o efeito tóxico, os fundos normais da fase são substituídos
            // por BackgroundToxic.png e BackgroundToxic2.png.
            bg1 = frame.waterToxicBg != null ? frame.waterToxicBg : frame.waterBg;
            bg2 = frame.waterToxicBg2 != null ? frame.waterToxicBg2 : bg1;
        } else if (phase == Phase.RAPIDS) {
            // Fase 2: Fase2.png primeiro, depois Fase2.1.png.
            bg1 = frame.fase2Bg != null ? frame.fase2Bg : frame.waterBg;
            bg2 = frame.fase2Bg2 != null ? frame.fase2Bg2 : bg1;
        } else if (phase == Phase.STORM) {
            // Fase 3: Fase3.png primeiro, depois Fase3.1.png.
            bg1 = frame.fase3Bg != null ? frame.fase3Bg : frame.waterBg;
            bg2 = frame.fase3Bg2 != null ? frame.fase3Bg2 : bg1;
        } else {
            // Fase 1: mantém Background.png e depois Background2.png.
            bg1 = frame.waterBg;
            bg2 = frame.waterBg2 != null ? frame.waterBg2 : frame.waterBg;
        }

        int imgW = bg1.getWidth();
        int imgH = bg1.getHeight();

        double scale = Math.max(w / (double) imgW, h / (double) imgH);
        int drawW = (int)Math.ceil(imgW * scale);
        int drawH = (int)Math.ceil(imgH * scale);
        int drawX = (w - drawW) / 2;

        int cycleH = drawH * 2;
        int offset = (int)(bgOffset % cycleH);
        if (offset < 0) offset += cycleH;

        for (int y = -cycleH + offset; y < h + cycleH; y += cycleH) {
            g2.drawImage(bg1, drawX, y, drawW, drawH, null);
            g2.drawImage(bg2, drawX, y + drawH, drawW, drawH, null);
        }
    }

    void spawnObstacle() {
        int w = Math.max(1, getWidth());

        ObstacleType type = chooseObstacleType();

        int obstacleW;
        int obstacleH;

        if (type == ObstacleType.ISLAND) {
            /*
             * Ilha aparece menos no início. Conforme o usuário avança,
             * ela aparece um pouco mais e pode variar de tamanho.
             */
            double progress = getPhaseProgress();
            double sizeFactor = 0.34 + random.nextDouble() * (0.10 + progress * 0.16);
            obstacleW = Math.max(300, (int)(w * sizeFactor));
            obstacleH = Math.max(155, (int)(obstacleW * 0.50));
        } else if (type == ObstacleType.BARREL) {
            obstacleW = Math.max(70, (int)(w * 0.075));
            obstacleH = Math.max(85, (int)(obstacleW * 1.18));
        } else {
            // Pedras 2x maiores.
            obstacleW = Math.max(190, (int)(w * 0.26));
            obstacleH = Math.max(110, (int)(obstacleW * 0.45));
        }

        /*
         * Nenhum obstáculo deve nascer em cima de outro.
         * Tentamos algumas posições horizontais e só adicionamos se houver espaço.
         */
        for (int attempt = 0; attempt < 18; attempt++) {
            int x = random.nextInt(Math.max(1, w - obstacleW));
            Rectangle candidate = new Rectangle(x, -obstacleH, obstacleW, obstacleH);

            if (!overlapsAnyObstacle(candidate)) {
                obstacles.add(new Obstacle(x, -obstacleH, obstacleW, obstacleH, type));
                return;
            }
        }
    }

    void startTrophyFinale() {
        if (phase.targetMeters <= 0 || trophyFinale) return;
        trophyFinale = true;
        distanceMeters = phase.targetMeters;
        obstacles.clear();
        spawnTrophy();
    }

    void spawnTrophy() {
        int panelW = Math.max(1, getWidth());
        int panelH = Math.max(1, getHeight());
        int trophyH = Math.max(95, (int)(panelH * 0.24));
        int trophyW = trophyH;

        if (frame.trophyImg != null) {
            trophyW = (int)(trophyH * (frame.trophyImg.getWidth() / (double) frame.trophyImg.getHeight()));
        }

        int maxW = Math.max(90, (int)(panelW * 0.42));
        if (trophyW > maxW) {
            trophyW = maxW;
            if (frame.trophyImg != null) {
                trophyH = (int)(trophyW * (frame.trophyImg.getHeight() / (double) frame.trophyImg.getWidth()));
            }
        }

        int x = random.nextInt(Math.max(1, panelW - trophyW));
        obstacles.add(new Obstacle(x, -trophyH, trophyW, trophyH, ObstacleType.TROPHY));
    }

    boolean hasTrophyObstacle() {
        for (Obstacle o : obstacles) {
            if (o.type == ObstacleType.TROPHY) return true;
        }
        return false;
    }

    void startCompletionAnimation() {
        completionAnimationActive = true;
        completionAnimationStart = System.currentTimeMillis();
        obstacles.clear();
        cadence = 0;
        brakeCadence = 0;
        brakingMode = false;
        islandPushing = false;
        left = false;
        right = false;
        repaint();
    }

    ObstacleType chooseObstacleType() {
        int islandsOnScreen = 0;
        for (Obstacle o : obstacles) {
            if (o.type == ObstacleType.ISLAND) islandsOnScreen++;
        }

        double progress = getPhaseProgress();
        double islandChance = 0.04 + progress * 0.10; // raro no começo, mais presente depois
        islandChance = Math.min(0.14, islandChance);

        double roll = random.nextDouble();

        if (islandsOnScreen < 2 && roll < islandChance) {
            return ObstacleType.ISLAND;
        }

        // Demais obstáculos aparecem mais.
        return random.nextDouble() < 0.58 ? ObstacleType.ROCK : ObstacleType.BARREL;
    }

    double getPhaseProgress() {
        if (phase.targetMeters <= 0) {
            return Math.max(0.0, Math.min(1.0, distanceMeters / 350.0));
        }
        return Math.max(0.0, Math.min(1.0, distanceMeters / Math.max(1.0, phase.targetMeters)));
    }

    boolean overlapsAnyObstacle(Rectangle candidate) {
        Rectangle paddedCandidate = new Rectangle(
                candidate.x - 24,
                candidate.y - 24,
                candidate.width + 48,
                candidate.height + 48
        );

        for (Obstacle existing : obstacles) {
            Rectangle existingRect = new Rectangle(existing.x, existing.y, existing.w, existing.h);

            /*
             * Também impede spawn em cima de obstáculos que acabaram de entrar
             * e ainda estão próximos do topo.
             */
            if (paddedCandidate.intersects(existingRect)) {
                return true;
            }
        }

        return false;
    }

    @Override public void actionPerformed(ActionEvent e) {
        double dt = 0.016;

        if (!countdownFinished) {
            if (System.currentTimeMillis() - countdownStart >= 3000) {
                countdownFinished = true;
                peleIntroStart = System.currentTimeMillis();
            }
            repaint();
            return;
        }

        if (!peleIntroFinished) {
            if (System.currentTimeMillis() - peleIntroStart >= 3000) {
                peleIntroFinished = true;
                lastRockSpawn = System.currentTimeMillis();
            }
            repaint();
            return;
        }

        if (completionAnimationActive) {
            if (System.currentTimeMillis() - completionAnimationStart >= 3000) {
                finish(true);
                return;
            }
            repaint();
            return;
        }

        // Direção manual: apenas controle lateral.
        if (left) boatX -= 0.9 * dt;
        if (right) boatX += 0.9 * dt;
        boatX = Math.max(0, Math.min(1, boatX));

        // Cadência cai quando o jogador para de pedalar.
        cadence = Math.max(0, cadence - 25 * dt);
        brakeCadence = Math.max(0, brakeCadence - 25 * dt);
        if (brakeCadence <= 1) {
            brakeCadence = 0;
            brakingMode = false;
        }

        if (brakingMode && brakeCadence > 8) {
            double brakeSpeed = 70 + brakeCadence * 3.8;

            boatY += (0.12 + brakeCadence / 760.0) * dt;
            bgOffset -= brakeSpeed * dt;
            if (!trophyFinale) {
                distanceMeters -= (brakeCadence / 16.0) * dt;
                if (distanceMeters < 0) distanceMeters = 0;
            } else if (phase.targetMeters > 0) {
                distanceMeters = phase.targetMeters;
            }

            currentPedalTime = 0;
        } else if (cadence > 8) {
            double forwardSpeed = 80 + cadence * 4.2;

            boatY -= (0.10 + cadence / 900.0) * dt;
            bgOffset += forwardSpeed * dt;
            if (!trophyFinale) {
                distanceMeters += (cadence / 18.0) * dt;
                if (phase.targetMeters > 0 && distanceMeters >= phase.targetMeters) {
                    startTrophyFinale();
                    repaint();
                    return;
                }
            } else if (phase.targetMeters > 0) {
                distanceMeters = phase.targetMeters;
            }

            currentPedalTime += dt;
            if (currentPedalTime > bestPedalTime) bestPedalTime = currentPedalTime;
        } else {
            // A força que puxa o barco para trás depende da fase:
            // fase 1 = pouco, fase 2 = médio, fase 3 = bastante.
            boatY += phase.reversePull * dt;
            bgOffset -= phase.reverseBgSpeed * dt;
            if (!trophyFinale) {
                distanceMeters -= phase.reverseDistanceLoss * dt;
                if (distanceMeters < 0) distanceMeters = 0;
            } else if (phase.targetMeters > 0) {
                distanceMeters = phase.targetMeters;
            }

            currentPedalTime = 0;
        }

        boatY = islandPushing ? Math.max(0.05, Math.min(1.45, boatY)) : Math.max(0.05, Math.min(0.82, boatY));

        long now = System.currentTimeMillis();
        // Obstáculos mais frequentes, sem sobreposição.
        int spawnInterval = Math.max(650, (int)((phase.spawnMs * 0.72) / OBSTACLE_DENSITY));
        if (trophyFinale) {
            if (!hasTrophyObstacle()) spawnTrophy();
        } else if (now - lastRockSpawn >= spawnInterval && obstacles.size() < 12) {
            spawnObstacle();
            lastRockSpawn = now;
        }

        int obstacleSpeed = Math.max(80, phase.obstacleSpeed / 2);
        Rectangle boatRect = currentBoatRect();
        boolean islandContactThisFrame = false;
        Iterator<Obstacle> it = obstacles.iterator();
        while (it.hasNext()) {
            Obstacle o = it.next();
            o.y += (int)(obstacleSpeed * dt);

            if (o.y > getHeight() + 40) {
                it.remove();
                continue;
            }

            Rectangle obstacleHitbox;
            if (o.type == ObstacleType.ISLAND) {
                obstacleHitbox = createIslandHitbox(new Rectangle(o.x, o.y, o.w, o.h));
            } else if (o.type == ObstacleType.TROPHY) {
                obstacleHitbox = createCenteredHitbox(new Rectangle(o.x, o.y, o.w, o.h), 0.70, 0.70);
            } else {
                obstacleHitbox = createCenteredHitbox(new Rectangle(o.x, o.y, o.w, o.h), 0.62, 0.62);
            }
            Rectangle boatHitbox = createCenteredHitbox(boatRect, 0.55, 0.55);

                if (boatHitbox.intersects(obstacleHitbox)) {
                    if (o.type == ObstacleType.TROPHY) {
                        it.remove();
                        frame.playBrazilEffectWithMutedMusic();
                        startCompletionAnimation();
                        return;
                    } else if (o.type == ObstacleType.ISLAND) {
                    /*
                     * Ilha não causa dano.
                     * Hitbox otimizada: usa apenas a área visual central da ilha,
                     * ignorando bordas transparentes.
                     *
                     * Se o barco tentar avançar contra a ilha, ele fica parado na borda.
                     * A ilha só empurra o barco para baixo quando ela realmente cai sobre ele.
                     */
                    islandContactThisFrame = true;

                    Rectangle fullBoat = boatRect;
                    Rectangle islandBox = obstacleHitbox;

                    int overlapLeft = fullBoat.x + fullBoat.width - islandBox.x;
                    int overlapRight = islandBox.x + islandBox.width - fullBoat.x;
                    int overlapTop = fullBoat.y + fullBoat.height - islandBox.y;
                    int overlapBottom = islandBox.y + islandBox.height - fullBoat.y;

                    int minX = Math.min(overlapLeft, overlapRight);
                    int minY = Math.min(overlapTop, overlapBottom);

                    int newX = fullBoat.x;
                    int newY = fullBoat.y;

                    if (minX < minY) {
                        // Colisão lateral: bloqueia sem arremessar.
                        if (overlapLeft < overlapRight) newX = islandBox.x - fullBoat.width - 1;
                        else newX = islandBox.x + islandBox.width + 1;
                        newX = Math.max(0, Math.min(getWidth() - fullBoat.width, newX));
                    } else {
                        if (fullBoat.getCenterY() >= islandBox.getCenterY()) {
                            /*
                             * Barco está abaixo da ilha:
                             * - Se o jogador tentar pedalar para cima contra ela, fica parado.
                             * - Se a ilha descer sobre o barco, ela empurra para baixo.
                             */
                            int blockedY = islandBox.y + islandBox.height + 1;
                            newY = Math.max(fullBoat.y, blockedY);
                        } else {
                            // Caso raro: barco por cima da ilha, bloqueia sem dano.
                            newY = islandBox.y - fullBoat.height - 1;
                        }
                    }

                    setBoatPixelPosition(newX, newY);
                    boatRect = currentBoatRect();
                } else {
                    it.remove();

                    boolean alreadyToxic = System.currentTimeMillis() < toxicUntil;
                    int multiplier = alreadyToxic ? 2 : 1;

                    if (o.type == ObstacleType.BARREL) {
                        // Barril tóxico causa -15. Se já estiver tóxico, causa dano dobrado.
                        life -= 15 * multiplier;
                        long duration = frame.playToxicEffect();
                        toxicUntil = System.currentTimeMillis() + duration;
                    } else {
                        // Pedra causa -5. Se já estiver tóxico, causa dano dobrado.
                        life -= 5 * multiplier;
                        frame.playCrashEffect();
                    }

                    if (life <= 0) {
                        life = 0;
                        finish(false);
                        return;
                    }
                }
            }
        }

        islandPushing = islandContactThisFrame;
        if (trophyFinale && !hasTrophyObstacle()) {
            spawnTrophy();
        }

        Rectangle finalBoatRect = currentBoatRect();
        if (islandPushing && finalBoatRect.y > getHeight()) {
            finish(false);
            return;
        }

        repaint();
    }

    void setBoatPixelPosition(int pixelX, int pixelY) {
        Rectangle r = currentBoatRect();
        int maxX = Math.max(1, getWidth() - r.width);
        int maxY = Math.max(1, getHeight() - r.height);
        boatX = pixelX / (double) maxX;
        boatY = pixelY / (double) maxY;
    }

    Rectangle createIslandHitbox(Rectangle rect) {
        /*
         * A imagem da ilha possui bastante transparência nas laterais e no topo.
         * Esta hitbox representa melhor a massa visual da ilha para simular física.
         */
        int hitX = rect.x + (int)(rect.width * 0.10);
        int hitY = rect.y + (int)(rect.height * 0.28);
        int hitW = (int)(rect.width * 0.80);
        int hitH = (int)(rect.height * 0.50);
        return new Rectangle(hitX, hitY, Math.max(1, hitW), Math.max(1, hitH));
    }

    Rectangle createCenteredHitbox(Rectangle rect, double scaleW, double scaleH) {
        int hitW = Math.max(1, (int)(rect.width * scaleW));
        int hitH = Math.max(1, (int)(rect.height * scaleH));
        int hitX = rect.x + (rect.width - hitW) / 2;
        int hitY = rect.y + (rect.height - hitH) / 2;
        return new Rectangle(hitX, hitY, hitW, hitH);
    }

    Rectangle currentBoatRect() {
        int w = Math.max(1, getWidth()), h = Math.max(1, getHeight());

        // Barco grande e visível: 30% da altura da janela.
        int boatH = Math.max(170, (int)(h * 0.30));
        int boatW;
        if (frame.boatImg != null) {
            boatW = (int) (boatH * (frame.boatImg.getWidth() / (double) frame.boatImg.getHeight()));
        } else {
            boatW = 180;
        }

        if (boatW > w * 0.55) {
            boatW = (int)(w * 0.55);
            if (frame.boatImg != null) {
                boatH = (int)(boatW * (frame.boatImg.getHeight() / (double) frame.boatImg.getWidth()));
            }
        }

        int x = (int)(boatX * Math.max(1, (w - boatW)));
        int y = (int)(boatY * Math.max(1, (h - boatH)));
        return new Rectangle(x, y, boatW, boatH);
    }

    void finish(boolean win) {
        timer.stop();
        frame.showResult(score, win, phase);
    }

    @Override public void keyTyped(KeyEvent e) {}

    @Override public void keyPressed(KeyEvent e) {
        if (!countdownFinished || !peleIntroFinished || completionAnimationActive) return;
        if (e.getKeyCode()==KeyEvent.VK_LEFT || e.getKeyCode()==KeyEvent.VK_A) left=true;
        if (e.getKeyCode()==KeyEvent.VK_RIGHT || e.getKeyCode()==KeyEvent.VK_D) right=true;

        if (e.getKeyCode()==KeyEvent.VK_SPACE || e.getKeyCode()==KeyEvent.VK_UP) {
            // Remada dividida em dois botões: cada botão tem menor potência.
            // Para avançar rápido, o jogador precisa apertar bastante ESPAÇO e SETA CIMA.
            brakingMode = false;
            brakeCadence = Math.max(0, brakeCadence - 10);
            cadence = Math.min(100, cadence + 10);
            score += pointsForCurrentCadenceAfterPedal();
        }

        if (e.getKeyCode()==KeyEvent.VK_DOWN) {
            brakingMode = true;
            brakeCadence = Math.min(100, brakeCadence + 16);
            cadence = Math.max(0, cadence - 14);
        }

        if (e.getKeyCode()==KeyEvent.VK_ESCAPE) {
            finish(true);
        }
    }

    @Override public void keyReleased(KeyEvent e) {
        if (e.getKeyCode()==KeyEvent.VK_LEFT || e.getKeyCode()==KeyEvent.VK_A) left=false;
        if (e.getKeyCode()==KeyEvent.VK_RIGHT || e.getKeyCode()==KeyEvent.VK_D) right=false;
    }
}
