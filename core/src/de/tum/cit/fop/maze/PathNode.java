package de.tum.cit.fop.maze;

import java.util.Objects;

public class PathNode {
    public int x, y;
    public float gCost;
    public float hCost;
    public PathNode parent;

    public PathNode(int x, int y) {
        this.x = x;
        this.y = y;
    }

    public float fCost(){
        return gCost + hCost;
    }

    @Override
    public boolean equals(Object o) {
        if(!(o instanceof PathNode)) return false;
        PathNode p = (PathNode) o;
        return this.x == p.x && this.y == p.y;
    }

    @Override
    public int hashCode() {
        return Objects.hash(x, y);
    }

}
