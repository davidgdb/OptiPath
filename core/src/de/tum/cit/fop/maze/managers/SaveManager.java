package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.data.GameState;

/**
 * Manages saving and loading of the game state.
 */
public class SaveManager {
    private static final String SAVE_FILE_NAME = "save.json";
    private final Json json;

    public SaveManager() {
        this.json = new Json();
    }

    public void saveGame(GameState state) {
        try {
            FileHandle file = Gdx.files.local(SAVE_FILE_NAME);
            file.writeString(json.toJson(state), false);
        } catch (Exception e) {
            Gdx.app.error("SaveManager", "Failed to save game", e);
        }
    }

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

    public boolean hasSaveGame() {
        return Gdx.files.local(SAVE_FILE_NAME).exists();
    }
}
