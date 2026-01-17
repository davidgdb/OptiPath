package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;

public class Enemy extends Character {
    private float moveTimer = 0f;
    private int direction = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;
    private EnemyState state;

    public Enemy(float x, float y, TextureRegion texture) {
        super(x, y, texture);
        this.speed = 50f; // slower than player
        this.random = new Random();
        this.state = EnemyState.PATROL;
    }

    public void update(float delta, MazeMap map, Player player) {
        if(playerInRange(player, 64f))
            state = EnemyState.CHASE;
        else
            state = EnemyState.PATROL;

        switch (state) {
            case PATROL:
                patrol(delta, map);
                break;
            case CHASE:
                chase(delta, map, player);
                break;
        }

        super.update(delta);
    }

    private void moveRandom(float delta, MazeMap map) {
        moveTimer -= delta;

        // change direction every 3s
        if (moveTimer <= 0) {
            moveTimer = 3f;
            direction = random.nextInt(5);
        }

        float newX = position.x;
        float newY = position.y;
        float moveAmount = speed * delta;

        if (direction == 1) newY += moveAmount;
        if (direction == 2) newY -= moveAmount;
        if (direction == 3) newX -= moveAmount;
        if (direction == 4) newX += moveAmount;

        // stop if hitting wall, bounce direction
        if (!isWall(newX, newY, map)) {
            position.x = newX;
            position.y = newY;
        } else {
            direction = random.nextInt(5);
        }
    }

    private void patrol(float delta, MazeMap map) {
        moveRandom(delta, map);
    }

    private void chase(float delta, MazeMap map, Player player) {
        Vector2 direction = player.getPosition().cpy().sub(position).nor();

        float newX = position.x + direction.x * speed * delta;
        float newY = position.y + direction.y * speed * delta;

        if(!isWall(newX, newY, map)) {
            position.x = newX;
            position.y = newY;
        }
        else
            patrol(delta, map);
    }

    private boolean playerInRange(Player player, float radius) {
        float dx = player.getX() - position.x;
        float dy = player.getY() - position.y;
        return dx * dx + dy * dy <= radius * radius;
    }

    private boolean isWall(float x, float y, MazeMap map) {
        int tileX = (int) Math.floor((x + 8) / 16);
        int tileY = (int) Math.floor((y + 8) / 16);
        return map.getType(tileX, tileY) == MazeMap.WALL;
    }
}