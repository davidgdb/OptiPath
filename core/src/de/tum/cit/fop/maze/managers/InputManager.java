package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Preferences;
import de.tum.cit.fop.maze.utils.GameAction;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages the mapping between logical GameActions and physical LibGDX KeyCodes.
 * Persistent bindings using LibGDX Preferences.
 */
public class InputManager implements InputProcessor {
    private static final String PREFS_NAME = "key_bindings";
    private final Map<GameAction, Integer> keyBindings;
    private final Preferences prefs;

    public InputManager() {
        keyBindings = new HashMap<>();
        prefs = Gdx.app.getPreferences(PREFS_NAME);
        loadBindings();
    }

    private void loadBinding(GameAction action, int defaultKey) {
        int key = prefs.getInteger(action.name(), defaultKey);
        keyBindings.put(action, key);
    }

    private void loadBindings() {
        // Load each action, defaulting to standard keys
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

    public void resetToDefaults() {
        prefs.clear();
        prefs.flush();
        loadBindings();
    }

    public boolean isPressed(GameAction action) {
        Integer key = keyBindings.get(action);
        return key != null && Gdx.input.isKeyPressed(key);
    }

    public boolean isJustPressed(GameAction action) {
        Integer key = keyBindings.get(action);
        return key != null && Gdx.input.isKeyJustPressed(key);
    }

    // remaps an action to a new key
    public void remap(GameAction action, int newKey) {
        keyBindings.put(action, newKey);
        prefs.putInteger(action.name(), newKey);
        prefs.flush();
    }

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
