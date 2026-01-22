package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.ExtendViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import java.util.ArrayList;
import java.util.List;

public class GameScreen implements Screen {
    private ArrayList<Bullet> bullets =  new ArrayList<>();

    private static final float COMPASS_RADIUS = 30f;
    private float shootTimer = 0f;

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final Viewport viewport;

    private final MazeMap mazeMap;
    private final HUD hud;
    private Texture tileset;
    private Texture mobsTexture;
    private Texture arrowTexture;
    private Texture spikesTexture;
    private Texture turretTexture;
    private Texture gunTexture;
    private TextureRegion fullHeart, emptyHeart, collectableHeart, speedBoost;
    private Texture objectsTexture; // To load objects.png

    private TextureRegion wallRegion, floorRegion, entryRegion, exitRegion, fireRegion, enemyRegion, suiciderRegion, keyRegion, spikesRegion, slowRegion, stuckRegion, turretRegion, turretBulletRegion, playerBulletRegion, gunRegion;
    private Player player;
    private List<Enemy> enemies;
    private String mapPath;
    private BitmapFont font;
    private Sprite sprite;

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

        // IMPORTANT: Load textures BEFORE creating the HUD
        loadAssetTextures();

        // Now pass the regions we just loaded into the HUD
        this.hud = new HUD(game.getSpriteBatch(), game.getSkin(), fullHeart, emptyHeart, speedBoost);

        TextureRegion playerSprite = game.getCharacterDownAnimation().getKeyFrame(0);
        Vector2 spawn = mazeMap.getEntryPoint();
        player = new Player(spawn.x, spawn.y, playerSprite, game.getInputManager());

        spawnEnemies();
    }

    public GameScreen(MazeRunnerGame game, GameState state) {
        this.game = game;
        this.mapPath = state.getLevelPath();
        this.mazeMap = new MazeMap(state.getLevelPath());
        this.hud = new HUD(game.getSpriteBatch(), game.getSkin(), fullHeart, emptyHeart, speedBoost);
        this.enemies = new ArrayList<>();

        camera = new OrthographicCamera();
        // Use ExtendViewport to handle resizing
        viewport = new ExtendViewport(1280, 720, camera);
        
        // Restore zoom from state
        camera.zoom = state.getZoom();
        camera.update();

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

        // Remove key from map if player already has it and replace with floor
        if (player.hasKey())
            for (int x = 0; x < mazeMap.getWidth(); x++)
                for (int y = 0; y < mazeMap.getHeight(); y++)
                    if (mazeMap.getType(x, y) == MazeMap.KEY)
                        mazeMap.updateTile(x, y, MazeMap.FLOOR);
    }

    private void loadAssetTextures() {
        tileset = new Texture(Gdx.files.internal("basictiles.png"));
        mobsTexture = new Texture(Gdx.files.internal("mobs.png"));
        arrowTexture = new Texture(Gdx.files.internal("exit_arrow.png"));
        spikesTexture = new Texture(Gdx.files.internal("spikes.png"));
        turretTexture = new Texture(Gdx.files.internal("turret.png"));
        gunTexture = new Texture(Gdx.files.internal("gun.png"));
        objectsTexture = new Texture(Gdx.files.internal("objects.png"));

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
        stuckRegion = new TextureRegion(tileset, 48, 0, 16, 16);
        turretRegion = new TextureRegion(turretTexture);
        turretBulletRegion = new TextureRegion(tileset, 16, 16, 16, 16);
        playerBulletRegion = new TextureRegion(tileset, 48, 16, 16, 16);
        gunRegion = new TextureRegion(gunTexture);
        fullHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        emptyHeart = new TextureRegion(objectsTexture, 64, 0, 16, 16);
        collectableHeart = new TextureRegion(objectsTexture, 0, 48, 16, 16);
        speedBoost = new TextureRegion(objectsTexture, 392, 42, 16, 16);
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
                if(mazeMap.getType(x, y) == MazeMap.SUICIDER){
                    enemies.add(new SuiciderEnemy(x * 16, y * 16, suiciderRegion));
                    mazeMap.updateTile(x, y, MazeMap.FLOOR);
                }
            }
        }
    }

    public void saveGame() {
        saveGame(false);
    }

    private void saveGame(boolean levelFinished) {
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
            enemyStates,
            levelFinished
        );
        
        // Save current zoom level
        state.setZoom(camera.zoom);

        game.getSaveManager().saveGame(state);
    }

    @Override
    public void render(float delta) {
        if (game.getInputManager().isJustPressed(GameAction.PAUSE)) {
            game.goToPause(this);
            return; // Prevent rendering after switching screen
        }

        // Zoom logic
        if (game.getInputManager().isPressed(GameAction.ZOOM_IN)) {
            camera.zoom = MathUtils.clamp(camera.zoom - delta, 0.2f, 2.0f);
        }
        if (game.getInputManager().isPressed(GameAction.ZOOM_OUT)) {
            camera.zoom = MathUtils.clamp(camera.zoom + delta, 0.2f, 2.0f);
        }

        player.update(delta, mazeMap);

        //update enemies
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

            if (player.getBoundingBox().overlaps(e.getBoundingBox())) {
                player.damage(1, -1, -1);
                player.playSoundEffect("enemy-sound.mp3");
            }
        }

        hud.update(player);

        // check game over
        if (player.isDead()) {
            saveGame(true);
            game.goToGameOver(false);
            player.playSoundEffect("game-over-sound.mp3");
            return; // Prevent rendering after disposal
        }

        // check victory
        int pX = (int) Math.floor((player.getX()+8)/16);
        int pY = (int) Math.floor((player.getY()+8)/16);
        if (mazeMap.getType(pX, pY) == MazeMap.EXIT && player.hasKey()) {
            saveGame(true);
            game.goToGameOver(true);
            player.playSoundEffect("victory-sound.mp3");
            return; // Prevent rendering after disposal
        }

        updateCameraPosition();
        camera.update();
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        ScreenUtils.clear(0, 0, 0, 1);

        // Turret bullets
        shootTimer -= delta;
        if(shootTimer <= 0){
            for(int x = 0; x < mazeMap.getWidth(); x++){
                for(int y = 0; y < mazeMap.getHeight(); y++){
                    if(mazeMap.getType(x, y) == MazeMap.TURRET){
                        float tx = x * 16 + 8;
                        float ty = y * 16 + 8;

                        for(int i = 0; i < 4; i++){
                            Bullet b = new Bullet();
                            b.x = tx;
                            b.y = ty;
                            switch(i){
                                case 0: b.dx = 100; b.dy = 0; break; //right
                                case 1: b.dx = -100; b.dy = 0; break; //left
                                case 2: b.dx = 0; b.dy = 100; break; //down
                                case 3: b.dx = 0; b.dy = -100; break; //up
                            }
                            b.hitFromPlayer = false;
                            bullets.add(b);
                        }
                    }
                }
            }
            shootTimer = 2f;
        }

        // player bullets
        Bullet bullet = player.tryShoot();
        if(bullet != null){
            bullets.add(bullet);
        }

        // update bullets
        for(int i = bullets.size() - 1; i >= 0; i--){
            Bullet b = bullets.get(i);
            b.update(delta);
            int tileX = (int) (b.x / 16);
            int tileY = (int) (b.y / 16);
            // wall hit by cannon
            if(mazeMap.getType(tileX, tileY) == MazeMap.WALL){
                bullets.remove(i);
                continue;
            }
            // player hit by cannon
            if(!b.hitFromPlayer && player.getBoundingBox().contains(b.x, b.y)){
                player.damage(1, -1, -1);
                bullets.remove(i);
            }
            // enemies hit by player
            if(b.hitFromPlayer)
                for(int j = enemies.size() - 1; j >= 0; j--){
                    Enemy e = enemies.get(j);
                    if(e.getBoundingBox().contains(b.x, b.y)){
                        if(e.isDead())
                            enemies.remove(j);
                        else
                            e.damage(1, -1, -1);
                        bullets.remove(i);
                        break;
                    }
                }
        }

        game.getSpriteBatch().begin();

        // draw map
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
                    // Choose which texture to use
                    TextureRegion region = (type == MazeMap.FIRE) ? fireRegion : spikesRegion;

                    // Get the current height percentage (0.0 to 1.0) from the player
                    float h = player.trapHeight;

                    if (h > 0) {
                        // We draw a "squashed" version of the sprite.
                        // As 'h' increases, the sprite grows taller from the bottom up.
                        game.getSpriteBatch().draw(
                                region,
                                x * tileSize,               // X position
                                y * tileSize,               // Y position (stays on the floor)
                                tileSize,                   // Width (stays constant)
                                tileSize * h                // Height (scales based on trapHeight)
                        );
                    }
                }
                else if (type == MazeMap.KEY) {
                    game.getSpriteBatch().draw(keyRegion, x * tileSize, y * tileSize);
                }
                else if(type == MazeMap.SLOW) game.getSpriteBatch().draw(slowRegion, x * tileSize, y * tileSize);
                else if(type == MazeMap.STUCK) game.getSpriteBatch().draw(stuckRegion, x * tileSize, y * tileSize);
                else if(type == MazeMap.TURRET) game.getSpriteBatch().draw(turretRegion, x * tileSize, y * tileSize, tileSize, tileSize);
                else if(type == MazeMap.GUN) game.getSpriteBatch().draw(gunRegion, x * tileSize, y * tileSize, tileSize,  tileSize);
                else if (type == MazeMap.LIFE_ITEM) game.getSpriteBatch().draw(collectableHeart, x * tileSize, y * tileSize, tileSize, tileSize);
                else if (type == MazeMap.SPEED) game.getSpriteBatch().draw(speedBoost, x * tileSize, y * tileSize, tileSize, tileSize);
            }
        }
        // draw bullets
        for(Bullet b : bullets){
            if(!b.hitFromPlayer)
                game.getSpriteBatch().draw(turretBulletRegion, b.x, b.y, 4, 4);
            else
                game.getSpriteBatch().draw(playerBulletRegion, b.x, b.y, 4, 4);
        }

        // draw enemies
        for (Enemy enemy : enemies)
            enemy.sprite.draw(game.getSpriteBatch());

        // draw player
        player.sprite.draw(game.getSpriteBatch());

        if (player.getSpeedBoostTimer() > 0) {
            String timerText = String.format("%.1fs", player.getSpeedBoostTimer());
            font.setColor(Color.YELLOW);
            // Draws the text 45 pixels above the player's current position
            font.draw(game.getSpriteBatch(), timerText, player.getX(), player.getY() + 45);
            font.setColor(Color.WHITE); // Reset for other text like "Blocked"
        }

        if(player.isStuckActive())
            font.draw(game.getSpriteBatch(), "Blocked for " + String.format("%.2f", player.getStuckTimeRemaining()) + " seconds!", player.getX(), player.getY() + 35);
        // show stuck time left

        renderCompass(delta);

        game.getSpriteBatch().end();

        hud.render();
    }

    private void updateCameraPosition() {
        // Safe zone logic (80% rule)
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

        // map boundaries
        float mapWidth = mazeMap.getWidth() * 16f;
        float mapHeight = mazeMap.getHeight() * 16f;

        // Ensure camera doesn't show outside map if map is larger than viewport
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

    private void renderCompass(float delta) {
        Vector2 exitPoint = mazeMap.getExitPoint();
        // don't draw if no exit or player gets close to the exit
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

    @Override public void resize(int width, int height) {
        viewport.update(width, height, false);
        hud.resize(width, height);
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void dispose() {
        if (tileset != null) tileset.dispose();
        if (mobsTexture != null) mobsTexture.dispose();
        if (arrowTexture != null) arrowTexture.dispose();
        if (hud != null) hud.dispose();
    }
}