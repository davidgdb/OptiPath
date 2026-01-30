package de.tum.cit.fop.maze.data;

import java.util.List;

/**
 * A lightweight POJO for JSON serialization of the game state.
 */
public class GameState {
    private String levelPath;
    private float playerX;
    private float playerY;
    private int lives;
    private boolean hasKey;
    private float zoom = 0.5f;
    private boolean levelFinished;
    private List<EnemyState> enemies;
    private int totalXP = 0;
    private int skillPoints = 0;
    private int speedLevel = 0;
    private int healthLevel = 0;
    private int defenseLevel = 0;

    public GameState() {}

    public GameState(String levelPath, float playerX, float playerY, int lives, boolean hasKey, List<EnemyState> enemies, boolean levelFinished) {
        this.levelPath = levelPath;
        this.playerX = playerX;
        this.playerY = playerY;
        this.lives = lives;
        this.hasKey = hasKey;
        this.enemies = enemies;
        this.levelFinished = levelFinished;
    }

    public String getLevelPath() { return levelPath; }
    public float getPlayerX() { return playerX; }
    public float getPlayerY() { return playerY; }
    public int getLives() { return lives; }
    public boolean isHasKey() { return hasKey; }
    public float getZoom() { return zoom; }
    public boolean isLevelFinished() { return levelFinished; }
    public List<EnemyState> getEnemies() { return enemies; }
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
    public void setZoom(float zoom) { this.zoom = zoom; }
    public void setLevelFinished(boolean levelFinished) { this.levelFinished = levelFinished; }
    public void setEnemies(List<EnemyState> enemies) { this.enemies = enemies; }
    public void setTotalXP(int totalXP) { this.totalXP = totalXP; }
    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; }
    public void setSpeedLevel(int speedLevel) { this.speedLevel = speedLevel; }
    public void setHealthLevel(int healthLevel) { this.healthLevel = healthLevel; }
    public void setDefenseLevel(int defenseLevel) {this.defenseLevel = defenseLevel;}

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
