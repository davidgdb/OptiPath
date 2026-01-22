package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;

public class Enemy extends Character {
    private float moveTimer = 0f;
    private int direction = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;
    public EnemyState state;
    public Sprite sprite;
    public Rectangle boundingBox;

    public Enemy(float x, float y, TextureRegion texture) {
        super(x, y, texture);
        this.lives = 2;
        this.speed = 50f; // slower than player
        this.random = new Random();
        this.state = EnemyState.PATROL;
        this.sprite = new Sprite(texture);
        this.sprite.setPosition(x, y);
        boundingBox = new Rectangle(x, y, sprite.getWidth(), sprite.getHeight());
    }

    public void update(float delta, MazeMap map, Player player) {
        if(playerInRange(player, 48f))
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

        sprite.setPosition(position.x, position.y);
        boundingBox.setPosition(sprite.getX(), sprite.getY());
        super.update(delta, map);
    }

    private void moveRandom(float delta, MazeMap map) {
        moveTimer -= delta;

        // change direction every 3s
        if (moveTimer <= 0) {
            moveTimer = 3f;
            direction = random.nextInt(4) + 1;
        }

        float newX = position.x;
        float newY = position.y;
        float moveAmount = speed * delta;

        if (direction == 1) newY += moveAmount;
        if (direction == 2) newY -= moveAmount;
        if (direction == 3) newX -= moveAmount;
        if (direction == 4) newX += moveAmount;

        if(!isWall(newX, newY, map)){
            position.x = newX;
            position.y = newY;
        }
        else
            direction = random.nextInt(5);
    }

    public void patrol(float delta, MazeMap map) {
        moveRandom(delta, map);
    }

    public void chase(float delta, MazeMap map, Player player) {
        Vector2 direction = player.getPosition().cpy().sub(position).nor();

        float moveX = direction.x * speed * delta;
        float moveY = direction.y * speed * delta;

        if(!isWall(position.x + moveX, position.y, map))
            position.x += moveX;

        if(!isWall(position.x, position.y + moveY, map))
            position.y += moveY;
    }

    private boolean playerInRange(Player player, float radius) {
        float dx = player.getX() - position.x;
        float dy = player.getY() - position.y;
        return dx * dx + dy * dy <= radius * radius;
    }

    private boolean isWall(float x, float y, MazeMap map) {
        float width = boundingBox.getWidth();
        float height = boundingBox.getHeight();

        int tileX1 = (int) (x / 16);
        int tileY1 = (int) (y / 16);

        int tileX2 = (int) ((x + width - 1) / 16);
        int tileY2 = (int) ((y + height - 1) / 16);

        return map.getType(tileX1, tileY1) == MazeMap.WALL ||
                map.getType(tileX2, tileY2) == MazeMap.WALL ||
                map.getType(tileX1, tileY2) == MazeMap.WALL ||
                map.getType(tileX2, tileY1) == MazeMap.WALL;
    }
}