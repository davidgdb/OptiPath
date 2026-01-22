package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.ArrayList;

public class BulletManager {
    private ArrayList<Bullet> bullets = new ArrayList<Bullet>();
    private TextureRegion turretBulletRegion, playerBulletRegion;
    private GameScreen gameScreen;


    public BulletManager(GameScreen gameScreen) {
        this.gameScreen = gameScreen;
        this.turretBulletRegion = new TextureRegion(gameScreen.tileset, 16, 16, 16, 16);
        this.playerBulletRegion = new TextureRegion(gameScreen.tileset, 48, 16, 16, 16);
    }

    public void add(Bullet bullet) {
        bullets.add(bullet);
    }

    public void update(float delta, MazeMap mazeMap, Player player, ArrayList<Enemy> enemies) {
        // update bullets
        for(int i = bullets.size() - 1; i >= 0; i--){
            Bullet b = bullets.get(i);
            b.update(delta);

            // wall hit by cannon
            int tileX = (int) (b.x / 16);
            int tileY = (int) (b.y / 16);
            if(mazeMap.getType(tileX, tileY) == MazeMap.WALL){
                bullets.remove(i);
                continue;
            }

            // player hit by cannon
            if(!b.hitFromPlayer && player.getBoundingBox().contains(b.x, b.y)){
                player.damage(1, -1, -1);
                bullets.remove(i);
                continue;
            }

            // enemies hit by player
            if(b.hitFromPlayer)
                for(int j = enemies.size() - 1; j >= 0; j--){
                    Enemy e = enemies.get(j);
                    if(e.boundingBox.overlaps(b.boundingBox)){
                        if(e.isDead())
                            enemies.remove(j);
                        else
                            e.damage(1, -1, -1);
                        bullets.remove(i);
                        break;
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
