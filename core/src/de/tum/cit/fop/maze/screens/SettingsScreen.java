package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Dialog;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
import de.tum.cit.fop.maze.utils.GameAction;
import de.tum.cit.fop.maze.MazeRunnerGame;

import java.util.ArrayList;
import java.util.List;

public class SettingsScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final Screen previousScreen;
    private boolean isListeningForKey = false;

    /**
     * Constructor for SettingsScreen.
     * @param game The main game class.
     * @param previousScreen The screen to return to when "Back" is pressed.
     */
    public SettingsScreen(MazeRunnerGame game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        this.stage = new Stage(new FitViewport(1280, 720), game.getSpriteBatch());
        
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        
        Label title = new Label("CONTROLS", game.getSkin(), "title");
        mainTable.add(title).colspan(3).padTop(20).padBottom(150).row();

        // Define groups
        List<GameAction> movementActions = new ArrayList<>();
        movementActions.add(GameAction.MOVE_UP);
        movementActions.add(GameAction.MOVE_DOWN);
        movementActions.add(GameAction.MOVE_LEFT);
        movementActions.add(GameAction.MOVE_RIGHT);
        movementActions.add(GameAction.SPRINT);

        List<GameAction> shootingActions =  new ArrayList<>();
        shootingActions.add(GameAction.SHOOT_UP);
        shootingActions.add(GameAction.SHOOT_LEFT);
        shootingActions.add(GameAction.SHOOT_DOWN);
        shootingActions.add(GameAction.SHOOT_RIGHT);

        List<GameAction> systemActions = new ArrayList<>();
        for (GameAction action : GameAction.values()) {
            if (!movementActions.contains(action) && !shootingActions.contains(action)) {
                systemActions.add(action);
            }
        }

        // Create columns
        Table leftCol = new Table();
        Table middleCol = new Table();
        Table rightCol = new Table();

        leftCol.add(new Label("MOVEMENT", game.getSkin())).padBottom(10).row();
        middleCol.add(new Label("SYSTEM", game.getSkin())).padBottom(10).row();
        rightCol.add(new Label("COMBAT", game.getSkin())).padBottom(10).row();

        populateColumn(leftCol, movementActions);
        populateColumn(middleCol, systemActions);
        populateColumn(rightCol, shootingActions);

        mainTable.add(leftCol).top().padRight(15);
        mainTable.add(middleCol).top().padLeft(15).padRight(15);
        mainTable.add(rightCol).top().padLeft(15);
        mainTable.row();

        Table bottomTable = new Table();

        TextButton resetProgressBtn = new TextButton("Reset Progress", game.getSkin());
        resetProgressBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                Dialog confirmationDialog = new Dialog("", game.getSkin()) {
                    @Override
                    protected void result(Object object) {
                        if(Boolean.TRUE.equals(object)) {
                            // 1. Reset Achievements (Wipes your medals/progress)
                            game.getAchievementManager().resetAchievements();

                            // 2. Reset GameState (Wipes XP, Skill Points, and Levels)
                            // Creating a 'new GameState()' sets all levels and points back to 0
                            de.tum.cit.fop.maze.data.GameState newState = new de.tum.cit.fop.maze.data.GameState();
                            game.getSaveManager().saveGame(newState);

                            // 3. Show the confirmation message
                            Dialog doneDialog = new Dialog("", game.getSkin()){
                                @Override
                                protected void result(Object object) {
                                    // Refresh the screen
                                    game.setScreen(new SettingsScreen(game, previousScreen));
                                }
                            };
                            doneDialog.text("All progress, levels, and achievements reset!");
                            doneDialog.button("OK");
                            doneDialog.show(stage);
                        }
                    }
                };
                confirmationDialog.text("Are you sure you want to reset your progress?");
                confirmationDialog.button("Yes", true);
                confirmationDialog.button("No", false);
                confirmationDialog.show(stage);
            }
        });
        bottomTable.add(resetProgressBtn).width(350).padRight(20);

        TextButton resetBtn = new TextButton("Reset to Defaults", game.getSkin());
        resetBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.getInputManager().resetToDefaults();
                game.setScreen(new SettingsScreen(game, previousScreen));
            }
        });
        bottomTable.add(resetBtn).width(350).padRight(20);

        TextButton backBtn = new TextButton("Back", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(previousScreen);
            }
        });
        bottomTable.add(backBtn).width(200);

        mainTable.add(bottomTable).colspan(3).padTop(30).padBottom(20);

        stage.addActor(mainTable);
    }

    private void populateColumn(Table table, List<GameAction> actions) {
        for (GameAction action : actions) {
            Label label = new Label(action.name(), game.getSkin());
            label.setFontScale(0.8f);
            table.add(label).left().padRight(10);
            
            int currentKey = game.getInputManager().getKeyForAction(action);
            String keyName = Input.Keys.toString(currentKey);
            final TextButton keyBtn = new TextButton(keyName, game.getSkin());
            keyBtn.getLabel().setFontScale(0.8f);
            
            // Check for conflicts
            boolean conflict = false;
            for (GameAction otherAction : GameAction.values()) {
                if (otherAction != action && game.getInputManager().getKeyForAction(otherAction) == currentKey) {
                    conflict = true;
                    break;
                }
            }
            if (conflict) {
                keyBtn.setColor(Color.RED);
            } else {
                keyBtn.setColor(Color.WHITE);
            }
            
            keyBtn.addListener(new ChangeListener() {
                @Override
                public void changed(ChangeEvent event, Actor actor) {
                    if (!isListeningForKey) {
                        isListeningForKey = true;
                        keyBtn.setText("Press any key...");
                        
                        Gdx.input.setInputProcessor(new InputAdapter() {
                            @Override
                            public boolean keyDown(int keycode) {
                                game.getInputManager().remap(action, keycode);
                                finishRemap();
                                // Refresh screen to update conflict colors
                                game.setScreen(new SettingsScreen(game, previousScreen));
                                return true;
                            }

                            @Override
                            public boolean touchDown(int screenX, int screenY, int pointer, int button) {
                                finishRemap();
                                keyBtn.setText(Input.Keys.toString(game.getInputManager().getKeyForAction(action)));
                                return true;
                            }
                            
                            private void finishRemap() {
                                isListeningForKey = false;
                                Gdx.input.setInputProcessor(stage);
                            }
                        });
                    }
                }
            });
            
            table.add(keyBtn).width(120).height(50).padBottom(10).row();
        }
    }

    @Override
    public void show() {
        Gdx.input.setInputProcessor(stage);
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
