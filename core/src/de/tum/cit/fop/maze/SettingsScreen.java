package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.ScrollPane;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.ui.TextButton;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;

public class SettingsScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private boolean isListeningForKey = false;

    public SettingsScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport(), game.getSpriteBatch());
        
        Table mainTable = new Table();
        mainTable.setFillParent(true);
        
        Table contentTable = new Table();
        contentTable.pad(20);

        Label title = new Label("CONTROLS", game.getSkin(), "title");
        mainTable.add(title).padBottom(20).row();

        // Create a row for each GameAction
        for (GameAction action : GameAction.values()) {
            contentTable.add(new Label(action.name(), game.getSkin())).left().padRight(20);
            
            String keyName = Input.Keys.toString(game.getInputManager().getKeyForAction(action));
            final TextButton keyBtn = new TextButton(keyName, game.getSkin());
            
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
            
            contentTable.add(keyBtn).width(150).row();
        }

        ScrollPane scrollPane = new ScrollPane(contentTable, game.getSkin());
        mainTable.add(scrollPane).expand().fill().row();

        TextButton backBtn = new TextButton("Back", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        mainTable.add(backBtn).width(200).padTop(20).padBottom(20);

        stage.addActor(mainTable);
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
