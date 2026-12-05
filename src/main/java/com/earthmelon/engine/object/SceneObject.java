package com.earthmelon.engine.object;

import com.earthmelon.engine.Camera;
import com.earthmelon.engine.HChess;
import com.earthmelon.engine.Light;
import com.earthmelon.math.*;
import com.earthmelon.render.Colour;
import com.earthmelon.render.MeshFactory;
import com.earthmelon.render.meshes.MaterialMesh;
import org.lwjgl.opengl.GL30;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

import static java.lang.Math.cos;
import static java.lang.Math.sin;

public class SceneObject {

    String id;
    public Vector3f position;

    public Vector3f[] vertices;
    public float[] uvs;
    public HashMap<Material, List<Integer>> indices;
    public float[] normals;

    Transform transform;
    public Vector3f[] transformedVertices;

    public Vector3f[] viewVertices;

    MaterialMesh[] meshes;

    /**
     * Used for when there is no associated meshes.
     * @param id
     * @param position
     */
    public SceneObject(String id, Vector3f position) {
        this.id = id;
        this.position = position;

        this.meshes = new MaterialMesh[0];

        attachTransform();
        if (HChess.SCENE_OBJECTS.containsKey(id)) throw new IllegalArgumentException("Duplicate id!");
        HChess.SCENE_OBJECTS.put(id, this);
    }

    /**
     * Constructor to be called via OBJHandler.importFromOBJ()
     * @param id is the unique identifier to reference the object later.
     */
    protected SceneObject(String id, Vector3f[] vertices, float[] uvs, HashMap<Material, List<Integer>> indices, float[] normals) {
        this.id = id;
        this.vertices = vertices;
        this.uvs = uvs;
        this.indices = indices;
        this.normals = normals.length > 0 ? normals : ObjectUtils.generateNormals(ArrayUtils.toPrimitive(vertices));

        this.position = new Vector3f(calculateCentre(vertices, 0),calculateCentre(vertices, 1),calculateCentre(vertices, 2));
        this.transformedVertices = Arrays.copyOf(vertices, vertices.length);
        this.viewVertices = Arrays.copyOf(vertices, vertices.length);

        this.meshes = ObjectUtils.generateMeshes(vertices, uvs, indices, normals);

        attachTransform();
        if (HChess.SCENE_OBJECTS.containsKey(id)) throw new IllegalArgumentException("Duplicate id!");
        HChess.SCENE_OBJECTS.put(id, this);
    }



    private float calculateCentre(Vector3f[] vertices, int axis) {
        float centre = 0.0f;

        for (Vector3f vertex : vertices) {
            centre += switch (axis) {
                case 0 -> vertex.getX();
                case 1 -> vertex.getY();
                case 2 -> vertex.getZ();
                default -> throw new IllegalArgumentException();
            };
        }
        return centre / vertices.length;
    }

    public Transform getTransform() {
        return transform;
    }

    public void attachTransform() {
        transform = new Transform(this);
    }

    public void detachTransform() {
        transform = null;
    }

    public void updateTransform() {
        int[] vaos = new int[meshes.length];
        for (int i=0; i< vaos.length; i++) {
            vaos[i] = meshes[i].getVaoID();
        }

        if (this instanceof PhysicsObject physicsObject) {
            for (SceneObject object : HChess.SCENE_OBJECTS.values()) {
                if (object instanceof PhysicsObject physicsObject1 && object != physicsObject) {
                    System.out.println(physicsObject.isCollided(physicsObject1) + physicsObject.toString());
                }
            }
        }

        if (!(this instanceof Light || this instanceof Camera)) {
            applyTransformation(Arrays.copyOf(vertices, vertices.length));
            viewVertices = convertToViewSpace(transformedVertices, Camera.getActiveCamera());
            this.meshes = ObjectUtils.updateMeshes(viewVertices, uvs, indices, normals, vaos);
        }
    }

    private Vector3f[] convertToViewSpace(Vector3f[] transformedVertices, Camera activeCamera) {
        ArrayList<Vector3f> rotated = new ArrayList<>();
        float yaw = activeCamera.getTransform().getRotation().getX();
        float pitch = activeCamera.getTransform().getRotation().getY();
        float roll = activeCamera.getTransform().getRotation().getZ();

        Matrix4f transformMatrix = new Matrix4f(new float[]{
                (float) ((cos(roll) * cos(pitch))), (float) ((cos(roll)*sin(pitch)*sin(yaw)-sin(roll)*cos(yaw))), (float) (cos(roll)*sin(pitch)*cos(yaw)+sin(roll)*sin(yaw)), activeCamera.getTransform().getTranslation().getX(),
                (float) (sin(roll)*cos(pitch)), (float) ((sin(roll)*sin(pitch)*sin(yaw)+cos(roll)*cos(yaw))), (float) ((sin(roll)*sin(pitch)*cos(yaw)-cos(roll)*sin(yaw))), activeCamera.getTransform().getTranslation().getY(),
                (float) (-sin(pitch)), (float) (cos(pitch)*sin(yaw)), (float) ((cos(pitch)*cos(yaw))), activeCamera.getTransform().getTranslation().getZ(),
                0,0,0,1
        });

        for (Vector3f point : transformedVertices) {
            Vector4f homogenised = new Vector4f(point.plus(activeCamera.position), 1);
            Vector4f transformed = transformMatrix.multiply(homogenised);
            rotated.add(new Vector3f(transformed.getX() - activeCamera.position.getX(),
                    transformed.getY() - activeCamera.position.getY(),
                    transformed.getZ() - activeCamera.position.getZ()));
        }
        return rotated.toArray(Vector3f[]::new);
    }

    private void applyTransformation(Vector3f[] vertices) {
        ArrayList<Vector3f> rotated = new ArrayList<>();
        float yaw = transform.getRotation().getX();
        float pitch = transform.getRotation().getY();
        float roll = transform.getRotation().getZ();

        Matrix4f transformMatrix = new Matrix4f(new float[]{
                (float) (getTransform().getScaleX() * (cos(roll) * cos(pitch))), (float) (getTransform().getScaleY() * (cos(roll)*sin(pitch)*sin(yaw)-sin(roll)*cos(yaw))), (float) (getTransform().getScaleZ() * (cos(roll)*sin(pitch)*cos(yaw)+sin(roll)*sin(yaw))), getTransform().getTranslation().getX(),
                (float) (getTransform().getScaleX() * sin(roll)*cos(pitch)), (float) (getTransform().getScaleY() * (sin(roll)*sin(pitch)*sin(yaw)+cos(roll)*cos(yaw))), (float) (getTransform().getScaleZ() * (sin(roll)*sin(pitch)*cos(yaw)-cos(roll)*sin(yaw))), getTransform().getTranslation().getY(),
                (float) (getTransform().getScaleX() * -sin(pitch)), (float) (getTransform().getScaleY() * cos(pitch)*sin(yaw)), (float) (getTransform().getScaleZ() * (cos(pitch)*cos(yaw))), getTransform().getTranslation().getZ(),
                0,0,0,1
        });

        for (Vector3f point : vertices) {
            Vector4f homogenised = new Vector4f(point.minus(position), 1);
            Vector4f transformed = transformMatrix.multiply(homogenised);
            rotated.add(new Vector3f(transformed.getX() + position.getX(),
                    transformed.getY() + position.getY(),
                    transformed.getZ() + position.getZ()));
        }
        transformedVertices = rotated.toArray(transformedVertices);
    }

    public MaterialMesh[] getMeshes() {
        return meshes;
    }

    public PhysicsObject addPhysics() {
        HChess.SCENE_OBJECTS.remove(id);
        return new PhysicsObject(id, vertices, uvs, indices, normals);
    }

    @Override
    public String toString() {
        return id;
    }
}
