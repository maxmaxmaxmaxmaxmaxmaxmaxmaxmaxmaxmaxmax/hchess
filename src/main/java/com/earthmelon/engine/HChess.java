package com.earthmelon.engine;

import com.earthmelon.engine.object.OBJHandler;
import com.earthmelon.engine.object.PhysicsObject;
import com.earthmelon.engine.object.SceneObject;
import com.earthmelon.math.Vector2f;
import com.earthmelon.math.Vector3f;
import com.earthmelon.render.Render;
import org.lwjgl.glfw.GLFW;

import java.util.HashMap;

public class HChess {

    // The window handle
    private static Window window;
    public static HashMap<String, SceneObject> SCENE_OBJECTS = new HashMap<>();

    private static final Vector2f windowSize = new Vector2f(1280, 800);


    public static float cameraMoveSpeed = 1.5f;

    PhysicsObject iphone;
    PhysicsObject iphone2;

    public static void calculateKeyInput(int key, int action) {
        Vector3f moveDir = new Vector3f(0);
        Vector3f rotateDir = Camera.getActiveCamera().getTransform().getRotation();
        if (action == GLFW.GLFW_PRESS || action == GLFW.GLFW_REPEAT) {
            switch (key) {
                case GLFW.GLFW_KEY_A -> moveDir = new Vector3f((float) -Math.sin(rotateDir.getY() - Math.PI / 2), 0, (float) Math.cos(rotateDir.getY() - Math.PI / 2)).multiply(cameraMoveSpeed);
                case GLFW.GLFW_KEY_D -> moveDir = new Vector3f((float) -Math.sin(rotateDir.getY() + Math.PI / 2), 0, (float) Math.cos(rotateDir.getY() + Math.PI / 2)).multiply(cameraMoveSpeed);
                case GLFW.GLFW_KEY_W -> moveDir = new Vector3f((float) -Math.sin(rotateDir.getY()), 0, (float) Math.cos(rotateDir.getY())).multiply(cameraMoveSpeed);
                case GLFW.GLFW_KEY_S -> moveDir = new Vector3f((float) Math.sin(rotateDir.getY()), 0, (float) -Math.cos(rotateDir.getY())).multiply(cameraMoveSpeed);
                case GLFW.GLFW_KEY_Q -> moveDir = new Vector3f(0, cameraMoveSpeed, 0);
                case GLFW.GLFW_KEY_E -> moveDir = new Vector3f(0, -cameraMoveSpeed, 0);
                case GLFW.GLFW_KEY_1 -> SCENE_OBJECTS.get("light").getTransform().translate(new Vector3f(0.05f, 0, 0));
            }

            Camera.getActiveCamera().getTransform().translate(moveDir);
        }

    }

    static Vector2f lastRotation = windowSize.divide(2);


    // Todo: swap x and y in rotation calculations.
    public static void updateViewSpace(double xpos, double ypos) {
        Camera.getActiveCamera().getTransform().rotate(new Vector3f(0, (float) (xpos - lastRotation.getX()) / 1000, 0));
        Camera.getActiveCamera().getTransform().rotate(new Vector3f((float) (ypos - lastRotation.getY()) / 1000, 0, 0));
        lastRotation = new Vector2f((float) xpos, (float) ypos);
    }

    public void run() {
        window = Window.createWindow((int) windowSize.getX(), (int) windowSize.getY());
        GLFW.glfwSetCursorPos(window.window, 640, 400);
        Light light = new Light("light", new Vector3f(0.5f, 0.5f, 15f));
        Camera camera = new Camera("camera", new Vector3f(0, 0, 0)).setActiveCamera();

        iphone = OBJHandler.importFromOBJ("iphone", "iphone_13_toilet.obj").addPhysics();
        iphone2 = OBJHandler.importFromOBJ("iphone2", "iphone_13_toilet.obj").addPhysics();
        iphone.getTransform().translate(new Vector3f(0.01f,0.01f,-10));

        loop();
        window.terminate();
    }

    private void loop() {
        Render render = new Render();
        while(!window.shouldClose()) {
            for (SceneObject object : SCENE_OBJECTS.values()) {
                object.updateTransform();
            }

            iphone.getTransform().translate(new Vector3f(0,0,0.1f));

            DebugMenu.update();

            render.render();

            window.update();
            render.cleanup();
        }
    }

    public static void main(String[] args) {
        new HChess().run();
    }


}