package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.Texture;
import de.tum.cit.fop.maze.screens.GameScreen;

import java.util.ArrayList;

public class Mortar {
    private float x, y;
    private GameScreen game;
    private float range = 96f;
    private float shootTimer = 0f;

    public Mortar(float tileX, float tileY, GameScreen game) {
        this.x = tileX * 16 + 8;
        this.y = tileY * 16 + 8;
        this.game = game;
    }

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

    private void shoot(Player player, ArrayList<MortarProjectile> projectiles){
        MortarProjectile p = new MortarProjectile(game.projectileTexture, x, y, player.getX() + 8, player.getY() + 8);
        projectiles.add(p);
    }
}
