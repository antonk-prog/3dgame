package ru.dino.trail;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.PerspectiveCamera;
import com.badlogic.gdx.graphics.VertexAttributes;
import com.badlogic.gdx.graphics.g3d.Environment;
import com.badlogic.gdx.graphics.g3d.Material;
import com.badlogic.gdx.graphics.g3d.Model;
import com.badlogic.gdx.graphics.g3d.ModelBatch;
import com.badlogic.gdx.graphics.g3d.ModelInstance;
import com.badlogic.gdx.graphics.g3d.attributes.ColorAttribute;
import com.badlogic.gdx.graphics.g3d.environment.DirectionalLight;
import com.badlogic.gdx.graphics.g3d.utils.ModelBuilder;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Disposable;

final class TrailWorld implements Disposable {
    private static final long ATTR = VertexAttributes.Usage.Position | VertexAttributes.Usage.Normal;
    private static final String[][] PALETTES = {
        {"9ed9d5", "497b59", "caae73", "5d8f60", "647468"},
        {"f3c497", "a07157", "dcb18a", "965f54", "705756"},
        {"d99588", "6a454f", "98737a", "764753", "4c3b46"}
    };
    private final PerspectiveCamera camera = new PerspectiveCamera(57, 1, 1);
    private final ModelBatch batch = new ModelBatch();
    private final Environment light = new Environment();
    private final ModelBuilder builder = new ModelBuilder();
    private final Array<Model> models = new Array<>();
    private final Array<Part> body = new Array<>();
    private final ModelInstance ground, trail, ridge, ridgeBack, plant, trunk, stone, shadow, stripe, warning, finish;
    private final Color sky = new Color();
    private int theme;

    private static final class Part {
        final ModelInstance mesh;
        final float x, y, z, tilt;
        final int leg;
        Part(ModelInstance mesh, float x, float y, float z, float tilt, int leg) {
            this.mesh = mesh; this.x = x; this.y = y; this.z = z; this.tilt = tilt; this.leg = leg;
        }
    }

    TrailWorld() {
        camera.near = .1f;
        camera.far = 125f;
        light.set(new ColorAttribute(ColorAttribute.AmbientLight, .62f, .62f, .65f, 1));
        light.add(new DirectionalLight().set(.89f, .82f, .67f, -.55f, -1, .38f));
        ground = box("ffffff"); trail = box("ffffff");
        ridge = cone("ffffff"); ridgeBack = cone("ffffff");
        plant = cone("619a69"); trunk = box("775843");
        stone = ellipsoid(1, 1, 1, "ffffff", 6, 4);
        shadow = ellipsoid(1, 1, 1, "806959", 12, 4);
        stripe = box("f6dfae"); warning = box("e26840"); finish = box("dcf5bd");
        part(0, .85f, 0, 1.02f, .94f, 1.40f, "62b853", 0, 0);
        part(0, .79f, .27f, .77f, .65f, 1.03f, "d7df87", 0, 0);
        part(0, 1.25f, .42f, .66f, .91f, .67f, "7fd262", 0, 0);
        part(0, 1.63f, .70f, .88f, .77f, .97f, "83d564", 0, 0);
        part(0, 1.49f, 1.06f, .71f, .39f, .69f, "a4df73", 0, 0);
        part(0, .92f, -.76f, .46f, .44f, 1.14f, "54aa59", 20, 0);
        part(0, 1.05f, -1.22f, .24f, .25f, .70f, "54aa59", 14, 0);
        for (int side : new int[]{-1, 1}) {
            part(side * .40f, 1.72f, .87f, .12f, .18f, .16f, "172b2a", 0, 0);
            part(side * .445f, 1.77f, .90f, .045f, .055f, .045f, "fff4d5", 0, 0);
            part(side * .38f, .38f, -.14f, .34f, .72f, .44f, "4d9a4e", 0, side);
            part(side * .38f, .13f, .02f, .36f, .25f, .57f, "76b755", 0, side);
            part(side * .38f, .82f, .49f, .19f, .44f, .24f, "60ac55", -22, 0);
        }
        theme(0);
    }

    private Material surface(String color) { return new Material(ColorAttribute.createDiffuse(Color.valueOf(color))); }
    private ModelInstance use(Model model) { models.add(model); return new ModelInstance(model); }
    private ModelInstance box(String color) { return use(builder.createBox(1, 1, 1, surface(color), ATTR)); }
    private ModelInstance cone(String color) { return use(builder.createCone(1, 1, 1, 5, surface(color), ATTR)); }
    private ModelInstance ellipsoid(float w, float h, float d, String color, int u, int v) {
        return use(builder.createSphere(w, h, d, u, v, surface(color), ATTR));
    }
    private void part(float x, float y, float z, float w, float h, float d, String color, float tilt, int leg) {
        body.add(new Part(ellipsoid(w, h, d, color, 10, 6), x, y, z, tilt, leg));
    }
    private void tint(ModelInstance model, String hex) {
        ((ColorAttribute) model.materials.first().get(ColorAttribute.Diffuse)).color.set(Color.valueOf(hex));
    }
    void theme(int index) {
        theme = index;
        String[] colors = PALETTES[index];
        sky.set(Color.valueOf(colors[0]));
        tint(ground, colors[1]); tint(trail, colors[2]); tint(ridge, colors[3]); tint(stone, colors[4]);
        tint(ridgeBack, index == 0 ? "80a59a" : index == 1 ? "c7876e" : "ab6069");
    }

    void begin(DinoMotion dino, boolean scene, int lanes, float finishZ, float stride, int width, int height) {
        float z = dino.z;
        Gdx.gl.glClearColor(sky.r, sky.g, sky.b, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT | GL20.GL_DEPTH_BUFFER_BIT);
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        if (scene) {
            camera.position.set(dino.x * .26f + 5.8f, 4.1f, 8.0f);
            camera.lookAt(dino.x * .46f, .8f, .2f);
        } else {
            camera.position.set(dino.x * .23f - 2.6f, 4.6f, z - 7.6f);
            camera.lookAt(dino.x * .16f, .75f, z + 4.8f);
        }
        camera.update();
        batch.begin(camera);
        draw(ground, 0, -.37f, z + 25, 116, .65f, 170, 0);
        draw(trail, 0, -.10f, scene ? 0 : z + 26, scene ? 11 : lanes == 3 ? 7.1f : 3.3f,
            .18f, scene ? 12 : 108, 0);
        for (int i = Math.max(-5, (int) z / 4 - 5); i <= (int) z / 4 + 17; i++) {
            float at = i * 4f;
            if (!scene && lanes == 3) {
                draw(stripe, -1.1f, .004f, at, .065f, .012f, 1.7f, 0);
                draw(stripe, 1.1f, .004f, at, .065f, .012f, 1.7f, 0);
            }
            for (int side : new int[]{-1, 1}) {
                if (i % 3 == 0) {
                    draw(ridge, side * (15 + Math.abs(i % 5)), 2.8f, at + side * 3, 13, 10, 15, i * 21);
                    draw(ridgeBack, side * 28, 5.2f, at + 4, 22, 17, 23, i * 15);
                }
                if ((i + side) % 2 == 0) {
                    float x = side * (6.4f + Math.abs(i % 4) * .8f);
                    if (theme == 0) {
                        draw(trunk, x, .31f, at, .23f, .65f, .23f, 0);
                        draw(plant, x, 1.24f, at, 1.28f, 1.9f, 1.35f, i * 19);
                    } else rock(x, 0, at, 1.5f, .95f, 1.6f);
                }
            }
        }
        if (!scene && Math.abs(finishZ - z) < 97) {
            float side = lanes == 3 ? 3.5f : 1.65f;
            draw(finish, -side, 1.5f, finishZ, .18f, 3, .20f, 0);
            draw(finish, side, 1.5f, finishZ, .18f, 3, .20f, 0);
            draw(finish, 0, 2.9f, finishZ, side * 2, .26f, .24f, 0);
            for (int i = 0; i < 8; i++) {
                draw(i % 2 == 0 ? finish : warning, -side + (i + .5f) * side / 4,
                    .013f, finishZ, side / 4, .026f, .55f, 0);
            }
        }
        draw(shadow, dino.x, .01f, z, 1.1f, .018f, 1.85f, 0);
        for (Part p : body) {
            float swing = p.leg * stride;
            p.mesh.transform.idt().translate(dino.x + p.x, dino.y + p.y + Math.abs(swing) * .25f, z + p.z + swing)
                .rotate(Vector3.X, p.tilt + swing * 65);
            batch.render(p.mesh, light);
        }
    }

    void drop(float x, float bottom, float z) { draw(stone, x, bottom + .4f, z, 1.1f, .8f, 1.1f, 31); }
    void rock(float x, float bottom, float z, float w, float h, float d) {
        draw(stone, x, bottom + h / 2, z, w, h, d, 17);
    }
    void warning(float x, float z) { draw(warning, x, .012f, z, 1.8f, .024f, 1.22f, 0); }
    private void draw(ModelInstance item, float x, float y, float z, float w, float h, float d, float rotation) {
        item.transform.idt().translate(x, y, z).rotate(Vector3.Y, rotation).scale(w, h, d);
        batch.render(item, light);
    }
    void end() { batch.end(); }
    @Override public void dispose() {
        batch.dispose();
        for (Model model : models) model.dispose();
    }
}
