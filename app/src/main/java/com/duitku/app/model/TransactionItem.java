package com.duitku.app.model;

public class TransactionItem {
    public final long id;
    public final String type;
    public final long amountSen;
    public final String category;
    public final long walletId;
    public final String wallet;
    public final String note;
    public final String date;

    public TransactionItem(long id, String type, long amountSen, String category,
                           long walletId, String wallet, String note, String date) {
        this.id = id;
        this.type = type;
        this.amountSen = amountSen;
        this.category = category;
        this.walletId = walletId;
        this.wallet = wallet;
        this.note = note;
        this.date = date;
    }
}
