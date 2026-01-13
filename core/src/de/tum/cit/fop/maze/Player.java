package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Player extends Character {

    public Player(float startX, float startY, TextureRegion texture) {
        super(startX, startY, texture);
        this.speed = 120f; // Player moves slightly faster
    }

    /**
     * Updates position based on Input and Wall Collision.
     */
    public void update(float delta, MazeMap map) {
        float moveAmount = speed * delta;

        if (Gdx.input.isKeyPressed(Input.Keys.SHIFT_LEFT)) {
            moveAmount *= 1.8f;
        }

        float newX = position.x;
        float newY = position.y;

        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) newX -= moveAmount;
        if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) newX += moveAmount;

        if (!checkCollision(newX, position.y, map)) {
            position.x = newX;
        }

        if (Gdx.input.isKeyPressed(Input.Keys.DOWN)) newY -= moveAmount;
        if (Gdx.input.isKeyPressed(Input.Keys.UP)) newY += moveAmount;

        if (!checkCollision(position.x, newY, map)) {
            position.y = newY;
        }

        super.update(delta);
    }

    private boolean checkCollision(float x, float y, MazeMap map) {
        float hitX = x + 2;
        float hitY = y + 2;
        float size = 12;

        if (isWall(hitX, hitY, map)) return true;
        if (isWall(hitX + size, hitY, map)) return true;
        if (isWall(hitX, hitY + size, map)) return true;
        if (isWall(hitX + size, hitY + size, map)) return true;

        return false;
    }

    private boolean isWall(float pixelX, float pixelY, MazeMap map) {
        // pixel coordinate to map grid index
        int tileX = (int) (pixelX / 16);
        int tileY = (int) (pixelY / 16);

        return map.getType(tileX, tileY) == MazeMap.WALL;
    }
}