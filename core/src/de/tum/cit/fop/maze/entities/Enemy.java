package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;
import de.tum.cit.fop.maze.Direction;
import de.tum.cit.fop.maze.EnemyState;
import de.tum.cit.fop.maze.MazeMap;

import java.util.Random;

public class Enemy extends Character {
    private float moveTimer = 0f;
    private int direction = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;
    public EnemyState state;
    public Sprite sprite;
    public Rectangle boundingBox;
    protected Direction currentDirection;
    protected Texture mobsSprite;
    protected TextureRegion[][] split;

    public Enemy(float x, float y, TextureRegion texture, Texture mobsSheet) {
        super(x, y, texture);
        this.lives = 2;
        this.speed = 50f; // slower than player
        this.random = new Random();
        this.state = EnemyState.PATROL;
        this.sprite = new Sprite(texture);
        this.sprite.setPosition(x, y);
        boundingBox = new Rectangle(x, y, sprite.getWidth(), sprite.getHeight());
        this.animationTimer = 0f;
        this.isMoving = false;
        this.currentDirection = Direction.DOWN;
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

        if(isMoving)
            animationTimer += delta;
        else
            animationTimer = 0f;

        frame = switch (currentDirection){
            case UP -> walkUp.getKeyFrame(animationTimer,  true);
            case DOWN -> walkDown.getKeyFrame(animationTimer,  true);
            case LEFT -> walkLeft.getKeyFrame(animationTimer,  true);
            case RIGHT -> walkRight.getKeyFrame(animationTimer,  true);
        };

        sprite.setRegion(frame);

        sprite.setPosition(position.x, position.y);
        boundingBox.setPosition(sprite.getX(), sprite.getY());
        super.update(delta, map);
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

        switch(direction){
            case 1: newY += moveAmount; currentDirection = Direction.UP; isMoving = true;  break;
            case 2: newY -= moveAmount; currentDirection = Direction.DOWN; isMoving = true; break;
            case 3: newX -= moveAmount; currentDirection = Direction.LEFT; isMoving = true; break;
            case 4: newX += moveAmount; currentDirection = Direction.RIGHT; isMoving = true; break;
        }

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

        boolean canMoveX = !isWall(position.x + moveX, position.y, map);
        boolean canMoveY = !isWall(position.x, position.y + moveY, map);

        if(Math.abs(moveX) > Math.abs(moveY)){
            if(moveX > 0)
                currentDirection = Direction.RIGHT;
            else if(moveX < 0)
                currentDirection = Direction.LEFT;
        }
        else{
            if(moveY > 0)
                currentDirection = Direction.UP;
            else if(moveY < 0)
                currentDirection = Direction.DOWN;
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
