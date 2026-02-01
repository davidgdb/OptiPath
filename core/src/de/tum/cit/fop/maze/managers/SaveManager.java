package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.data.GameState;

/**
 * Manages the persistence of the game state to a local file.
 */
public class SaveManager {
    private static final String SAVE_FILE_NAME = "save.json";
    private final Json json;

    /**
     * Constructs a new SaveManager.
     */
    public SaveManager() {
        this.json = new Json();
    }

    /**
     * Saves the current game state to a JSON file.
     *
     * @param state The game state to save.
     */
    public void saveGame(GameState state) {
        try {
            FileHandle file = Gdx.files.local(SAVE_FILE_NAME);
            file.writeString(json.toJson(state), false);
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Failed to save game", e);
        }
    }

    /**
     * Loads the game state from the local JSON file.
     *
     * @return The loaded GameState, or null if loading fails or file doesn't exist.
     */
    public GameState loadGame() {
        try {
            FileHandle file = Gdx.files.local(SAVE_FILE_NAME);
            if (file.exists()) {
                return json.fromJson(GameState.class, file.readString());
            }
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Failed to load game", e);
        }
        return null;
    }

    /**
     * Checks if a save file exists.
     *
     * @return True if a save file exists, false otherwise.
     */
    public boolean hasSaveGame() {
        return Gdx.files.local(SAVE_FILE_NAME).exists();
    }
}
