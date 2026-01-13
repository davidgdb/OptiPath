package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import java.io.IOException;
import java.util.Properties;

public class MazeMap {
    private int[][] mapArray;
    private int width;
    private int height;

    // Constants
    public static final int FLOOR = -1;
    public static final int WALL = 0;
    public static final int ENTRY = 1;
    public static final int EXIT = 2;
    public static final int TRAP = 3;
    public static final int ENEMY = 4;
    public static final int KEY = 5;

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

            // any coordinate pair NOT listed in the file is walkable ground.
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    mapArray[x][y] = FLOOR;
                }
            }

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
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Invalid line in map file: " + key + "=" + value);
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void calculateDimensions(Properties props) {
        int maxX = 0;
        int maxY = 0;

        for (String key : props.stringPropertyNames()) {
            if (key.equals("Width") || key.equals("Height")) continue;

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

    // getters for GameScreen
    public int getType(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height) return WALL;
        return mapArray[x][y];
    }

    public int getWidth() { return width; }
    public int getHeight() { return height; }
}