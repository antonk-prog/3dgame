package ru.dino.trail;

final class DinoMotion {
    static final float STEP = 1f / 120f;
    float x, y, z;
    private float vy;

    void reset() { x = y = z = vy = 0; }

    void jump() {
        if (y == 0 && vy == 0) vy = 7.8f;
    }

    void step() {
        if (y == 0 && vy == 0) return;
        vy -= 18f * STEP;
        y += vy * STEP;
        if (y <= 0) y = vy = 0;
    }
}
