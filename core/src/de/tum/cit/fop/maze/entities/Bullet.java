package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.math.Rectangle;

/**
 * Represents a bullet projectile in the game.
 */
public class Bullet{
    public float x, y;
    public float dx, dy;
    public boolean hitFromPlayer;
    public Rectangle boundingBox;

    /**
     * Constructs a new Bullet.
     *
     * @param x             The starting x-coordinate.
     * @param y             The starting y-coordinate.
     * @param dx            The x-velocity.
     * @param dy            The y-velocity.
     * @param hitFromPlayer True if fired by the player, false if by an enemy/turret.
     */
    public Bullet(float x, float y, float dx, float dy, boolean hitFromPlayer){
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.hitFromPlayer = hitFromPlayer;

        boundingBox = new Rectangle(x, y, 4, 4);
    }

    /**
     * Updates the bullet's position.
     *
     * @param delta The time elapsed since the last frame.
     */
    public void update(float delta){
        x += dx * delta;
        y += dy * delta;
        boundingBox.setPosition(x, y);
    }
}
