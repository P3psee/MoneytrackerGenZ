package com.duitku.app.model;

public class Bill {
    public final long id;
    public final String title;
    public final String due;
    public final long amountSen;
    public final String category;
    public final long walletId;
    public final String walletName;
    public final boolean paid;

    public Bill(long id, String title, String due, long amountSen, String category,
                long walletId, String walletName, boolean paid) {
        this.id = id;
        this.title = title;
        this.due = due;
        this.amountSen = amountSen;
        this.category = category;
        this.walletId = walletId;
        this.walletName = walletName;
        this.paid = paid;
    }
}
