package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.ui.TextField;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.maze.MazeRunnerGame;

public class GameOverScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private int score;
    private BitmapFont font;

    public GameOverScreen(MazeRunnerGame game, boolean victory, int score, boolean consoleUsed) {
        this.game = game;
        this.score = score;
        this.stage = new Stage(new FitViewport(1280, 720), game.getSpriteBatch());
        // Input processor is set in show()

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        String titleText = victory ? "VICTORY!" : "GAME OVER";
        Label title = new Label(titleText, game.getSkin(), "title");

        // Green for win, Red for loss
        if (victory) {
            title.setColor(Color.GREEN);
        } else {
            title.setColor(Color.RED);
        }

        table.add(title).padBottom(50).row();

        Label scoreLabel = new Label("SCORE: " + score, game.getSkin());
        scoreLabel.setColor(Color.GOLD);
        scoreLabel.setFontScale(1.5f);
        table.add(scoreLabel).padBottom(50).row();

        if (victory) {
            if(!consoleUsed) {
                table.add(new Label("ENTER NAME: ", game.getSkin())).padBottom(10).row();

                final TextField nameInput = new TextField("", game.getSkin());
                table.add(nameInput).width(400).padBottom(30).row();

                TextButton saveAndExitBtn = new TextButton("Save and Exit", game.getSkin());
                saveAndExitBtn.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        String playerName = nameInput.getText().trim();
                        if (playerName.isEmpty()) playerName = "Unknown";

                        game.updateHighScores(playerName, score, consoleUsed);

                        game.setScreen(new LeaderboardScreen(game));
                    }
                });
                table.add(saveAndExitBtn).width(300).row();
            }
            else{
                Label warning = new Label("GAME CONSOLE WAS USED\nYOUR SCORE WILL NOT APPEAR ON THE LEADERBOARD", game.getSkin());
                warning.setAlignment(Align.center);
                table.add(warning).center().padBottom(30).row();

                TextButton backBtn = new TextButton("Back to Menu", game.getSkin());
                backBtn.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        game.goToMenu();
                    }
                });
                table.add(backBtn).width(300).row();
            }
        }
        else{
            table.add(new Label("BETTER LUCK NEXT TIME!", game.getSkin())).padBottom(30).row();

            TextButton backBtn = new TextButton("Back to Menu", game.getSkin());
            backBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToMenu();
                }
            });
            table.add(backBtn).width(300).row();
        }
    }

    @Override
    public void render(float delta) {
        // Clear with black background
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act();
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
    
    @Override 
    public void show() {
        Gdx.input.setInputProcessor(stage);
    }

    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}