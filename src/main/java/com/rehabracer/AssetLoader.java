package com.rehabracer;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.*;

final class AssetLoader {
    private AssetLoader() {}
    static BufferedImage loadImage(String name) {
        try (InputStream in = openAsset(name)) { return in == null ? null : ImageIO.read(in); }
        catch (Exception e) { return null; }
    }
    static Path findAssetPath(String name) {
        Path[] paths = {
                Paths.get("assets", name),
                Paths.get("RehabRacer_COMPLETO_CORRIGIDO", "assets", name),
                Paths.get("..", "assets", name)
        };
        for (Path p : paths) {
            if (Files.exists(p)) return p.toAbsolutePath().normalize();
        }
        return null;
    }
    static InputStream openAsset(String name) throws IOException {
        Path assetPath = findAssetPath(name);
        if (assetPath != null) return Files.newInputStream(assetPath);
        return AssetLoader.class.getResourceAsStream("/assets/" + name);
    }
}
