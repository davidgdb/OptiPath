package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Enemy extends Character {
    private float moveTimer = 0f;
    private int direction = 0; // 0=stop, 1=up, 2=down, 3=left, 4=right
    private Random random;
    public EnemyState state;
    public Sprite sprite;
    public Rectangle boundingBox;
    protected Direction currentDirection;
    protected Texture mobsSprite = new Texture(Gdx.files.internal("mobs.png"));
    protected TextureRegion[][] split = TextureRegion.split(mobsSprite, 16, 16);
    private List<PathNode> path =  new ArrayList<>();
    private int pathIndex = 0;
    private float pathTimer = 0f;

    public Enemy(float x, float y, TextureRegion texture) {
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
        pathTimer -= delta;

        int enemyTileX = (int)(position.x / 16);
        int enemyTileY = (int)(position.y / 16);
        int playerTileX = (int)(player.getX() / 16);
        int playerTileY = (int)(player.getY() / 16);

        if(pathTimer <= 0f || path.isEmpty()) {
            pathTimer = 2f;
            path = AStarPathfinder.findPath(map, enemyTileX, enemyTileY, playerTileX, playerTileY);
            pathIndex = 0;
        }

        if(path.size() < 2 || pathIndex >= path.size() - 1) return;

        PathNode next = path.get(pathIndex + 1);

        float nextX = next.x * 16 + 8;
        float nextY = next.y * 16 + 8;

        Vector2 dir = new Vector2(nextX - position.x, nextY - position.y);

        if(dir.len() < 1.5f){
            pathIndex++;
            return;
        }

        dir.nor();
        position.x += dir.x * speed * delta;
        position.y += dir.y * speed * delta;
        isMoving = true;

        if(Math.abs(dir.x) > Math.abs(dir.y))
            currentDirection = dir.x > 0 ? Direction.RIGHT : Direction.LEFT;
        else
            currentDirection = dir.y > 0 ? Direction.UP : Direction.DOWN;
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