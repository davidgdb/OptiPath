package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Preferences;
import de.tum.cit.fop.maze.utils.GameAction;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages input handling, mapping logical GameActions to physical keys.
 * Supports persistent key remapping via LibGDX Preferences.
 */
public class InputManager implements InputProcessor {
    private static final String PREFS_NAME = "key_bindings";
    private final Map<GameAction, Integer> keyBindings;
    private final Preferences prefs;

    /**
     * Constructs a new InputManager and loads saved key bindings.
     */
    public InputManager() {
        keyBindings = new HashMap<>();
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        loadBindings();
    }

    /**
     * Loads a single binding from preferences or uses the default.
     *
     * @param action     The game action.
     * @param defaultKey The default key code.
     */
    private void loadBinding(GameAction action, int defaultKey) {
        int key = prefs.getInteger(action.name(), defaultKey);
        keyBindings.put(action, key);
    }

    /**
     * Loads all key bindings from preferences.
     */
    private void loadBindings() {
        loadBinding(GameAction.MOVE_UP, Input.Keys.UP);
        loadBinding(GameAction.MOVE_DOWN, Input.Keys.DOWN);
        loadBinding(GameAction.MOVE_LEFT, Input.Keys.LEFT);
        loadBinding(GameAction.MOVE_RIGHT, Input.Keys.RIGHT);
        loadBinding(GameAction.SPRINT, Input.Keys.SHIFT_LEFT);
        loadBinding(GameAction.PAUSE, Input.Keys.ESCAPE);
        loadBinding(GameAction.TOGGLE_FULLSCREEN, Input.Keys.F);
        loadBinding(GameAction.ZOOM_IN, Input.Keys.I);
        loadBinding(GameAction.ZOOM_OUT, Input.Keys.O);
        loadBinding(GameAction.SHOOT_UP, Input.Keys.W);
        loadBinding(GameAction.SHOOT_LEFT, Input.Keys.A);
        loadBinding(GameAction.SHOOT_DOWN, Input.Keys.S);
        loadBinding(GameAction.SHOOT_RIGHT, Input.Keys.D);
        loadBinding(GameAction.TOGGLE_CONSOLE, Input.Keys.Z);
    }

    /**
     * Resets all key bindings to their default values.
     */
    public void resetToDefaults() {
        prefs.clear();
        prefs.flush();
        loadBindings();
    }

    /**
     * Checks if the key corresponding to the action is currently pressed.
     *
     * @param action The game action to check.
     * @return True if pressed, false otherwise.
     */
    public boolean isPressed(GameAction action) {
        Integer key = keyBindings.get(action);
        return key != null && Gdx.input.isKeyPressed(key);
    }

    /**
     * Checks if the key corresponding to the action was just pressed in this frame.
     *
     * @param action The game action to check.
     * @return True if just pressed, false otherwise.
     */
    public boolean isJustPressed(GameAction action) {
        Integer key = keyBindings.get(action);
        return key != null && Gdx.input.isKeyJustPressed(key);
    }

    /**
     * Remaps an action to a new key and saves the preference.
     *
     * @param action The action to remap.
     * @param newKey The new key code.
     */
    public void remap(GameAction action, int newKey) {
        keyBindings.put(action, newKey);
        prefs.putInteger(action.name(), newKey);
        prefs.flush();
    }

    /**
     * Gets the current key code bound to an action.
     *
     * @param action The game action.
     * @return The key code.
     */
    public int getKeyForAction(GameAction action) {
        return keyBindings.getOrDefault(action, Input.Keys.UNKNOWN);
    }

    @Override
    public boolean keyDown(int keycode) {
        return false;
    }

    @Override
    public boolean keyUp(int keycode) {
        return false;
    }

    @Override
    public boolean keyTyped(char character) {
        return false;
    }

    @Override
    public boolean touchDown(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchUp(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchCancelled(int screenX, int screenY, int pointer, int button) {
        return false;
    }

    @Override
    public boolean touchDragged(int screenX, int screenY, int pointer) {
        return false;
    }

    @Override
    public boolean mouseMoved(int screenX, int screenY) {
        return false;
    }

    @Override
    public boolean scrolled(float amountX, float amountY) {
        return false;
    }
}
