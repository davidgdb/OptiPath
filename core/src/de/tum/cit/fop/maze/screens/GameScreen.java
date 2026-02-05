package de.tum.cit.fop.maze.screens;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import de.tum.cit.fop.maze.*;
import de.tum.cit.fop.maze.data.GameState;
import de.tum.cit.fop.maze.entities.*;
import de.tum.cit.fop.maze.managers.BulletManager;
import de.tum.cit.fop.maze.ui.DeveloperConsole;
import de.tum.cit.fop.maze.ui.HUD;
import de.tum.cit.fop.maze.utils.GameAction;
import de.tum.cit.fop.maze.utils.GameEventType;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The main game screen where the gameplay takes place.
 */
public class GameScreen implements Screen {

    private static final float COMPASS_RADIUS = 30f;

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    private MazeMap mazeMap;
    private final HUD hud;
    private BulletManager bulletManager;
    public Texture tileset;
    private Texture mobsTexture;
    private Texture arrowTexture;
    private Texture spikesTexture;
    private Texture turretTexture;
    private Texture mortarTexture;
    private Texture gunTexture;
    public Texture projectileTexture;
    private Texture targetTexture;
    private TextureRegion fullHeart, emptyHeart, collectableHeart, speedBoost;
    private Texture objectsTexture;
    private final float LEVEl_MAX_TIME = 150f;
    private int maxLives;
    private float levelTimeRemaining = 150f;
    private int timeSpent;
    private boolean timeUp = false;
    private int enemiesSpawned = 0;

    private TextureRegion wallRegion, floorRegion, entryRegion, exitRegion, fireRegion, enemyRegion, suiciderRegion, keyRegion, spikesRegion, slowRegion, stuckRegion, turretRegion, mortarRegion, gunRegion, shieldRegion, clockRegion;
    private Player player;
    private List<Enemy> enemies;
    private String mapPath;
    private BitmapFont font;
    private StringBuilder uiStringBuilder = new StringBuilder();

    private ArrayList<Turret> turrets = new ArrayList<>();
    private ArrayList<Mortar> mortars = new ArrayList<>();
    private ArrayList<MortarProjectile> projectiles = new ArrayList<>();
    private DeveloperConsole console;
    private Stage stage;
    private List<int[]> collectedItems = new ArrayList<>();
    private boolean isEndless = false;
    private int accumulatedScore = 0;
    private long currentSeed = 0;
    private int currentFloor = 0;

    /**
     * Constructs a GameScreen for a new campaign level.
     *
     * @param game    The main game class.
     * @param mapPath The path to the map file.
     */
    public GameScreen(MazeRunnerGame game, String mapPath) {
        this.game = game;
        this.mapPath = mapPath;
        this.mazeMap = new MazeMap(mapPath);
        this.enemies = new ArrayList<>();

        font = new BitmapFont();
        font.getData().setScale(0.65f);
        font.setColor(Color.WHITE);

        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280, 720, camera);
        camera.zoom = 0.5f;

        loadAssetTextures();

        this.hud = new HUD(game.getSpriteBatch(), game.getSkin(), fullHeart, emptyHeart, speedBoost, shieldRegion);

        bulletManager = new BulletManager(this, game);

        GameState state = game.getSaveManager().loadGame();
        if (state == null) state = new GameState();

        TextureRegion playerSprite = game.getCharacterDownAnimation().getKeyFrame(0);
        Vector2 spawn = mazeMap.getEntryPoint();
        player = new Player(spawn.x, spawn.y, playerSprite, game.getInputManager(), state, game.getAssetManager(), game.getAssetManager().get("textures/character.png", Texture.class));

        spawnEnemies();
        spawnTurretsAndMortars();
        
        stage = new Stage(new ExtendViewport(1280, 720));
        console = new DeveloperConsole(game.getSkin(), this, player);
        console.setSize(600, 300);
        console.setPosition(0, 720 - 300);
        stage.addActor(console);
    }

    /**
     * Constructs a GameScreen from a loaded game state.
     *
     * @param game  The main game class.
     * @param state The loaded game state.
     */
    public GameScreen(MazeRunnerGame game, GameState state) {
        this.game = game;
        this.mapPath = state.getLevelPath();
        this.isEndless = state.getCurrentFloor() > 0;
        this.accumulatedScore = state.getScore();
        this.currentFloor = state.getCurrentFloor();
        this.currentSeed = state.getSeed();

        if (isEndless) {
            int size = 31 + (currentFloor * 2);
            this.mazeMap = new MazeMap(size, size, currentSeed);
        } else {
            this.mazeMap = new MazeMap(state.getLevelPath());
        }
        
        loadAssetTextures();

        this.hud = new HUD(game.getSpriteBatch(), game.getSkin(), fullHeart, emptyHeart, speedBoost, shieldRegion);
        this.enemies = new ArrayList<>();
        
        bulletManager = new BulletManager(this, game);

        font = new BitmapFont();
        font.getData().setScale(0.65f);
        font.setColor(Color.WHITE);

        camera = new OrthographicCamera();
        viewport = new ExtendViewport(1280, 720, camera);
        
        camera.zoom = state.getZoom();
        camera.update();

        TextureRegion playerSprite = game.getCharacterDownAnimation().getKeyFrame(0);
        
        float startX = state.getPlayerX();
        float startY = state.getPlayerY();
        if (isEndless && startX == 0 && startY == 0) {
             Vector2 spawn = mazeMap.getEntryPoint();
             startX = spawn.x;
             startY = spawn.y;
        }

        player = new Player(startX, startY, playerSprite, game.getInputManager(), state, game.getAssetManager(), game.getAssetManager().get("textures/character.png", Texture.class));
        player.setLives(state.getLives());
        player.setHasKey(state.isHasKey());
        player.hasWeapon = state.hasWeapon();

        if (state.getEnemies().isEmpty() && isEndless) {
             spawnProceduralEnemies(currentFloor, mazeMap.getWidth(), mazeMap.getHeight());
        } else {
            for (GameState.EnemyState enemyState : state.getEnemies()) {
                if ("SUICIDER".equals(enemyState.getType())) {
                    enemies.add(new SuiciderEnemy(enemyState.getX(), enemyState.getY(), suiciderRegion, mobsTexture));
                } else {
                    enemies.add(new Enemy(enemyState.getX(), enemyState.getY(), enemyRegion, mobsTexture));
                }
            }
        }
        
        if (!isEndless) {
            for (int x = 0; x < mazeMap.getWidth(); x++) {
                for (int y = 0; y < mazeMap.getHeight(); y++) {
                    int type = mazeMap.getType(x, y);
                    if (type == MazeMap.ENEMY || type == MazeMap.SUICIDER) {
                        enemiesSpawned++;
                        mazeMap.updateTile(x, y, MazeMap.FLOOR);
                    }
                }
            }
        } else {
            enemiesSpawned = enemies.size();
        }

        this.collectedItems = state.getCollectedItems();
        for (int[] item : collectedItems) {
            mazeMap.updateTile(item[0], item[1], MazeMap.FLOOR);
        }

        if (!isEndless) spawnTurretsAndMortars();

        if (player.hasKey())
            for (int x = 0; x < mazeMap.getWidth(); x++)
                for (int y = 0; y < mazeMap.getHeight(); y++)
                    if (mazeMap.getType(x, y) == MazeMap.KEY)
                        mazeMap.updateTile(x, y, MazeMap.FLOOR);

        stage = new Stage(new ExtendViewport(1280, 720));
        console = new DeveloperConsole(game.getSkin(), this, player);
        console.setSize(600, 300);
        console.setPosition(0, 720 - 300);
        stage.addActor(console);
    }

    /**
     * Spawns enemies procedurally for Endless Mode.
     *
     * @param floor The current floor number.
     * @param w     The width of the maze.
     * @param h     The height of the maze.
     */
    private void spawnProceduralEnemies(int floor, int w, int h) {
        int enemyCount = 5 + (int)(floor * 1.5f);
        float eliteChance = Math.min(0.4f, floor * 0.05f);

        for (int i = 0; i < enemyCount; i++) {
            int rx, ry;
            do {
                rx = MathUtils.random(1, w - 2);
                ry = MathUtils.random(1, h - 2);
            } while (mazeMap.getType(rx, ry) != MazeMap.FLOOR || 
                     Vector2.dst(rx*16, ry*16, player.getX(), player.getY()) < 100);

            if (MathUtils.random() < eliteChance) {
                enemies.add(new SuiciderEnemy(rx * 16, ry * 16, suiciderRegion, mobsTexture));
            } else {
                enemies.add(new Enemy(rx * 16, ry * 16, enemyRegion, mobsTexture));
            }
        }
    }

    /**
     * Advances to the next level in Endless Mode.
     */
    public void nextLevel() {
        int nextFloor = currentFloor + 1;
        
        int floorScore = calculateScore(timeSpent, player.getLives(), enemiesSpawned - enemies.size(), enemiesSpawned);
        accumulatedScore += floorScore;

        GameState state = game.getSaveManager().loadGame();
        state.setCurrentFloor(nextFloor);
        state.setLevelFinished(false);
        state.setEnemies(new ArrayList<>());
        state.setCollectedItems(new ArrayList<>());
        state.setPlayerX(0);
        state.setPlayerY(0);
        state.setHasKey(false);
        state.setScore(accumulatedScore);
        state.setSeed(new Random().nextLong());
        
        state.setLives(player.getLives());
        state.setHasWeapon(player.hasWeapon);
        
        game.setScreen(new GameScreen(game, state));
    }

    /**
     * Loads all texture assets required for the game screen.
     */
    private void loadAssetTextures() {
        tileset = game.getAssetManager().get("textures/basictiles.png", Texture.class);
        mobsTexture = game.getAssetManager().get("textures/mobs.png", Texture.class);
        arrowTexture = game.getAssetManager().get("textures/exit_arrow.png", Texture.class);
        spikesTexture = game.getAssetManager().get("textures/spikes.png", Texture.class);
        turretTexture = game.getAssetManager().get("textures/turret.png", Texture.class);
        gunTexture = game.getAssetManager().get("textures/gun.png", Texture.class);
        objectsTexture = game.getAssetManager().get("textures/objects.png", Texture.class);
        mortarTexture = game.getAssetManager().get("textures/mortar.png", Texture.class);
        projectileTexture = game.getAssetManager().get("textures/projectile.png", Texture.class);
        targetTexture = game.getAssetManager().get("textures/target.png", Texture.class);

        wallRegion = new TextureRegion(tileset, 0, 0, 16, 16);
        floorRegion = new TextureRegion(tileset, 16, 0, 16, 16);
        entryRegion = new TextureRegion(tileset, 16, 112, 16, 16);
        exitRegion = new TextureRegion(tileset, 0, 112, 16, 16);
        fireRegion = new TextureRegion(tileset, 64, 0, 16, 16);
        enemyRegion = new TextureRegion(mobsTexture, 0, 0, 16, 16);
        suiciderRegion = new TextureRegion(mobsTexture, 160, 0, 16, 16);
        keyRegion = new TextureRegion(tileset, 48, 128, 16, 16);
        spikesRegion = new TextureRegion(spikesTexture);
        slowRegion = new TextureRegion(tileset, 80, 16, 16, 16);
        stuckRegion = new TextureRegion(tileset, 96, 16, 16, 16);
        turretRegion = new TextureRegion(turretTexture);
        mortarRegion = new TextureRegion(mortarTexture);
        gunRegion = new TextureRegion(gunTexture);
        fullHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        emptyHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        collectableHeart = new TextureRegion(objectsTexture, 0, 48, 16, 16);
        speedBoost = new TextureRegion(objectsTexture, 392, 42, 16, 16);
        shieldRegion = new TextureRegion(objectsTexture, 0, 144, 16, 16);
        clockRegion = new TextureRegion(objectsTexture, 0, 128, 16, 16);
    }

    /**
     * Spawns enemies based on the map layout for campaign mode.
     */
    private void spawnEnemies() {
        int w = mazeMap.getWidth();
        int h = mazeMap.getHeight();

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (mazeMap.getType(x, y) == MazeMap.ENEMY) {
                    enemies.add(new Enemy(x * 16, y * 16, enemyRegion, mobsTexture));
                    mazeMap.updateTile(x, y, MazeMap.FLOOR);
                    enemiesSpawned++;
                }
                if(mazeMap.getType(x, y) == MazeMap.SUICIDER){
                    enemies.add(new SuiciderEnemy(x * 16, y * 16, suiciderRegion, mobsTexture));
                    mazeMap.updateTile(x, y, MazeMap.FLOOR);
                    enemiesSpawned++;
                }
            }
        }
    }

    /**
     * Spawns turrets and mortars based on the map layout.
     */
    private void spawnTurretsAndMortars() {
        for(int x = 0; x < mazeMap.getWidth(); x++){
            for(int y = 0; y < mazeMap.getHeight(); y++){
                if (mazeMap.getType(x, y) == MazeMap.TURRET)
                    turrets.add(new Turret(x, y));
                if (mazeMap.getType(x, y) == MazeMap.MORTAR)
                    mortars.add(new Mortar(x, y, this));
            }
        }
    }

    /**
     * Removes all enemies from the game.
     */
    public void killAllEnemies() {
        enemies.clear();
    }

    /**
     * Saves the current game state.
     */
    public void saveGame() {
        saveGame(false);
    }

    /**
     * Saves the current game state with an optional level finished flag.
     *
     * @param levelFinished True if the level is finished.
     */
    private void saveGame(boolean levelFinished) {
        GameState persistentState = game.getSaveManager().loadGame();
        if (persistentState == null) persistentState = new GameState();
        List<GameState.EnemyState> enemyStates = new ArrayList<>();
        for (Enemy enemy : enemies) {
            String type = "DEFAULT";
            if (enemy instanceof SuiciderEnemy) {
                type = "SUICIDER";
            }
            enemyStates.add(new GameState.EnemyState(enemy.getX(), enemy.getY(), type));
        }

        int floor = isEndless ? this.currentFloor : 0;
        long seed = isEndless ? this.currentSeed : 0;

        GameState newState = new GameState(
            mapPath,
            player.getX(),
            player.getY(),
            player.getLives(),
            player.hasKey(),
            player.hasWeapon,
            enemyStates,
            levelFinished,
            floor,
            seed
        );

        newState.setCollectedItems(collectedItems);
        newState.setTotalXP(persistentState.getTotalXP());
        newState.setSkillPoints(persistentState.getSkillPoints());
        newState.setHealthLevel(persistentState.getHealthLevel());
        newState.setSpeedLevel(persistentState.getSpeedLevel());
        newState.setDefenseLevel(persistentState.getDefenseLevel());
        newState.setScore(accumulatedScore);

        newState.setZoom(camera.zoom);
        game.getSaveManager().saveGame(newState);
    }

    /**
     * Renders the game frame.
     *
     * @param delta The time in seconds since the last render.
     */
    @Override
    public void render(float delta) {
        if (game.getInputManager().isJustPressed(GameAction.TOGGLE_CONSOLE)) {
            console.toggle();
            if (console.isVisible()) {
                com.badlogic.gdx.Gdx.input.setInputProcessor(stage);
            } else {
                com.badlogic.gdx.Gdx.input.setInputProcessor(game.getInputManager());
            }
        }

        if (console.isVisible()) {
            ScreenUtils.clear(0, 0, 0, 1);

            updateCameraPosition();
            camera.update();
            game.getSpriteBatch().setProjectionMatrix(camera.combined);

            game.getSpriteBatch().begin();
            drawMap();
            drawEntities();
            game.getSpriteBatch().end();

            hud.render(delta);

            stage.act(delta);
            stage.draw();
            return;
        }

        if (game.getInputManager().isJustPressed(GameAction.PAUSE)) {
            game.goToPause(this);
            return;
        }

        if (game.getInputManager().isPressed(GameAction.ZOOM_IN)) {
            camera.zoom = MathUtils.clamp(camera.zoom - delta, 0.2f, 2.0f);
        }
        if (game.getInputManager().isPressed(GameAction.ZOOM_OUT)) {
            camera.zoom = MathUtils.clamp(camera.zoom + delta, 0.2f, 2.0f);
        }

        player.update(delta, mazeMap);
        player.shoot(bulletManager);

        if(player.collectedHeart)
            maxLives = 4;
        else
            maxLives = 3;

        for(Turret t : turrets)
            t.update(delta, bulletManager);

        bulletManager.update(delta, mazeMap, player, (ArrayList<Enemy>) enemies);

        for(Mortar m : mortars)
            m.update(delta, player, projectiles);

        for(int i = projectiles.size() - 1; i >= 0; i--) {
            MortarProjectile p = projectiles.get(i);
            p.update(delta, player);

            if(p.isExploded())
                projectiles.remove(i);
        }

        for(int i = enemies.size() - 1; i >= 0; i--) {
            Enemy e = enemies.get(i);

            if(e instanceof SuiciderEnemy){
                ((SuiciderEnemy) e).update(delta, mazeMap, player);

                if(((SuiciderEnemy) e).isExploded()){
                    enemies.remove(i);
                    continue;
                }
            }
            else
                e.update(delta, mazeMap, player);

            if (!(e instanceof SuiciderEnemy) && player.getBoundingBox().overlaps(e.getBoundingBox())) {
                if(player.canTakeDamage()) {
                    player.damage(1, -1, -1);
                    player.playSoundEffect("enemy-sound.mp3", 1f);
                }
            }
        }

        if (!player.isDead() && !timeUp) {
            hud.update(player, levelTimeRemaining);
            updateCameraPosition();
            camera.update();
        }

        if(!timeUp){
            levelTimeRemaining -= delta;
            timeSpent = (int) (LEVEl_MAX_TIME - levelTimeRemaining);
            if(levelTimeRemaining <= 0){
                levelTimeRemaining = 150f;
                timeUp = true;
            }
        }

        int currentTileX = (int) Math.floor((player.getX() + 8) / 16);
        int currentTileY = (int) Math.floor((player.getY() + 8) / 16);
        int tileType = mazeMap.getType(currentTileX, currentTileY);

        if (tileType == MazeMap.CLOCK) {
            levelTimeRemaining += 20f;
            hud.showTimeBonus(20);
            mazeMap.updateTile(currentTileX, currentTileY, MazeMap.FLOOR);
            player.playSoundEffect("clock-pickup.mp3", 1f);
            collectedItems.add(new int[]{currentTileX, currentTileY});
        }
        else if (tileType == MazeMap.LIFE_ITEM) {
            collectedItems.add(new int[]{currentTileX, currentTileY});
            mazeMap.updateTile(currentTileX, currentTileY, MazeMap.FLOOR);
        }
        else if (tileType == MazeMap.SPEED) {
            collectedItems.add(new int[]{currentTileX, currentTileY});
            mazeMap.updateTile(currentTileX, currentTileY, MazeMap.FLOOR);
        }
        else if (tileType == MazeMap.SHIELD) {
            collectedItems.add(new int[]{currentTileX, currentTileY});
            mazeMap.updateTile(currentTileX, currentTileY, MazeMap.FLOOR);
        }
        else if (tileType == MazeMap.GUN) {
            collectedItems.add(new int[]{currentTileX, currentTileY});
            mazeMap.updateTile(currentTileX, currentTileY, MazeMap.FLOOR);
            player.hasWeapon = true;
        }

        int score = calculateScore(timeSpent, player.getLives(),enemiesSpawned - enemies.size(), enemiesSpawned);

        hud.update(player, levelTimeRemaining);

        if (player.isDead() || timeUp) {
            saveGame(true);
            if (isEndless) {
                accumulatedScore += score;
                game.goToGameOver(true, accumulatedScore, console.isConsoleUsed());
            } else {
                game.goToGameOver(false, 0, console.isConsoleUsed());
            }
            player.playSoundEffect("game-over-sound.mp3", 1f);
            return;
        }

        int pX = (int) Math.floor((player.getX()+8)/16);
        int pY = (int) Math.floor((player.getY()+8)/16);
        if (mazeMap.getType(pX, pY) == MazeMap.EXIT && player.hasKey()) {
            if (isEndless) {
                player.playSoundEffect("victory-sound.mp3", 1f);
                nextLevel();
                return;
            } else {
                saveGame(true);
                game.getAchievementManager().addExperience(50);
                game.goToGameOver(true, score, console.isConsoleUsed());
                game.getAchievementManager().onEvent(GameEventType.RUNS_COMPLETED);
                if(timeSpent <= 30f)
                    game.getAchievementManager().onEvent(GameEventType.LEVEL_COMPLETED_UNDER_30S);
                if(timeSpent <= 60f)
                    game.getAchievementManager().onEvent(GameEventType.LEVEL_COMPLETED_UNDER_60S);
                if(player.getLives() == maxLives)
                    game.getAchievementManager().onEvent(GameEventType.LEVEL_COMPLETED_NO_DAMAGE);
                if(player.getLives() == 1)
                    game.getAchievementManager().onEvent(GameEventType.LEVEL_COMPLETED_1_LIFE);
                player.playSoundEffect("victory-sound.mp3", 1f);
                return;
            }
        }

        updateCameraPosition();
        camera.update();
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        ScreenUtils.clear(0, 0, 0, 1);

        game.getSpriteBatch().begin();
        drawMap();
        drawEntities();
        renderCompass(delta);
        game.getSpriteBatch().end();

        hud.render(delta);
    }

    /**
     * Draws the map tiles.
     */
    private void drawMap() {
        float tileSize = 16f;
        int width = mazeMap.getWidth();
        int height = mazeMap.getHeight();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                game.getSpriteBatch().draw(floorRegion, x * tileSize, y * tileSize);
                int type = mazeMap.getType(x, y);

                float rotation = 0f;
                if (type == MazeMap.WALL) game.getSpriteBatch().draw(wallRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.ENTRY) {
                    if(mazeMap.getType(x + 1, y) != MazeMap.WALL) rotation = 0f;
                    else if(mazeMap.getType(x, y + 1) != MazeMap.WALL) rotation = 90f;
                    else if(mazeMap.getType(x - 1, y) != MazeMap.WALL) rotation = 180f;
                    else if(mazeMap.getType(x, y - 1) != MazeMap.WALL) rotation = 270f;
                    game.getSpriteBatch().draw(entryRegion, x * tileSize, y * tileSize, tileSize / 2f, tileSize / 2f, tileSize, tileSize, 1f, 1f, rotation);
                }
                else if (type == MazeMap.EXIT) {
                    if(mazeMap.getType(x + 1, y) != MazeMap.WALL) rotation = 180f;
                    else if(mazeMap.getType(x, y + 1) != MazeMap.WALL) rotation = 270f;
                    else if(mazeMap.getType(x - 1, y) != MazeMap.WALL) rotation = 0f;
                    else if(mazeMap.getType(x, y - 1) != MazeMap.WALL) rotation = 90f;
                    game.getSpriteBatch().draw(exitRegion, x * tileSize, y * tileSize, tileSize / 2f, tileSize / 2f, tileSize, tileSize, 1f, 1f, rotation);
                }
                else if (type == MazeMap.FIRE || type == MazeMap.SPIKES) {
                    TextureRegion region = (type == MazeMap.FIRE) ? fireRegion : spikesRegion;
                    float h = player.trapHeight;

                    if (h > 0) {
                        game.getSpriteBatch().draw(
                                region,
                                x * tileSize,
                                y * tileSize,
                                tileSize,
                                tileSize * h
                        );
                    }
                }
                else if (type == MazeMap.KEY) {
                    game.getSpriteBatch().draw(keyRegion, x * tileSize, y * tileSize);
                }
                else if(type == MazeMap.SLOW) game.getSpriteBatch().draw(slowRegion, x * tileSize, y * tileSize);
                else if(type == MazeMap.STUCK) game.getSpriteBatch().draw(stuckRegion, x * tileSize, y * tileSize);
                else if(type == MazeMap.TURRET) game.getSpriteBatch().draw(turretRegion, x * tileSize, y * tileSize, tileSize, tileSize);
                else if(type == MazeMap.MORTAR) game.getSpriteBatch().draw(mortarRegion, x * tileSize, y * tileSize, tileSize, tileSize);
                else if(type == MazeMap.GUN) game.getSpriteBatch().draw(gunRegion, x * tileSize, y * tileSize, tileSize,  tileSize);
                else if (type == MazeMap.LIFE_ITEM) game.getSpriteBatch().draw(collectableHeart, x * tileSize, y * tileSize, tileSize, tileSize);
                else if (type == MazeMap.SPEED) game.getSpriteBatch().draw(speedBoost, x * tileSize, y * tileSize, tileSize, tileSize);
                else if (type == MazeMap.SHIELD) game.getSpriteBatch().draw(shieldRegion, x * tileSize, y * tileSize, tileSize, tileSize);
                else if (type == MazeMap.CLOCK) game.getSpriteBatch().draw(clockRegion, x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }
    }

    /**
     * Draws all entities (player, enemies, bullets, etc.).
     */
    private void drawEntities() {
        for (Enemy enemy : enemies)
            enemy.getSprite().draw(game.getSpriteBatch());

        player.getSprite().draw(game.getSpriteBatch());

        bulletManager.render(game.getSpriteBatch());

        for(MortarProjectile p : projectiles)
            p.drawTarget(game.getSpriteBatch(), targetTexture);

        for(MortarProjectile p : projectiles)
            p.draw(game.getSpriteBatch());

        if (player.getSpeedBoostTimer() > 0) {
            uiStringBuilder.setLength(0);
            appendFloat(uiStringBuilder, player.getSpeedBoostTimer(), 1).append("s");
            font.setColor(Color.YELLOW);
            font.draw(game.getSpriteBatch(), uiStringBuilder, player.getX(), player.getY() + 45);
            font.setColor(Color.WHITE);
        }

        if(player.isStuckActive()) {
            uiStringBuilder.setLength(0);
            uiStringBuilder.append("Blocked for ");
            appendFloat(uiStringBuilder, player.getStuckTimeRemaining(), 2).append(" seconds!");
            font.draw(game.getSpriteBatch(), uiStringBuilder, player.getX(), player.getY() + 35);
        }

        if (player.getShieldTimer() > 0) {
            uiStringBuilder.setLength(0);
            appendFloat(uiStringBuilder, player.getShieldTimer(), 1).append("s");
            font.setColor(Color.CYAN);
            font.draw(game.getSpriteBatch(), uiStringBuilder, player.getX(), player.getY() + 60);
            font.setColor(Color.WHITE);
        }
    }

    /**
     * Calculates the score based on performance.
     *
     * @param timeSpent      Time spent in the level.
     * @param livesRemaining Lives remaining.
     * @param enemiesKilled  Number of enemies killed.
     * @param totalEnemies   Total number of enemies.
     * @return The calculated score.
     */
    private int calculateScore(float timeSpent, int livesRemaining, int enemiesKilled, int totalEnemies){
        final int MAX_TIME_SCORE = 400;
        final int MAX_LIFE_SCORE = 300;
        final int MAX_COMBAT_SCORE = 300;
        final float PERFECT_TIME = 30f;

        int timeScore;
        if(timeSpent <= PERFECT_TIME)
            timeScore = MAX_TIME_SCORE;
        else {
            float timeFactor = 1f - (timeSpent - PERFECT_TIME) / (LEVEl_MAX_TIME - PERFECT_TIME);
            timeScore = (int) (timeFactor * MAX_TIME_SCORE);
        }

        int lifeScore = (int) (((float) livesRemaining / maxLives) * MAX_LIFE_SCORE);
        int combatScore = (int) (((float) enemiesKilled / totalEnemies) * MAX_COMBAT_SCORE);

        return timeScore + lifeScore + combatScore;
    }

    /**
     * Updates the camera position to follow the player within bounds.
     */
    private void updateCameraPosition() {
        float viewportWidth = camera.viewportWidth * camera.zoom;
        float viewportHeight = camera.viewportHeight * camera.zoom;

        float safeZoneWidth = viewportWidth * 0.8f;
        float safeZoneHeight = viewportHeight * 0.8f;

        float minX = camera.position.x - safeZoneWidth / 2;
        float maxX = camera.position.x + safeZoneWidth / 2;
        float minY = camera.position.y - safeZoneHeight / 2;
        float maxY = camera.position.y + safeZoneHeight / 2;

        if (player.getX() < minX) camera.position.x -= (minX - player.getX());
        if (player.getX() > maxX) camera.position.x += (player.getX() - maxX);
        if (player.getY() < minY) camera.position.y -= (minY - player.getY());
        if (player.getY() > maxY) camera.position.y += (player.getY() - maxY);

        float mapWidth = mazeMap.getWidth() * 16f;
        float mapHeight = mazeMap.getHeight() * 16f;

        if (mapWidth > viewportWidth) {
            camera.position.x = MathUtils.clamp(camera.position.x, viewportWidth / 2f, mapWidth - viewportWidth / 2f);
        } else {
            camera.position.x = mapWidth / 2f;
        }

        if (mapHeight > viewportHeight) {
            camera.position.y = MathUtils.clamp(camera.position.y, viewportHeight / 2f, mapHeight - viewportHeight / 2f);
        } else {
            camera.position.y = mapHeight / 2f;
        }
    }

    /**
     * Helper to append a float to StringBuilder without allocation.
     *
     * @param builder   The StringBuilder.
     * @param value     The float value.
     * @param precision The number of decimal places.
     * @return The StringBuilder.
     */
    private StringBuilder appendFloat(StringBuilder builder, float value, int precision) {
        int intPart = (int) value;
        builder.append(intPart).append('.');
        float fractional = Math.abs(value - intPart);
        for (int i = 0; i < precision; i++) {
            fractional *= 10;
            builder.append((int) fractional % 10);
        }
        return builder;
    }

    /**
     * Renders the compass pointing to the exit.
     *
     * @param delta The time delta.
     */
    private void renderCompass(float delta) {
        Vector2 exitPoint = mazeMap.getExitPoint();
        if (exitPoint == null) return;

        float playerCenterX = player.getX() + 8;
        float playerCenterY = player.getY() + 16;
        float dx = exitPoint.x - playerCenterX;
        float dy = exitPoint.y - playerCenterY;
        float dist = (float) Math.sqrt(dx*dx + dy*dy);

        if (dist < COMPASS_RADIUS) return;

        float angleRad = MathUtils.atan2(dy, dx);
        float angleDeg = angleRad * MathUtils.radiansToDegrees;

        float arrowX = playerCenterX + COMPASS_RADIUS * MathUtils.cos(angleRad);
        float arrowY = playerCenterY + COMPASS_RADIUS * MathUtils.sin(angleRad);

        float w = arrowTexture.getWidth();
        float h = arrowTexture.getHeight();
        
        game.getSpriteBatch().draw(
            arrowTexture,
            arrowX - w/2f, arrowY - h/2f,
            w/2f, h/2f,
            w, h,
            1f, 1f,
            angleDeg,
            0, 0, (int)w, (int)h,
            false, false
        );
    }

    /**
     * Resizes the viewport.
     *
     * @param width  The new width.
     * @param height The new height.
     */
    @Override public void resize(int width, int height) {
        viewport.update(width, height, false);
        hud.resize(width, height);
        stage.getViewport().update(width, height, true);
    }

    @Override public void pause() {}
    @Override public void resume() {}

    /**
     * Sets the input processor when the screen is shown.
     */
    @Override public void show() {
        com.badlogic.gdx.Gdx.input.setInputProcessor(game.getInputManager());
    }

    @Override public void hide() {}

    /**
     * Disposes of resources.
     */
    @Override public void dispose() {
        if (hud != null) hud.dispose();
        if (font != null) font.dispose();
        if (stage != null) stage.dispose();
    }
}
