package com.duitku.app.model;

public class Wallet {
    public final long id;
    public final String name;
    public final String kind;
    public final long balanceSen;

    public Wallet(long id, String name, String kind, long balanceSen) {
        this.id = id;
        this.name = name;
        this.kind = kind;
        this.balanceSen = balanceSen;
    }
}
