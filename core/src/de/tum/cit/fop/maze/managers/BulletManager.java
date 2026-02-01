package de.tum.cit.fop.maze.managers;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.utils.GameEventType;
import de.tum.cit.fop.maze.MazeMap;
import de.tum.cit.fop.maze.MazeRunnerGame;
import de.tum.cit.fop.maze.entities.Bullet;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.screens.GameScreen;

import java.util.ArrayList;
import java.util.Iterator;

/**
 * Manages all bullets in the game, handling their updates, collisions, and rendering.
 */
public class BulletManager {
    private ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    private TextureRegion turretBulletRegion, playerBulletRegion;
    private GameScreen gameScreen;
    private MazeRunnerGame game;

    /**
     * Constructs a new BulletManager.
     *
     * @param gameScreen The current game screen.
     * @param game       The main game instance.
     */
    public BulletManager(GameScreen gameScreen, MazeRunnerGame game) {
        this.game = game;
        this.gameScreen = gameScreen;
        this.turretBulletRegion = new TextureRegion(gameScreen.tileset, 16, 16, 16, 16);
        this.playerBulletRegion = new TextureRegion(gameScreen.tileset, 48, 16, 16, 16);
        clear();
    }

    /**
     * Adds a bullet to the manager.
     *
     * @param bullet The bullet to add.
     */
    public void add(Bullet bullet) {
        bullets.add(bullet);
    }

    /**
     * Clears all bullets.
     */
    public void clear() {
        bullets.clear();
    }

    /**
     * Updates all bullets and handles collisions.
     *
     * @param delta   The time elapsed.
     * @param mazeMap The maze map for wall collisions.
     * @param player  The player for collision checks.
     * @param enemies The list of enemies for collision checks.
     */
    public void update(float delta, MazeMap mazeMap, Player player, ArrayList<Enemy> enemies) {
        Iterator<Bullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            Bullet b = iterator.next();
            b.update(delta);

            int tileX = (int) (b.x / 16);
            int tileY = (int) (b.y / 16);
            if(mazeMap.getType(tileX, tileY) == MazeMap.WALL){
                iterator.remove();
                continue;
            }

            if(!b.hitFromPlayer && player.getBoundingBox().contains(b.x, b.y)){
                player.damage(1, -1, -1);
                iterator.remove();
                continue;
            }

            if(b.hitFromPlayer) {
                boolean hit = false;
                for(int j = enemies.size() - 1; j >= 0; j--){
                    Enemy e = enemies.get(j);
                    if(e.getBoundingBox().overlaps(b.boundingBox)){
                        if(e.isDead()) {
                            enemies.remove(j);
                            game.getAchievementManager().onEvent(GameEventType.ENEMY_KILLED);
                        }
                        else
                            e.damage(1, -1, -1);
                        hit = true;
                        break;
                    }
                }
                if (hit) {
                    iterator.remove();
                }
            }
        }
    }

    /**
     * Renders all bullets.
     *
     * @param batch The sprite batch.
     */
    public void render(SpriteBatch batch) {
        for(Bullet b : bullets){
            if(!b.hitFromPlayer)
                batch.draw(turretBulletRegion, b.x, b.y, 4, 4);
            else
                batch.draw(playerBulletRegion, b.x, b.y, 4, 4);
        }
    }
}
