package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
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

/**
 * The screen displaying the top high scores.
 */
public class LeaderboardScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;

    /**
     * Constructs a new LeaderboardScreen.
     *
     * @param game The main game instance.
     */
    public LeaderboardScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new FitViewport(1280, 720), game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("HIGH SCORES", game.getSkin(), "title")).colspan(2).padBottom(50).row();

        Preferences prefs = Gdx.app.getPreferences("TopScores");

        String row1 = "1. " + prefs.getString("n1", "---") + " : " + prefs.getInteger("s1", 0);
        table.add(new Label(row1, game.getSkin())).colspan(2).padBottom(10).row();

        String row2 = "2. " + prefs.getString("n2", "---") + " : " + prefs.getInteger("s2", 0);
        table.add(new Label(row2, game.getSkin())).colspan(2).padBottom(10).row();

        String row3 = "3. " + prefs.getString("n3", "---") + " : " + prefs.getInteger("s3", 0);
        table.add(new Label(row3, game.getSkin())).colspan(2).padBottom(30).row();

        TextButton resetBtn =  new TextButton("Reset HighScores", game.getSkin());
        resetBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Preferences prefs = Gdx.app.getPreferences("TopScores");
                prefs.clear();
                prefs.flush();

                game.setScreen(new LeaderboardScreen(game));
            }
        });

        TextButton backBtn = new TextButton("Back to menu", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });

        table.add(resetBtn).width(400).padTop(10);
        table.add(backBtn).width(400).padTop(10);
    }

    /**
     * Renders the leaderboard screen.
     *
     * @param delta The time elapsed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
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
