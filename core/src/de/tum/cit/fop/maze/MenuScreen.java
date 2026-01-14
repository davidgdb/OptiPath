package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class MenuScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;

    public MenuScreen(MazeRunnerGame game) {
        this.game = game;

        // Use ScreenViewport for UI so it stays consistent on resize
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());

        Table table = new Table();
        table.setFillParent(true);
        stage.addActor(table);

        table.add(new Label("OPTIPATH", game.getSkin(), "title")).padBottom(50).row();

        // Check for save game
        if (game.getSaveManager().hasSaveGame()) {
            TextButton continueBtn = new TextButton("Continue", game.getSkin());
            continueBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    GameState state = game.getSaveManager().loadGame();
                    if (state != null) {
                        game.goToGame(state);
                    }
                }
            });
            table.add(continueBtn).width(300).padBottom(20).row();
        }

        // Create buttons for Levels 1-5
        for (int i = 1; i <= 5; i++) {
            final int level = i;
            TextButton levelBtn = new TextButton("Play Level " + i, game.getSkin());
            levelBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    game.goToGame("maps/level-" + level + ".properties");
                }
            });
            table.add(levelBtn).width(300).padBottom(10).row();
        }

        TextButton settingsBtn = new TextButton("Settings", game.getSkin());
        settingsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });
        table.add(settingsBtn).width(300).padTop(10).row();

        TextButton exitBtn = new TextButton("Exit", game.getSkin());
        exitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        table.add(exitBtn).width(300).padTop(20).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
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