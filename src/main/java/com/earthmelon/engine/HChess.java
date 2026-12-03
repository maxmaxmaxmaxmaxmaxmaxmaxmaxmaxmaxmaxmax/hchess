package com.earthmelon.engine;

import com.earthmelon.engine.object.OBJHandler;
import com.earthmelon.engine.object.SceneObject;
import com.earthmelon.math.Vector3f;
import com.earthmelon.render.Render;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;

public class HChess {

    // The window handle
    private static Window window;
    public static HashMap<String, SceneObject> SCENE_OBJECTS = new HashMap<>();

    public static float cameraMoveSpeed = 1.5f;

    SceneObject iphone;

    public static void calculateKeyInput(int key, int action) {
        Vector3f moveDir = new Vector3f(0,0,0);
        if (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_REPEAT) {
            switch (key) {
                case GLFW.GLFW_KEY_A -> moveDir = new Vector3f(cameraMoveSpeed, 0, 0);
                case GLFW.GLFW_KEY_D -> moveDir = new Vector3f(-cameraMoveSpeed, 0, 0);
                case GLFW.GLFW_KEY_W -> moveDir = new Vector3f(0, 0, cameraMoveSpeed);
                case GLFW.GLFW_KEY_S -> moveDir = new Vector3f(0, 0, -cameraMoveSpeed);
                case GLFW.GLFW_KEY_Q -> moveDir = new Vector3f(0, cameraMoveSpeed, 0);
                case GLFW.GLFW_KEY_E -> moveDir = new Vector3f(0, -cameraMoveSpeed, 0);
                case GLFW.GLFW_KEY_1 -> SCENE_OBJECTS.get("light").getTransform().translate(new Vector3f(0.05f, 0, 0));
            }

            for (SceneObject object : SCENE_OBJECTS.values()) {
                object.getTransform().translate(moveDir);
            }
        }

    }

    public void run() {
        window = Window.createWindow(1280, 800);
        Light light = new Light("light", new Vector3f(0.5f, 0.5f, 15f));
        Camera camera = new Camera("camera", new Vector3f(0, 0, 0));
        iphone = OBJHandler.importFromOBJ("iphone", "iphone_13_toilet.obj");
        iphone.getTransform().translate(new Vector3f(0,0,-5));

        loop();
        window.terminate();
    }

    private void loop() {
        Render render = new Render();
        while(!window.shouldClose()) {

            iphone.updateTransform();

            UIElement.calculateFrames();

            render.render();

            iphone.getTransform().rotate(new Vector3f(0.01f, 0, 0.001f));

            window.update();
            render.cleanup();
        }
    }

    public static void main(String[] args) {
        new HChess().run();
    }


}