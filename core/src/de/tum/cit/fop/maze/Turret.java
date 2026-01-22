package de.tum.cit.fop.maze;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Turret {
    private float x, y;
    private float shootTimer = 0f;

    public Turret(float tileX, float tileY) {
        this.x = tileX * 16 + 8;
        this.y = tileY * 16 + 8;
    }

    public void update(float delta, BulletManager bulletManager) {
        shootTimer -= delta;

        if(shootTimer <= 0){
            shoot(bulletManager);
            shootTimer = 2f;
        }
    }

    public void shoot(BulletManager bulletManager){
        bulletManager.add(new Bullet(x, y, 100, 0, false));   // right
        bulletManager.add(new Bullet(x, y, -100, 0, false));  // left
        bulletManager.add(new Bullet(x, y, 0, 100, false));   // up
        bulletManager.add(new Bullet(x, y, 0, -100, false));  // down
    }
}
