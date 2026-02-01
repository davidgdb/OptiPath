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
        this.state = game.getSaveManager().loadGame();

        Table mainTable = new Table();
        mainTable.setFillParent(true);
        stage.addActor(mainTable);

        mainTable.add(new Label("SKILL TREE", game.getSkin(), "title")).padBottom(20).row();

        pointsLabel = new Label("Skill Points Available: " + state.getSkillPoints(), game.getSkin());
        pointsLabel.setColor(Color.YELLOW);
        mainTable.add(pointsLabel).padBottom(40).row();

        Table skillTable = new Table();
        skillTable.defaults().pad(10);

        addSkillRow(skillTable, "Vitality (+1 Life)", state.getHealthLevel(), "health");
        addSkillRow(skillTable, "Agility (+Speed)", state.getSpeedLevel(), "speed");
        addSkillRow(skillTable, "Fortitude (Damage Red.)", state.getDefenseLevel(), "defense");

        mainTable.add(skillTable).row();

        // --- NEW RESET BUTTON ---
        TextButton resetSkillsBtn = new TextButton("Reset Skill Points", game.getSkin());
        resetSkillsBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                // Return spent points to the pool
                int spentPoints = state.getHealthLevel() + state.getSpeedLevel() + state.getDefenseLevel();
                state.setSkillPoints(state.getSkillPoints() + spentPoints);

                // Reset levels to 0
                state.setHealthLevel(0);
                state.setSpeedLevel(0);
                state.setDefenseLevel(0);

                game.getSaveManager().saveGame(state);
                game.setScreen(new SkillTreeScreen(game)); // Refresh
            }
        });
        mainTable.add(resetSkillsBtn).padTop(30).width(350).row();

        TextButton backBtn = new TextButton("Back to Menu", game.getSkin());
        backBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) { game.goToMenu(); }
        });
        mainTable.add(backBtn).padTop(10).width(350);
    }

    private void addSkillRow(Table table, String skillName, int currentLevel, final String type) {
        table.add(new Label(skillName, game.getSkin())).left().width(450).padLeft(20);

        // Color level red if maxed out
        Label levelLabel = new Label("Lvl: " + currentLevel + "/5", game.getSkin());
        if (currentLevel >= 5) levelLabel.setColor(Color.RED);
        table.add(levelLabel).width(150).padLeft(20);

        TextButton upgradeBtn = new TextButton("Upgrade (1pt)", game.getSkin());

        // --- CAP LOGIC (5) ---
        if (state.getSkillPoints() <= 0 || currentLevel >= 5) {
            upgradeBtn.setDisabled(true);
            upgradeBtn.setColor(Color.GRAY);
            if (currentLevel >= 5) upgradeBtn.setText("MAXED");
        }

        upgradeBtn.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                if (state.getSkillPoints() > 0) {
                    if (type.equals("health") && state.getHealthLevel() < 5) {
                        state.setHealthLevel(state.getHealthLevel() + 1);
                    } else if (type.equals("speed") && state.getSpeedLevel() < 5) {
                        state.setSpeedLevel(state.getSpeedLevel() + 1);
                    } else if (type.equals("defense") && state.getDefenseLevel() < 5) {
                        state.setDefenseLevel(state.getDefenseLevel() + 1);
                    } else {
                        return; // Exit if already at cap
                    }

                    state.setSkillPoints(state.getSkillPoints() - 1);
                    game.getSaveManager().saveGame(state);
                    game.setScreen(new SkillTreeScreen(game));
                }
            }
        });
        table.add(upgradeBtn).width(275).padLeft(40).padBottom(10).row();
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