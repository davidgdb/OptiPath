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

    // Map and Assets
    private final MazeMap mazeMap;
    private Texture tileset;
    private TextureRegion wallRegion, floorRegion, entryRegion, exitRegion, trapRegion, enemyRegion, keyRegion;

    public GameScreen(MazeRunnerGame game) {
        this.game = game;

        // load the Map
        this.mazeMap = new MazeMap("maps/level-1.properties");

        // camera setup
        camera = new OrthographicCamera();
        camera.setToOrtho(false);
        camera.zoom = 0.5f;

        // 3. Center camera on the map center
        float mapPixelWidth = mazeMap.getWidth() * 16f;
        float mapPixelHeight = mazeMap.getHeight() * 16f;
        camera.position.set(mapPixelWidth / 2f, mapPixelHeight / 2f, 0);

        font = game.getSkin().getFont("font");
        loadAssetTextures();
    }

    private void loadAssetTextures() {
        tileset = new Texture(Gdx.files.internal("basictiles.png"));

        // Cut it into 16x16 pieces
        // wall = 0,0  | floor = 16,0 | entry = 32,0 | etc...
        // YOU MUST CHECK: Open basictiles.png to verify these orders!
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

        ScreenUtils.clear(0, 0, 0, 1); // Black background

        camera.update();
        game.getSpriteBatch().setProjectionMatrix(camera.combined);

        game.getSpriteBatch().begin();

        // RENDER LOOP
        float tileSize = 16f;
        int width = mazeMap.getWidth();
        int height = mazeMap.getHeight();

        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {

                //draw floor everywhere
                game.getSpriteBatch().draw(floorRegion, x * tileSize, y * tileSize);

                //draw objects on top
                int type = mazeMap.getType(x, y);
                switch (type) {
                    case MazeMap.WALL:
                        game.getSpriteBatch().draw(wallRegion, x * tileSize, y * tileSize);
                        break;
                    case MazeMap.ENTRY:
                        game.getSpriteBatch().draw(entryRegion, x * tileSize, y * tileSize);
                        break;
                    case MazeMap.EXIT:
                        game.getSpriteBatch().draw(exitRegion, x * tileSize, y * tileSize);
                        break;
                    case MazeMap.TRAP:
                        game.getSpriteBatch().draw(trapRegion, x * tileSize, y * tileSize);
                        break;
                    case MazeMap.ENEMY:
                        game.getSpriteBatch().draw(enemyRegion, x * tileSize, y * tileSize);
                        break;
                    case MazeMap.KEY:
                        game.getSpriteBatch().draw(keyRegion, x * tileSize, y * tileSize);
                        break;
                }
            }
        }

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