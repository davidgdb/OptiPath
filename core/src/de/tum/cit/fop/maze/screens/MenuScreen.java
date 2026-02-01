package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.maze.data.GameState;
import de.tum.cit.fop.maze.MazeRunnerGame;

public class MenuScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Table table;

    public MenuScreen(MazeRunnerGame game) {
        this.game = game;

        // Use FitViewport for UI so it scales correctly
        this.stage = new Stage(new FitViewport(1280, 720), game.getSpriteBatch());

        table = new Table();
        table.setFillParent(true);
        stage.addActor(table);
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
        
        // Rebuild UI every time the screen is shown to update button states
        table.clear();

        table.add(new Label("OPTIPATH", game.getSkin(), "title")).padBottom(50).row();

        // New Game Button
        TextButton newGameBtn = new TextButton("New Game", game.getSkin());
        newGameBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLevelSelection();
            }
        });
        table.add(newGameBtn).width(300).padBottom(10).row();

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
                game.goToGame(endlessState);
            }
        });
        table.add(endlessBtn).width(300).padBottom(10).row();

        // Check for save game
        if (game.getSaveManager().hasSaveGame()) {
            TextButton continueBtn = new TextButton("Continue", game.getSkin());
            
            GameState state = game.getSaveManager().loadGame();
            if (state != null && state.isLevelFinished()) {
                continueBtn.setTouchable(Touchable.disabled);
                continueBtn.setColor(Color.GRAY);
            } else {
                continueBtn.addListener(new ChangeListener() {
                    @Override
                    public void changed(ChangeEvent event, Actor actor) {
                        if (state != null)
                            game.goToGame(state);
                    }
                });
            }
            table.add(continueBtn).width(300).padBottom(10).row();
        }

        TextButton leaderboardBtn = new TextButton("Leaderboard", game.getSkin());
        leaderboardBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToLeaderboard();
            }
        });
        table.add(leaderboardBtn).width(300).padBottom(10).row();

        TextButton skillTreeBtn = new TextButton("Skill Tree", game.getSkin());
        skillTreeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSkillTree();
            }
        });
        table.add(skillTreeBtn).width(300).padBottom(10).row();

        TextButton achievementsBtn = new TextButton("Achievements", game.getSkin());
        achievementsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToAchievements();
            }
        });
        table.add(achievementsBtn).width(300).padBottom(10).row();

        TextButton settingsBtn = new TextButton("Settings", game.getSkin());
        settingsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToSettings();
            }
        });
        table.add(settingsBtn).width(300).padBottom(10).row();

        TextButton exitBtn = new TextButton("Exit", game.getSkin());
        exitBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Gdx.app.exit();
            }
        });
        table.add(exitBtn).width(300).row();
    }

    @Override
    public void render(float delta) {
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(Math.min(Gdx.graphics.getDeltaTime(), 1 / 30f));
        stage.draw();
    }

    @Override public void resize(int width, int height) { stage.getViewport().update(width, height, true); }
    @Override public void dispose() { stage.dispose(); }
    
    @Override public void hide() {}
    @Override public void pause() {}
    @Override public void resume() {}
}
