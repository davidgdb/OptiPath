package de.tum.cit.fop.maze;

import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class SuiciderEnemy extends Enemy {
    private boolean exploded = false;
    private float explosionRadius = 16f;

    public SuiciderEnemy(float x, float y, TextureRegion texture) {
        super(x, y, texture);
        this.state = EnemyState.CHASE;
        this.speed = 10f;
    }

    @Override
    public void update(float delta, MazeMap map, Player player) {
        if(exploded)
            return;

        chase(delta, map, player);

        float dx = player.getX() + player.getBoundingBox().getWidth() - (this.getX() + 8);
        float dy = player.getY() + player.getBoundingBox().getHeight() - (this.getY() + 8);

        if(dx*dx + dy*dy <= explosionRadius * explosionRadius){
            player.damage(2);
            exploded = true;
        }
    }

    public boolean isExploded() {
        return exploded;
    }
}
