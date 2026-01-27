package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import de.tum.cit.fop.maze.utils.Direction;
import de.tum.cit.fop.maze.utils.EnemyState;
import de.tum.cit.fop.maze.MazeMap;

public class SuiciderEnemy extends Enemy {
    private boolean exploded = false;
    private float explosionRadius = 16f;
    private float fuseTimer = 0.4f;
    private boolean fuseLit = false;

    public SuiciderEnemy(float x, float y, TextureRegion texture, Texture mobsSheet) {
        super(x, y, texture, mobsSheet);
        this.state = EnemyState.CHASE;
        this.speed = 10f;
        this.lives = 3;
        this.isMoving = false;
        this.direction = Direction.DOWN;

        loadAnimations();
    }

    @Override
    public void update(float delta, MazeMap map, Player player) {
        if (exploded) return;// Stop if already done

        // We call super.update() to handle basic movement/animation if needed,
        // but Suicider has custom chase logic below.
        // However, super.update() calls chase() which modifies position.
        // The original code called super.update() first, then did its own movement logic which OVERWROTE position if fuse not lit.
        // To preserve behavior, we should let super update animation but maybe override chase?
        // Actually, the original code called super.update() then did its own movement logic.
        // Let's stick to the original flow: call super, then do custom logic.
        
        // NOTE: super.update() in Enemy calls chase() if state is CHASE.
        // Suicider sets state to CHASE in constructor.
        // So super.update() will move the enemy.
        // The original SuiciderEnemy.java had:
        // super.update(delta, map, player);
        // ... then custom movement logic that updated position.x/y again.
        // This means it moved TWICE per frame or overwrote it.
        // Given the "Constraints: Preserve Behavior", I will keep the structure but use the new isColliding.

        super.update(delta, map, player);

        float oldX = position.x;
        float oldY = position.y;

        if (!fuseLit) {
            // Axis-Separate Movement for sliding along walls
            float targetX = player.getX();
            float targetY = player.getY();
            float moveAmount = speed * delta;

            // X-Axis Movement
            float nextX = position.x;
            if (Math.abs(targetX - position.x) > 1f) {
                if (targetX > position.x) nextX += moveAmount;
                else nextX -= moveAmount;
            }
            
            if (!isColliding(nextX, position.y, map)) {
                position.x = nextX;
            }

            // Y-Axis Movement
            float nextY = position.y;
            if (Math.abs(targetY - position.y) > 1f) {
                if (targetY > position.y) nextY += moveAmount;
                else nextY -= moveAmount;
            }

            if (!isColliding(position.x, nextY, map)) {
                position.y = nextY;
            }

            sprite.setPosition(position.x, position.y);

            // Update Direction and Movement State for Animation
            float movedX = position.x - oldX;
            float movedY = position.y - oldY;

            if (Math.abs(movedX) > Math.abs(movedY)) {
                direction = movedX > 0 ? Direction.RIGHT : Direction.LEFT;
            } else if (Math.abs(movedY) > 0) {
                direction = movedY > 0 ? Direction.UP : Direction.DOWN;
            }
            isMoving = (Math.abs(movedX) > 0.01f || Math.abs(movedY) > 0.01f);

            float dx = (player.getX() + 8) - (this.getX() + 8);
            float dy = (player.getY() + 8) - (this.getY() + 8);

            // Check if player is within blast range
            if (dx*dx + dy*dy <= explosionRadius * explosionRadius) {
                fuseLit = true; // Start the countdown
            }
        } else {
            // The "Explosion Animation" phase
            fuseTimer -= delta;

            // 1. Flash effect: makes the enemy flicker red and white
            float colorPulse = (float) Math.abs(Math.sin(fuseTimer * 20));
            sprite.setColor(1, 1 - colorPulse, 1 - colorPulse, 1);

            // 2. Expansion effect: enemy grows to 2.5x size before vanishing
            float scale = 1.0f + (0.5f - fuseTimer) * 3.0f;
            sprite.setScale(scale);

            // 3. Shake effect: adds vibration for impact
            sprite.setX(this.getX() + (float)(Math.random() - 0.5f) * 4);
            sprite.setY(this.getY() + (float)(Math.random() - 0.5f) * 4);

            if (fuseTimer <= 0) {
                exploded = true; // Signal GameScreen to remove the enemy

                // Check distance again to deal damage (gives player chance to escape)
                float dx = (player.getX() + 8) - (this.getX() + 8);
                float dy = (player.getY() + 8) - (this.getY() + 8);
                if (dx*dx + dy*dy <= explosionRadius * explosionRadius) {
                    player.damage(2, -1, -1);
                }
                player.playSoundEffect("explosion-sound.mp3");
            }
        }
    }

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

    public boolean isExploded() {
        return exploded;
    }
}
