package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import de.tum.cit.fop.maze.screens.GameScreen;

import java.util.ArrayList;

/**
 * Represents a stationary mortar enemy that fires projectiles at the player.
 */
public class Mortar {
    private float x, y;
    private GameScreen game;
    private float range = 96f;
    private float shootTimer = 0f;

    /**
     * Constructs a new Mortar.
     *
     * @param tileX The x-coordinate in tiles.
     * @param tileY The y-coordinate in tiles.
     * @param game  The game screen instance.
     */
    public Mortar(float tileX, float tileY, GameScreen game) {
        this.x = tileX * 16 + 8;
        this.y = tileY * 16 + 8;
        this.game = game;
    }

    /**
     * Updates the mortar's state, checking for player proximity and firing.
     *
     * @param delta       The time elapsed.
     * @param player      The player target.
     * @param projectiles The list of active projectiles to add to.
     */
    public void update(float delta, Player player, ArrayList<MortarProjectile> projectiles) {
        shootTimer -= delta;

        float dx = player.getX() - x;
        float dy = player.getY() - y;

        if(dx * dx + dy * dy <= range * range) {
            if(shootTimer <= 0f) {
                shoot(player, projectiles);
                shootTimer = 2f;
            }
        }
    }

    /**
     * Fires a projectile at the player.
     *
     * @param player      The target player.
     * @param projectiles The list of projectiles.
     */
    private void shoot(Player player, ArrayList<MortarProjectile> projectiles){
        MortarProjectile p = new MortarProjectile(game.projectileTexture, x, y, player.getX() + 8, player.getY() + 8);
        projectiles.add(p);
    }
}
