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
        keyLabel.setText("Key: " + (player.hasKey() ? "Obtained" : "Missing"));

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