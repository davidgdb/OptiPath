package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.utils.Direction;
import de.tum.cit.fop.maze.utils.EnemyState;
import de.tum.cit.fop.maze.MazeMap;

import java.util.Random;

public class Enemy extends Character {
    private float moveTimer = 0f;
    private int moveDirection = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;
    public EnemyState state;
    protected Texture mobsSprite;
    protected TextureRegion[][] split;

    public Enemy(float x, float y, TextureRegion texture, Texture mobsSheet) {
        super(x, y, texture);
        this.lives = 2;
        this.speed = 50f; // slower than player
        this.random = new Random();
        this.state = EnemyState.PATROL;
        this.sprite.setPosition(x, y);
        
        // Adjust bounding box to match sprite size minus 1 pixel, to preserve original collision behavior
        // Original code used x + width - 1 for collision checks.
        this.boundsOffset.set(0, 0);
        this.boundingBox.set(x, y, sprite.getWidth() - 1, sprite.getHeight() - 1);
        
        this.animationTimer = 0f;
        this.isMoving = false;
        this.direction = Direction.DOWN;
        this.mobsSprite = mobsSheet;
        this.split = TextureRegion.split(mobsSprite, 16, 16);

        loadAnimations();
    }

    public void update(float delta, MazeMap map, Player player) {
        isMoving = false;

        if(playerInRange(player, 48f))
            state = EnemyState.CHASE;
        else
            state = EnemyState.PATROL;

        if(this instanceof SuiciderEnemy)
            state = EnemyState.CHASE;

        switch (state) {
            case PATROL:
                patrol(delta, map);
                break;
            case CHASE:
                chase(delta, map, player);
                break;
        }

        updateAnimation(delta);

        // Bounding box and sprite update is handled in super.update()
        super.update(delta, map);
    }

    private void moveRandom(float delta, MazeMap map) {
        moveTimer -= delta;

        // change direction every 3s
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

    public void patrol(float delta, MazeMap map) {
        moveRandom(delta, map);
    }

    public void chase(float delta, MazeMap map, Player player) {
        Vector2 directionVec = player.getPosition().cpy().sub(position).nor();

        float moveX = directionVec.x * speed * delta;
        float moveY = directionVec.y * speed * delta;

        boolean canMoveX = !isColliding(position.x + moveX, position.y, map);
        boolean canMoveY = !isColliding(position.x, position.y + moveY, map);

        if(Math.abs(moveX) > Math.abs(moveY)){
            if(moveX > 0)
                direction = Direction.RIGHT;
            else if(moveX < 0)
                direction = Direction.LEFT;
        }
        else{
            if(moveY > 0)
                direction = Direction.UP;
            else if(moveY < 0)
                direction = Direction.DOWN;
        }

        if(canMoveX && canMoveY){
            position.x += moveX;
            position.y += moveY;
            isMoving = true;
        }
        else if(canMoveX) {
            position.x += moveX;
            isMoving = true;
        }
        else if(canMoveY) {
            position.y += moveY;
            isMoving = true;
        }
    }

    private boolean playerInRange(Player player, float radius) {
        float dx = player.getX() - position.x;
        float dy = player.getY() - position.y;
        return dx * dx + dy * dy <= radius * radius;
    }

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
