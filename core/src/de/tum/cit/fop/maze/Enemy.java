package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.TextureRegion;
import java.util.Random;

public class Enemy extends Character {
    private float moveTimer = 0f;
    private int direction = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;

    public Enemy(float x, float y, TextureRegion texture) {
        super(x, y, texture);
        this.speed = 50f; // slower than player
        this.random = new Random();
    }

    public void update(float delta, MazeMap map) {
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

        super.update(delta);
    }

    private boolean isWall(float x, float y, MazeMap map) {
        int tileX = (int) Math.floor((x + 8) / 16);
        int tileY = (int) Math.floor((y + 8) / 16);
        return map.getType(tileX, tileY) == MazeMap.WALL;
    }
}