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

/**
 * Represents the player character in the game.
 * Handles movement, collision, interaction with map elements, and combat.
 */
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
    private final float CYCLE_MAX = 5.0f;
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

    /**
     * Constructs a new Player.
     *
     * @param startX         The starting x-coordinate.
     * @param startY         The starting y-coordinate.
     * @param texture        The initial texture region for the player.
     * @param inputManager   The input manager for handling controls.
     * @param state          The game state for initializing stats.
     * @param assetManager   The asset manager for loading sounds.
     * @param characterSheet The texture sheet for animations.
     */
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

    /**
     * Updates the player's state, including movement, interactions, and animations.
     *
     * @param delta The time elapsed since the last frame.
     * @param map   The current maze map for collision detection.
     */
    public void update(float delta, MazeMap map) {
        isMoving = false;
        trapCycleTimer += delta;

        if (!leftStart)
            if (position.dst(startPos) > 16f)
                leftStart = true;

        if (!initialWarningDone) {
            if (trapCycleTimer < 0.3f) {
                trapHeight = trapCycleTimer / 0.3f;
            } else if (trapCycleTimer < 0.6f) {
                trapHeight = Math.max(0f, 1.0f - ((trapCycleTimer - 0.3f) / 0.3f));
            } else if (trapCycleTimer < 0.9f) {
                trapHeight = (trapCycleTimer - 0.6f) / 0.3f;
            } else if (trapCycleTimer < 1.2f) {
                trapHeight = Math.max(0f, 1.0f - ((trapCycleTimer - 0.9f) / 0.3f));
            } else {
                initialWarningDone = true;
                trapCycleTimer = 2.0f;
            }
            trapsLethal = false;
        } else {
            if (trapCycleTimer >= CYCLE_MAX) trapCycleTimer = 2.0f;

            if (trapCycleTimer < 4.0f) {
                float riseProgress = trapCycleTimer - 2.0f;
                trapHeight = Math.min(1.0f, riseProgress / 0.2f);
                trapsLethal = true;
            } else {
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

            float frictionFactor = 0.6f;

            boolean collidedX = isColliding(newX, position.y, map);
            boolean collidedY = isColliding(position.x, newY, map);

            if (!collidedX) {
                if (collidedY) {
                    float frictionX = (newX - position.x) * frictionFactor;
                    if (!isColliding(position.x + frictionX, position.y, map)) {
                        position.x += frictionX;
                    }
                } else {
                    position.x = newX;
                }
            }

            if (!collidedY) {
                if (collidedX) {
                    float frictionY = (newY - position.y) * frictionFactor;
                    if (!isColliding(position.x, position.y + frictionY, map)) {
                        position.y += frictionY;
                    }
                } else {
                    position.y = newY;
                }
            }
        }

        if (speedBoostTimer > 0) {
            speedBoostTimer -= delta;
        }

        if (shieldTimer > 0) {
            shieldTimer -= delta;
        }

        handleInteractions(delta, map);
        super.update(delta, map);

        if (damageCooldown > 0.8f) {
            sprite.setColor(Color.RED);
            sprite.setRotation(-20f);
        } else {
            sprite.setColor(Color.WHITE);
            sprite.setRotation(0f);
        }

        checkWeaponPickup(map);
    }

    /**
     * Handles interactions with map tiles (traps, items, etc.).
     *
     * @param delta The time elapsed.
     * @param map   The maze map.
     */
    private void handleInteractions(float delta, MazeMap map) {
        if (damageCooldown > 0) damageCooldown -= delta;

        int tileX = (int) Math.floor((position.x + 8) / 16);
        int tileY = (int) Math.floor((position.y + 8) / 16);
        int type = map.getType(tileX, tileY);

        if (type == MazeMap.KEY) {
            hasKey = true;
            map.updateTile(tileX, tileY, MazeMap.FLOOR);
            playSoundEffect("key-collection-sound.mp3", 1f);
        }

        if ((type == MazeMap.FIRE || type == MazeMap.SPIKES) && trapsLethal) {
            float pushSourceX = position.x;
            float pushSourceY = position.y;

            if (inputManager.isPressed(GameAction.MOVE_RIGHT)) pushSourceX += 10;
            else if (inputManager.isPressed(GameAction.MOVE_LEFT)) pushSourceX -= 10;
            if (inputManager.isPressed(GameAction.MOVE_UP)) pushSourceY += 10;
            else if (inputManager.isPressed(GameAction.MOVE_DOWN)) pushSourceY -= 10;
            if(canTakeDamage()) {
                damage(1, pushSourceX, pushSourceY);
                playSoundEffect(type == MazeMap.FIRE ? "trap-encounter-sound.mp3" : "spike-trap-sound.mp3", 1f);
            }
        }

        if (type == MazeMap.SLOW && !godMode && !noclip)
            speed = baseSpeed * 0.4f;
        else
            speed = baseSpeed;

        if (speedBoostTimer > 0)
            speed *= 1.8f;

        if(type == MazeMap.STUCK && !stuckActive && !stuckCooldown && !godMode && !noclip){
            stuckActive = true;
            stuckTimer = 0f;
        }
        if (type == MazeMap.LIFE_ITEM) {
                this.lives++;
                playSoundEffect("life-sound.mp3", 1f);
                collectedHeart = true;
        }
        if (type == MazeMap.SPEED) {
            speedBoostTimer = MAX_BOOST_TIME;
            playSoundEffect("speed-sound.mp3", 1f);
        }
        if (type == MazeMap.SHIELD) {
            shieldTimer = MAX_SHIELD_TIME;
            playSoundEffect("shield-sound.mp3", 1f);
        }
    }

    /**
     * Checks if the player has picked up a weapon.
     *
     * @param mazeMap The maze map.
     */
    public void checkWeaponPickup(MazeMap mazeMap){
        int vX = (int)((getX() + 8) / 16);
        int vY = (int)((getY() + 8) / 16);

        if(mazeMap.getType(vX, vY) == MazeMap.GUN){
            hasWeapon = true;
            playSoundEffect("gun-pickup-sound.mp3", 1f);
        }
    }

    /**
     * Shoots a bullet in the direction of input.
     *
     * @param bulletManager The bullet manager to add the bullet to.
     */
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

    /**
     * Checks if a tile type is solid (impassable).
     *
     * @param tileType The tile type.
     * @return True if solid, false otherwise.
     */
    @Override
    protected boolean isSolid(int tileType) {
        if (noclip) return false;
        if (tileType == MazeMap.WALL)
            return true;
        
        if (tileType == MazeMap.ENTRY) return leftStart;

        return tileType == MazeMap.EXIT && !hasKey;
    }

    /**
     * Plays a sound effect.
     *
     * @param fileName The name of the sound file.
     */
    public void playSoundEffect(String fileName, float volume) {
        String path = "audio/" + fileName;
        if (assetManager.isLoaded(path)) {
            Sound sound = assetManager.get(path, Sound.class);
            sound.play(volume);
        } else {
            Gdx.app.error("Player", "Sound not loaded: " + path);
        }
    }

    /**
     * Loads the player animations from the texture sheet.
     */
    private void loadAnimations(){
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

    /**
     * Applies damage to the player and handles knockback.
     *
     * @param amount The amount of damage.
     * @param trapX  The x-coordinate of the damage source (for knockback).
     * @param trapY  The y-coordinate of the damage source (for knockback).
     */
    @Override
    public void damage(int amount, float trapX, float trapY) {
        if (godMode) return;
        if (shieldTimer > 0|| damageCooldown > 0) return;
        float chance = (float) Math.random();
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
