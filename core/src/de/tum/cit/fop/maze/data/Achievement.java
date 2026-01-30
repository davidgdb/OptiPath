package de.tum.cit.fop.maze.data;

import de.tum.cit.fop.maze.utils.GameEventType;

public class Achievement {
    public String id;
    public String name;
    public String description;
    public GameEventType type;
    public int target;

    public int progress = 0;
    public boolean unlocked = false;
}
