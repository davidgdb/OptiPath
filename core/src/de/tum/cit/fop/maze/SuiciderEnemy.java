package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class SuiciderEnemy extends Enemy {
    private boolean exploded = false;
    private float explosionRadius = 16f;
    private float fuseTimer = 0.4f;
    private boolean fuseLit = false;

    public SuiciderEnemy(float x, float y, TextureRegion texture) {
        super(x, y, texture);
        this.state = EnemyState.CHASE;
        this.speed = 25f;
        this.lives = 3;
        this.isMoving = false;
        this.currentDirection = Direction.DOWN;

        loadAnimations();
    }

    @Override
    public void update(float delta, MazeMap map, Player player) {
        if (exploded) return;// Stop if already done

        super.update(delta, map, player);

        if (!fuseLit) {
            // Normal chase behavior while searching for player
            chase(delta, map, player);

            sprite.setPosition(position.x, position.y);

            float dx = (player.getX() + 8) - (this.getX() + 8);
            float dy = (player.getY() + 8) - (this.getY() + 8);

            // Check if player is within blast range
            if (dx*dx + dy*dy <= explosionRadius * explosionRadius) {
                fuseLit = true; // Start the countdown
                player.damage(2, -1, -1);// Deal damage immediately
                player.playSoundEffect("explosion-sound.mp3"); // Play sound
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
