package de.tum.cit.fop.maze;

public class Bullet{
    public float x, y;
    public float dx, dy;
    public boolean hitFromPlayer;

    public void update(float delta){
        x += dx * delta;
        y += dy * delta;
    }
}
