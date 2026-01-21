package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.FitViewport;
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

        populateColumn(leftCol, movementActions);
        populateColumn(middleCol, systemActions);
        populateColumn(rightCol, shootingActions);

        mainTable.add(leftCol).top().padRight(15);
        mainTable.add(middleCol).top().padLeft(15).padRight(15);
        mainTable.add(rightCol).top().padLeft(15);
        mainTable.row();

        TextButton backBtn = new TextButton("Back", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.setScreen(previousScreen);
            }
        });
        mainTable.add(backBtn).colspan(3).width(200).padTop(30).padBottom(20);

        stage.addActor(mainTable);
    }

    private void populateColumn(Table table, List<GameAction> actions) {
        for (GameAction action : actions) {
            Label label = new Label(action.name(), game.getSkin());
            label.setFontScale(0.8f);
            table.add(label).left().padRight(10);
            
            String keyName = Input.Keys.toString(game.getInputManager().getKeyForAction(action));
            final TextButton keyBtn = new TextButton(keyName, game.getSkin());
            keyBtn.getLabel().setFontScale(0.8f);
            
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
                                keyBtn.setText(Input.Keys.toString(keycode));
                                isListeningForKey = false;
                                // Restore the stage as input processor
                                Gdx.input.setInputProcessor(stage);
                                return true;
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
