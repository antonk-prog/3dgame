package ru.dino.trail;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.math.Vector2;

abstract class TrailApp extends ApplicationAdapter {
    final DinoMotion dino = new DinoMotion();
    final TrailHud.Button left = new TrailHud.Button(), right = new TrailHud.Button(), jump = new TrailHud.Button();
    TrailWorld world;
    TrailHud hud;
    private final Vector2 touch = new Vector2();
    private float backlog;
    int leftPointer = -1, rightPointer = -1;
    private int width, height;

    @Override public void create() {
        world = new TrailWorld();
        hud = new TrailHud();
        ready();
        Gdx.input.setInputProcessor(new InputAdapter() {
            @Override public boolean touchDown(int x, int y, int pointer, int button) {
                hud.viewport.unproject(touch.set(x, y));
                return pressed(touch.x, touch.y, pointer);
            }
            @Override public boolean touchUp(int x, int y, int pointer, int button) { release(pointer); return true; }
            @Override public boolean touchCancelled(int x, int y, int pointer, int button) { release(pointer); return true; }
        });
    }

    private void release(int pointer) {
        if (pointer == leftPointer) leftPointer = -1;
        if (pointer == rightPointer) rightPointer = -1;
    }
    void clearInput() { leftPointer = rightPointer = -1; }
    void ready() { }
    void layout() { }
    abstract boolean pressed(float x, float y, int pointer);
    abstract void update();
    abstract void renderWorld(int width, int height);
    abstract void renderHud();

    @Override public void resize(int width, int height) {
        this.width = width;
        this.height = height;
        hud.resize(width, height);
        left.set(24, 22, 100, 58);
        right.set(136, 22, 100, 58);
        jump.set(hud.width() - 180, 22, 156, 58);
        layout();
    }

    @Override public void render() {
        if (width <= 0 || height <= 0) return;
        backlog += Math.min(Gdx.graphics.getDeltaTime(), .1f);
        while (backlog >= DinoMotion.STEP) {
            update();
            backlog -= DinoMotion.STEP;
        }
        hud.viewport.apply();
        renderWorld(width, height);
        hud.begin();
        renderHud();
        hud.end();
    }
    @Override public void pause() { clearInput(); backlog = 0; }
    @Override public void dispose() { world.dispose(); hud.dispose(); }
}
