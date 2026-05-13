package com.rehabracer;

enum Phase {
    FREE("Modo Livre - Recorde", 60, 150, 1300, 0.08, 80, 1.0, 0),
    CALM("Fase 1 - Rio Calmo", 60, 150, 1300, 0.08, 80, 1.0, 100),
    RAPIDS("Fase 2 - Corredeiras", 45, 210, 1050, 0.15, 140, 1.35, 200),
    STORM("Fase 3 - Tempestade", 30, 280, 850, 0.24, 220, 1.75, 300);
    final String label;
    final int seconds;
    final int obstacleSpeed;
    final int spawnMs;
    final double reversePull;
    final double reverseBgSpeed;
    final double reverseDistanceLoss;
    final int targetMeters;
    Phase(String label, int seconds, int obstacleSpeed, int spawnMs, double reversePull, double reverseBgSpeed, double reverseDistanceLoss, int targetMeters) {
        this.label = label;
        this.seconds = seconds;
        this.obstacleSpeed = obstacleSpeed;
        this.spawnMs = spawnMs;
        this.reversePull = reversePull;
        this.reverseBgSpeed = reverseBgSpeed;
        this.reverseDistanceLoss = reverseDistanceLoss;
        this.targetMeters = targetMeters;
    }
}
