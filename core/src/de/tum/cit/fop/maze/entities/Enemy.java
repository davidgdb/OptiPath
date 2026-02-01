package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.AStarPathfinder;
import de.tum.cit.fop.maze.PathNode;
import de.tum.cit.fop.maze.utils.Direction;
import de.tum.cit.fop.maze.utils.EnemyState;
import de.tum.cit.fop.maze.MazeMap;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Represents an enemy character in the game.
 * Handles AI movement, pathfinding, and state management.
 */
public class Enemy extends Character {
    private float moveTimer = 0f;
    private int moveDirection = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;
    public EnemyState state;
    protected Texture mobsSprite;
    protected TextureRegion[][] split;
    private List<PathNode> path =  new ArrayList<>();
    private int pathIndex = 0;
    protected float pathTimer = 0f;

    /**
     * Constructs a new Enemy.
     *
     * @param x         The starting x-coordinate.
     * @param y         The starting y-coordinate.
     * @param texture   The texture region for the enemy.
     * @param mobsSheet The texture sheet for animations.
     */
    public Enemy(float x, float y, TextureRegion texture, Texture mobsSheet) {
        super(x, y, texture);
        this.lives = 2;
        this.speed = 35f;
        this.random = new Random();
        this.state = EnemyState.PATROL;
        this.sprite.setPosition(x, y);

        this.boundsOffset.set(0, 0);
        this.boundingBox.set(x, y, sprite.getWidth() - 1, sprite.getHeight() - 1);

        this.animationTimer = 0f;
        this.isMoving = false;
        this.direction = Direction.DOWN;
        this.mobsSprite = mobsSheet;
        this.split = TextureRegion.split(mobsSprite, 16, 16);

        loadAnimations();
    }

    /**
     * Updates the enemy's state and position.
     *
     * @param delta  The time elapsed since the last frame.
     * @param map    The maze map for collision detection.
     * @param player The player character for targeting.
     */
    public void update(float delta, MazeMap map, Player player) {
        isMoving = false;

        if(this instanceof SuiciderEnemy) {
            state = EnemyState.CHASE;
        } else {
            float dist = getDistanceToPlayer(player);
            if (state == EnemyState.PATROL) {
                if (dist < 50f) state = EnemyState.CHASE;
            } else if (state == EnemyState.CHASE) {
                if (dist > 70f) state = EnemyState.PATROL;
            }
        }

        switch (state) {
            case PATROL:
                patrol(delta, map);
                break;
            case CHASE:
                chase(delta, map, player);
                break;
        }

        updateAnimation(delta);

        super.update(delta, map);
    }

    /**
     * Moves the enemy randomly for patrolling.
     *
     * @param delta The time elapsed.
     * @param map   The maze map.
     */
    private void moveRandom(float delta, MazeMap map) {
        moveTimer -= delta;

        if (moveTimer <= 0) {
            moveTimer = 3f;
            moveDirection = random.nextInt(5);
        }

        float newX = position.x;
        float newY = position.y;
        float moveAmount = speed * delta;

        switch(moveDirection){
            case 1: newY += moveAmount; direction = Direction.UP; isMoving = true;  break;
            case 2: newY -= moveAmount; direction = Direction.DOWN; isMoving = true; break;
            case 3: newX -= moveAmount; direction = Direction.LEFT; isMoving = true; break;
            case 4: newX += moveAmount; direction = Direction.RIGHT; isMoving = true; break;
        }

        if(!isColliding(newX, newY, map)){
            position.x = newX;
            position.y = newY;
        }
        else
            moveDirection = random.nextInt(5);
    }

    /**
     * Executes the patrol behavior.
     *
     * @param delta The time elapsed.
     * @param map   The maze map.
     */
    public void patrol(float delta, MazeMap map) {
        moveRandom(delta, map);
    }

    /**
     * Executes the chase behavior using A* pathfinding.
     *
     * @param delta  The time elapsed.
     * @param map    The maze map.
     * @param player The target player.
     */
    public void chase(float delta, MazeMap map, Player player) {
        pathTimer -= delta;

        int enemyTileX = (int)(position.x / 16);
        int enemyTileY = (int)(position.y / 16);
        int playerTileX = (int)(player.getX() / 16);
        int playerTileY = (int)(player.getY() / 16);

        if(pathTimer <= 0f || path.isEmpty()) {
            pathTimer = 0.4f;
            path.clear();
            AStarPathfinder.findPath(map, enemyTileX, enemyTileY, playerTileX, playerTileY, path);
            pathIndex = 0;
        }

        if(path.size() < 2 || pathIndex >= path.size() - 1) return;

        PathNode next = path.get(pathIndex + 1);

        float nextX = next.x * 16;
        float nextY = next.y * 16;

        Vector2 dir = new Vector2(nextX - position.x, nextY - position.y);

        if(dir.len() < 2f){
            pathIndex++;
            return;
        }

        dir.nor();
        position.x += dir.x * speed * delta;
        position.y += dir.y * speed * delta;
        isMoving = true;

        if(Math.abs(dir.x) > Math.abs(dir.y))
            direction = dir.x > 0 ? Direction.RIGHT : Direction.LEFT;
        else
            direction = dir.y > 0 ? Direction.UP : Direction.DOWN;
    }

    /**
     * Calculates the distance to the player.
     *
     * @param player The player.
     * @return The distance.
     */
    private float getDistanceToPlayer(Player player) {
        float dx = player.getX() - position.x;
        float dy = player.getY() - position.y;
        return (float) Math.sqrt(dx * dx + dy * dy);
    }

    /**
     * Checks if the player is within a certain radius.
     *
     * @param player The player.
     * @param radius The radius.
     * @return True if within range.
     */
    private boolean playerInRange(Player player, float radius) {
        return getDistanceToPlayer(player) <= radius;
    }

    /**
     * Loads the enemy animations.
     */
    protected void loadAnimations(){
        TextureRegion[] walkDownFrames = new TextureRegion[3];
        TextureRegion[] walkUpFrames = new TextureRegion[3];
        TextureRegion[] walkLeftFrames = new TextureRegion[3];
        TextureRegion[] walkRightFrames = new TextureRegion[3];

        for(int i = 0; i < 3; i++) {
            walkDownFrames[i] = split[0][i];
            walkLeftFrames[i] = split[1][i];
            walkRightFrames[i] = split[2][i];
            walkUpFrames[i] = split[3][i];
        }

        walkDown = new Animation<>(0.15f, walkDownFrames);
        walkUp = new Animation<>(0.15f, walkUpFrames);
        walkLeft = new Animation<>(0.15f, walkLeftFrames);
        walkRight = new Animation<>(0.15f, walkRightFrames);
    }
}
