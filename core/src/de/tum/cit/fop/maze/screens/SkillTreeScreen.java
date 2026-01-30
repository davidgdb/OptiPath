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
import de.tum.cit.fop.maze.data.GameState;
import de.tum.cit.fop.maze.MazeRunnerGame;

public class SkillTreeScreen implements Screen {
    private final MazeRunnerGame game;
    private final Stage stage;
    private final GameState state;
    private Label pointsLabel;

    public SkillTreeScreen(MazeRunnerGame game) {
        this.game = game;
        this.stage = new Stage(new ScreenViewport());
        // Load current state to get XP and Points
        this.state = game.getSaveManager().loadGame();

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        // Title
        mainTable.add(new Label("SKILL TREE", game.getSkin(), "title")).padBottom(20).row();

        // Display Points Available
        pointsLabel = new Label("Skill Points: " + state.getSkillPoints(), game.getSkin());
        pointsLabel.setColor(Color.YELLOW);
        mainTable.add(pointsLabel).padBottom(40).row();

        // Container for Skill Rows
        Table skillTable = new Table();
        skillTable.defaults().pad(10);

        // Add Skill Rows: Name | Level | Button
        addSkillRow(skillTable, "Vitality (+1 Life)", state.getHealthLevel(), "health");
        addSkillRow(skillTable, "Agility (+Speed)", state.getSpeedLevel(), "speed");
        addSkillRow(skillTable, "Fortitude (Damage Red.)", state.getDefenseLevel(), "defense");

        mainTable.add(skillTable).row();

        // Back Button
        TextButton backBtn = new TextButton("Back to Menu", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                game.goToMenu();
            }
        });
        mainTable.add(backBtn).padTop(50).width(300);
    }

    private void addSkillRow(Table table, String skillName, int currentLevel, final String type) {
        // Left-aligned skill name with enough width to prevent overlapping levels
        Label nameLabel = new Label(skillName, game.getSkin());
        table.add(nameLabel).left().width(450).padLeft(20);

        // Level indicator with its own padding
        Label levelLabel = new Label("Lvl: " + currentLevel, game.getSkin());
        table.add(levelLabel).width(150).padLeft(20);

        // Upgrade button
        TextButton upgradeBtn = new TextButton("Upgrade (1pt)", game.getSkin());

        // Disable logic if no points available
        if (state.getSkillPoints() <= 0) {
            upgradeBtn.setDisabled(true);
            upgradeBtn.setColor(Color.GRAY);
        }

        upgradeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (state.getSkillPoints() > 0) {
                    if (type.equals("health")) state.setHealthLevel(state.getHealthLevel() + 1);
                    else if (type.equals("speed")) state.setSpeedLevel(state.getSpeedLevel() + 1);
                    else if (type.equals("defense")) state.setDefenseLevel(state.getDefenseLevel() + 1);

                    state.setSkillPoints(state.getSkillPoints() - 1);
                    game.getSaveManager().saveGame(state);
                    game.setScreen(new SkillTreeScreen(game));
                }
            }
        });

        table.add(upgradeBtn).width(250).padLeft(40).padBottom(10).row();
    }

    @Override
    public void show() { Gdx.input.setInputProcessor(stage); }

    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0.1f, 0.1f, 0.1f, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        stage.act(delta);
        stage.draw();
    }

    @Override
    public void resize(int width, int height) { stage.getViewport().update(width, height, true); }

    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() { stage.dispose(); }
}