package com.earthmelon.engine.object;

import com.earthmelon.math.Vector3f;

import java.util.HashMap;
import java.util.List;

public class PhysicsObject extends SceneObject {

    public Vector3f[] AABB = new Vector3f[8];

    /**
     * Constructor to be called via OBJHandler.importFromOBJ()
     * @param id is the unique identifier to reference the object later.
     */
    protected PhysicsObject(String id, Vector3f[] vertices, float[] uvs, HashMap<Material, List<Integer>> indices, float[] normals) {
        super(id, vertices, uvs, indices, normals);
        AABB = generateAABB(vertices);
    }

    private Vector3f[] generateAABB(Vector3f[] vertices) {
        Vector3f minXYZ = vertices[0];
        Vector3f maxXYZ = vertices[0];

        for (Vector3f vertex : vertices) {
            float vertX = vertex.getX();
            float vertY = vertex.getY();
            float vertZ = vertex.getZ();

            // Check x
            if (vertX < minXYZ.getX()) {
                minXYZ = new Vector3f(vertX, minXYZ.getY(), minXYZ.getZ());
            }
            if (vertX > maxXYZ.getX()) {
                maxXYZ = new Vector3f(vertX, maxXYZ.getY(), maxXYZ.getZ());
            }

            // Check y
            if (vertY < minXYZ.getY()) {
                minXYZ = new Vector3f(minXYZ.getX(), vertY, minXYZ.getZ());
            }
            if (vertY > maxXYZ.getY()) {
                maxXYZ = new Vector3f(maxXYZ.getX(), vertY, maxXYZ.getZ());
            }

            // Check z
            if (vertZ < minXYZ.getZ()) {
                minXYZ = new Vector3f(minXYZ.getX(), minXYZ.getY(), vertZ);
            }
            if (vertZ > maxXYZ.getZ()) {
                maxXYZ = new Vector3f(maxXYZ.getX(), maxXYZ.getY(), vertZ);
            }
        }

        return new Vector3f[]{minXYZ, new Vector3f(minXYZ.getX(), minXYZ.getY(), maxXYZ.getZ()),
                new Vector3f(minXYZ.getX(), maxXYZ.getY(), minXYZ.getZ()), new Vector3f(minXYZ.getX(), maxXYZ.getY(), maxXYZ.getZ()),
                new Vector3f(maxXYZ.getX(), minXYZ.getY(), minXYZ.getZ()), new Vector3f(maxXYZ.getX(), minXYZ.getY(), maxXYZ.getZ()),
                new Vector3f(maxXYZ.getX(), maxXYZ.getY(), minXYZ.getZ()), maxXYZ};
    }

    public boolean isCollided(PhysicsObject other) {
        Vector3f minAABB = AABB[0];
        Vector3f maxAABB = AABB[7];

        for (Vector3f boundingBoxPoint : other.AABB) {
            if (boundingBoxPoint.getX() >= minAABB.getX() && boundingBoxPoint.getX() <= maxAABB.getX() &&
                    boundingBoxPoint.getY() >= minAABB.getY() && boundingBoxPoint.getY() <= maxAABB.getY() &&
                    boundingBoxPoint.getZ() >= minAABB.getZ() && boundingBoxPoint.getZ() <= maxAABB.getZ()) {
                return true;
            }
        }
        // Fails if 'this' is within 'other'.
        return false;
    }

}
