package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.ScreenUtils;

public class GameScreen implements Screen {

    private final MazeRunnerGame game;
    private final OrthographicCamera camera;
    private final BitmapFont font;

    private final MazeMap mazeMap;
    private Texture tileset;
    private TextureRegion wallRegion, floorRegion, entryRegion, exitRegion, trapRegion, enemyRegion, keyRegion;

    // NEW: The Player
    private Player player;

    public GameScreen(MazeRunnerGame game) {
        this.game = game;
        this.mazeMap = new MazeMap("maps/level-1.properties");

        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.5f;

        font = game.getSkin().getFont("font");
        loadAssetTextures();

        TextureRegion playerSprite = game.getCharacterDownAnimation().getKeyFrame(0);
        // spawn at tile 2, 2
        player = new Player(32, 32, playerSprite);
    }

    private void loadAssetTextures() {
        tileset = new Texture(Gdx.files.internal("basictiles.png"));
        wallRegion = new TextureRegion(tileset, 0, 0, 16, 16);
        floorRegion = new TextureRegion(tileset, 16, 0, 16, 16);
        entryRegion = new TextureRegion(tileset, 32, 0, 16, 16);
        exitRegion = new TextureRegion(tileset, 48, 0, 16, 16);
        trapRegion = new TextureRegion(tileset, 64, 0, 16, 16);
        enemyRegion = new TextureRegion(tileset, 80, 0, 16, 16);
        keyRegion = new TextureRegion(tileset, 96, 0, 16, 16);
    }

    @Override
    public void render(float delta) {
        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            game.goToMenu();
        }

        player.update(delta, mazeMap);

        // Camera follows player
        camera.position.set(player.getX(), player.getY(), 0);
        camera.update();
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        ScreenUtils.clear(0, 0, 0, 1);

        game.getSpriteBatch().begin();

        // map
        float tileSize = 16f;
        int width = mazeMap.getWidth();
        int height = mazeMap.getHeight();

        // draw floor everywhere
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                game.getSpriteBatch().draw(floorRegion, x * tileSize, y * tileSize);

                int type = mazeMap.getType(x, y);
                if (type == MazeMap.WALL) game.getSpriteBatch().draw(wallRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.ENTRY) game.getSpriteBatch().draw(entryRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.EXIT) game.getSpriteBatch().draw(exitRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.TRAP) game.getSpriteBatch().draw(trapRegion, x * tileSize, y * tileSize);
                else if (type == MazeMap.ENEMY) game.getSpriteBatch().draw(enemyRegion, x * tileSize, y * tileSize);
            }
        }

        // draw player
        game.getSpriteBatch().draw(player.getTexture(), player.getX(), player.getY(), 16, 32);

        game.getSpriteBatch().end();
    }

    @Override public void resize(int width, int height) {
        camera.viewportWidth = width;
        camera.viewportHeight = height;
        camera.update();
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void show() {}
    @Override public void hide() {}
    @Override public void dispose() { tileset.dispose(); }
}