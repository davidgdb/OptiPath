package de.tum.cit.fop.maze;

public class PathNode {
    public int x, y;
    public float gCost;
    public float hCost;
    public PathNode parent;
    
    // Optimization fields
    public int searchId;
    public boolean closed;
    public boolean inOpen;

    public PathNode(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public float fCost(){
        return gCost + hCost;
    }
    
    public void reset(int currentSearchId) {
        this.searchId = currentSearchId;
        this.gCost = Float.MAX_VALUE;
        this.hCost = 0;
        this.parent = null;
        this.closed = false;
        this.inOpen = false;
    }
}
