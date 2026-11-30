package ru.dino.trail;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.viewport.ExtendViewport;

final class TrailHud implements Disposable {
    static final Color INK = Color.valueOf("172d30");
    static final Color PANEL = Color.valueOf("142a2deb");
    static final Color WHITE = Color.valueOf("fff7e7");
    static final Color MUTED = Color.valueOf("b8d0c8");
    static final Color LIME = Color.valueOf("d1f49c");
    static final Color AMBER = Color.valueOf("ffd08e");

    final ExtendViewport viewport = new ExtendViewport(960, 480);
    private final SpriteBatch batch = new SpriteBatch();
    private final BitmapFont font = new BitmapFont(Gdx.files.internal("trail.fnt"));
    private final GlyphLayout layout = new GlyphLayout();
    private final Texture pixel;

    TrailHud() {
        Pixmap p = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        p.setColor(Color.WHITE);
        p.fill();
        pixel = new Texture(p);
        p.dispose();
        font.getRegion().getTexture().setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
    }

    void resize(int width, int height) { viewport.update(width, height, true); }
    float width() { return viewport.getWorldWidth(); }
    float height() { return viewport.getWorldHeight(); }
    void begin() {
        viewport.apply();
        batch.setProjectionMatrix(viewport.getCamera().combined);
        batch.begin();
    }
    void end() { batch.end(); }

    void rect(float x, float y, float w, float h, Color color) {
        batch.setColor(color);
        batch.draw(pixel, x, y, w, h);
        batch.setColor(Color.WHITE);
    }

    void text(String text, float x, float top, float size, Color color, boolean centered) {
        font.getData().setScale(size / 32f);
        font.setColor(color);
        layout.setText(font, text);
        font.draw(batch, layout, centered ? x - layout.width / 2 : x, top);
    }

    void button(Button button, String text, boolean highlighted) {
        rect(button.x + 3, button.y - 3, button.w, button.h, INK);
        rect(button.x, button.y, button.w, button.h, highlighted ? LIME : PANEL);
        rect(button.x, button.y + button.h - 3, button.w, 3, highlighted ? WHITE : MUTED);
        text(text, button.x + button.w / 2, button.y + button.h / 2 + 10,
            20, highlighted ? INK : WHITE, true);
    }

    @Override public void dispose() { font.dispose(); pixel.dispose(); batch.dispose(); }

    static final class Button {
        float x, y, w, h;
        void set(float x, float y, float w, float h) { this.x = x; this.y = y; this.w = w; this.h = h; }
        boolean has(float px, float py) { return px >= x && px <= x + w && py >= y && py <= y + h; }
    }
}
