package de.tum.cit.fop.maze;

import java.util.*;

public class AStarPathfinder {
    public static List<PathNode> findPath(MazeMap map, int startX, int startY, int endX, int endY) {
        PathNode start = new PathNode(startX, startY);
        PathNode end = new PathNode(endX, endY);

        PriorityQueue<PathNode> upcoming = new PriorityQueue<>(Comparator.comparing(PathNode::fCost));
        Set<PathNode> visited = new HashSet<>();

        start.gCost = 0;
        start.hCost = heuristic(start, end);
        upcoming.add(start);

        while(!upcoming.isEmpty()) {
            PathNode current = upcoming.poll();

            if(current.equals(end)) return reconstructPath(current);
            visited.add(current);

            for(PathNode neighbour : getNeighbours(current, map)){
                if(visited.contains(neighbour)) continue;

                float tentativeG = current.gCost + 1;
                boolean inOpen = upcoming.contains(neighbour);
                if(!inOpen || tentativeG < neighbour.gCost) {
                    neighbour.parent = current;
                    neighbour.gCost = tentativeG;
                    neighbour.hCost = heuristic(neighbour, end);

                    if(!inOpen) upcoming.add(neighbour);
                }
            }
        }
        return Collections.emptyList();
    }

    private static float heuristic(PathNode a, PathNode b){
        return Math.abs(a.x - b.x) + Math.abs(a.y - b.y);
    }

    private static List<PathNode> getNeighbours(PathNode node, MazeMap map){
        List<PathNode> neighbours = new ArrayList<>();

        int[][] dirs = new int[][]{{0, 1}, {0, -1}, {1, 0}, {-1, 0}};
        for(int[] dir : dirs){
            int nx = node.x + dir[0];
            int ny = node.y + dir[1];

            if(map.getType(nx, ny) != MazeMap.WALL) neighbours.add(new PathNode(nx, ny));
        }
        return neighbours;
    }

    private static List<PathNode> reconstructPath(PathNode node){
        List<PathNode> path = new ArrayList<>();
        while(node != null){
            path.add(node);
            node = node.parent;
        }
        Collections.reverse(path);
        return path;
    }
}
