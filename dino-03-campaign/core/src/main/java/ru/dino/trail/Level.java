package ru.dino.trail;

final class Level {
    static final int PLANE = 0, GORGE = 1, VOLCANO = 2;
    final int number, lanes, mode;
    final String title, hint;
    final float finish, speed;
    final float[][] rocks;
    final float[][] drops;

    Level(int number, String title, String hint, float finish, float speed, int lanes, int mode) {
        this.number = number;
        this.title = title;
        this.hint = hint;
        this.finish = finish;
        this.speed = speed;
        this.lanes = lanes;
        this.mode = mode;
        float[][][] plans = {
            {{40, .9f, 1.6f}, {66, .55f, 1.3f}, {92, 1.05f, 1.8f}, {118, .6f, 1.3f}, {144, .95f, 1.6f},
             {170, .5f, 1.3f}, {196, 1.1f, 1.8f}, {222, .6f, 1.3f}, {248, .9f, 1.6f}, {274, .55f, 1.3f}},
            {},
            {{40, .85f, 1.6f}, {74, .6f, 1.3f}, {108, 1.0f, 1.7f}, {142, .6f, 1.3f}, {176, .85f, 1.6f},
             {210, .6f, 1.3f}, {244, 1.0f, 1.7f}, {278, .6f, 1.3f}, {312, .85f, 1.6f}}
        };
        float[][][] dropPlans = {
            {},
            {{50, 0}, {76, -1}, {102, 1}, {128, 0}, {154, -1}, {180, 1}, {206, 0}, {232, -1}, {258, 1}, {284, 0}, {310, -1}},
            {{58, 0}, {92, -1}, {126, 1}, {160, 0}, {194, -1}, {228, 1}, {262, 0}, {296, -1}, {330, 1}}
        };
        this.rocks = mode == GORGE ? new float[0][] : plans[mode];
        this.drops = dropPlans[mode];
    }
}
