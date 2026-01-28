package de.tum.cit.fop.maze.entities;


import com.badlogic.gdx.math.Rectangle;

public class Bullet{
    public float x, y;
    public float dx, dy;
    public boolean hitFromPlayer;
    public Rectangle boundingBox;

    public Bullet(float x, float y, float dx, float dy, boolean hitFromPlayer){
        this.x = x;
        this.y = y;
        this.dx = dx;
        this.dy = dy;
        this.hitFromPlayer = hitFromPlayer;

        boundingBox = new Rectangle(x, y, 4, 4);
    }

    public void update(float delta){
        x += dx * delta;
        y += dy * delta;
        boundingBox.setPosition(x, y);
    }
}
