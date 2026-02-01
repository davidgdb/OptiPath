package de.tum.cit.fop.maze.ui;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.entities.Player;

import static com.badlogic.gdx.scenes.scene2d.actions.Actions.*;

/**
 * The Heads-Up Display (HUD) overlay.
 * Displays player health, key status, timer, and active power-ups.
 */
public class HUD {
    public Stage stage;
    private Label keyLabel;
    private Table heartTable;
    private TextureRegion fullHeart, emptyHeart, speedBoostRegion, shieldRegion;
    private final int MAX_LIVES = 3;
    private Table powerupTable;
    private Label timerLabel;

    /**
     * Constructs a new HUD.
     *
     * @param batch      The sprite batch for rendering.
     * @param skin       The UI skin.
     * @param full       The texture region for a full heart.
     * @param empty      The texture region for an empty heart.
     * @param speedBoost The texture region for the speed boost icon.
     * @param shield     The texture region for the shield icon.
     */
    public HUD(SpriteBatch batch, Skin skin, TextureRegion full, TextureRegion empty, TextureRegion speedBoost, TextureRegion shield) {
        this.fullHeart = full;
        this.emptyHeart = empty;
        this.speedBoostRegion = speedBoost;
        this.shieldRegion = shield;

        stage = new Stage(new ScreenViewport(), batch);
        Table mainTable = new Table();
        mainTable.top().left();
        mainTable.setFillParent(true);

        heartTable = new Table();
        keyLabel = new Label("Key: Missing", new Label.LabelStyle(skin.getFont("font"), Color.WHITE));
        powerupTable = new Table();

        timerLabel = new Label("", skin);
        timerLabel.setPosition(20, 20);
        stage.addActor(timerLabel);

        mainTable.add(heartTable).pad(10).left();
        mainTable.row();
        mainTable.add(powerupTable).padLeft(10).left();

        mainTable.add(keyLabel).expandX().right().pad(10).top();
        stage.addActor(mainTable);
    }

    /**
     * Updates the HUD elements based on the player's state.
     *
     * @param player             The player entity.
     * @param levelTimeRemaining The remaining time in the level.
     */
    public void update(Player player, float levelTimeRemaining) {
        keyLabel.setText("Key: " + (player.hasKey() ? "Obtained" : "Missing"));

        timerLabel.setText("Time: " + (int) levelTimeRemaining / 60 + "m " + (int) levelTimeRemaining % 60 + "s");

        if(levelTimeRemaining < 10)
            timerLabel.setColor(Color.RED);
        else
            timerLabel.setColor(Color.WHITE);

        heartTable.clearChildren();
        int currentLives = player.getLives();

        for (int i = 0; i < currentLives; i++) {
            Image heartImg = new Image(fullHeart);
            if (i < currentLives) {
                heartImg.setColor(Color.WHITE);
            } else {
                heartImg.setColor(0.2f, 0.2f, 0.2f, 0.5f);
            }

            heartTable.add(heartImg).size(32, 32).padRight(5);
        }

        powerupTable.clearChildren();

        if (player.getSpeedBoostTimer() > 0) {
            Image thunderImg = new Image(speedBoostRegion);
            thunderImg.setColor(Color.YELLOW);

            float ratio = player.getSpeedBoostTimer() / 5.0f;
            thunderImg.setScaleY(ratio);

            powerupTable.add(thunderImg).size(32, 32);
        }

        if (player.getShieldTimer() > 0) {
            Image shieldImg = new Image(shieldRegion);
            shieldImg.setColor(Color.CYAN);

            float ratio = player.getShieldTimer() / 5.0f;
            shieldImg.setScaleY(ratio);

            powerupTable.add(shieldImg).size(32, 32);
        }
    }

    /**
     * Displays a floating text animation for a time bonus.
     *
     * @param amount The amount of time added.
     */
    public void showTimeBonus(int amount) {
        Label bonusLabel = new Label("+" + amount, timerLabel.getStyle());
        bonusLabel.setColor(Color.GREEN);

        bonusLabel.setPosition(timerLabel.getX() + 30, timerLabel.getY() + 20);

        stage.addActor(bonusLabel);

        bonusLabel.addAction(sequence(
                parallel(
                        moveBy(0, 40, 1.2f),
                        fadeOut(1.2f)
                ),
                removeActor()
        ));
    }

    /**
     * Renders the HUD.
     *
     * @param delta The time elapsed since the last frame.
     */
    public void render(float delta) {
        stage.act(delta);
        stage.draw();
        stage.getBatch().setColor(Color.WHITE);
    }

    /**
     * Resizes the HUD viewport.
     *
     * @param width  The new width.
     * @param height The new height.
     */
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Disposes of the HUD resources.
     */
    public void dispose() {
        stage.dispose();
    }
}
