package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.maze.utils.GameAction;
import de.tum.cit.fop.maze.MazeRunnerGame;

/**
 * The screen displayed when the game is paused.
 * Allows resuming, saving, and accessing settings/achievements.
 */
public class PauseScreen implements Screen {
    private final MazeRunnerGame game;
    private final GameScreen parentScreen;
    private final Stage stage;

    /**
     * Constructs a new PauseScreen.
     *
     * @param game         The main game instance.
     * @param parentScreen The game screen that was paused.
     */
    public PauseScreen(MazeRunnerGame game, GameScreen parentScreen) {
        this.game = game;
        this.parentScreen = parentScreen;
        this.stage = new Stage(new FitViewport(1280, 720), game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("PAUSED", game.getSkin(), "title")).padBottom(50).row();

        TextButton resumeBtn = new TextButton("Resume", game.getSkin());
        resumeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(parentScreen);
                dispose();
            }
        });
        table.add(resumeBtn).width(300).padBottom(20).row();

        TextButton achievementsBtn = new TextButton("Achievements", game.getSkin());
        achievementsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToAchievements();
            }
        });
        table.add(achievementsBtn).width(300).padBottom(20).row();

        TextButton settingsBtn = new TextButton("Settings", game.getSkin());
        settingsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });
        table.add(settingsBtn).width(300).padBottom(20).row();

        TextButton saveExitBtn = new TextButton("Save & Exit", game.getSkin());
        saveExitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                parentScreen.saveGame();
                parentScreen.dispose();
                game.goToMenu();
                dispose();
            }
        });
        table.add(saveExitBtn).width(300).row();
    }

    /**
     * Renders the pause screen.
     *
     * @param delta The time elapsed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        if (game.getInputManager().isJustPressed(GameAction.PAUSE)) {
            game.setScreen(parentScreen);
            dispose();
            return;
        }

        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }

    /**
     * Sets the input processor when the screen is shown.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override
    public void hide() {}

    @Override
    public void pause() {}

    @Override
    public void resume() {}

    /**
     * Disposes of resources.
     */
    @Override
    public void dispose() {
        stage.dispose();
    }
}
