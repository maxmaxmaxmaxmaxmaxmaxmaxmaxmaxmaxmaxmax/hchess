package com.earthmelon.engine;

import com.earthmelon.math.Vector2f;

public class DebugMenu {

    public static HTextBox fpsCounter = new HTextBox(new Vector2f(-1, 1), 0.15f, 0.15f);
    public static HTextBox camRotate = new HTextBox(new Vector2f(-0.85f, 1), 1.2f, 0.15f);
    public static HTextBox camPosition = new HTextBox(new Vector2f(-0.85f, 0.85f), 1.2f, 0.3f);

    static long time = System.currentTimeMillis();
    static int frames =0;

    public static void calculateFrames() {
        if (System.currentTimeMillis() - time > 1000) {
            fpsCounter.setText(String.valueOf(frames), 0.05f);
            time = System.currentTimeMillis();
            frames = 0;
        } else {
            frames++;
        }
    }

    public static void update() {
        calculateFrames();
        camRotate.setText(HChess.SCENE_OBJECTS.get("camera").getTransform().getRotation().toString(), 0.05f);
        camPosition.setText(HChess.SCENE_OBJECTS.get("iphone").position.toString(), 0.05f);

    }
}
