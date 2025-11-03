package io.jbnu.test;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Circle;
import com.badlogic.gdx.math.Vector2;

public class Ball {
    public Vector2 position;
    public final Vector2 velocity;
    private final Texture texture;
    private final Circle bounds;
    public static final float RADIUS = 16f;
    private static final float DRAW_WIDTH = RADIUS * 2;
    private static final float DRAW_HEIGHT = RADIUS * 2;
    public Ball(Texture texture) {
        this.texture = texture;
        this.position = new Vector2();
        this.velocity = new Vector2();
        this.bounds = new Circle(position.x, position.y, RADIUS);
    }

    public void update(float delta, float friction, Vector2 gravity) {
        if (velocity.len() > 0) {
            // 중력 적용
            velocity.add(gravity.x * delta, gravity.y * delta);
            // 위치 업데이트
            position.add(velocity.x * delta, velocity.y * delta);
            // 마찰력 적용 (속도 감소)
            velocity.scl(friction);
            // 속도가 매우 느려지면 정지
            if (velocity.len() < 1f) {
                stop();
            }
        }
        bounds.setPosition(position);
    }

    public void applyForce(Vector2 force) {
        velocity.add(force);
    }

    public void setPosition(Vector2 position) {
        this.position.set(position);
        this.bounds.setPosition(position);
    }

    public void stop() {
        velocity.set(0, 0);
    }

    public boolean isMoving() {
        return velocity.len() > 0;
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
