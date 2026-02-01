package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import de.tum.cit.fop.maze.data.Achievement;
import de.tum.cit.fop.maze.MazeRunnerGame;

/**
 * The screen displaying the list of achievements and their status.
 */
public class AchievementsScreen implements Screen {
    private MazeRunnerGame game;
    private Stage stage;
    private Screen previousScreen;
    private ScrollPane scrollPane;

    /**
     * Constructs a new AchievementsScreen.
     *
     * @param game           The main game instance.
     * @param previousScreen The screen to return to when "Back" is pressed.
     */
    public AchievementsScreen(MazeRunnerGame game, Screen previousScreen) {
        this.game = game;
        this.previousScreen = previousScreen;
        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        mainTable.add(new Label("ACHIEVEMENTS", game.getSkin(), "title")).expandX().padBottom(50).row();

        Table achievements = new Table();
        achievements.center();
        achievements.defaults().pad(4f).center();

        for(Achievement a : game.getAchievementManager().getAchievements()){
            Label nameLabel = new Label(a.name, game.getSkin());
            Label descriptionLabel = new Label(a.description, game.getSkin());
            nameLabel.setWrap(true);
            descriptionLabel.setWrap(true);


            if(a.unlocked){
                nameLabel.setColor(Color.GREEN);
                descriptionLabel.setColor(Color.GREEN);
            }
            else {
                nameLabel.setColor(Color.GRAY);
                descriptionLabel.setColor(Color.GRAY);
            }

            achievements.add(nameLabel).width(400);
            achievements.add(descriptionLabel).width(375).row();
        }

        scrollPane = new ScrollPane(achievements, game.getSkin());
        scrollPane.setFadeScrollBars(false);
        scrollPane.setScrollingDisabled(true, false);
        mainTable.add(scrollPane).expand().fill().colspan(3).row();

        TextButton backBtn = new TextButton("Back", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (previousScreen != null) {
                    game.setScreen(previousScreen);
                    dispose();
                } else {
                    game.goToMenu();
                }
            }
        });
        mainTable.add(backBtn).colspan(3).padTop(20f);
        stage.addActor(mainTable);
    }

    /**
     * Called when this screen becomes the current screen.
     */
    @Override
    public void show() {
        stage.setScrollFocus(scrollPane);
    }

    /**
     * Renders the achievements screen.
     *
     * @param delta The time elapsed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) {
        stage.getViewport().update(width, height, true);
    }
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}

    /**
     * Disposes of resources.
     */
    @Override
    public void dispose() {
        stage.dispose();
    }
}
