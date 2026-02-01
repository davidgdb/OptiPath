package de.tum.cit.fop.maze.entities;

import de.tum.cit.fop.maze.managers.BulletManager;

/**
 * Represents a stationary turret that fires bullets in four directions.
 */
public class Turret {
    private float x, y;
    private float shootTimer = 0f;

    /**
     * Constructs a new Turret.
     *
     * @param tileX The x-coordinate in tiles.
     * @param tileY The y-coordinate in tiles.
     */
    public Turret(float tileX, float tileY) {
        this.x = tileX * 16 + 8;
        this.y = tileY * 16 + 8;
    }

    /**
     * Updates the turret's state and fires bullets periodically.
     *
     * @param delta         The time elapsed.
     * @param bulletManager The bullet manager to add bullets to.
     */
    public void update(float delta, BulletManager bulletManager) {
        shootTimer -= delta;

        if(shootTimer <= 0){
            shoot(bulletManager);
            shootTimer = 2f;
        }
    }

    /**
     * Fires bullets in four cardinal directions.
     *
     * @param bulletManager The bullet manager.
     */
    public void shoot(BulletManager bulletManager){
        bulletManager.add(new Bullet(x, y, 100, 0, false));   // right
        bulletManager.add(new Bullet(x, y, -100, 0, false));  // left
        bulletManager.add(new Bullet(x, y, 0, 100, false));   // up
        bulletManager.add(new Bullet(x, y, 0, -100, false));  // down
    }
}
