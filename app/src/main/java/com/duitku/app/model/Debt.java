package com.duitku.app.model;

public class Debt {
    public final long id;
    public final String person;
    public final String kind;
    public final long totalSen;
    public final long paidSen;
    public final String due;

    public Debt(long id, String person, String kind, long totalSen, long paidSen, String due) {
        this.id = id;
        this.person = person;
        this.kind = kind;
        this.totalSen = totalSen;
        this.paidSen = paidSen;
        this.due = due;
    }

    public long remainingSen() {
        return totalSen - paidSen;
    }
}
