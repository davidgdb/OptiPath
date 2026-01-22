package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class HUD {
    public Stage stage;
    private Label keyLabel;
    private Table heartTable;
    private TextureRegion fullHeart, emptyHeart;
    private final int MAX_LIVES = 3;

    public HUD(SpriteBatch batch, Skin skin, TextureRegion full, TextureRegion empty) {
        this.fullHeart = full;
        this.emptyHeart = empty;

        stage = new Stage(new ScreenViewport(), batch);
        Table mainTable = new Table();
        mainTable.top().left(); // Align the whole UI to top-left
        mainTable.setFillParent(true);

        heartTable = new Table(); // This holds the heart images
        keyLabel = new Label("Key: Missing", new Label.LabelStyle(skin.getFont("font"), Color.WHITE));

        // CRITICAL: Add the heartTable to the mainTable so it renders
        mainTable.add(heartTable).pad(10).left();
        mainTable.add(keyLabel).expandX().pad(10).right();

        stage.addActor(mainTable);
    }

    public void update(Player player) {
        // 1. Update Key Status
        keyLabel.setText("Key: " + (player.hasKey() ? "Obtained" : "Missing"));

        // 2. Refresh the heart icons
        heartTable.clearChildren();
        int currentLives = player.getLives();

        for (int x = 0; x < 3; x++) { // 3 slots total
            Image heartImg;
            if (x < currentLives) {
                heartImg = new Image(fullHeart);
            } else {
                heartImg = new Image(emptyHeart);
                // Shadowed effect for lost lives
                heartImg.setColor(0.2f, 0.2f, 0.2f, 0.6f);
            }
            heartTable.add(heartImg).size(32, 32).padRight(5);
        }
    }

    public void render() {
        stage.act();
        stage.draw();
        stage.getBatch().setColor(com.badlogic.gdx.graphics.Color.WHITE);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
    }
}