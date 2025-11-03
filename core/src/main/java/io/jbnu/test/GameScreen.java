package io.jbnu.test;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.math.MathUtils;
public class GameScreen implements Screen {

    private final MainGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;
    private final ShapeRenderer shapeRenderer;

    private static final float WORLD_WIDTH = 3200;
    private static final float WORLD_HEIGHT = 900;
    private static final float VIEWPORT_WIDTH = 1280;
    private static final float VIEWPORT_HEIGHT = 720;
    private final Texture backgroundTexture;
    private final Ball ball;
    private final Hole hole;

    // 게임 상태 관리
    private enum GameState { PLAYING, PAUSED, LEVEL_COMPLETE, GAME_COMPLETE }
    private GameState gameState;

    // 레벨 전환 딜레이를 위한 타이머 변수 추가
    private float levelCompleteTimer = 0f;
    private static final float LEVEL_TRANSITION_DELAY = 1.5f; // 1.5초 딜레이

    private int currentLevel = 1;
    private static final int MAX_LEVELS = 3;

    private Vector2 gravity;
    private float friction;

    private final Vector2 dragStartPos = new Vector2();
    private boolean isDragging = false;

    public GameScreen(MainGame game) {
        this.game = game;
        camera = new OrthographicCamera();
        viewport = new ExtendViewport(VIEWPORT_WIDTH, VIEWPORT_HEIGHT, camera);
        shapeRenderer = new ShapeRenderer();

        backgroundTexture = new Texture("background.png");
        Texture ballTexture = new Texture("ball.png");
        Texture holeTexture = new Texture("hole.png");

        ball = new Ball(ballTexture);
        hole = new Hole(holeTexture);

        setupLevel(1);
        gameState = GameState.PLAYING;
    }

    // 각 레벨의 공/홀 위치, 물리 법칙(마찰, 중력)을 다르게 설정
    private void setupLevel(int level) {
        currentLevel = level;
        ball.stop();

        switch (level) {
            case 1:
                ball.setPosition(new Vector2(200, WORLD_HEIGHT / 2));
                hole.setPosition(new Vector2(3000, WORLD_HEIGHT / 2)); // (1400 -> 3000)
                this.friction = 0.98f;
                this.gravity = new Vector2(0, 0);
                break;
            case 2:
                ball.setPosition(new Vector2(150, 200));
                hole.setPosition(new Vector2(3050, 700)); // (1450 -> 3050)
                this.friction = 0.96f;
                this.gravity = new Vector2(0, 0);
                break;
            case 3:
                ball.setPosition(new Vector2(WORLD_WIDTH / 2 - 500, 800));
                hole.setPosition(new Vector2(WORLD_WIDTH / 2 + 500, 100));
                this.friction = 0.98f;
                this.gravity = new Vector2(0, -80f);
                break;
        }

        camera.position.set(ball.position.x, ball.position.y, 0);
        clampCamera(); // 시작 위치에 카메라 고정
        camera.update();
    }


    @Override
    public void render(float delta) {
        handleInput();

        // 일시정지 및 재개
        if (gameState == GameState.PLAYING) {
            // 공의 관성/작용-반작용, 마찰, 중력이 상호작용
            ball.update(delta, friction, gravity);
            checkWallCollisions();
            checkCollision();
        }

        //  타이머를 이용한 레벨 전환 로직
        if (gameState == GameState.LEVEL_COMPLETE) {
            levelCompleteTimer += delta;
            if (levelCompleteTimer >= LEVEL_TRANSITION_DELAY) {
                setupLevel(currentLevel + 1);
                gameState = GameState.PLAYING;
            }
        }

        // 카메라 이동
        if (ball.isMoving()) {
            camera.position.lerp(new Vector3(ball.position.x, ball.position.y, 0), 0.02f);
        }
        clampCamera();
        camera.update();

        ScreenUtils.clear(0.1f, 0.5f, 0.1f, 1);
        game.batch.setProjectionMatrix(camera.combined);
        game.batch.begin();
        game.batch.draw(backgroundTexture, 0, 0, WORLD_WIDTH, WORLD_HEIGHT);
        hole.draw(game.batch);
        ball.draw(game.batch);
        game.batch.end();

        if (isDragging) {
            drawAimLine();
        }

        // UI
        game.batch.setProjectionMatrix(game.uiMatrix);
        game.batch.begin();
        game.font.draw(game.batch, "Level: " + currentLevel, 20, Gdx.graphics.getHeight() - 20);
        if (gameState == GameState.PAUSED) {
            game.font.draw(game.batch, "PAUSED", Gdx.graphics.getWidth() / 2f - 50, Gdx.graphics.getHeight() / 2f);
        } else if (gameState == GameState.LEVEL_COMPLETE) {
            game.font.draw(game.batch, "LEVEL COMPLETE!", Gdx.graphics.getWidth() / 2f - 120, Gdx.graphics.getHeight() / 2f);
        } else if (gameState == GameState.GAME_COMPLETE) {
            game.font.draw(game.batch, "YOU WIN!", Gdx.graphics.getWidth() / 2f - 80, Gdx.graphics.getHeight() / 2f + 30);
            game.font.draw(game.batch, "Press ENTER to Restart", Gdx.graphics.getWidth() / 2f - 150, Gdx.graphics.getHeight() / 2f - 30);
        }
        game.batch.end();
    }
    private void clampCamera() {
        float halfCamWidth = camera.viewportWidth / 2;
        float halfCamHeight = camera.viewportHeight / 2;

        // 카메라의 x 좌표를 (월드 왼쪽 + 절반) ~ (월드 오른쪽 - 절반) 사이로 제한
        camera.position.x = MathUtils.clamp(camera.position.x, halfCamWidth, WORLD_WIDTH - halfCamWidth);
        // 카메라의 y 좌표를 (월드 아래쪽 + 절반) ~ (월드 위쪽 - 절반) 사이로 제한
        camera.position.y = MathUtils.clamp(camera.position.y, halfCamHeight, WORLD_HEIGHT - halfCamHeight);
    }
    private void checkWallCollisions() {
        // 약간의 탄성을 주기 위해 속도를 벽에 부딛힐 때 0.7을 곱함 (0.7f)

        // 왼쪽 벽
        if (ball.position.x - Ball.RADIUS < 0) {
            ball.position.x = Ball.RADIUS; // 위치 보정
            ball.velocity.x *= -0.7f; // x 속도 반전
        }
        // 오른쪽 벽
        if (ball.position.x + Ball.RADIUS > WORLD_WIDTH) {
            ball.position.x = WORLD_WIDTH - Ball.RADIUS;
            ball.velocity.x *= -0.7f;
        }
        // 아래쪽 벽
        if (ball.position.y - Ball.RADIUS < 0) {
            ball.position.y = Ball.RADIUS;
            ball.velocity.y *= -0.7f; // y 속도 반전
        }
        // 위쪽 벽
        if (ball.position.y + Ball.RADIUS > WORLD_HEIGHT) {
            ball.position.y = WORLD_HEIGHT - Ball.RADIUS;
            ball.velocity.y *= -0.7f;
        }
    }
    private void handleInput() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (gameState == GameState.PLAYING) gameState = GameState.PAUSED;
            else if (gameState == GameState.PAUSED) gameState = GameState.PLAYING;
        }

        if (gameState == GameState.PLAYING && !ball.isMoving()) {
            if (Gdx.input.isButtonPressed(Input.Buttons.LEFT)) {
                Vector3 worldCoordinates = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
                if (!isDragging) {
                    isDragging = true;
                    dragStartPos.set(worldCoordinates.x, worldCoordinates.y);
                }
            } else if (isDragging) {
                isDragging = false;
                Vector3 worldCoordinates = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
                Vector2 dragEndPos = new Vector2(worldCoordinates.x, worldCoordinates.y);
                Vector2 force = dragStartPos.cpy().sub(dragEndPos).scl(5f);
                ball.applyForce(force);
            }
        }

        // 모든 레벨 클리어 후 재시작
        if (gameState == GameState.GAME_COMPLETE && Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            setupLevel(1);
            gameState = GameState.PLAYING;
        }
    }

    private void checkCollision() {
        if (ball.getBounds().overlaps(hole.getBounds())) {
            ball.stop();
            if (currentLevel >= MAX_LEVELS) {
                gameState = GameState.GAME_COMPLETE;
            } else {
                // 타이머 초기화 및 상태 변경
                gameState = GameState.LEVEL_COMPLETE;
                levelCompleteTimer = 0f;
            }
        }
    }

    private void drawAimLine() {
        Vector3 worldCoordinates = camera.unproject(new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0));
        Gdx.gl.glEnable(Gdx.gl.GL_BLEND);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.line(ball.position.x, ball.position.y, worldCoordinates.x, worldCoordinates.y);
        shapeRenderer.end();
        Gdx.gl.glDisable(Gdx.gl.GL_BLEND);
    }

    @Override
    public void resize(int width, int height) { viewport.update(width, height, true);
        game.uiMatrix.setToOrtho2D(0, 0, width, height);}
    @Override
    public void show() {}
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}
    @Override
    public void dispose() {
        backgroundTexture.dispose();
        ball.dispose();
        hole.dispose();
        shapeRenderer.dispose();
    }
}
