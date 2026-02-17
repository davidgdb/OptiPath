package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

/**
 * Represents a projectile fired by a Mortar enemy.
 * It follows a parabolic trajectory to a target location.
 */
public class MortarProjectile {
    private float targetX, targetY;
    private Vector2 position;
    private Vector2 velocity;

    private float gravity = -300f;
    private boolean exploded = false;
    private float damageRadius = 16f;
    private Sprite sprite;

    /**
     * Constructs a new MortarProjectile.
     *
     * @param texture The texture of the projectile.
     * @param startX  The starting x-coordinate.
     * @param startY  The starting y-coordinate.
     * @param targetX The target x-coordinate.
     * @param targetY The target y-coordinate.
     */
    public MortarProjectile(Texture texture, float startX, float startY, float targetX, float targetY){
        position = new Vector2(startX, startY);
        this.targetX = targetX;
        this.targetY = targetY;
        float time = 1.2f;

        float vx = (targetX - startX) / time;
        float vy = (targetY - startY) / time - gravity * time / 2f;

        velocity = new Vector2(vx, vy);

        this.sprite = new Sprite(texture);
        sprite.setPosition(startX, startY);
        sprite.setSize(8f, 8f);
        sprite.setOriginCenter();
    }

    /**
     * Updates the projectile's position and checks for impact.
     *
     * @param delta  The time elapsed.
     * @param player The player to check for damage upon impact.
     */
    public void update(float delta, Player player){
        if(exploded) return;

        velocity.y += gravity * delta;
        position.x += velocity.x * delta;
        position.y += velocity.y * delta;

        sprite.setPosition(position.x - 4, position.y - 4);

        if(velocity.y < 0 && position.y <= targetY)
            explode(player);
    }

    /**
     * Explodes the projectile, dealing damage if the player is within radius.
     *
     * @param player The player to damage.
     */
    public void explode(Player player){
        exploded = true;

        float dx = player.getX() + 8 - position.x;
        float dy = player.getY() + 8 - position.y;

        if(dx * dx + dy * dy <= damageRadius * damageRadius)
            player.damage(2, -1, -1);

        player.playSoundEffect("mortar_explosion.mp3", 0.07f);
    }

    /**
     * Checks if the projectile has exploded.
     *
     * @return True if exploded, false otherwise.
     */
    public boolean isExploded(){
        return exploded;
    }

    /**
     * Draws the projectile sprite.
     *
     * @param batch The sprite batch.
     */
    public void draw(SpriteBatch batch){
        if(!exploded)
            sprite.draw(batch);
    }

    /**
     * Draws the target indicator on the ground.
     *
     * @param batch   The sprite batch.
     * @param texture The target texture.
     */
    public void drawTarget(SpriteBatch batch, Texture texture){
        if (exploded) return;

        batch.draw(texture, targetX - 8, targetY - 8, 16, 16);
    }
}
