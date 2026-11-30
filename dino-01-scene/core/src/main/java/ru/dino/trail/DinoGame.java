package ru.dino.trail;

import com.badlogic.gdx.math.MathUtils;

public final class DinoGame extends TrailApp {
    private float phase;

    @Override boolean pressed(float x, float y, int pointer) {
        if (left.has(x, y)) leftPointer = pointer;
        else if (right.has(x, y)) rightPointer = pointer;
        else if (jump.has(x, y)) dino.jump();
        else return false;
        return true;
    }

    @Override void update() {
        int direction = (rightPointer >= 0 ? 1 : 0) - (leftPointer >= 0 ? 1 : 0);
        float next = MathUtils.clamp(dino.x + direction * 4.4f * DinoMotion.STEP, -4.7f, 4.7f);
        if (next != dino.x) phase += DinoMotion.STEP * 13;
        else phase = 0;
        dino.x = next;
        dino.step();
    }

    @Override void renderWorld(int width, int height) {
        world.begin(dino, true, 1, 0, .17f * MathUtils.sin(phase), width, height);
        world.rock(-3.7f, 0, 2.8f, 1.6f, .96f, 1.2f);
        world.rock(3.4f, 0, -2.1f, 1.4f, .8f, 1.6f);
        world.rock(-2.8f, 0, -3.5f, .8f, .5f, .9f);
        world.end();
    }

    @Override void renderHud() {
        float top = hud.height() - 22;
        hud.rect(24, top - 96, 415, 96, TrailHud.PANEL);
        hud.rect(24, top - 96, 4, 96, TrailHud.LIME);
        hud.text("ДИНОЗАВРИК   /   ЧАСТЬ 1", 44, top - 11, 15, TrailHud.LIME, false);
        hud.text("Тренировочная площадка", 44, top - 35, 25, TrailHud.WHITE, false);
        hud.text("Удерживай стрелку, чтобы двигаться", 44, top - 67, 16, TrailHud.MUTED, false);
        hud.button(left, "←", leftPointer >= 0);
        hud.button(right, "→", rightPointer >= 0);
        hud.button(jump, "ПРЫЖОК", true);
    }
}
