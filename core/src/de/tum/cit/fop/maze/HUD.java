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
    private TextureRegion fullHeart, emptyHeart, speedBoostRegion;
    private final int MAX_LIVES = 3;
    private Table powerupTable;
    private Label timerLabel;

    public HUD(SpriteBatch batch, Skin skin, TextureRegion full, TextureRegion empty, TextureRegion speedBoost) {
        this.fullHeart = full;
        this.emptyHeart = empty;
        this.speedBoostRegion = speedBoost;

        stage = new Stage(new ScreenViewport(), batch);
        Table mainTable = new Table();
        mainTable.top().left(); // Align the whole UI to top-left
        mainTable.setFillParent(true);

        heartTable = new Table(); // This holds the heart images
        keyLabel = new Label("Key: Missing", new Label.LabelStyle(skin.getFont("font"), Color.WHITE));
        powerupTable = new Table();

        timerLabel = new Label("", skin);
        timerLabel.setPosition(20, 20);
        stage.addActor(timerLabel);

        // CRITICAL: Add the heartTable to the mainTable so it renders
        mainTable.add(heartTable).pad(10).left(); // Add hearts first
        mainTable.row(); // THIS LINE moves the next item to the next row
        mainTable.add(powerupTable).padLeft(10).left(); // Power-ups appear under hearts

        // Expand the key to the right across both rows
        mainTable.add(keyLabel).expandX().right().pad(10).top();
        stage.addActor(mainTable);
    }

    public void update(Player player, float levelTimeRemaining) {
        keyLabel.setText("Key: " + (player.hasKey() ? "Obtained" : "Missing"));

        timerLabel.setText("Time: " + (int) levelTimeRemaining / 60 + "m " + (int) levelTimeRemaining % 60 + "s");

        if(levelTimeRemaining < 10)
            timerLabel.setColor(Color.RED);
        else
            timerLabel.setColor(Color.WHITE);

        heartTable.clearChildren();
        int currentLives = player.getLives();

        // We now loop 4 times to show the extra empty slot
        for (int i = 0; i < 4; i++) {
            Image heartImg = new Image(fullHeart);
            if (i < currentLives) {
                // This heart is ACTIVE. It must be full color (White).
                heartImg.setColor(Color.WHITE);
            } else {
                // This heart is EMPTY/NOT PICKED UP. It must be shadowy.
                heartImg.setColor(0.2f, 0.2f, 0.2f, 0.5f);
            }

            heartTable.add(heartImg).size(32, 32).padRight(5);
        }

        powerupTable.clearChildren();

        if (player.getSpeedBoostTimer() > 0) {
            // Use speedBoostRegion here to match the variable at the top
            Image thunderImg = new Image(speedBoostRegion);
            thunderImg.setColor(Color.YELLOW);

            float ratio = player.getSpeedBoostTimer() / 5.0f;
            thunderImg.setScaleY(ratio);

            powerupTable.add(thunderImg).size(32, 32);
        }
    }

    public void render() {
        stage.act();
        stage.draw();
        stage.getBatch().setColor(Color.WHITE);
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
    }
}