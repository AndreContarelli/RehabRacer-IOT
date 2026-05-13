package com.rehabracer;

import javax.sound.sampled.*;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;

import static com.rehabracer.AssetLoader.*;
final class GameFrame extends JFrame {
    final CardLayout cards = new CardLayout();
    final JPanel root = new JPanel(cards);
    final BufferedImage appIconImg = loadImage("RehabRacerLogo.png");
    final BufferedImage menuBg = loadImage("menu.png");
    final BufferedImage waterBg = loadImage("Background.png");
    final BufferedImage waterBg2 = loadImage("Background2.png");
    final BufferedImage waterToxicBg = loadImage("BackgroundToxic.png");
    final BufferedImage waterToxicBg2 = loadImage("BackgroundToxic2.png");
    final BufferedImage fase2Bg = loadImage("Fase2.png");
    final BufferedImage fase2Bg2 = loadImage("Fase2.1.png");
    final BufferedImage fase3Bg = loadImage("Fase3.png");
    final BufferedImage fase3Bg2 = loadImage("Fase3.1.png");
    final BufferedImage boatImg = loadImage("Barco.png");
    final BufferedImage toxicBoatImg = loadImage("ToxicBoat.png");
    final BufferedImage rockImg = loadImage("rock.png");
    final BufferedImage toxicRockImg = loadImage("ToxicRock.png");
    final BufferedImage barrelImg = loadImage("Barril.png");
    final BufferedImage islandImg = loadImage("Ilha.png");
    final BufferedImage peleImg = loadImage("ReiPeleComHexa.png");
    final BufferedImage trophyImg = loadImage("Taca.png");
    final BufferedImage congratulationsImg = loadImage("ParabensNeymar.png");
    final ScoreStore scoreStore = new ScoreStore();
    String playerName = "Jogador";
    Clip music;
    int musicVolume = 75;
    boolean musicMuted = false;
    boolean musicSuppressed = false;

    GameFrame() {
        setTitle("RehabRacer");
        applyAppIcon();
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 540));
        setPreferredSize(new Dimension(960, 540));
        setLocationByPlatform(true);
        setContentPane(root);
        startMusic();
        showLogin();
        pack();
        setLocationRelativeTo(null);
    }

    void applyAppIcon() {
        if (appIconImg == null) return;

        setIconImages(Arrays.asList(
                appIconImg.getScaledInstance(16, 16, Image.SCALE_SMOOTH),
                appIconImg.getScaledInstance(32, 32, Image.SCALE_SMOOTH),
                appIconImg.getScaledInstance(48, 48, Image.SCALE_SMOOTH),
                appIconImg.getScaledInstance(64, 64, Image.SCALE_SMOOTH),
                appIconImg.getScaledInstance(128, 128, Image.SCALE_SMOOTH),
                appIconImg
        ));

        try {
            if (Taskbar.isTaskbarSupported()) {
                Taskbar.getTaskbar().setIconImage(appIconImg);
            }
        } catch (Exception ignored) {
            // Alguns ambientes Java/Windows não permitem trocar o ícone da barra de tarefas.
        }
    }

    void startMusic() {
        try {
            InputStream in = openAsset("background_music.wav");
            if (in == null) return;
            AudioInputStream ais = AudioSystem.getAudioInputStream(new BufferedInputStream(in));
            music = AudioSystem.getClip();
            music.open(ais);
            music.loop(Clip.LOOP_CONTINUOUSLY);
            applyMusicSettings();
            if (!musicMuted && musicVolume > 0 && !music.isRunning()) {
                music.loop(Clip.LOOP_CONTINUOUSLY);
                music.start();
            }
        } catch (Exception ignored) {
            // O jogo deve continuar mesmo se o áudio falhar.
        }
    }

    void setMusicVolume(int value) {
        musicVolume = Math.max(0, Math.min(100, value));
        applyMusicSettings();
    }

    void setMusicMuted(boolean muted) {
        musicMuted = muted;
        applyMusicSettings();
    }

    void setBackgroundMusicSuppressed(boolean suppressed) {
        musicSuppressed = suppressed;
        applyMusicSettings();
    }

    void applyMusicSettings() {
        if (music == null) return;
        try {
            int effectiveVolume = musicSuppressed ? 0 : musicVolume;
            if (music.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) music.getControl(FloatControl.Type.MASTER_GAIN);
                float volume = Math.max(0.0001f, effectiveVolume / 100f);
                float db = (float) (20.0 * Math.log10(volume));
                db = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), db));
                gain.setValue(db);
            }

            if (musicMuted || effectiveVolume <= 0) {
                if (music.isRunning()) music.stop();
            } else {
                if (!music.isRunning()) {
                    music.loop(Clip.LOOP_CONTINUOUSLY);
                    music.start();
                }
            }
        } catch (Exception ignored) {
            // Controle de volume pode variar por sistema operacional.
        }
    }

    void playCrashEffect() {
        playOneShotEffect("crash_effect.wav", 1.0f);
    }

    long playToxicEffect() {
        return playOneShotEffect("ToxicEffect.wav", 1.0f);
    }

    void playBrazilEffectWithMutedMusic() {
        Thread sfxThread = new Thread(() -> {
            SwingUtilities.invokeLater(() -> setBackgroundMusicSuppressed(true));
            try {
                if (!playMediaAssetAndWait("BraSil.mp4")) {
                    Thread.sleep(2500);
                }
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            } finally {
                SwingUtilities.invokeLater(() -> setBackgroundMusicSuppressed(false));
            }
        }, "rehabracer-sfx-BraSil");
        sfxThread.setDaemon(true);
        sfxThread.start();
    }

    boolean playMediaAssetAndWait(String assetName) {
        Path mediaPath = findAssetPath(assetName);
        if (mediaPath == null) return false;

        String mediaUri = mediaPath.toUri().toString().replace("'", "''");
        String script =
                "Add-Type -AssemblyName PresentationCore; " +
                "$player = New-Object System.Windows.Media.MediaPlayer; " +
                "$player.Open([Uri]'" + mediaUri + "'); " +
                "$limit = [DateTime]::Now.AddSeconds(10); " +
                "while (-not $player.NaturalDuration.HasTimeSpan -and [DateTime]::Now -lt $limit) { Start-Sleep -Milliseconds 100 }; " +
                "$duration = 5000; " +
                "if ($player.NaturalDuration.HasTimeSpan) { $duration = [int][Math]::Min($player.NaturalDuration.TimeSpan.TotalMilliseconds + 250, 300000) }; " +
                "$player.Volume = 1.0; " +
                "$player.Play(); " +
                "Start-Sleep -Milliseconds $duration; " +
                "$player.Close();";

        try {
            Process process = new ProcessBuilder(
                    "powershell.exe",
                    "-NoProfile",
                    "-ExecutionPolicy", "Bypass",
                    "-WindowStyle", "Hidden",
                    "-STA",
                    "-Command", script
            ).redirectErrorStream(true).start();

            boolean completed = process.waitFor(5, TimeUnit.MINUTES);
            if (!completed) {
                process.destroyForcibly();
                return false;
            }
            return process.exitValue() == 0;
        } catch (Exception ignored) {
            return false;
        }
    }

    long playOneShotEffect(String assetName, float effectVolume) {
        long durationMs = estimateAudioDuration(assetName, 2500);

        /*
         * Efeitos sonoros agora usam streaming via SourceDataLine.
         * Isso evita conflito com a música de fundo em loop usando Clip
         * e torna pedra/barril mais confiáveis no Windows.
         */
        Thread sfxThread = new Thread(() -> streamAudioEffect(assetName, effectVolume), "rehabracer-sfx-" + assetName);
        sfxThread.setDaemon(true);
        sfxThread.start();

        return durationMs;
    }

    long estimateAudioDuration(String assetName, long fallbackMs) {
        try (AudioInputStream ais = openAudioStream(assetName)) {
            if (ais == null) return fallbackMs;
            AudioFormat format = ais.getFormat();
            long frames = ais.getFrameLength();
            float frameRate = format.getFrameRate();
            if (frames > 0 && frameRate > 0) {
                return Math.max(500, (long)((frames * 1000.0) / frameRate));
            }
        } catch (Exception ignored) {}
        return fallbackMs;
    }

    void streamAudioEffect(String assetName, float effectVolume) {
        AudioInputStream raw = null;
        AudioInputStream decoded = null;
        SourceDataLine line = null;

        try {
            raw = openAudioStream(assetName);
            if (raw == null) return;

            AudioFormat baseFormat = raw.getFormat();
            AudioFormat pcmFormat = new AudioFormat(
                    AudioFormat.Encoding.PCM_SIGNED,
                    baseFormat.getSampleRate(),
                    16,
                    baseFormat.getChannels(),
                    Math.max(1, baseFormat.getChannels()) * 2,
                    baseFormat.getSampleRate(),
                    false
            );

            decoded = AudioSystem.getAudioInputStream(pcmFormat, raw);
            DataLine.Info info = new DataLine.Info(SourceDataLine.class, pcmFormat);
            line = (SourceDataLine) AudioSystem.getLine(info);
            line.open(pcmFormat);
            line.start();

            byte[] buffer = new byte[4096];
            int bytesRead;
            float volume = Math.max(0f, Math.min(1f, effectVolume));

            while ((bytesRead = decoded.read(buffer, 0, buffer.length)) != -1) {
                if (volume < 0.999f) {
                    for (int i = 0; i + 1 < bytesRead; i += 2) {
                        int sample = (buffer[i + 1] << 8) | (buffer[i] & 0xff);
                        sample = (int)(sample * volume);
                        if (sample > Short.MAX_VALUE) sample = Short.MAX_VALUE;
                        if (sample < Short.MIN_VALUE) sample = Short.MIN_VALUE;
                        buffer[i] = (byte)(sample & 0xff);
                        buffer[i + 1] = (byte)((sample >> 8) & 0xff);
                    }
                }
                line.write(buffer, 0, bytesRead);
            }

            line.drain();
        } catch (Exception ignored) {
            // Efeito opcional: o jogo não pode travar por falha de mixer/áudio.
        } finally {
            try { if (line != null) { line.stop(); line.close(); } } catch (Exception ignored) {}
            try { if (decoded != null) decoded.close(); } catch (Exception ignored) {}
            try { if (raw != null) raw.close(); } catch (Exception ignored) {}
        }
    }

    AudioInputStream openAudioStream(String assetName) {
        try {
            Path p = findAssetPath(assetName);
            if (p != null) {
                return AudioSystem.getAudioInputStream(p.toFile());
            }

            InputStream in = openAsset(assetName);
            if (in == null) return null;
            return AudioSystem.getAudioInputStream(new BufferedInputStream(in));
        } catch (Exception ignored) {
            return null;
        }
    }

    void setPanel(String id, JPanel panel) {
        root.add(panel, id);
        cards.show(root, id);
        panel.requestFocusInWindow();
    }
    void showLogin() { setPanel("login", new LoginPanel(this)); }
    void showMenu() { setPanel("menu", new MenuPanel(this)); }
    void showPhaseSelect() { setPanel("phase", new PhasePanel(this)); }
    void showHowToPlay() { setPanel("how", new InfoPanel(this, "COMO JOGAR", new String[]{
            "ESPAÇO ou SETA CIMA: simulam as pedaladas/remadas.",
            "SETA BAIXO: freia o barco com cadência rosa no sentido contrário.",
            "SETAS ESQUERDA / DIREITA ou A/D: movem o barco lateralmente.",
            "Desvie dos obstáculos para manter suas vidas.",
            "No fim da fase, pegue a Taça para concluir.",
            "A pontuação é salva no Histórico com o nome informado."
    })); }
    void showSettings() { setPanel("settings", new SettingsPanel(this)); }
    void showHistory() { setPanel("history", new HistoryPanel(this)); }
    void startGame(Phase phase) { setPanel("game", new GamePanel(this, phase)); }
    void showResult(int score, boolean win, Phase phase) {
        scoreStore.add(playerName, score, phase.label);
        setPanel("result", new ResultPanel(this, score, win, phase));
    }
}
