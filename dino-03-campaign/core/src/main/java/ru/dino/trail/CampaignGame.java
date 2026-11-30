package ru.dino.trail;

import com.badlogic.gdx.math.MathUtils;

final class CampaignGame extends TrailApp {
    private enum Phase { READY, RUN, DEAD, CLEARED, WIN }
    private static final Level[] LEVELS = {
        new Level(1, "РАВНИНА", "Прыгай через камни", 300, 8.4f, 1, Level.PLANE),
        new Level(2, "УЩЕЛЬЕ", "Красная метка — уходи на другую полосу", 330, 8.8f, 3, Level.GORGE),
        new Level(3, "ВУЛКАН", "Прыжки и полосы вместе", 360, 9.2f, 3, Level.VOLCANO)
    };
    private static final float LANE = 1.85f;
    private int levelIndex, lane;
    private Phase state = Phase.READY;
    private float swing, seconds, total;
    private final TrailHud.Button action = new TrailHud.Button(), again = new TrailHud.Button();

    @Override void ready() { levelIndex = 0; beginLevel(); }

    private void beginLevel() {
        dino.reset();
        lane = 0;
        seconds = 0;
        swing = 0;
        state = Phase.READY;
    }

    @Override void layout() {
        float w = hud.width(), h = hud.height();
        action.set(w / 2 - 115, h * .38f, 230, 62);
        again.set(w / 2 - 115, h * .38f - 74, 230, 56);
    }

    @Override boolean pressed(float x, float y, int pointer) {
        if (state == Phase.RUN) {
            if (jump.has(x, y)) {
                dino.jump();
                return true;
            }
            if (LEVELS[levelIndex].lanes == 3) {
                if (left.has(x, y)) {
                    lane = Math.max(lane - 1, -1);
                    return true;
                }
                if (right.has(x, y)) {
                    lane = Math.min(lane + 1, 1);
                    return true;
                }
            }
            return false;
        }
        if (action.has(x, y)) {
            if (state == Phase.READY) state = Phase.RUN;
            else if (state == Phase.DEAD) beginLevel();
            else if (state == Phase.CLEARED) {
                total += seconds;
                levelIndex++;
                beginLevel();
            } else {
                total = 0;
                levelIndex = 0;
                beginLevel();
            }
            return true;
        }
        if (state == Phase.DEAD && again.has(x, y)) {
            total = 0;
            levelIndex = 0;
            beginLevel();
            return true;
        }
        return false;
    }

    @Override void update() {
        if (state != Phase.RUN) return;
        Level level = LEVELS[levelIndex];
        seconds += DinoMotion.STEP;
        swing += DinoMotion.STEP * 13;
        dino.z += level.speed * DinoMotion.STEP;
        if (level.lanes == 3) dino.x += MathUtils.clamp(lane * LANE - dino.x, -10f * DinoMotion.STEP, 10f * DinoMotion.STEP);
        dino.step();
        for (float[] rock : level.rocks) {
            if (Math.abs(dino.z - rock[0]) < rock[2] / 2 + .5f && dino.y < rock[1] - .18f
                && Math.abs(dino.x) < 1.3f) {
                dead();
                return;
            }
        }
        for (float[] dropPos : level.drops) {
            float dz = dropPos[0] - dino.z;
            if (dz > -1.0f && dz < 1.0f && Math.abs(dino.x - dropPos[1] * LANE) < 1.3f
                && dino.y < MathUtils.clamp(dz, 0, 1) / 3.5f * 15f + .8f) {
                dead();
                return;
            }
        }
        if (dino.z >= level.finish) {
            state = levelIndex == LEVELS.length - 1 ? Phase.WIN : Phase.CLEARED;
            clearInput();
        }
    }

    private void dead() {
        state = Phase.DEAD;
        clearInput();
    }

    @Override void renderWorld(int width, int height) {
        Level level = LEVELS[levelIndex];
        world.theme(level.mode == Level.PLANE ? 0 : level.mode == Level.GORGE ? 1 : 2);
        world.begin(dino, false, level.lanes, level.finish, state == Phase.RUN ? .17f * MathUtils.sin(swing) : 0, width, height);
        for (float[] rock : level.rocks) world.rock(0, 0, rock[0], 1.5f, rock[1], rock[2]);
        for (float[] dropPos : level.drops) {
            float dz = dropPos[0] - dino.z;
            if (dz > 14 || dz < -2.5f) continue;
            world.warning(dropPos[1] * LANE, dropPos[0]);
            world.drop(dropPos[1] * LANE, MathUtils.clamp(dz / 3.5f, 0, 1) * 15f, dropPos[0]);
        }
        world.end();
    }

    @Override void renderHud() {
        Level level = LEVELS[levelIndex];
        float top = hud.height() - 22, w = hud.width();
        hud.rect(24, top - 86, 430, 86, TrailHud.PANEL);
        hud.rect(24, top - 86, 4, 86, TrailHud.LIME);
        hud.text("ДИНОЗАВРИК   /   ЧАСТЬ 3   ·   УРОВЕНЬ " + level.number + " ИЗ 3", 44, top - 11, 15, TrailHud.LIME, false);
        hud.text(level.title, 44, top - 35, 25, TrailHud.WHITE, false);
        hud.text(level.hint, 44, top - 63, 16, TrailHud.MUTED, false);
        if (state == Phase.READY || state == Phase.RUN) {
            hud.rect(w - 470, top - 20, 340, 15, TrailHud.PANEL);
            hud.rect(w - 468, top - 18, 336 * MathUtils.clamp(dino.z / level.finish, 0, 1), 11, TrailHud.LIME);
        }
        if (state != Phase.RUN) {
            if (state == Phase.READY) {
                hud.text("УРОВЕНЬ " + level.number + " · " + level.title, w / 2, action.y + action.h + 66, 28, TrailHud.LIME, true);
                hud.button(action, "ПОЕХАЛИ", true);
            } else if (state == Phase.DEAD) {
                hud.text("Столкновение! Уровень начнётся заново", w / 2, action.y + action.h + 66, 20, TrailHud.AMBER, true);
                hud.button(action, "ЕЩЁ РАЗ", false);
                hud.button(again, "С НАЧАЛА", false);
            } else if (state == Phase.CLEARED) {
                hud.text("Уровень " + level.number + " пройден за " + Math.round(seconds) + " с!", w / 2, action.y + action.h + 66, 24, TrailHud.LIME, true);
                hud.button(action, "ДАЛЬШЕ", true);
            } else {
                hud.text("Кампания пройдена за " + Math.round(total + seconds) + " с!", w / 2, action.y + action.h + 66, 26, TrailHud.LIME, true);
                hud.button(action, "С НАЧАЛА", true);
            }
            return;
        }
        if (level.lanes == 3) {
            hud.button(left, "←", lane == -1);
            hud.button(right, "→", lane == 1);
        }
        hud.button(jump, "ПРЫЖОК", true);
    }
}
