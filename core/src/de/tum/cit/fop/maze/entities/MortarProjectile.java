package de.tum.cit.fop.maze.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector2;

public class MortarProjectile {
    private float targetX, targetY;
    private Vector2 position;
    private Vector2 velocity;

    private float gravity = -300f;
    private boolean exploded = false;
    private float damageRadius = 16f;
    private Sprite sprite;

    public MortarProjectile(Texture texture, float startX, float startY, float targetX, float targetY){
        position = new Vector2(startX, startY);
        this.targetX = targetX;
        this.targetY = targetY;
        float time = 1.2f;

        float vx = (targetX - startX) / time;
        float vy = (targetY - startY) / time - gravity * time / 2f;

        velocity = new Vector2(vx, vy);

        this.sprite = new Sprite(texture);
        sprite.setPosition(startX, startY);
        sprite.setSize(8f, 8f);
        sprite.setOriginCenter();
    }

    public void update(float delta, Player player){
        if(exploded) return;

        velocity.y += gravity * delta;
        position.x += velocity.x * delta;
        position.y += velocity.y * delta;

        sprite.setPosition(position.x - 4, position.y - 4);

        if(velocity.y < 0 && position.y <= targetY)
            explode(player);
    }

    public void explode(Player player){
        exploded = true;

        float dx = player.getX() + 8 - position.x;
        float dy = player.getY() + 8 - position.y;

        if(dx * dx + dy * dy <= damageRadius * damageRadius)
            player.damage(2, -1, -1);

        player.playSoundEffect("mortar_explosion.mp3");
    }

    public boolean isExploded(){
        return exploded;
    }

    public void draw(SpriteBatch batch){
        if(!exploded)
            sprite.draw(batch);
    }

    public void drawTarget(SpriteBatch batch, Texture texture){
        if (exploded) return;

        batch.draw(texture, targetX - 8, targetY - 8, 16, 16);
    }
}
