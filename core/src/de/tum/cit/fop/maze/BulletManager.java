package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.entities.Bullet;
import de.tum.cit.fop.maze.entities.Enemy;
import de.tum.cit.fop.maze.entities.Player;
import de.tum.cit.fop.maze.screens.GameScreen;
import de.tum.cit.fop.maze.utils.GameEventType;

import java.util.ArrayList;
import java.util.Iterator;

public class BulletManager {
    private ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    private TextureRegion turretBulletRegion, playerBulletRegion;
    private GameScreen gameScreen;
    private MazeRunnerGame game;


    public BulletManager(GameScreen gameScreen, MazeRunnerGame game) {
        this.game = game;
        this.gameScreen = gameScreen;
        this.turretBulletRegion = new TextureRegion(gameScreen.tileset, 16, 16, 16, 16);
        this.playerBulletRegion = new TextureRegion(gameScreen.tileset, 48, 16, 16, 16);
        clear(); // Ensure list is empty on creation
    }

    public void add(Bullet bullet) {
        bullets.add(bullet);
    }

    public void clear() {
        bullets.clear();
    }

    public void update(float delta, MazeMap mazeMap, Player player, ArrayList<Enemy> enemies) {
        if (player == null || player.isDead()) return;
        Iterator<Bullet> iterator = bullets.iterator();
        while (iterator.hasNext()) {
            Bullet b = iterator.next();
            b.update(delta);

            // wall hit by cannon
            int tileX = (int) (b.x / 16);
            int tileY = (int) (b.y / 16);
            if(mazeMap.getType(tileX, tileY) == MazeMap.WALL){
                iterator.remove();
                continue;
            }

            // player hit by cannon
            if(!b.hitFromPlayer && player.getBoundingBox().contains(b.x, b.y)){
                player.damage(1, -1, -1);
                iterator.remove();
                continue;
            }

            // enemies hit by player
            if(b.hitFromPlayer) {
                boolean hit = false;
                for(int j = enemies.size() - 1; j >= 0; j--){
                    Enemy e = enemies.get(j);
                    if (e.getBoundingBox().overlaps(b.boundingBox)) {

                        e.damage(1, -1, -1); // Deal damage first

                        if (e.isDead()) {
                            // Award XP and achievements before removing
                            game.getAchievementManager().onEvent(GameEventType.ENEMY_KILLED);
                            game.getAchievementManager().addExperience(25);

                            enemies.remove(j); // Now safe because we are going backwards
                        }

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

    public void render(SpriteBatch batch) {
        for(Bullet b : bullets){
            if(!b.hitFromPlayer)
                batch.draw(turretBulletRegion, b.x, b.y, 4, 4);
            else
                batch.draw(playerBulletRegion, b.x, b.y, 4, 4);
        }
    }
}
