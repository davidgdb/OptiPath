package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.utils.Direction;
import de.tum.cit.fop.maze.utils.EnemyState;
import de.tum.cit.fop.maze.MazeMap;

/**
 * Represents a suicidal enemy that explodes upon reaching the player.
 */
public class SuiciderEnemy extends Enemy {
    private boolean exploded = false;
    private float explosionRadius = 16f;
    private float fuseTimer = 0.4f;
    private boolean fuseLit = false;

    /**
     * Constructs a new SuiciderEnemy.
     *
     * @param x         The starting x-coordinate.
     * @param y         The starting y-coordinate.
     * @param texture   The texture region for the enemy.
     * @param mobsSheet The texture sheet for animations.
     */
    public SuiciderEnemy(float x, float y, TextureRegion texture, Texture mobsSheet) {
        super(x, y, texture, mobsSheet);
        this.state = EnemyState.CHASE;
        this.speed = 20f;
        this.lives = 3;
        this.isMoving = false;
        this.direction = Direction.DOWN;
        this.pathTimer = 0.3f;

        loadAnimations();
    }

    /**
     * Updates the enemy's state, handling movement and explosion logic.
     *
     * @param delta  The time elapsed.
     * @param map    The maze map.
     * @param player The player target.
     */
    @Override
    public void update(float delta, MazeMap map, Player player) {
        if (exploded) return;

        super.update(delta, map, player);

        if (!fuseLit) {
            float dx = (player.getX() + 8) - (this.getX() + 8);
            float dy = (player.getY() + 8) - (this.getY() + 8);
            if (dx*dx + dy*dy <= explosionRadius * explosionRadius)
                fuseLit = true;
        } else {
            fuseTimer -= delta;

            float colorPulse = (float) Math.abs(Math.sin(fuseTimer * 20));
            sprite.setColor(1, 1 - colorPulse, 1 - colorPulse, 1);

            float scale = 1.0f + (0.5f - fuseTimer) * 3.0f;
            sprite.setScale(scale);

            sprite.setX(this.getX() + (float)(Math.random() - 0.5f) * 4);
            sprite.setY(this.getY() + (float)(Math.random() - 0.5f) * 4);

            if (fuseTimer <= 0) {
                exploded = true;
                player.damage(2, -1, -1);
                player.playSoundEffect("explosion-sound.mp3", 1f);
            }
        }
    }

    /**
     * Loads the specific animations for the suicider enemy.
     */
    public void loadAnimations(){
        TextureRegion[] walkDownFrames = new TextureRegion[3];
        TextureRegion[] walkUpFrames = new TextureRegion[3];
        TextureRegion[] walkLeftFrames = new TextureRegion[3];
        TextureRegion[] walkRightFrames = new TextureRegion[3];

        for(int j = 9; j < 12; j++) {
            int i = j - 9;

            walkDownFrames[i] = split[0][j];
            walkLeftFrames[i] = split[1][j];
            walkRightFrames[i] = split[2][j];
            walkUpFrames[i] = split[3][j];
        }

        walkDown = new Animation<>(0.15f, walkDownFrames);
        walkUp = new Animation<>(0.15f, walkUpFrames);
        walkLeft = new Animation<>(0.15f, walkLeftFrames);
        walkRight = new Animation<>(0.15f, walkRightFrames);
    }

    /**
     * Checks if the enemy has exploded.
     *
     * @return True if exploded, false otherwise.
     */
    public boolean isExploded() {
        return exploded;
    }
}
