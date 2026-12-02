package com.earthmelon.math;

import com.earthmelon.engine.HChess;
import com.earthmelon.engine.object.Material;
import com.earthmelon.render.MeshFactory;
import com.earthmelon.render.meshes.MaterialMesh;

import java.util.HashMap;
import java.util.List;

public class ObjectUtils {

    public static MaterialMesh[] generateMeshes(Vector3f[] vertices, float[] uvs, HashMap<Material, List<Integer>> indices, float[] normals) {
        MaterialMesh[] meshes = new MaterialMesh[indices.size()];
        Material[] orderedMaterials = indices.keySet().toArray(Material[]::new);

        for (int i=0; i< meshes.length; i++) {
            meshes[i] = MeshFactory.createMesh(ArrayUtils.toPrimitive(vertices),
                    uvs,
                    ArrayUtils.toPrimitive(indices.get(orderedMaterials[i]).toArray(Integer[]::new)),
                    normals).setMaterial(orderedMaterials[i]);
        }
        return meshes;
    }

    public static MaterialMesh[] updateMeshes(Vector3f[] vertices, float[] uvs, HashMap<Material, List<Integer>> indices, float[] normals, int[] oldVAOs) {
        MaterialMesh[] meshes = new MaterialMesh[indices.size()];
        Material[] orderedMaterials = indices.keySet().toArray(Material[]::new);

        for (int i=0; i< meshes.length; i++) {
            meshes[i] = MeshFactory.updateMesh(ArrayUtils.toPrimitive(vertices),
                    uvs,
                    ArrayUtils.toPrimitive(indices.get(orderedMaterials[i]).toArray(Integer[]::new)),
                    normals, oldVAOs[i]).setMaterial(orderedMaterials[i]);
        }
        return meshes;
    }

    public static float[] generateNormals(float[] positions) {
        float[] normals = new float[positions.length];
        Vector3f[] vectors = Vector3f.fromFloat(positions);
        for (int i=0; i< vectors.length; i+=9) {
            Vector3f normal = getNormal(vectors[i / 3], vectors[i / 3 +1], vectors[i / 3 +2]);
            normals[i] = normal.getX();
            normals[i+1] = normal.getY();
            normals[i+2] = normal.getZ();
            normals[i+3] = normal.getX();
            normals[i+4] = normal.getY();
            normals[i+5] = normal.getZ();
            normals[i+6] = normal.getX();
            normals[i+7] = normal.getY();
            normals[i+8] = normal.getZ();
        }
        return normals;
    }

    private static Vector3f getNormal(Vector3f point1, Vector3f point2, Vector3f point3) {
        Vector3f normWithMagnitude = Vector3f.cross(point2.minus(point1), point3.minus(point1));
        return normWithMagnitude.divide(normWithMagnitude.magnitude());
    }
}
