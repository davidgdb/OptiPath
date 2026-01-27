package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.screens.*;

/**
 * The MazeRunnerGame class represents the core of the Maze Runner game.
 * It manages the screens and global resources like SpriteBatch and Skin.
 */
public class MazeRunnerGame extends Game {
    private static final String PREF_FULLSCREEN = "fullscreen_enabled";

    private SpriteBatch spriteBatch;
    private Skin skin;
    private Animation<TextureRegion> characterDownAnimation;
    private Music backgroundMusic;
    private Texture characterTexture;
    private SaveManager saveManager;
    private InputManager inputManager;
    private AchievementManager achievementManager;
    private AssetManager assetManager;

    // cache the main menu
    private MenuScreen menuScreen;

    // LibGDX uses create() instead of constructor
    @Override
    public void create() {
        // Restore display mode from preferences
        Preferences prefs = Gdx.app.getPreferences("maze_runner_settings");
        boolean fullscreen = prefs.getBoolean(PREF_FULLSCREEN, true);

        if (fullscreen) {
            if (!Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode(Gdx.graphics.getMonitor()));
                Gdx.app.log("MazeRunnerGame", "Restored fullscreen mode from preferences.");
            }
        } else {
            if (Gdx.graphics.isFullscreen()) {
                Gdx.graphics.setWindowedMode(1280, 720);
                Gdx.app.log("MazeRunnerGame", "Restored windowed mode from preferences.");
            }
        }

        spriteBatch = new SpriteBatch();
        skin = new Skin(Gdx.files.internal("craft/craftacular-ui.json"));
        saveManager = new SaveManager();
        inputManager = new InputManager();
        achievementManager = new AchievementManager();
        assetManager = new AssetManager();

        // Queue Assets
        assetManager.load("basictiles.png", Texture.class);
        assetManager.load("mobs.png", Texture.class);
        assetManager.load("character.png", Texture.class);
        assetManager.load("exit_arrow.png", Texture.class);
        assetManager.load("spikes.png", Texture.class);
        assetManager.load("turret.png", Texture.class);
        assetManager.load("gun.png", Texture.class);
        assetManager.load("objects.png", Texture.class);

        assetManager.finishLoading();

        Json json = new Json();
        @SuppressWarnings("unchecked")
        Array<Achievement> loaded = json.fromJson(Array.class, Achievement.class, Gdx.files.internal("achievements.json"));
        achievementManager.load(loaded);

        loadCharacterAnimation();

        playMusic("background.mp3");
        goToMenu();
    }

    public void toggleFullscreen() {
        Preferences prefs = Gdx.app.getPreferences("maze_runner_settings");
        if (Gdx.graphics.isFullscreen()) {
            Gdx.graphics.setWindowedMode(1280, 720);
            prefs.putBoolean(PREF_FULLSCREEN, false);
        } else {
            Gdx.graphics.setFullscreenMode(Gdx.graphics.getDisplayMode(Gdx.graphics.getMonitor()));
            prefs.putBoolean(PREF_FULLSCREEN, true);
        }
        prefs.flush();
    }

    public void goToMenu() {
        // Dispose current screen if it's not the menu (to avoid memory leaks)
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }

        // Initialize only if it doesn't exist yet
        if (menuScreen == null) {
            menuScreen = new MenuScreen(this);
        }
        this.setScreen(menuScreen);
    }

    public void goToLevelSelection() {
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        this.setScreen(new LevelSelectionScreen(this));
    }

    public void goToGame(String mapPath) {
        // Dispose current screen if it's not the menu
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        // We MUST create a new GameScreen to reset the state (lives, position, etc.)
        this.setScreen(new GameScreen(this, mapPath));
    }

    public void goToGame(GameState state) {
        // Dispose current screen if it's not the menu
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        // Load game from state
        this.setScreen(new GameScreen(this, state));
    }

    public void goToGameOver(boolean victory, int score) {
        // Dispose current screen if it's not the menu
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        this.setScreen(new GameOverScreen(this, victory, score));
    }

    public void goToSettings() {
        Screen current = getScreen();
        this.setScreen(new SettingsScreen(this, current));
    }

    public void goToLeaderboard() {
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        this.setScreen(new LeaderboardScreen(this));
    }

    /**
     * Switches to the achievements screen, remembering the current screen to return to.
     */
    public void goToAchievements() {
        Screen current = getScreen();
        this.setScreen(new AchievementsScreen(this, current));
    }

    public void goToPause(GameScreen parent) {
        // Do NOT dispose the current screen (GameScreen) as we want to resume it later
        this.setScreen(new PauseScreen(this, parent));
    }

    @Override
    public void render() {
        // Global fullscreen toggle check
        if (inputManager.isJustPressed(GameAction.TOGGLE_FULLSCREEN)) {
            toggleFullscreen();
        }
        super.render(); // delegates render to the active screen
    }

    private void loadCharacterAnimation() {
        characterTexture = assetManager.get("character.png", Texture.class);
        TextureRegion walk1 = new TextureRegion(characterTexture, 0, 0, 16, 32);
        TextureRegion walk2 = new TextureRegion(characterTexture, 16, 0, 16, 32);
        TextureRegion walk3 = new TextureRegion(characterTexture, 32, 0, 16, 32);
        TextureRegion walk4 = new TextureRegion(characterTexture, 48, 0, 16, 32);
        characterDownAnimation = new Animation<>(0.1f, Array.with(walk1, walk2, walk3, walk4));
    }

    public void playMusic(String filePath) {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            backgroundMusic.dispose();
        }
        backgroundMusic = Gdx.audio.newMusic(Gdx.files.internal(filePath));
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.1f);
        backgroundMusic.play();
    }

    public Skin getSkin() { return skin; }
    public SpriteBatch getSpriteBatch() { return spriteBatch; }
    public Animation<TextureRegion> getCharacterDownAnimation() { return characterDownAnimation; }
    public SaveManager getSaveManager() { return saveManager; }
    public InputManager getInputManager() { return inputManager; }
    public AchievementManager getAchievementManager() { return achievementManager; }
    public AssetManager getAssetManager() { return assetManager; }

    @Override
    public void dispose() {
        // dispose screens
        if (menuScreen != null) menuScreen.dispose();
        if (getScreen() != null && getScreen() != menuScreen) getScreen().dispose();

        spriteBatch.dispose();
        skin.dispose();
        if (backgroundMusic != null) backgroundMusic.dispose();
        if (assetManager != null) assetManager.dispose();
    }
}
