package com.rehabracer;

import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
class ScoreStore {
    final Path file = Paths.get(System.getProperty("user.home"), ".rehabracer_scores.txt");
    void add(String name, int score, String phase) {
        String date = new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date());
        String row = date + " | " + name + " | " + phase + " | " + score + " pontos" + System.lineSeparator();
        try { Files.write(file, row.getBytes(StandardCharsets.UTF_8), StandardOpenOption.CREATE, StandardOpenOption.APPEND); }
        catch (Exception ignored) {}
    }
    List<String> readAll() {
        try {
            if (!Files.exists(file)) return Collections.emptyList();
            List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
            Collections.reverse(lines);
            return lines.subList(0, Math.min(12, lines.size()));
        } catch (Exception e) { return Collections.emptyList(); }
    }
}
