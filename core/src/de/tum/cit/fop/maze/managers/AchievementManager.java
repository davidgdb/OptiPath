package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.data.Achievement;
import de.tum.cit.fop.maze.utils.GameEventType;
import de.tum.cit.fop.maze.data.GameState;

/**
 * Manages game achievements, tracking progress and unlocking them.
 * Also handles player experience and leveling up.
 */
public class AchievementManager {
    private Array<Achievement> achievements =  new Array<>();
    private Json json = new Json();
    private FileHandle file = com.badlogic.gdx.Gdx.files.local("achievements.json");
    private MazeRunnerGame game;

    /**
     * Loads achievements from a list and restores progress from file.
     *
     * @param loaded The initial list of achievements.
     */
    public void load(Array<Achievement> loaded){
        achievements.clear();
        achievements.addAll(loaded);
        loadProgress();
    }

    /**
     * Loads achievement progress from the local JSON file.
     */
    private void loadProgress(){
        if (!file.exists() || file.readString().trim().isEmpty()) return;

        Achievement[] saved = json.fromJson(Achievement[].class, file);

        for (Achievement savedA : saved) {
            for (Achievement a : achievements) {
                if (a.id.equals(savedA.id)) {
                    a.unlocked = savedA.unlocked;
                    a.progress = savedA.progress;
                    break;
                }
            }
        }
    }

    /**
     * Handles a game event, updating relevant achievements.
     *
     * @param type The type of event that occurred.
     */
    public void onEvent(GameEventType type) {
        for(Achievement a : achievements){
            if(a.unlocked) continue;
            if(a.type == type){
                a.progress++;
                if(a.progress >= a.target)
                    unlock(a);
            }
        }
    }

    /**
     * Adds experience points to the player and handles leveling up.
     *
     * @param amount The amount of XP to add.
     */
    public void addExperience(int amount) {
        if (game == null) return;
        GameState state = game.getSaveManager().loadGame();
        if (state == null) state = new GameState();

        int oldXP = state.getTotalXP();
        int newXP = oldXP + amount;

        state.setTotalXP(newXP);

        if (newXP / 100 > oldXP / 100) {
            state.setSkillPoints(state.getSkillPoints() + 1);
            System.out.println("LEVEL UP! Skill Point Awarded: " + state.getSkillPoints());
        }

        game.getSaveManager().saveGame(state);
    }

    /**
     * Unlocks an achievement and saves progress.
     *
     * @param a The achievement to unlock.
     */
    public void unlock(Achievement a){
        a.unlocked = true;
        System.out.println("NEW ACHIEVEMENT UNLOCKED: " + a.name);
        saveProgress();
    }

    /**
     * Saves the current achievement progress to a JSON file.
     */
    public void saveProgress(){
        json.toJson(achievements.toArray(Achievement.class), file);
    }

    /**
     * Resets all achievements to their locked state.
     */
    public void resetAchievements() {
        for (Achievement a : achievements) {
            a.unlocked = false;
            a.progress = 0;
        }
        saveProgress();
    }

    /**
     * Gets the list of all achievements.
     *
     * @return The array of achievements.
     */
    public Array<Achievement> getAchievements(){
        return achievements;
    }

    /**
     * Sets the game instance.
     *
     * @param game The main game instance.
     */
    public void setGame(MazeRunnerGame game) { this.game = game; }
}
