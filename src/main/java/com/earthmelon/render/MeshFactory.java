package com.earthmelon.render;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.earthmelon.math.Vector2f;
import com.earthmelon.render.meshes.MaterialMesh;
import com.earthmelon.render.meshes.Mesh2D;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

public class MeshFactory {
    // Add to these so they get destroyed when program exits, apparently
    public static Set<Integer> vaos = new HashSet<>();
    private static List<Integer> vbos = new ArrayList<Integer>();
    private static List<Integer> textures = new ArrayList<>();

    private static final MeshFactory instance = new MeshFactory();

    public static MeshFactory getInstance() {
        return instance;
    }

    public void addTexture(Integer textureID) {
        textures.add(textureID);
    }

    private static FloatBuffer createFloatBuffer(float[] data) {
        FloatBuffer buffer = BufferUtils.createFloatBuffer(data.length);
        buffer.put(data);
        buffer.flip();
        return buffer;
    }

    private static IntBuffer createIntBuffer(int[] data) {
        IntBuffer buffer = BufferUtils.createIntBuffer(data.length);
        buffer.put(data);
        buffer.flip();
        return buffer;
    }

    private static void storeData(int attribute, int dimensions, float[] data) {
        int vbo = GL15.glGenBuffers(); //Creates a VBO ID
        vbos.add(vbo);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, vbo); //Loads the current VBO to store the data
        FloatBuffer buffer = createFloatBuffer(data);
        GL15.glBufferData(GL15.GL_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
        GL20.glVertexAttribPointer(attribute, dimensions, GL11.GL_FLOAT, false, 0, 0);
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0); //Unloads the current VBO when done.
    }

    private static void bindIndices(int[] data) {
        int vbo = GL15.glGenBuffers();
        vbos.add(vbo);
        GL15.glBindBuffer(GL15.GL_ELEMENT_ARRAY_BUFFER, vbo);
        IntBuffer buffer = createIntBuffer(data);
        GL15.glBufferData(GL15.GL_ELEMENT_ARRAY_BUFFER, buffer, GL15.GL_STATIC_DRAW);
    }

    public static MaterialMesh createMesh(float[] positions, float[] UVs, int[] indices, float[] normals) {
        int vao = genVAO();
        storeData(0,3, positions);
        storeData(1,2,UVs);
        storeData(2, 3, normals);
        bindIndices(indices);
        GL30.glBindVertexArray(0);
        return new MaterialMesh(vao,indices.length);
    }

    public static MaterialMesh updateMesh(float[] positions, float[] UVs, int[] indices, float[] normals, int oldVAO) {
        GL30.glBindVertexArray(oldVAO);
        storeData(0,3, positions);
        storeData(1,2,UVs);
        storeData(2, 3, normals);
        bindIndices(indices);
        GL30.glBindVertexArray(0);
        return new MaterialMesh(oldVAO,indices.length);
    }

    private static int genVAO() {
        int vao = GL30.glGenVertexArrays();
        vaos.add(vao);
        GL30.glBindVertexArray(vao);
        return vao;
    }


    public static Mesh2D create2DQuad(Vector2f pos, float scaleX, float scaleY) {
        int vao = genVAO();
        int[] indices = {0,2,1,1,2,3};
        Vector2f[] vertices = new Vector2f[]{pos, pos.plus(scaleX,0), pos.plus(0,-scaleY), pos.plus(scaleX,-scaleY)};
        float[] uvs = {0, 0, 1, 0, 0, 1, 1, 0, 0, 1, 1, 1};
        float[] positions = Vector2f.toFloat(vertices);
        storeData(0,2,positions);
        storeData(1,2,uvs);
        bindIndices(indices);
        GL30.glBindVertexArray(0);
        return new Mesh2D(vao, indices.length);
    }

    /**
     *
     * @param atlasSize is the nxn side length of the image file of the atlas.
     * @param hpos is the column the wanted character is in.
     * @param vpos is the row the wanted character is in.
     * @param textureSize is the nxn grid size of one tile in the atlas.
     */
    public static Mesh2D create2DQuadAtlas(Vector2f pos, float scale, int atlasSize, int hpos, int vpos, int textureSize) {
        float sizeRatio = (float) textureSize / atlasSize;
        float hratio = (float) textureSize * hpos / atlasSize;
        float vratio = (float) textureSize * vpos / atlasSize;
        int vao = genVAO();
        int[] indices = {0,2,1,1,2,3};
        Vector2f[] vertices = new Vector2f[]{pos, pos.plus(scale,0), pos.plus(0,-scale), pos.plus(scale,-scale)};
        float[] uvs = {hratio, vratio, hratio + sizeRatio, vratio,
                hratio, sizeRatio + vratio, hratio + sizeRatio, vratio,
                hratio, sizeRatio + vratio, hratio + sizeRatio, sizeRatio + vratio};
        float[] positions = Vector2f.toFloat(vertices);
        storeData(0,2,positions);
        storeData(1,2,uvs);
        bindIndices(indices);
        GL30.glBindVertexArray(0);
        return new Mesh2D(vao, indices.length);
    }

    public static void deleteVBOs() {
        int[] oldVBOs = new int[vbos.size()];
        for (int i=0; i<oldVBOs.length; i++) {
            oldVBOs[i] = vbos.get(i);
        }
        GL15.glBindBuffer(GL15.GL_ARRAY_BUFFER, 0);
        GL15.glDeleteBuffers(oldVBOs);
        vbos.clear();
    }

}
