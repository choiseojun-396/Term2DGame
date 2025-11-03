package io.jbnu.test;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Matrix4;

public class MainGame extends Game {
    public SpriteBatch batch;
    public BitmapFont font;
    public Matrix4 uiMatrix;

    @Override
    public void create() {
        batch = new SpriteBatch();
        font = new BitmapFont();
        font.getData().setScale(2); // 폰트 크기 설정
        uiMatrix = batch.getProjectionMatrix().cpy();
        this.setScreen(new GameScreen(this)); // GameScreen을 첫 화면으로 설정
    }

    @Override
    public void render() {
        super.render(); // 현재 설정된 Screen의 render()를 자동으로 호출
    }

    @Override
    public void dispose() {
        batch.dispose();
        font.dispose();
    }
}
