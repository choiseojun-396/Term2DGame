package io.jbnu.test;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;

public class Hole {
    private final Vector2 position;
    private final Texture texture;
    private final Circle bounds;
    public static final float RADIUS = 32f;
    private static final float DRAW_WIDTH = RADIUS * 2;
    private static final float DRAW_HEIGHT = RADIUS * 2;
    public Hole(Texture texture) {
        this.texture = texture;
        this.position = new Vector2();
        this.bounds = new Circle(position.x, position.y, RADIUS);
    }

    public void setPosition(Vector2 position) {
        this.position.set(position);
        this.bounds.setPosition(position);
    }

    public Circle getBounds() {
        return bounds;
    }

    public void draw(SpriteBatch batch) {
        batch.draw(texture,
            position.x - RADIUS,
            position.y - RADIUS,
            DRAW_WIDTH,
            DRAW_HEIGHT);
    }

    public void dispose() {
        texture.dispose();
    }
}
