package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import java.io.IOException;
import java.util.Properties;

public class MazeMap {
    private int[][] mapArray;
    private int width;
    private int height;
    private final Vector2 entryPoint = new Vector2();
    private final Vector2 exitPoint = new Vector2();

    // constants
    public static final int FLOOR = -1;
    public static final int WALL = 0;
    public static final int ENTRY = 1;
    public static final int EXIT = 2;
    public static final int FIRE = 3;
    public static final int ENEMY = 4;
    public static final int KEY = 5;
    public static final int SPIKES = 6;
    public static final int SLOW = 7;
    public static final int STUCK = 8;
    public static final int TURRET = 9;
    public static final int SUICIDER = 10;
    public static final int GUN = 11;
    public static final int LIFE_ITEM = 12;
    public static final int SPEED = 13;
    public static final int SHIELD = 14;
    public static final int CLOCK = 15;
    public static final int MORTAR = 16;

    public MazeMap(String mapFile) {
        loadMap(mapFile);
    }

    private void loadMap(String mapFile) {
        Properties properties = new Properties();
        try {
            FileHandle file = Gdx.files.internal(mapFile);
            properties.load(file.reader());

            // map dimensions
            if (properties.containsKey("Width") && properties.containsKey("Height")) {
                this.width = Integer.parseInt(properties.getProperty("Width"));
                this.height = Integer.parseInt(properties.getProperty("Height"));
            } else {
                calculateDimensions(properties);
            }

            mapArray = new int[width][height];

            // fill with floor
            for (int x = 0; x < width; x++)
                for (int y = 0; y < height; y++)
                    mapArray[x][y] = FLOOR;

            for (String key : properties.stringPropertyNames()) {
                if (key.equals("Width") || key.equals("Height")) continue;

                String value = properties.getProperty(key);
                String[] parts = key.split(",");

                if (parts.length == 2) {
                    try {
                        int x = Integer.parseInt(parts[0].trim());
                        int y = Integer.parseInt(parts[1].trim());
                        int type = Integer.parseInt(value.trim());

                        // safety check to prevent crashing
                        if (x >= 0 && x < width && y >= 0 && y < height) {
                            mapArray[x][y] = type;
                            if (type == ENTRY)
                                entryPoint.set(x * 16, y * 16);
                            if (type == EXIT)
                                exitPoint.set(x * 16, y * 16);
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("invalid line: " + key);
                    }
                }
            }

        } catch (IOException e) {
            //TODO add a fallback for map load failure
            e.printStackTrace();
        }
    }

    private void calculateDimensions(Properties props) {
        int maxX = 0;
        int maxY = 0;
        for (String key : props.stringPropertyNames()) {
            if (key.equals("Width") || key.equals("Height"))
                continue;
            String[] parts = key.split(",");
            if (parts.length == 2) {
                try {
                    int x = Integer.parseInt(parts[0].trim());
                    int y = Integer.parseInt(parts[1].trim());
                    if (x > maxX) maxX = x;
                    if (y > maxY) maxY = y;
                } catch (NumberFormatException ignored) {}
            }
        }
        this.width = maxX + 1;
        this.height = maxY + 1;
    }

    public void updateTile(int x, int y, int newType) {
        if (x >= 0 && x < width && y >= 0 && y < height)
            mapArray[x][y] = newType;
    }

    public int getType(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return WALL;
        return mapArray[x][y];
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
    public Vector2 getEntryPoint() { return entryPoint; }
    public Vector2 getExitPoint() { return exitPoint; }
}