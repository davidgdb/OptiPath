package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.graphics.Color;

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
    private Sound soundEffect;
    private float trapCycleTimer = 0f;
    private final float CYCLE_MAX = 5.0f; // The total length of one full loop
    public float trapHeight = 0f;
    public boolean trapsLethal = false;

    public Player(float startX, float startY, TextureRegion texture, InputManager inputManager) {
        super(startX, startY, texture);
        this.lives = 100;
        this.speed = 120f;
        this.inputManager = inputManager;
    }

    public void update(float delta, MazeMap map) {
        // 1. Advance the timer
        trapCycleTimer += delta;
        if (trapCycleTimer >= CYCLE_MAX) trapCycleTimer = 0f;

        // 2. Define the smooth rising rhythm
        if (trapCycleTimer < 0.3f) {          // First Quick Pop
            trapHeight = trapCycleTimer / 0.3f;
            trapsLethal = false;
        } else if (trapCycleTimer < 0.6f) {   // Short Pause
            trapHeight = 0f;
            trapsLethal = false;
        } else if (trapCycleTimer < 0.9f) {   // Second Quick Pop
            trapHeight = (trapCycleTimer - 0.6f) / 0.3f;
            trapsLethal = false;
        } else if (trapCycleTimer < 2.0f) {   // Long Anticipation Pause
            trapHeight = 0f;
            trapsLethal = false;
        } else if (trapCycleTimer < 4.0f) {   // THE MAIN LETHAL POP
            // Rises quickly in 0.2s, then stays at 1.0 (full height)
            float riseProgress = trapCycleTimer - 2.0f;
            trapHeight = Math.min(1.0f, riseProgress / 0.2f);
            trapsLethal = true;
        } else {                              // Reset/Downtime
            trapHeight = 0f;
            trapsLethal = false;
        }

        spikeTimer += delta;
        if (spikeTimer >= 1.5f) {
            spikesActive = !spikesActive;
            spikeTimer = 0f;
        }

        if(stuckActive){
            stuckTimer += delta;
            if(stuckTimer >= 5f) {
                stuckActive = false;
                stuckTimer = 0f;
                stuckCooldown = true;
                stuckCoolDownTimer = 0f;
            }
            stuckTimeRemaining = 5 - stuckTimer;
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

            if (inputManager.isPressed(GameAction.MOVE_LEFT)) newX -= moveAmount;
            if (inputManager.isPressed(GameAction.MOVE_RIGHT)) newX += moveAmount;

            if (inputManager.isPressed(GameAction.MOVE_DOWN)) newY -= moveAmount;
            if (inputManager.isPressed(GameAction.MOVE_UP)) newY += moveAmount;

            float frictionFactor = 0.6f; // 60% speed when rubbing against walls

            // Pre-check collisions for both axes
            boolean collidedX = checkCollision(newX, position.y, map);
            boolean collidedY = checkCollision(position.x, newY, map);

            // Horizontal Movement Logic (with friction from Y-walls)
            if (!collidedX) {
                if (collidedY) {
                    // We are hitting a ceiling/floor, apply friction to horizontal slide
                    float frictionX = (newX - position.x) * frictionFactor;
                    if (!checkCollision(position.x + frictionX, position.y, map)) {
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
                    if (!checkCollision(position.x, position.y + frictionY, map)) {
                        position.y += frictionY;
                    }
                } else {
                    position.y = newY; // No walls, move full speed
                }
            }
        }

        handleInteractions(delta, map);
        super.update(delta, map);

        sprite.setPosition(position.x, position.y);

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

            damage(1, pushSourceX, pushSourceY);
            playSoundEffect(type == MazeMap.FIRE ? "trap-encounter-sound.mp3" : "spike-trap-sound.mp3");
        }

        // 2. Handle the slow trap separately (keep this logic)
        if (type == MazeMap.SLOW) {
            speed = 45f;
        } else {
            speed = 120f;
        }

        if(type == MazeMap.STUCK && !stuckActive && !stuckCooldown){
            stuckActive = true;
            stuckTimer = 0f;
        }
    }

    // Weapon pickup
    public void checkWeaponPickup(MazeMap mazeMap){
        // Weapon pickup
        int vX = (int)((getX() + 8) / 16);
        int vY = (int)((getY() + 8) / 16);

        if(mazeMap.getType(vX, vY) == MazeMap.GUN){
            hasWeapon = true;
            mazeMap.updateTile(vX, vY, MazeMap.FLOOR);
        }
    }

    // Player shooting
    public Bullet tryShoot(){
        if(!hasWeapon) return null;
        int dx = 0;
        int dy = 0;

        if(inputManager.isJustPressed(GameAction.SHOOT_RIGHT)) dx = 150;
        if(inputManager.isJustPressed(GameAction.SHOOT_LEFT)) dx = -150;
        if(inputManager.isJustPressed(GameAction.SHOOT_UP)) dy = 150;
        if(inputManager.isJustPressed(GameAction.SHOOT_DOWN)) dy = -150;

        if(dx == 0 && dy == 0) return null;

        Bullet b = new Bullet();
        b.x = getX() + 8;
        b.y = getY() + 8;
        b.dx = dx;
        b.dy = dy;
        b.hitFromPlayer = true;

        return b;
    }

    private boolean checkCollision(float x, float y, MazeMap map) {
        float hitX = x + 2;
        float hitY = y + 2;
        float size = 12;

        if (isSolid(hitX, hitY, map)) return true;
        if (isSolid(hitX + size, hitY, map)) return true;
        if (isSolid(hitX, hitY + size, map)) return true;
        if (isSolid(hitX + size, hitY + size, map)) return true;

        return false;
    }

    private boolean isSolid(float x, float y, MazeMap map) {
        int tileX = (int) Math.floor(x / 16);
        int tileY = (int) Math.floor(y / 16);
        int type = map.getType(tileX, tileY);

        if (type == MazeMap.WALL)
            return true;

        // exit acts as wall if no key
        return type == MazeMap.EXIT && !hasKey;
    }

    public void playSoundEffect(String filePath) {
        if (soundEffect != null) {
            soundEffect.dispose();
        }
        
        // Check if sounds exists before loading
        if (Gdx.files.internal(filePath).exists()) {
            try {
                soundEffect = Gdx.audio.newSound(Gdx.files.internal(filePath));
                long sound = soundEffect.play();
                soundEffect.setVolume(sound, 1f);
            } catch (Exception e) {
                Gdx.app.error("Player", "Failed to play sound: " + filePath, e);
            }
        } else {
            Gdx.app.error("Player", "Sound file not found: " + filePath);
        }
    }

    public int getLives() { return lives; }
    public boolean hasKey() { return hasKey; }

    public void setLives(int lives) {this.lives = lives;}
    public void setHasKey(boolean hasKey) {this.hasKey = hasKey;}

    public float getStuckTimeRemaining() { return stuckTimeRemaining; }
    public boolean isStuckActive() { return stuckActive; }

    public Vector2 getPosition() { return position.cpy(); }
}
