package de.tum.cit.fop.maze.data;

import java.util.ArrayList;
import java.util.List;

/**
 * A lightweight POJO for JSON serialization of the game state.
 */
public class GameState {
    private String levelPath;
    private float playerX;
    private float playerY;
    private int lives = 3; // Default to 3 lives to prevent instant death if not set
    private boolean hasKey;
    private boolean hasWeapon;
    private float zoom = 0.5f;
    private boolean levelFinished;
    private int currentFloor = 0; // 0 = Campaign, 1+ = Endless
    private long seed; // Seed for procedural generation
    private List<EnemyState> enemies = new ArrayList<>();
    private List<int[]> collectedItems = new ArrayList<>();
    private int totalXP;
    private int skillPoints;
    private int speedLevel;
    private int healthLevel;
    private int defenseLevel;
    private int score; // New field for accumulating score

    public GameState() {}

    public GameState(String levelPath, float playerX, float playerY, int lives, boolean hasKey, boolean hasWeapon, List<EnemyState> enemies, boolean levelFinished, int currentFloor, long seed) {
        this.levelPath = levelPath;
        this.playerX = playerX;
        this.playerY = playerY;
        this.lives = lives;
        this.hasKey = hasKey;
        this.hasWeapon = hasWeapon;
        this.enemies = enemies != null ? enemies : new ArrayList<>();
        this.levelFinished = levelFinished;
        this.currentFloor = currentFloor;
        this.seed = seed;
        this.totalXP = 0;
        this.skillPoints = 0;
        this.speedLevel = 0;
        this.healthLevel = 0;
        this.defenseLevel = 0;
        this.score = 0;
    }

    public String getLevelPath() { return levelPath; }
    public float getPlayerX() { return playerX; }
    public float getPlayerY() { return playerY; }
    public int getLives() { return lives; }
    public boolean isHasKey() { return hasKey; }
    public boolean hasWeapon() { return hasWeapon; }
    public float getZoom() { return zoom; }
    public boolean isLevelFinished() { return levelFinished; }
    public int getCurrentFloor() { return currentFloor; }
    public long getSeed() { return seed; }
    public int getScore() { return score; }
    
    public List<EnemyState> getEnemies() { 
        if (enemies == null) {
            enemies = new ArrayList<>();
        }
        return enemies; 
    }

    public List<int[]> getCollectedItems() {
        if (collectedItems == null) {
            collectedItems = new ArrayList<>();
        }
        return collectedItems;
    }
    
    public int getTotalXP() { return totalXP; }
    public int getSkillPoints() { return skillPoints; }
    public int getSpeedLevel() { return speedLevel; }
    public int getHealthLevel() { return healthLevel; }
    public int getDefenseLevel() { return defenseLevel; }

    public void setLevelPath(String levelPath) { this.levelPath = levelPath; }
    public void setPlayerX(float playerX) { this.playerX = playerX; }
    public void setPlayerY(float playerY) { this.playerY = playerY; }
    public void setLives(int lives) { this.lives = lives; }
    public void setHasKey(boolean hasKey) { this.hasKey = hasKey; }
    public void setHasWeapon(boolean hasWeapon) { this.hasWeapon = hasWeapon; }
    public void setZoom(float zoom) { this.zoom = zoom; }
    public void setLevelFinished(boolean levelFinished) { this.levelFinished = levelFinished; }
    public void setCurrentFloor(int currentFloor) { this.currentFloor = currentFloor; }
    public void setSeed(long seed) { this.seed = seed; }
    public void setEnemies(List<EnemyState> enemies) { this.enemies = enemies; }
    public void setCollectedItems(List<int[]> collectedItems) { this.collectedItems = collectedItems; }
    public void setTotalXP(int totalXP) { this.totalXP = totalXP; }
    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; }
    public void setSpeedLevel(int speedLevel) { this.speedLevel = speedLevel; }
    public void setHealthLevel(int healthLevel) { this.healthLevel = healthLevel; }
    public void setDefenseLevel(int defenseLevel) {this.defenseLevel = defenseLevel;}
    public void setScore(int score) { this.score = score; }

    public static class EnemyState {
        private float x;
        private float y;
        private String type;

        public EnemyState() {}

        public EnemyState(float x, float y, String type) {
            this.x = x;
            this.y = y;
            this.type = type;
        }

        public float getX() {
            return x;
        }

        public void setX(float x) {
            this.x = x;
        }

        public float getY() {
            return y;
        }

        public void setY(float y) {
            this.y = y;
        }

        public String getType() {
            return type;
        }

        public void setType(String type) {
            this.type = type;
        }
    }
}
