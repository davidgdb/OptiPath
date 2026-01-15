package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;
import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;

    private final MazeMap mazeMap;
    private final HUD hud;
    private Texture tileset;
    private Texture mobsTexture;

    private TextureRegion wallRegion, floorRegion, entryRegion, exitRegion, trapRegion, enemyRegion, keyRegion;
    private Player player;
    private List<Enemy> enemies;
    private String mapPath;

    public GameScreen(MazeRunnerGame game, String mapPath) {
        this.game = game;
        this.mapPath = mapPath;
        this.mazeMap = new MazeMap(mapPath);
        // Pass the shared SpriteBatch to HUD
        this.hud = new HUD(game.getSpriteBatch(), game.getSkin());
        this.enemies = new ArrayList<>();

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.5f;

        loadAssetTextures();

        TextureRegion playerSprite = game.getCharacterDownAnimation().getKeyFrame(0);
        player = new Player(32, 32, playerSprite, game.getInputManager());

        spawnEnemies();
    }

    public GameScreen(MazeRunnerGame game, GameState state) {
        this.game = game;
        this.mapPath = state.getLevelPath();
        this.mazeMap = new MazeMap(state.getLevelPath());
        this.hud = new HUD(game.getSpriteBatch(), game.getSkin());
        this.enemies = new ArrayList<>();

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.5f;

        loadAssetTextures();

        TextureRegion playerSprite = game.getCharacterDownAnimation().getKeyFrame(0);
        player = new Player(state.getPlayerX(), state.getPlayerY(), playerSprite, game.getInputManager());
        player.setLives(state.getLives());
        player.setHasKey(state.isHasKey());

        // Clear default enemies spawned by map loading if any were added (though MazeMap doesn't spawn them, spawnEnemies does)
        // But we need to make sure we don't call spawnEnemies() here.
        // Instead, we reconstruct from state.

        for (GameState.EnemyState enemyState : state.getEnemies()) {
            // Currently only one enemy type supported, but structure allows for more
            enemies.add(new Enemy(enemyState.getX(), enemyState.getY(), enemyRegion));
        }
    }

    private void loadAssetTextures() {
        tileset = new Texture(Gdx.files.internal("basictiles.png"));
        mobsTexture = new Texture(Gdx.files.internal("mobs.png"));

        wallRegion = new TextureRegion(tileset, 0, 0, 16, 16);
        floorRegion = new TextureRegion(tileset, 16, 0, 16, 16);
        entryRegion = new TextureRegion(tileset, 32, 0, 16, 16);
        exitRegion = new TextureRegion(tileset, 48, 0, 16, 16);
        trapRegion = new TextureRegion(tileset, 64, 0, 16, 16);
        enemyRegion = new TextureRegion(mobsTexture, 0, 0, 16, 16);
        keyRegion = new TextureRegion(tileset, 48, 128, 16, 16);
    }

    private void spawnEnemies() {
        int w = mazeMap.getWidth();
        int h = mazeMap.getHeight();

        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                if (mazeMap.getType(x, y) == MazeMap.ENEMY) {
                    enemies.add(new Enemy(x * 16, y * 16, enemyRegion));
                    mazeMap.updateTile(x, y, MazeMap.FLOOR);
                }
            }
        }
    }

    private void saveGame() {
        List<GameState.EnemyState> enemyStates = new ArrayList<>();
        for (Enemy enemy : enemies) {
            enemyStates.add(new GameState.EnemyState(enemy.getX(), enemy.getY(), "DEFAULT"));
        }

        GameState state = new GameState(
            mapPath,
            player.getX(),
            player.getY(),
            player.getLives(),
            player.hasKey(),
            enemyStates
        );

        game.getSaveManager().saveGame(state);
    }

    @Override
    public void render(float delta) {
        if (game.getInputManager().isJustPressed(GameAction.PAUSE)) {
            saveGame();
            game.goToMenu();
            return; // Prevent rendering after disposal
        }

        player.update(delta, mazeMap);

        for (Enemy enemy : enemies) {
            enemy.update(delta, mazeMap);
            if (player.getBoundingBox().overlaps(enemy.getBoundingBox())) {
                player.damage(1);
                player.playSoundEffect("enemy-sound.mp3");
            }
        }

        hud.update(player);

        // check game over
        if (player.getLives() <= 0) {
            game.goToGameOver(false);
            player.playSoundEffect("game-over-sound.mp3");
            return; // Prevent rendering after disposal
        }

        // check victory
        int pX = (int) Math.floor((player.getX()+8)/16);
        int pY = (int) Math.floor((player.getY()+8)/16);
        if (mazeMap.getType(pX, pY) == MazeMap.EXIT && player.hasKey()) {
            game.goToGameOver(true);
            player.playSoundEffect("victory-sound.mp3");
            return; // Prevent rendering after disposal
        }

        camera.position.set(player.getX(), player.getY(), 0);
        camera.update();
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        ScreenUtils.clear(0, 0, 0, 1);

        game.getSpriteBatch().begin();

        // draw map
        float tileSize = 16f;
        int width = mazeMap.getWidth();
        int height = mazeMap.getHeight();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                game.getSpriteBatch().draw(floorRegion, x * tileSize, y * tileSize);
                int type = mazeMap.getType(x, y);

                if (type == MazeMap.WALL) game.getSpriteBatch().draw(wallRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.ENTRY) game.getSpriteBatch().draw(entryRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.EXIT) game.getSpriteBatch().draw(exitRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.TRAP) game.getSpriteBatch().draw(trapRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.KEY) game.getSpriteBatch().draw(keyRegion, x * tileSize, y * tileSize);
            }
        }

        // draw enemies
        for (Enemy enemy : enemies)
            game.getSpriteBatch().draw(enemy.getTexture(), enemy.getX(), enemy.getY());
        // draw player
        game.getSpriteBatch().draw(player.getTexture(), player.getX(), player.getY(), 16, 32);
        game.getSpriteBatch().end();

        hud.render();
    }

    @Override public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
        hud.resize(width, height);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void dispose() {
        if (tileset != null) tileset.dispose();
        if (mobsTexture != null) mobsTexture.dispose();
        if (hud != null) hud.dispose();
    }
}