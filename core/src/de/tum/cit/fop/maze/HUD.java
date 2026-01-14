package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class HUD {
    public Stage stage;
    private Label livesLabel;
    private Label keyLabel;

    public HUD(SpriteBatch batch, Skin skin) {
        // Use the shared SpriteBatch to improve performance
        stage = new Stage(new ScreenViewport(), batch);
        Table table = new Table();
        table.top();
        table.setFillParent(true);

        Label.LabelStyle labelStyle = new Label.LabelStyle(skin.getFont("font"), Color.WHITE);

        livesLabel = new Label("Lives: 3", labelStyle);
        keyLabel = new Label("Key: No", labelStyle);

        table.add(livesLabel).expandX().padTop(10);
        table.add(keyLabel).expandX().padTop(10);

        stage.addActor(table);
    }

    public void update(Player player) {
        livesLabel.setText("Lives: " + player.getLives());
        keyLabel.setText("Key: " + (player.hasKey() ? "Yes" : "No"));

        if (player.getLives() <= 0) {
            livesLabel.setColor(Color.RED);
        }
    }

    public void render() {
        stage.act();
        stage.draw();
    }

    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
    }
}