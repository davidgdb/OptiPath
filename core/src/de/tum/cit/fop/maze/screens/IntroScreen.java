package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.utils.Align;
import de.tum.cit.fop.maze.MazeRunnerGame;

/**
 * The intro screen displaying the game's backstory with a typewriter effect.
 */
public class IntroScreen implements Screen {
    private final MazeRunnerGame game;
    private BitmapFont font;

    private final String story = "WORLD DATA: YEAR 2084 | LOCATION: SECTOR ZERO\n" +
            "-------------------------------------------------------------\n" +
            "After the Great Collapse, the surface became uninhabitable.\n" +
            "The remnants of humanity now live in 'The Hive', a city\n" +
            "controlled by the all-seeing OptiPath AI. You are a Runner,\n" +
            "a scavenger forced into this subterranean facility. This is\n" +
            "not just a maze; it is a sentient testing ground designed\n" +
            "to recycle the weak. The system is failing. To stabilize\n" +
            "the core and find a way back to the surface, you must\n" +
            "navigate through a graveyard of military technology.\n" +
            "MISSION OBJECTIVES:\n" +
            "1. SECURE THE ENCRYPTION KEY\n" +
            "2. REACH THE ACCESS PORTAL\n" +
            "TACTICAL THREATS DETECTED:\n" +
            "- HAZARDS: SPIKES, FIRE, SLOW REGIONS AND STUCK ZONES\n" +
            "- DANGEROUS ENEMIES AND SUICIDERS: PATROLLING\n" +
            "- LETHAL TURRETS AND MORTARS: ACTIVE\n" +
            "The maze is watching. The system is hungry.\n" +
            "\n" +
            "PROCEED WITH CAUTION, RUNNER!";
    private String displayedText = "";
    private float stateTime = 0;
    private float cooldown = 0.05f;
    private int charIndex = 0;

    /**
     * Constructs a new IntroScreen.
     *
     * @param game The main game instance.
     */
    public IntroScreen(MazeRunnerGame game) {
        this.game = game;
        this.font = game.getSkin().getFont("font");
        this.font.getData().setScale(1.1f);
    }

    /**
     * Called when this screen becomes the current screen.
     */
    @Override
    public void show() {
        Gdx.input.setInputProcessor(null);
    }

    /**
     * Renders the intro screen with the scrolling text.
     *
     * @param delta The time elapsed since the last frame.
     */
    @Override
    public void render(float delta) {
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        stateTime += delta;
        if (stateTime >= cooldown && charIndex < story.length()) {
            displayedText += story.charAt(charIndex);
            charIndex++;
            stateTime = 0;
        }

        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();

        float textWidth = screenWidth * 0.8f;

        float x = (screenWidth - textWidth) / 2f;
        float y = screenHeight * 0.925f;

        game.getSpriteBatch().begin();

        font.setColor(Color.CYAN);
        font.draw(game.getSpriteBatch(), displayedText, x, y, textWidth, Align.center, true);

        font.setColor(Color.GRAY);
        font.draw(game.getSpriteBatch(), "PRESS [ENTER] TO SKIP", 0, screenHeight * 0.1f, screenWidth, Align.center, false);

        game.getSpriteBatch().end();

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {
            game.goToMenu();
        }
    }

    @Override
    public void resize(int width, int height) {
        game.getSpriteBatch().getProjectionMatrix().setToOrtho2D(0, 0, width, height);
    }
    @Override
    public void pause() {}
    @Override
    public void resume() {}
    @Override
    public void hide() {}
    @Override
    public void dispose() {}
}
