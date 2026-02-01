package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.utils.Direction;
import de.tum.cit.fop.maze.MazeMap;

/**
 * Represents a generic character in the game, providing basic movement, collision, and animation functionality.
 */
public class Character {
    protected Vector2 position;
    protected Rectangle boundingBox;
    protected Vector2 boundsOffset;
    protected TextureRegion texture;
    protected float speed = 100f;
    protected Sprite sprite;
    protected int lives;
    protected float damageCooldown = 0f;
    protected Vector2 knockbackVelocity = new Vector2(0, 0);
    protected Direction direction = Direction.DOWN;
    protected float animationTimer = 0f;
    protected boolean isMoving = false;
    protected TextureRegion frame;

    protected Animation<TextureRegion> walkUp;
    protected Animation<TextureRegion> walkDown;
    protected Animation<TextureRegion> walkLeft;
    protected Animation<TextureRegion> walkRight;

    /**
     * Constructs a new Character.
     *
     * @param startX  The starting x-coordinate.
     * @param startY  The starting y-coordinate.
     * @param texture The initial texture region.
     */
    public Character(float startX, float startY, TextureRegion texture) {
        this.position = new Vector2(startX, startY);
        this.texture = texture;
        this.boundsOffset = new Vector2(2, 2);
        this.boundingBox = new Rectangle(startX + boundsOffset.x, startY + boundsOffset.y, 12, 12);
        this.sprite = new Sprite(texture);
        this.sprite.setPosition(startX, startY);
        this.sprite.setOrigin(sprite.getWidth() / 2, sprite.getHeight() / 2);
    }

    /**
     * Updates the character's state, including position and knockback.
     *
     * @param delta The time elapsed since the last frame.
     * @param map   The maze map for collision detection.
     */
    public void update(float delta, MazeMap map) {
        if (damageCooldown > 0f) damageCooldown -= delta;

        if (knockbackVelocity.len() > 0.1f) {
            float nextX = position.x + (knockbackVelocity.x * delta);
            if (!isColliding(nextX, position.y, map)) {
                position.x = nextX;
            } else {
                knockbackVelocity.x = 0;
            }

            float nextY = position.y + (knockbackVelocity.y * delta);
            if (!isColliding(position.x, nextY, map)) {
                position.y = nextY;
            } else {
                knockbackVelocity.y = 0;
            }

            knockbackVelocity.scl(0.85f);
        }
        boundingBox.setPosition(position.x + boundsOffset.x, position.y + boundsOffset.y);
        sprite.setPosition(position.x, position.y);
    }

    /**
     * Applies damage to the character and calculates knockback.
     *
     * @param amount The amount of damage to apply.
     * @param trapX  The x-coordinate of the damage source.
     * @param trapY  The y-coordinate of the damage source.
     */
    public void damage(int amount, float trapX, float trapY) {
        if (damageCooldown <= 0) {
            lives -= amount;
            damageCooldown = 1.0f;

            if (trapX != -1) {
                float dirX = position.x - trapX;
                float dirY = position.y - trapY;

                float length = (float) Math.sqrt(dirX * dirX + dirY * dirY);
                if (length != 0) {
                    knockbackVelocity.set((dirX / length) * 200f, (dirY / length) * 200f);
                }
            }
        }
    }

    /**
     * Checks if the character is colliding with solid tiles.
     *
     * @param x   The x-coordinate to check.
     * @param y   The y-coordinate to check.
     * @param map The maze map.
     * @return True if colliding, false otherwise.
     */
   protected boolean isColliding(float x, float y, MazeMap map) {
        float offX = boundsOffset.x;
        float offY = boundsOffset.y;
        float w = boundingBox.width;
        float h = boundingBox.height;
        
        int x1 = (int) ((x + offX) / 16);
        int x2 = (int) ((x + offX + w) / 16);
        int y1 = (int) ((y + offY) / 16);
        int y2 = (int) ((y + offY + h) / 16);

        return isSolid(map.getType(x1, y1)) ||
               isSolid(map.getType(x2, y1)) ||
               isSolid(map.getType(x1, y2)) ||
               isSolid(map.getType(x2, y2));
    }

    /**
     * Determines if a specific tile type is solid.
     *
     * @param tileType The tile type.
     * @return True if solid, false otherwise.
     */
    protected boolean isSolid(int tileType) {
        return tileType == MazeMap.WALL || tileType == MazeMap.ENTRY || tileType == MazeMap.EXIT;
    }

    /**
     * Updates the character's animation based on movement direction.
     *
     * @param delta The time elapsed.
     */
    protected void updateAnimation(float delta) {
        if(isMoving)
            animationTimer += delta;
        else
            animationTimer = 0f;

        if (walkUp != null && walkDown != null && walkLeft != null && walkRight != null) {
             frame = switch (direction){
                case UP -> walkUp.getKeyFrame(animationTimer,  true);
                case DOWN -> walkDown.getKeyFrame(animationTimer,  true);
                case LEFT -> walkLeft.getKeyFrame(animationTimer,  true);
                case RIGHT -> walkRight.getKeyFrame(animationTimer,  true);
            };
            sprite.setRegion(frame);
        }
    }

    /**
     * Checks if the character is dead.
     *
     * @return True if lives are less than or equal to zero.
     */
    public boolean isDead(){
        return lives <= 0;
    }

    public float getX() { return position.x; }
    public float getY() { return position.y; }
    public Rectangle getBoundingBox() { return boundingBox; }
    public TextureRegion getTexture() { return texture; }
    public Sprite getSprite(){
        return this.sprite;
    };
    public int getLives() { return lives; }
    public void setSpeed(float speed) { this.speed = speed; }
}