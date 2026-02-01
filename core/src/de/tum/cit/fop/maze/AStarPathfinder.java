package de.tum.cit.fop.maze;

import java.util.*;

public class AStarPathfinder {
    private static PathNode[][] nodeGrid;
    private static int currentSearchId = 0;
    private static final int[][] DIRS = {{0, 1}, {0, -1}, {1, 0}, {-1, 0}};

    // Overload for convenience/legacy (allocates list)
    public static List<PathNode> findPath(MazeMap map, int startX, int startY, int endX, int endY) {
        List<PathNode> path = new ArrayList<>();
        findPath(map, startX, startY, endX, endY, path);
        return path;
    }

    // Zero-allocation version
    public static void findPath(MazeMap map, int startX, int startY, int endX, int endY, List<PathNode> outPath) {
        outPath.clear();
        int width = map.getWidth();
        int height = map.getHeight();

        // Initialize or resize grid if necessary
        if (nodeGrid == null || nodeGrid.length != width || nodeGrid[0].length != height) {
            nodeGrid = new PathNode[width][height];
            for (int x = 0; x < width; x++) {
                for (int y = 0; y < height; y++) {
                    nodeGrid[x][y] = new PathNode(x, y);
                }
            }
        }

        currentSearchId++; // New search session

        // Bounds check for start/end
        if (!isValid(startX, startY, width, height) || !isValid(endX, endY, width, height)) {
            return;
        }

        PathNode startNode = getNode(startX, startY);
        PathNode endNode = getNode(endX, endY);

        PriorityQueue<PathNode> openSet = new PriorityQueue<>(Comparator.comparingDouble(PathNode::fCost));

        startNode.gCost = 0;
        startNode.hCost = heuristic(startNode, endNode);
        startNode.inOpen = true;
        openSet.add(startNode);

        while (!openSet.isEmpty()) {
            PathNode current = openSet.poll();
            current.inOpen = false; // Removed from queue
            current.closed = true;  // Mark as visited/closed

            if (current == endNode) {
                reconstructPath(current, outPath);
                return;
            }

            for (int[] dir : DIRS) {
                int nx = current.x + dir[0];
                int ny = current.y + dir[1];

                if (isValid(nx, ny, width, height) && map.getType(nx, ny) != MazeMap.WALL) {
                    PathNode neighbour = getNode(nx, ny);

                    if (neighbour.closed) continue;

                    float tentativeG = current.gCost + 1;

                    if (tentativeG < neighbour.gCost) {
                        neighbour.parent = current;
                        neighbour.gCost = tentativeG;
                        neighbour.hCost = heuristic(neighbour, endNode);

                        if (!neighbour.inOpen) {
                            neighbour.inOpen = true;
                            openSet.add(neighbour);
                        } else {
                            openSet.remove(neighbour);
                            openSet.add(neighbour);
                        }
                    }
                }
            }
        }
    }

    private static PathNode getNode(int x, int y) {
        PathNode node = nodeGrid[x][y];
        if (node.searchId != currentSearchId) {
            node.reset(currentSearchId);
        }
        return node;
    }

    private static boolean isValid(int x, int y, int width, int height) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    private static float heuristic(PathNode a, PathNode b) {
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    private static void reconstructPath(PathNode node, List<PathNode> outPath) {
        while (node != null) {
            outPath.add(node);
            node = node.parent;
        }
        Collections.reverse(outPath);
    }
}
