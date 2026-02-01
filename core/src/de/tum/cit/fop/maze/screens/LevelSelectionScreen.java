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
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.data.GameState;
import java.util.Random;

/**
 * The screen for selecting a level to play, including campaign levels and Endless Mode.
 */
public class LevelSelectionScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Constructs a new LevelSelectionScreen.
     *
     * @param game The main game instance.
     */
    public LevelSelectionScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new FitViewport(1280, 720), game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("SELECT LEVEL", game.getSkin(), "title")).padBottom(50).row();

        // Create buttons for Levels 1-5
        for (int i = 1; i <= 5; i++) {
            final int level = i;
            TextButton levelBtn = new TextButton("Level " + i, game.getSkin());
            levelBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToGame("maps/level-" + level + ".properties");
                }
            });
            table.add(levelBtn).width(300).padBottom(10).row();
        }

        // Endless Mode Button
        TextButton endlessBtn = new TextButton("Endless Mode", game.getSkin());
        endlessBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Initialize Endless Mode
                GameState endlessState = new GameState();
                endlessState.setCurrentFloor(1);
                endlessState.setLevelPath("PROCEDURAL");
                endlessState.setLives(3); // Start with 3 lives
                endlessState.setSeed(new Random().nextLong()); // Generate initial seed
                game.goToGame(endlessState);
            }
        });
        table.add(endlessBtn).width(300).padBottom(10).row();

        TextButton backBtn = new TextButton("Back", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        table.add(backBtn).width(300).padTop(20).row();
    }

    /**
     * Renders the level selection screen.
     *
     * @param delta The time elapsed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
    
    /**
     * Sets the input processor when the screen is shown.
     */
    @Override 
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
