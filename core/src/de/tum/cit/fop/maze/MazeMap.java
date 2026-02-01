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

public class MazeMap {
    private int[][] mapArray;
    private int width;
    private int height;
    private final Vector2 entryPoint = new Vector2();
    private final Vector2 exitPoint = new Vector2();
    private Random random;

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

    // New Constructor for Procedural Generation with Seed
    public MazeMap(int width, int height, long seed) {
        this.width = width;
        this.height = height;
        this.mapArray = new int[width][height];
        this.random = new Random(seed);
        generateMaze();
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

    private void generateMaze() {
        // 1. Fill with Walls
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                mapArray[x][y] = WALL;
            }
        }

        // 2. Recursive Backtracker
        Stack<int[]> stack = new Stack<>();
        int startX = 1;
        int startY = 1;
        
        mapArray[startX][startY] = FLOOR;
        stack.push(new int[]{startX, startY});

        // Directions: Up, Right, Down, Left (Step size 2)
        int[][] dirs = {{0, 2}, {2, 0}, {0, -2}, {-2, 0}};

        while (!stack.isEmpty()) {
            int[] current = stack.peek();
            int cx = current[0];
            int cy = current[1];

            // Shuffle directions for randomness using seeded random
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

                // Check bounds (leave 1 tile border)
                if (nx > 0 && nx < width - 1 && ny > 0 && ny < height - 1) {
                    if (mapArray[nx][ny] == WALL) {
                        // Carve path (intermediate wall)
                        mapArray[cx + dir[0]/2][cy + dir[1]/2] = FLOOR;
                        // Carve target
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

        // 3. Set Entry and Exit
        // Entry is always bottom-left (safe zone)
        entryPoint.set(16, 16); 
        mapArray[1][1] = ENTRY;

        // Exit is top-right (furthest point roughly)
        // Find a valid floor tile near top-right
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

        // 4. Place Items
        placeItems();
    }

    private void placeItems() {
        // Place Key (Exactly 1)
        placeItem(KEY, 1);
        
        // Place Gun (Exactly 1)
        placeItem(GUN, 1);

        // Place other items randomly based on map size
        int area = width * height;
        int itemCount = area / 200; // Roughly 1 item per 200 tiles

        for (int i = 0; i < itemCount; i++) {
            int type = random.nextInt(5);
            switch (type) {
                case 0: placeItem(LIFE_ITEM, 1); break;
                case 1: placeItem(SPEED, 1); break;
                case 2: placeItem(SHIELD, 1); break;
                case 3: placeItem(CLOCK, 1); break;
                case 4: placeItem(MORTAR, 1); break; // Or Turret? Let's stick to items.
            }
        }
    }

    private void placeItem(int type, int count) {
        int placed = 0;
        while (placed < count) {
            int x = random.nextInt(width - 2) + 1;
            int y = random.nextInt(height - 2) + 1;

            // Ensure tile is floor and not entry/exit
            if (mapArray[x][y] == FLOOR) {
                // Also check distance from entry to avoid instant pickup
                if (Vector2.dst(x * 16, y * 16, entryPoint.x, entryPoint.y) > 64) {
                    mapArray[x][y] = type;
                    placed++;
                }
            }
        }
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