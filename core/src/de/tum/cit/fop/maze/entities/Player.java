package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.assets.AssetManager;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;
import de.tum.cit.fop.maze.*;
import de.tum.cit.fop.maze.data.GameState;
import de.tum.cit.fop.maze.managers.BulletManager;
import de.tum.cit.fop.maze.managers.InputManager;
import de.tum.cit.fop.maze.utils.Direction;
import de.tum.cit.fop.maze.utils.GameAction;

public class Player extends Character {
    private boolean hasKey = false;
    public boolean hasWeapon = false;
    private float spikeTimer = 0f;
    public boolean spikesActive = true;
    private float stuckTimer = 0f;
    private boolean stuckCooldown = false;
    private float stuckCoolDownTimer = 0f;
    private float stuckTimeRemaining;
    private boolean stuckActive = false;
    private final InputManager inputManager;
    private final AssetManager assetManager;
    private float trapCycleTimer = 0f;
    private final float CYCLE_MAX = 5.0f; // The total length of one full loop
    public float trapHeight = 0f;
    public boolean trapsLethal = false;
    private boolean initialWarningDone = false;
    private float speedBoostTimer = 0f;
    private final float MAX_BOOST_TIME = 5.0f;
    private float shieldTimer = 0f;
    private final float MAX_SHIELD_TIME = 5.0f;
    public boolean collectedHeart = false;
    private Texture characterSheet;
    private int defenseLevel = 0;

    private boolean godMode = false;
    private boolean noclip = false;
    private float baseSpeed;
    private boolean leftStart = false;
    private Vector2 startPos;

    public Player(float startX, float startY, TextureRegion texture, InputManager inputManager, GameState state, AssetManager assetManager, Texture characterSheet) {
        super(startX, startY, texture);
        this.startPos = new Vector2(startX, startY);
        this.lives = 3 + state.getHealthLevel();
        this.speed = 80f + (state.getSpeedLevel() * 15f);
        this.baseSpeed = 80f + (state.getSpeedLevel() * 15f);
        this.defenseLevel = state.getDefenseLevel();
        this.inputManager = inputManager;
        this.assetManager = assetManager;
        this.animationTimer = 0f;
        this.isMoving = false;
        this.characterSheet = characterSheet;

        loadAnimations();
    }

    public void update(float delta, MazeMap map) {
        isMoving = false;
        trapCycleTimer += delta;

        if (!leftStart)
            if (position.dst(startPos) > 16f)
                leftStart = true;

        if (!initialWarningDone) {
            // --- ONE-TIME INITIAL WARNING WITH SMOOTH FALLS ---
            if (trapCycleTimer < 0.3f) {          // 1st Rise (0.3s)
                trapHeight = trapCycleTimer / 0.3f;
            } else if (trapCycleTimer < 0.6f) {   // 1st Fall (0.3s)
                trapHeight = Math.max(0f, 1.0f - ((trapCycleTimer - 0.3f) / 0.3f));
            } else if (trapCycleTimer < 0.9f) {   // 2nd Rise (0.3s)
                trapHeight = (trapCycleTimer - 0.6f) / 0.3f;
            } else if (trapCycleTimer < 1.2f) {   // 2nd Fall (0.3s)
                trapHeight = Math.max(0f, 1.0f - ((trapCycleTimer - 0.9f) / 0.3f));
            } else {
                initialWarningDone = true;
                trapCycleTimer = 2.0f; // Jump straight to the lethal start time
            }
            trapsLethal = false;
        } else {
            // --- REPEATING LETHAL CYCLE WITH SMOOTH FALL ---
            if (trapCycleTimer >= CYCLE_MAX) trapCycleTimer = 2.0f;

            if (trapCycleTimer < 4.0f) {   // THE MAIN LETHAL POP
                float riseProgress = trapCycleTimer - 2.0f;
                // Rises in 0.2s, then stays at 1.0 until 4.0s
                trapHeight = Math.min(1.0f, riseProgress / 0.2f);
                trapsLethal = true;
            } else {                      // SMOOTH DESCENT
                // Starts falling at 4.0s, finishes by 4.2s
                float fallProgress = trapCycleTimer - 4.0f;
                trapHeight = Math.max(0f, 1.0f - (fallProgress / 0.2f));
                trapsLethal = false;
            }
        }

        spikeTimer += delta;
        if (spikeTimer >= 1.5f) {
            spikesActive = !spikesActive;
            spikeTimer = 0f;
        }

        if(stuckActive){
            stuckTimer += delta;
            if(stuckTimer >= 3f) {
                stuckActive = false;
                stuckTimer = 0f;
                stuckCooldown = true;
                stuckCoolDownTimer = 0f;
            }
            stuckTimeRemaining = 3 - stuckTimer;
        }

        if(stuckCooldown){
            stuckCoolDownTimer  += delta;
            if(stuckCoolDownTimer >= 2f) {
                stuckCooldown = false;
                stuckCoolDownTimer = 0f;
            }
        }

        if(!stuckActive){
            float moveAmount = speed * delta;
            if (inputManager.isPressed(GameAction.SPRINT)) moveAmount *= 1.7f;

            float newX = position.x;
            float newY = position.y;

            if (inputManager.isPressed(GameAction.MOVE_LEFT)) {
                newX -= moveAmount;
                direction = Direction.LEFT;
                isMoving = true;
            }
            if (inputManager.isPressed(GameAction.MOVE_RIGHT)) {
                newX += moveAmount;
                direction = Direction.RIGHT;
                isMoving = true;
            }
            if (inputManager.isPressed(GameAction.MOVE_DOWN)) {
                newY -= moveAmount;
                direction = Direction.DOWN;
                isMoving = true;
            }
            if (inputManager.isPressed(GameAction.MOVE_UP)) {
                newY += moveAmount;
                direction = Direction.UP;
                isMoving = true;
            }

            updateAnimation(delta);

            float frictionFactor = 0.6f; // 60% speed when rubbing against walls

            // Pre-check collisions for both axes
            boolean collidedX = isColliding(newX, position.y, map);
            boolean collidedY = isColliding(position.x, newY, map);

            // Horizontal Movement Logic (with friction from Y-walls)
            if (!collidedX) {
                if (collidedY) {
                    // We are hitting a ceiling/floor, apply friction to horizontal slide
                    float frictionX = (newX - position.x) * frictionFactor;
                    if (!isColliding(position.x + frictionX, position.y, map)) {
                        position.x += frictionX;
                    }
                } else {
                    position.x = newX; // No walls, move full speed
                }
            }

            // Vertical Movement Logic (with friction from X-walls)
            if (!collidedY) {
                if (collidedX) {
                    // We are hitting a side wall, apply friction to vertical slide
                    float frictionY = (newY - position.y) * frictionFactor;
                    if (!isColliding(position.x, position.y + frictionY, map)) {
                        position.y += frictionY;
                    }
                } else {
                    position.y = newY; // No walls, move full speed
                }
            }
        }

        if (speedBoostTimer > 0) {
            speedBoostTimer -= delta;
        }

        if (shieldTimer > 0) { // Add this
            shieldTimer -= delta;
        }

        handleInteractions(delta, map);
        super.update(delta, map);

        // sprite.setPosition(position.x, position.y); // Removed because super.update() does this now

        if (damageCooldown > 0.8f) {
            sprite.setColor(Color.RED);
            sprite.setRotation(-20f); // The "Quick Rotation"
        } else {
            sprite.setColor(Color.WHITE);
            sprite.setRotation(0f);
        }

        checkWeaponPickup(map);
    }

    private void handleInteractions(float delta, MazeMap map) {
        if (damageCooldown > 0) damageCooldown -= delta;

        // check tile at center of player
        int tileX = (int) Math.floor((position.x + 8) / 16);
        int tileY = (int) Math.floor((position.y + 8) / 16);
        int type = map.getType(tileX, tileY);

        if (type == MazeMap.KEY) {
            hasKey = true;
            map.updateTile(tileX, tileY, MazeMap.FLOOR);
            playSoundEffect("key-collection-sound.mp3");
        }

        // 1. Determine if we are on a trap
        if ((type == MazeMap.FIRE || type == MazeMap.SPIKES) && trapsLethal) {
            float pushSourceX = position.x;
            float pushSourceY = position.y;

            if (inputManager.isPressed(GameAction.MOVE_RIGHT)) pushSourceX += 10;
            else if (inputManager.isPressed(GameAction.MOVE_LEFT)) pushSourceX -= 10;
            if (inputManager.isPressed(GameAction.MOVE_UP)) pushSourceY += 10;
            else if (inputManager.isPressed(GameAction.MOVE_DOWN)) pushSourceY -= 10;
            if(canTakeDamage()) {
                damage(1, pushSourceX, pushSourceY);
                playSoundEffect(type == MazeMap.FIRE ? "trap-encounter-sound.mp3" : "spike-trap-sound.mp3");
            }
        }

        // 2. Handle the slow trap separately (keep this logic)
        if (type == MazeMap.SLOW && !godMode && !noclip)
            speed = baseSpeed * 0.4f;
        else
            speed = baseSpeed;

        if (speedBoostTimer > 0)
            speed *= 1.8f; // Boost the current speed (works on floor or slow traps)

        if(type == MazeMap.STUCK && !stuckActive && !stuckCooldown && !godMode && !noclip){
            stuckActive = true;
            stuckTimer = 0f;
        }
        if (type == MazeMap.LIFE_ITEM) {
                this.lives++;
                // map.updateTile(tileX, tileY, MazeMap.FLOOR); // Handled by GameScreen
                playSoundEffect("life-sound.mp3");
                collectedHeart = true;
        }
        if (type == MazeMap.SPEED) {
            speedBoostTimer = MAX_BOOST_TIME;
            // map.updateTile(tileX, tileY, MazeMap.FLOOR); // Handled by GameScreen
            playSoundEffect("speed-sound.mp3");
        }
        if (type == MazeMap.SHIELD) {
            shieldTimer = MAX_SHIELD_TIME;
            // map.updateTile(tileX, tileY, MazeMap.FLOOR); // Handled by GameScreen
            playSoundEffect("shield-sound.mp3");
        }
    }

    // Weapon pickup
    public void checkWeaponPickup(MazeMap mazeMap){
        int vX = (int)((getX() + 8) / 16);
        int vY = (int)((getY() + 8) / 16);

        if(mazeMap.getType(vX, vY) == MazeMap.GUN){
            hasWeapon = true;
            // mazeMap.updateTile(vX, vY, MazeMap.FLOOR); // Handled by GameScreen
            playSoundEffect("gun-pickup-sound.mp3");
        }
    }

    // Player shooting
    public void shoot(BulletManager bulletManager){
        if(!hasWeapon) return;
        int dx = 0;
        int dy = 0;

        if(inputManager.isJustPressed(GameAction.SHOOT_RIGHT)) dx = 150;
        if(inputManager.isJustPressed(GameAction.SHOOT_LEFT)) dx = -150;
        if(inputManager.isJustPressed(GameAction.SHOOT_UP)) dy = 150;
        if(inputManager.isJustPressed(GameAction.SHOOT_DOWN)) dy = -150;

        if(dx == 0 && dy == 0) return;

        bulletManager.add(new Bullet(getX() + 8, getY() + 8, dx, dy,true));
    }

    @Override
    protected boolean isSolid(int tileType) {
        if (noclip) return false;
        if (tileType == MazeMap.WALL)
            return true;
        
        // Allow entry
        if (tileType == MazeMap.ENTRY) return leftStart;

        // exit acts as wall if no key
        return tileType == MazeMap.EXIT && !hasKey;
    }

    public void playSoundEffect(String fileName) {
        // Use AssetManager to get the sound
        // fileName is expected to be just the name, e.g. "jump.mp3"
        // We prepend "audio/" to match the key in AssetManager
        String path = "audio/" + fileName;
        if (assetManager.isLoaded(path)) {
            Sound sound = assetManager.get(path, Sound.class);
            sound.play(1f);
        } else {
            Gdx.app.error("Player", "Sound not loaded: " + path);
        }
    }

    private void loadAnimations(){
        // Use the passed texture instead of loading a new one
        TextureRegion[][] split = TextureRegion.split(characterSheet, 16, 32);
        TextureRegion[] walkDownFrames = new TextureRegion[4];
        TextureRegion[] walkUpFrames = new TextureRegion[4];
        TextureRegion[] walkLeftFrames = new TextureRegion[4];
        TextureRegion[] walkRightFrames = new TextureRegion[4];

        for(int i = 0; i < 4; i++) {
            walkDownFrames[i] = split[0][i];
            walkRightFrames[i] = split[1][i];
            walkUpFrames[i] = split[2][i];
            walkLeftFrames[i] = split[3][i];
        }

        walkDown = new Animation<>(0.15f, walkDownFrames);
        walkUp = new Animation<>(0.15f, walkUpFrames);
        walkLeft = new Animation<>(0.15f, walkLeftFrames);
        walkRight = new Animation<>(0.15f, walkRightFrames);
    }

    @Override
    public void damage(int amount, float trapX, float trapY) {
        if (godMode) return;
        if (shieldTimer > 0|| damageCooldown > 0) return; // Invincible!
        // Example: 10% chance per defense level to ignore damage
        float chance = (float) Math.random();
        // If defenseLevel is 2, there is a 20% chance to block
        if (chance < (defenseLevel * 0.1f)) return;
        super.damage(amount, trapX, trapY);
    }

    public int getLives() { return lives; }
    public boolean hasKey() { return hasKey; }

    public void setLives(int lives) {this.lives = lives;}
    public void setHasKey(boolean hasKey) {this.hasKey = hasKey;}

    public float getStuckTimeRemaining() { return stuckTimeRemaining; }
    public boolean isStuckActive() { return stuckActive; }

    public Vector2 getPosition() { return position.cpy(); }
    public float getSpeedBoostTimer() { return speedBoostTimer; }

    public float getShieldTimer() {
        return shieldTimer;
    }
    public boolean canTakeDamage() {
        return !godMode && damageCooldown <= 0 && shieldTimer <= 0;
    }

    public boolean isGodMode() { return godMode; }
    public void setGodMode(boolean godMode) { this.godMode = godMode; }

    public boolean isNoclip() { return noclip; }
    public void setNoclip(boolean noclip) { this.noclip = noclip; }

    @Override
    public void setSpeed(float speed) { this.baseSpeed = speed; }
}
