package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.ui.Skin;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.data.Achievement;
import de.tum.cit.fop.maze.data.GameState;
import de.tum.cit.fop.maze.managers.AchievementManager;
import de.tum.cit.fop.maze.managers.InputManager;
import de.tum.cit.fop.maze.managers.SaveManager;
import de.tum.cit.fop.maze.screens.*;
import de.tum.cit.fop.maze.ui.DeveloperConsole;
import de.tum.cit.fop.maze.utils.GameAction;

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
        assetManager.load("textures/basictiles.png", Texture.class);
        assetManager.load("textures/mobs.png", Texture.class);
        assetManager.load("textures/character.png", Texture.class);
        assetManager.load("textures/exit_arrow.png", Texture.class);
        assetManager.load("textures/spikes.png", Texture.class);
        assetManager.load("textures/turret.png", Texture.class);
        assetManager.load("textures/gun.png", Texture.class);
        assetManager.load("textures/objects.png", Texture.class);
        assetManager.load("textures/mortar.png", Texture.class);
        assetManager.load("textures/projectile.png", Texture.class);
        assetManager.load("textures/target.png", Texture.class);

        // Queue Audio
        assetManager.load("audio/background.mp3", Music.class);
        assetManager.load("audio/spawn-sound.mp3", Sound.class);
        assetManager.load("audio/key-collection-sound.mp3", Sound.class);
        assetManager.load("audio/trap-encounter-sound.mp3", Sound.class);
        assetManager.load("audio/spike-trap-sound.mp3", Sound.class);
        assetManager.load("audio/life-sound.mp3", Sound.class);
        assetManager.load("audio/speed-sound.mp3", Sound.class);
        assetManager.load("audio/shield-sound.mp3", Sound.class);
        assetManager.load("audio/gun-pickup-sound.mp3", Sound.class);
        assetManager.load("audio/enemy-sound.mp3", Sound.class);
        assetManager.load("audio/game-over-sound.mp3", Sound.class);
        assetManager.load("audio/victory-sound.mp3", Sound.class);
        assetManager.load("audio/clock-pickup.mp3", Sound.class);
        assetManager.load("audio/explosion-sound.mp3", Sound.class);
        assetManager.load("audio/mortar_explosion.mp3", Sound.class);

        assetManager.finishLoading();

        achievementManager.setGame(this);
        Json json = new Json();
        @SuppressWarnings("unchecked")
        Array<Achievement> loaded = json.fromJson(Array.class, Achievement.class, Gdx.files.internal("achievements.json"));
        achievementManager.load(loaded);

        loadCharacterAnimation();

        playMusic("background.mp3");
        goToIntro();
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

    public void goToIntro(){
        this.setScreen(new IntroScreen(this));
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

    public void goToSkillTree() {
        Screen current = getScreen();
        // Only dispose if it's not the menu (consistent with your current architecture)
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        this.setScreen(new SkillTreeScreen(this));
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

    public void goToGameOver(boolean victory, int score, boolean consoleUsed) {
        // Dispose current screen if it's not the menu
        Screen current = getScreen();
        if (current != null && current != menuScreen) {
            current.dispose();
        }
        this.setScreen(new GameOverScreen(this, victory, score, consoleUsed));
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
        characterTexture = assetManager.get("textures/character.png", Texture.class);
        TextureRegion walk1 = new TextureRegion(characterTexture, 0, 0, 16, 32);
        TextureRegion walk2 = new TextureRegion(characterTexture, 16, 0, 16, 32);
        TextureRegion walk3 = new TextureRegion(characterTexture, 32, 0, 16, 32);
        TextureRegion walk4 = new TextureRegion(characterTexture, 48, 0, 16, 32);
        characterDownAnimation = new Animation<>(0.1f, Array.with(walk1, walk2, walk3, walk4));
    }

    public void playMusic(String filePath) {
        if (backgroundMusic != null) {
            backgroundMusic.stop();
            // We don't dispose here because AssetManager owns it
        }
        // filePath is just the filename, e.g. "background.mp3"
        // We need to prepend "audio/" to match the key in AssetManager
        backgroundMusic = assetManager.get("audio/" + filePath, Music.class);
        backgroundMusic.setLooping(true);
        backgroundMusic.setVolume(0.1f);
        backgroundMusic.play();
    }

    public void updateHighScores(String playerName, int newScore, boolean wasConsoleUsed){
        if(wasConsoleUsed) return;

        Preferences prefs = Gdx.app.getPreferences("TopScores");
        int s1 = prefs.getInteger("s1", 0);
        int s2 = prefs.getInteger("s2", 0);
        int s3 = prefs.getInteger("s3", 0);

        String n1 = prefs.getString("n1", "---");
        String n2 = prefs.getString("n2", "---");
        String n3 = prefs.getString("n3", "---");

        if (newScore > s1) {
            prefs.putInteger("s3", s2); prefs.putString("n3", n2);
            prefs.putInteger("s2", s1); prefs.putString("n2", n1);
            prefs.putInteger("s1", newScore); prefs.putString("n1", playerName);
        } else if (newScore > s2) {
            prefs.putInteger("s3", s2); prefs.putString("n3", n2);
            prefs.putInteger("s2", newScore); prefs.putString("n2", playerName);
        } else if (newScore > s3) {
            prefs.putInteger("s3", newScore); prefs.putString("n3", playerName);
        }

        prefs.flush();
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
        // backgroundMusic is managed by AssetManager
        if (assetManager != null) assetManager.dispose();
    }
}
