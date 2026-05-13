package com.rehabracer;

class Obstacle {
    int x, y, w, h;
    ObstacleType type;

    Obstacle(int x, int y, int w, int h, ObstacleType type) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.type = type;
    }
}
