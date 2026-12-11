package com.duitku.app.model;

public class Goal {
    public final long id;
    public final String name;
    public final long targetSen;
    public final long savedSen;
    public final String deadline;

    public Goal(long id, String name, long targetSen, long savedSen, String deadline) {
        this.id = id;
        this.name = name;
        this.targetSen = targetSen;
        this.savedSen = savedSen;
        this.deadline = deadline;
    }

    public int percent() {
        if (targetSen <= 0) {
            return 0;
        }
        return (int) Math.round(savedSen * 100.0 / targetSen);
    }
}
