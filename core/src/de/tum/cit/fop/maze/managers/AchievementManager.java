package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.data.Achievement;
import de.tum.cit.fop.maze.utils.GameEventType;
import de.tum.cit.fop.maze.data.GameState;

public class AchievementManager {
    private Array<Achievement> achievements =  new Array<>();
    private Json json = new Json();
    private FileHandle file = com.badlogic.gdx.Gdx.files.local("achievements.json");
    private MazeRunnerGame game;

    public void load(Array<Achievement> loaded){
        achievements.clear();
        achievements.addAll(loaded);
        loadProgress();
    }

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

    public void addExperience(int amount) {
        // 1. FIX: Use the SaveManager to get the REAL GameState (save.json)
        // Old version was trying to load GameState from achievements.json (CRASH)
        if (game == null) return;
        GameState state = game.getSaveManager().loadGame();
        if (state == null) state = new GameState(); // Fallback if no save exists

        int oldXP = state.getTotalXP();
        int newXP = oldXP + amount;

        // 2. Update XP
        state.setTotalXP(newXP);

        // 3. Level Up Logic
        if (newXP / 100 > oldXP / 100) {
            state.setSkillPoints(state.getSkillPoints() + 1);
            System.out.println("LEVEL UP! Skill Point Awarded: " + state.getSkillPoints());
        }

        // 4. FIX: Use SaveManager to save back to save.json
        game.getSaveManager().saveGame(state);
    }

    public void unlock(Achievement a){
        a.unlocked = true;
        System.out.println("NEW ACHIEVEMENT UNLOCKED: " + a.name);
        saveProgress();
    }

    public void saveProgress(){
        json.toJson(achievements.toArray(Achievement.class), file);
    }

    public void resetAchievements() {
        for (Achievement a : achievements) {
            a.unlocked = false;
            a.progress = 0;
        }
        saveProgress();
    }

    public Array<Achievement> getAchievements(){
        return achievements;
    }
    public void setGame(MazeRunnerGame game) { this.game = game; }
}
