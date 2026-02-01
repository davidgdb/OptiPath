# OptiPath - Maze Runner Game

## 1. Project Overview
**OptiPath** is a top-down 2D maze shooter game developed using Java and the LibGDX framework. The player assumes the role of a "Runner" in a dystopian future, navigating through procedurally generated or pre-designed mazes, fighting enemies, avoiding traps, and upgrading their abilities.

This project demonstrates a robust game architecture featuring:
*   **Component-based Screens**: Clean separation of UI and Game Logic.
*   **Entity-Component-System (Lite)**: Inheritance-based entity hierarchy.
*   **Persistence**: JSON-based save system for game state, settings, and achievements.
*   **Procedural Generation**: Infinite replayability via the Endless Mode.

---

## 2. Code Structure & Organization

The source code is located in `core/src/de/tum/cit/fop/maze` and is organized into the following packages:

### **Root Package (`de.tum.cit.fop.maze`)**
*   **`MazeRunnerGame.java`**: The main entry point extending `com.badlogic.gdx.Game`. It manages the global `AssetManager`, `SpriteBatch`, and screen transitions.
*   **`MazeMap.java`**: Handles map data. It supports two modes:
    1.  **File-based**: Loads `.properties` files for campaign levels.
    2.  **Procedural**: Uses the **Recursive Backtracker** algorithm to generate solvable mazes on the fly for Endless Mode.
*   **`AStarPathfinder.java` / `PathNode.java`**: Implements the A* algorithm for enemy pathfinding.

### **`data` Package**
Contains Plain Old Java Objects (POJOs) for serialization.
*   **`GameState.java`**: The central data object saved to `save.json`. Stores player position, stats, inventory, current floor, seed, and enemy states.
*   **`Achievement.java`**: Data model for individual achievements.

### **`entities` Package**
Contains all game objects that exist within the game world.
*   **`Character.java`**: Abstract base class handling movement, collision detection, and animation.
*   **`Player.java`**: Extends `Character`. Handles input processing, weapon usage, and interaction with map tiles (items, traps).
*   **`Enemy.java`**: Extends `Character`. Implements AI states (`PATROL`, `CHASE`) and pathfinding.
*   **`SuiciderEnemy.java`**: Extends `Enemy`. A variant that explodes upon reaching the player.
*   **`Turret.java` / `Mortar.java`**: Static enemies that fire projectiles.
*   **`Bullet.java` / `MortarProjectile.java`**: Projectile logic.

### **`managers` Package**
Handles specific subsystems.
*   **`InputManager.java`**: Maps logical `GameAction` enums to physical keys. Supports remapping via `SettingsScreen`.
*   **`SaveManager.java`**: Handles reading/writing `GameState` to JSON.
*   **`BulletManager.java`**: Manages the lifecycle and collision of all bullets.
*   **`AchievementManager.java`**: Tracks events (`GameEventType`) to unlock achievements and manages XP/Leveling.

### **`screens` Package**
Each class represents a distinct view in the game.
*   **`GameScreen.java`**: The core gameplay loop. Manages the `MazeMap`, `Player`, `Enemies`, and `HUD`. Handles level transitions and rendering.
*   **`MenuScreen.java`**: Main entry menu.
*   **`LevelSelectionScreen.java`**: Allows choosing campaign levels or starting Endless Mode.
*   **`SkillTreeScreen.java`**: UI for spending Skill Points to upgrade stats.
*   **`SettingsScreen.java`**: UI for key remapping and resetting progress.
*   **`GameOverScreen.java`**, `PauseScreen.java`, `LeaderboardScreen.java`, `AchievementsScreen.java`, `IntroScreen.java`.

### **`ui` Package**
*   **`HUD.java`**: Heads-Up Display overlay (Health, Timer, Key status).
*   **`DeveloperConsole.java`**: In-game debug console (toggle with `Z`).

### **`utils` Package**
*   Enums: `Direction`, `GameAction`, `GameEventType`, `EnemyState`.

---

## 3. Class Hierarchy Diagram

*(Placeholder: Insert UML Class Diagram here)*

**Key Inheritance Flows:**
*   `Screen` (LibGDX) -> `GameScreen`, `MenuScreen`, etc.
*   `Character` -> `Player`, `Enemy`
*   `Enemy` -> `SuiciderEnemy`

---

## 4. How to Run & Use

### **Running the Game**
1.  Ensure Java 17+ is installed.
2.  Run the project via Gradle:
    *   **Command Line**: `./gradlew desktop:run` (Linux/Mac) or `gradlew desktop:run` (Windows).
    *   **IDE**: Run the `DesktopLauncher` configuration.

### **Controls (Default)**
*   **Movement**: `Arrow Keys`
*   **Sprint**: `Shift`
*   **Shoot**: `W`, `A`, `S`, `D` (Directional shooting)
*   **Pause**: `ESC`
*   **Console**: `Z`
*   **Fullscreen**: `F`
*   **Zoom**: `I` / `O`

*Note: Controls can be remapped in the Settings menu.*

---

## 5. Advanced Game Mechanics

### **Endless Dungeon Mode**
*   **Access**: Via "Endless Mode" in the Level Selection screen.
*   **Mechanic**: The game generates a random maze using a seed.
*   **Progression**: Finding the exit generates a new, larger, and harder maze (more enemies, higher elite chance).
*   **Persistence**: The game saves the current floor, seed, and player state. Continuing a game restores the exact maze layout and enemy positions.

### **RPG Elements (Skill Tree)**
*   **XP System**: Players gain XP by killing enemies and finishing levels.
*   **Level Up**: Gaining a level grants a **Skill Point**.
*   **Upgrades**: Points can be spent in the `SkillTreeScreen` on:
    *   **Vitality**: Increases Max Health.
    *   **Agility**: Increases Movement Speed.
    *   **Fortitude**: Adds a chance to ignore incoming damage.

### **Traps & Hazards**
*   **Spikes / Fire**: Deal damage over time.
*   **Slow Zones**: Reduce player movement speed.
*   **Stuck Zones**: Temporarily immobilize the player.

### **Developer Console**
Press `Z` to open. Commands:
*   `god`: Toggle invincibility.
*   `noclip`: Walk through walls.
*   `killall`: Kill all active enemies.
*   `getkey`: Instantly obtain the key.
*   `speed [value]`: Set player speed.
*   *Note: Using the console disables leaderboard submission for that run.*

## 6.UML Diagram(System Architecture)
The following diagram illustrates the class hierarchy and relationships within the Maze Runner engine, including the core managers and entity inheritance (Character -> Player/Enemy).

![Project Class Diagram](class_diagram.png)
