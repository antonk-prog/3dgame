package ru.dino.trail;

import com.badlogic.gdx.math.MathUtils;

final class RunnerGame extends TrailApp {
    private enum Phase { READY, RUN, DEAD, WIN }
    private static final float FINISH = 300;
    private static final float SPEED = 8.4f;
    private static final float[][] STONES = {
        {46, .9f, 1.7f}, {68, .55f, 1.3f}, {92, 1.05f, 1.8f}, {118, .6f, 1.3f},
        {140, .95f, 1.6f}, {164, .5f, 1.3f}, {188, 1.1f, 1.8f}, {212, .6f, 1.3f},
        {234, .9f, 1.6f}, {258, .55f, 1.3f}, {282, 1.0f, 1.7f}
    };
    private Phase state = Phase.READY;
    private float swing, seconds;
    private final TrailHud.Button action = new TrailHud.Button();

    @Override void layout() { action.set(hud.width() / 2 - 110, hud.height() * .40f, 220, 64); }

    private void resetRun() {
        dino.reset();
        seconds = 0;
        swing = 0;
        state = Phase.READY;
    }

    @Override boolean pressed(float x, float y, int pointer) {
        if (state == Phase.RUN) {
            if (jump.has(x, y)) {
                dino.jump();
                return true;
            }
            return false;
        }
        if (action.has(x, y)) {
            if (state == Phase.READY) state = Phase.RUN;
            else resetRun();
            return true;
        }
        return false;
    }

    @Override void update() {
        if (state != Phase.RUN) return;
        seconds += DinoMotion.STEP;
        swing += DinoMotion.STEP * 13;
        dino.z += SPEED * DinoMotion.STEP;
        dino.step();
        for (float[] stone : STONES) {
            if (Math.abs(dino.z - stone[0]) < stone[2] / 2 + .5f && dino.y < stone[1] - .18f) {
                state = Phase.DEAD;
                clearInput();
                return;
            }
        }
        if (dino.z >= FINISH) {
            state = Phase.WIN;
            clearInput();
        }
    }

    @Override void renderWorld(int width, int height) {
        world.begin(dino, false, 1, FINISH, state == Phase.RUN ? .17f * MathUtils.sin(swing) : 0, width, height);
        for (float[] stone : STONES) world.rock(0, 0, stone[0], 1.5f, stone[1], stone[2]);
        world.end();
    }

    @Override void renderHud() {
        float top = hud.height() - 22;
        hud.rect(24, top - 86, 420, 86, TrailHud.PANEL);
        hud.rect(24, top - 86, 4, 86, TrailHud.LIME);
        hud.text("ДИНОЗАВРИК   /   ЧАСТЬ 2", 44, top - 11, 15, TrailHud.LIME, false);
        hud.text("Финиш через " + Math.max(0, Math.round(FINISH - dino.z)) + " м", 44, top - 35, 25, TrailHud.WHITE, false);
        hud.text("Прыжок — касание кнопки", 44, top - 63, 16, TrailHud.MUTED, false);
        if (state == Phase.READY || state == Phase.RUN) {
            hud.rect(hud.width() - 470, top - 20, 340, 15, TrailHud.PANEL);
            hud.rect(hud.width() - 468, top - 18, 336 * MathUtils.clamp(dino.z / FINISH, 0, 1), 11, TrailHud.LIME);
        }
        if (state == Phase.RUN) hud.button(jump, "ПРЫЖОК", true);
        if (state == Phase.READY) {
            hud.text("РАВНИНА", hud.width() / 2, action.y + action.h + 68, 30, TrailHud.LIME, true);
            hud.text("Перепрыгивай камни и доберись до финиша", hud.width() / 2, action.y + action.h + 36, 18, TrailHud.WHITE, true);
            hud.button(action, "БЕГИ", true);
        } else if (state == Phase.DEAD) {
            hud.text("Камень! Попробуй ещё раз", hud.width() / 2, action.y + action.h + 36, 20, TrailHud.AMBER, true);
            hud.button(action, "ЕЩЁ РАЗ", false);
        } else if (state == Phase.WIN) {
            hud.text("Забег пройден за " + Math.round(seconds) + " с!", hud.width() / 2, action.y + action.h + 36, 24, TrailHud.LIME, true);
            hud.button(action, "ЕЩЁ РАЗ", true);
        }
    }
}
