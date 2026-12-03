package com.earthmelon.engine;

import com.earthmelon.math.Vector2f;
import com.earthmelon.math.Vector3f;
import com.earthmelon.render.Colour;
import com.earthmelon.render.MeshFactory;
import com.earthmelon.render.meshes.Mesh2D;
import com.earthmelon.render.meshes.TextMesh;
import com.earthmelon.render.Renderable;
import com.earthmelon.render.shader.Tintable;

import java.util.Arrays;
import java.util.stream.Stream;

public class HTextBox implements Renderable {
    Vector2f position;
    float width;
    float height;

    private Mesh2D[] text = new Mesh2D[0];

    public HTextBox(Vector2f position, float width, float height) {
        this.position = position;
        this.width = width;
        this.height = height;
    }

    @Override
    public Mesh2D[] getRenderables() {
        return Arrays.stream(text).toArray(Mesh2D[]::new);
    }

    public HTextBox setText(String text, float size) {
        this.text = TextMesh.drawString(text, position, width, height, size);
        return this;
    }

    public HTextBox setTextTint(Colour colour) {
        for (Mesh2D letter : text) {
            letter.setTint(colour);
        }
        return this;
    }
}
