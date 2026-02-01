package de.tum.cit.fop.maze;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Vector2;
import java.io.IOException;
import java.util.Properties;
import java.util.Stack;
import java.util.Collections;
import java.util.Arrays;
import java.util.Random;
import com.badlogic.gdx.math.MathUtils;

/**
 * Represents the maze map, handling loading from files or procedural generation.
 */
public class MazeMap {
    private int[][] mapArray;
    private int width;
    private int height;
    private final Vector2 entryPoint = new Vector2();
    private final Vector2 exitPoint = new Vector2();
    private Random random;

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

    /**
     * Constructs a MazeMap by loading from a file.
     *
     * @param mapFile The path to the map file.
     */
    public MazeMap(String mapFile) {
        loadMap(mapFile);
    }

    /**
     * Constructs a MazeMap by procedurally generating it.
     *
     * @param width  The width of the maze.
     * @param height The height of the maze.
     * @param seed   The seed for random generation.
     */
    public MazeMap(int width, int height, long seed) {
        this.width = width;
        this.height = height;
        this.mapArray = new int[width][height];
        this.random = new Random(seed);
        generateMaze();
    }

    /**
     * Loads the map from a properties file.
     *
     * @param mapFile The path to the map file.
     */
    private void loadMap(String mapFile) {
        Properties properties = new Properties();
        try {
            FileHandle file = Gdx.files.internal(mapFile);
            properties.load(file.reader());

            if (properties.containsKey("Width") && properties.containsKey("Height")) {
                this.width = Integer.parseInt(properties.getProperty("Width"));
                this.height = Integer.parseInt(properties.getProperty("Height"));
            } else {
                calculateDimensions(properties);
            }

            mapArray = new int[width][height];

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
            e.printStackTrace();
        }
    }

    /**
     * Calculates the dimensions of the map based on the properties file.
     *
     * @param props The properties loaded from the file.
     */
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

    /**
     * Generates a maze using the Recursive Backtracker algorithm.
     */
    private void generateMaze() {
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                mapArray[x][y] = WALL;
            }
        }

        Stack<int[]> stack = new Stack<>();
        int startX = 1;
        int startY = 1;
        
        mapArray[startX][startY] = FLOOR;
        stack.push(new int[]{startX, startY});

        int[][] dirs = {{0, 2}, {2, 0}, {0, -2}, {-2, 0}};

        while (!stack.isEmpty()) {
            int[] current = stack.peek();
            int cx = current[0];
            int cy = current[1];

            for (int i = dirs.length - 1; i > 0; i--) {
                int index = random.nextInt(i + 1);
                int[] a = dirs[index];
                dirs[index] = dirs[i];
                dirs[i] = a;
            }
            
            boolean found = false;

            for (int[] dir : dirs) {
                int nx = cx + dir[0];
                int ny = cy + dir[1];

                if (nx > 0 && nx < width - 1 && ny > 0 && ny < height - 1) {
                    if (mapArray[nx][ny] == WALL) {
                        mapArray[cx + dir[0]/2][cy + dir[1]/2] = FLOOR;
                        mapArray[nx][ny] = FLOOR;
                        
                        stack.push(new int[]{nx, ny});
                        found = true;
                        break;
                    }
                }
            }

            if (!found) {
                stack.pop();
            }
        }

        entryPoint.set(16, 16); 
        mapArray[1][1] = ENTRY;

        boolean exitPlaced = false;
        for(int x = width - 2; x > 0; x--) {
            for(int y = height - 2; y > 0; y--) {
                if(mapArray[x][y] == FLOOR) {
                    mapArray[x][y] = EXIT;
                    exitPoint.set(x * 16, y * 16);
                    exitPlaced = true;
                    break;
                }
            }
            if (exitPlaced) break;
        }

        placeItems();
    }

    /**
     * Places items randomly in the generated maze.
     */
    private void placeItems() {
        placeItem(KEY, 1);
        placeItem(GUN, 1);

        int area = width * height;
        int itemCount = area / 200;

        for (int i = 0; i < itemCount; i++) {
            int type = random.nextInt(5);
            switch (type) {
                case 0: placeItem(LIFE_ITEM, 1); break;
                case 1: placeItem(SPEED, 1); break;
                case 2: placeItem(SHIELD, 1); break;
                case 3: placeItem(CLOCK, 1); break;
                case 4: placeItem(MORTAR, 1); break;
            }
        }
    }

    /**
     * Places a specific item type a certain number of times.
     *
     * @param type  The item type to place.
     * @param count The number of items to place.
     */
    private void placeItem(int type, int count) {
        int placed = 0;
        while (placed < count) {
            int x = random.nextInt(width - 2) + 1;
            int y = random.nextInt(height - 2) + 1;

            if (mapArray[x][y] == FLOOR) {
                if (Vector2.dst(x * 16, y * 16, entryPoint.x, entryPoint.y) > 64) {
                    mapArray[x][y] = type;
                    placed++;
                }
            }
        }
    }

    /**
     * Updates a tile at a specific coordinate.
     *
     * @param x       The x-coordinate.
     * @param y       The y-coordinate.
     * @param newType The new tile type.
     */
    public void updateTile(int x, int y, int newType) {
        if (x >= 0 && x < width && y >= 0 && y < height)
            mapArray[x][y] = newType;
    }

    /**
     * Gets the tile type at a specific coordinate.
     *
     * @param x The x-coordinate.
     * @param y The y-coordinate.
     * @return The tile type.
     */
    public int getType(int x, int y) {
        if (x < 0 || x >= width || y < 0 || y >= height)
            return WALL;
        return mapArray[x][y];
    }

    /**
     * Gets the width of the maze.
     *
     * @return The width.
     */
    public int getWidth() { return width; }

    /**
     * Gets the height of the maze.
     *
     * @return The height.
     */
    public int getHeight() { return height; }

    /**
     * Gets the entry point of the maze.
     *
     * @return The entry point vector.
     */
    public Vector2 getEntryPoint() { return entryPoint; }

    /**
     * Gets the exit point of the maze.
     *
     * @return The exit point vector.
     */
    public Vector2 getExitPoint() { return exitPoint; }
}
