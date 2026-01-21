package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.Sprite;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector2;

public class Character {
    protected Vector2 position;
    protected Rectangle boundingBox;
    protected TextureRegion texture;
    protected float speed = 100f;
    protected Sprite sprite;
    protected int lives;
    protected float damageCooldown = 0f;

    public Character(float startX, float startY, TextureRegion texture) {
        this.position = new Vector2(startX, startY);
        this.texture = texture;
        this.boundingBox = new Rectangle(startX + 2, startY + 2, 12, 12);
        this.sprite = new Sprite(texture);
        this.sprite.setOrigin(sprite.getWidth() / 2, sprite.getHeight() / 2);
    }

    public void update(float delta) {
        if(damageCooldown > 0f)
            damageCooldown -= delta;

        //sync the hitbox
        boundingBox.setPosition(position.x + 2, position.y + 2);
    }

    public void damage(int amount) {
        if (damageCooldown <= 0) {
            lives -= amount;
            damageCooldown = 1.0f; // 1 second invincibility
        }
    }

    public boolean isDead(){
        return lives <= 0;
    }

    public float getX() { return position.x; }
    public float getY() { return position.y; }
    public Rectangle getBoundingBox() { return boundingBox; }
    public TextureRegion getTexture() { return texture; }
}