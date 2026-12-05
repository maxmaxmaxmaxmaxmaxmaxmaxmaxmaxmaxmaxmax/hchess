package com.earthmelon.engine;

import com.earthmelon.engine.object.SceneObject;
import com.earthmelon.math.Vector2f;
import com.earthmelon.math.Vector3f;

public class Camera extends SceneObject {

    private static Camera activeCamera;

    Vector2f direction;

    public Camera(String id, Vector3f position) {
        super(id, position);
    }

    public static Camera getActiveCamera() {
        return activeCamera;
    }

    public Camera setActiveCamera() {
        Camera.activeCamera = this;
        return this;
    }


}
