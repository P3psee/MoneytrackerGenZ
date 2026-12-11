package com.duitku.app.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.duitku.app.model.Bill;
import com.duitku.app.model.CategoryInfo;
import com.duitku.app.model.Debt;
import com.duitku.app.model.Goal;
import com.duitku.app.model.TransactionItem;
import com.duitku.app.model.Wallet;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "duitku.db";
    private static final int DB_VERSION = 2;
    private static final SimpleDateFormat ISO =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US);
    private static final SimpleDateFormat MONTH =
            new SimpleDateFormat("yyyy-MM", Locale.US);

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE wallets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "kind TEXT NOT NULL, opening_balance_sen INTEGER NOT NULL DEFAULT 0)");
        db.execSQL("CREATE TABLE categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL UNIQUE, " +
                "kind TEXT NOT NULL)");
        db.execSQL("CREATE TABLE transactions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, type TEXT NOT NULL, " +
                "amount_sen INTEGER NOT NULL CHECK(amount_sen > 0), " +
                "category TEXT NOT NULL, wallet_id INTEGER NOT NULL, note TEXT, " +
                "transaction_date TEXT NOT NULL, " +
                "FOREIGN KEY(wallet_id) REFERENCES wallets(id))");
        db.execSQL("CREATE TABLE budgets (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, category TEXT NOT NULL, " +
                "limit_sen INTEGER NOT NULL, month_key TEXT NOT NULL)");
        db.execSQL("CREATE TABLE debts (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, person TEXT NOT NULL, " +
                "kind TEXT NOT NULL, total_sen INTEGER NOT NULL, " +
                "paid_sen INTEGER NOT NULL DEFAULT 0, due_date TEXT)");
        db.execSQL("CREATE TABLE savings_goals (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL, " +
                "target_sen INTEGER NOT NULL, saved_sen INTEGER NOT NULL DEFAULT 0, " +
                "deadline TEXT)");
        db.execSQL("CREATE TABLE upcoming_bills (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, title TEXT NOT NULL, " +
                "amount_sen INTEGER NOT NULL, due_date TEXT, " +
                "paid INTEGER NOT NULL DEFAULT 0, category TEXT NOT NULL DEFAULT 'bills', " +
                "wallet_id INTEGER NOT NULL DEFAULT 1)");

        seed(db);
    }

    private void seed(SQLiteDatabase db) {
        insertWallet(db, "Maybank MAE", "bank", 485040L);
        insertWallet(db, "Touch 'n Go", "ewallet", 34280L);
        insertWallet(db, "Cash (Tunai)", "cash", 21500L);
        insertWallet(db, "CIMB Visa", "credit", -64020L);

        for (CategoryInfo info : CategoryInfo.all()) {
            ContentValues v = new ContentValues();
            v.put("name", info.key);
            v.put("kind", "salary".equals(info.key) ? "income" : "expense");
            db.insert("categories", null, v);
        }

        String month = MONTH.format(new Date());
        for (CategoryInfo info : CategoryInfo.all()) {
            if (info.budgetSen > 0L) {
                ContentValues b = new ContentValues();
                b.put("category", info.key);
                b.put("limit_sen", info.budgetSen);
                b.put("month_key", month);
                db.insert("budgets", null, b);
            }
        }

        Calendar now = Calendar.getInstance();
        Calendar dec2 = (Calendar) now.clone();
        dec2.set(Calendar.MONTH, Calendar.DECEMBER);
        dec2.set(Calendar.DAY_OF_MONTH, 2);
        dec2.set(Calendar.HOUR_OF_DAY, 10);
        dec2.set(Calendar.MINUTE, 12);
        dec2.set(Calendar.SECOND, 0);
        if (dec2.after(now)) dec2.add(Calendar.YEAR, -1);

        Calendar dec1 = (Calendar) dec2.clone();
        dec1.set(Calendar.DAY_OF_MONTH, 1);
        dec1.set(Calendar.HOUR_OF_DAY, 9);
        dec1.set(Calendar.MINUTE, 0);

        Calendar lastSat = (Calendar) now.clone();
        int back = (lastSat.get(Calendar.DAY_OF_WEEK) - Calendar.SATURDAY + 7) % 7;
        lastSat.add(Calendar.DAY_OF_YEAR, -back);
        lastSat.set(Calendar.HOUR_OF_DAY, 20);
        lastSat.set(Calendar.MINUTE, 45);
        lastSat.set(Calendar.SECOND, 0);

        Calendar yesterday = (Calendar) now.clone();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        yesterday.set(Calendar.HOUR_OF_DAY, 18);
        yesterday.set(Calendar.MINUTE, 20);
        yesterday.set(Calendar.SECOND, 0);

        Calendar today0840 = (Calendar) now.clone();
        today0840.set(Calendar.HOUR_OF_DAY, 8);
        today0840.set(Calendar.MINUTE, 40);
        today0840.set(Calendar.SECOND, 0);

        Calendar today1315 = (Calendar) now.clone();
        today1315.set(Calendar.HOUR_OF_DAY, 13);
        today1315.set(Calendar.MINUTE, 15);
        today1315.set(Calendar.SECOND, 0);

        // Insert oldest first so ORDER BY id DESC shows the prototype order 101..106.
        addSeedTx(db, "expense", 12900L, "bills", 1L, "Unifi Fibre 300Mbps", iso(dec2));
        addSeedTx(db, "income", 580000L, "salary", 1L, "Monthly Salary Credit", iso(dec1));
        addSeedTx(db, "expense", 8900L, "makan", 4L, "Family Dinner Ikan Bakar #weekend", iso(lastSat));
        addSeedTx(db, "expense", 16890L, "groceries", 1L, "Jaya Grocer Putrajaya #weekly", iso(yesterday));
        addSeedTx(db, "expense", 4800L, "transport", 1L, "PETRONAS RON95 #fuel", iso(today0840));
        addSeedTx(db, "expense", 1450L, "makan", 2L, "Nasi Kandar Pelita #lunch", iso(today1315));

        ContentValues b1 = new ContentValues();
        b1.put("title", "TNB Electricity");
        b1.put("due_date", "Due in 3 days (10 Dec)");
        b1.put("amount_sen", 14250L);
        b1.put("paid", 0);
        b1.put("category", "bills");
        b1.put("wallet_id", 1L);
        db.insert("upcoming_bills", null, b1);

        ContentValues b2 = new ContentValues();
        b2.put("title", "CelcomDigi Postpaid");
        b2.put("due_date", "Due in 7 days (14 Dec)");
        b2.put("amount_sen", 6800L);
        b2.put("paid", 0);
        b2.put("category", "bills");
        b2.put("wallet_id", 2L);
        db.insert("upcoming_bills", null, b2);

        insertDebt(db, "Hafiz (Office)", "lent", 15000L, 10000L, "15 Dec");
        insertDebt(db, "Aisyah", "borrowed", 8000L, 0L, "20 Dec");

        insertGoal(db, "Tabung Haji / Umrah", 1500000L, 975000L, "Aug 2027");
        insertGoal(db, "Emergency Fund (6 Mo)", 1800000L, 1260000L, "Dec 2026");
    }

    private void insertWallet(SQLiteDatabase db, String name, String kind, long balanceSen) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("kind", kind);
        v.put("opening_balance_sen", balanceSen);
        db.insert("wallets", null, v);
    }

    private void addSeedTx(SQLiteDatabase db, String type, long amountSen, String category,
                           long walletId, String note, String date) {
        ContentValues v = new ContentValues();
        v.put("type", type);
        v.put("amount_sen", amountSen);
        v.put("category", category);
        v.put("wallet_id", walletId);
        v.put("note", note);
        v.put("transaction_date", date);
        db.insert("transactions", null, v);
    }

    private void insertDebt(SQLiteDatabase db, String person, String kind,
                            long totalSen, long paidSen, String due) {
        ContentValues v = new ContentValues();
        v.put("person", person);
        v.put("kind", kind);
        v.put("total_sen", totalSen);
        v.put("paid_sen", paidSen);
        v.put("due_date", due);
        db.insert("debts", null, v);
    }

    private void insertGoal(SQLiteDatabase db, String name, long targetSen,
                            long savedSen, String deadline) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("target_sen", targetSen);
        v.put("saved_sen", savedSen);
        v.put("deadline", deadline);
        db.insert("savings_goals", null, v);
    }

    private static String iso(Calendar calendar) {
        return ISO.format(calendar.getTime());
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            try {
                db.execSQL("ALTER TABLE upcoming_bills ADD COLUMN category TEXT NOT NULL DEFAULT 'bills'");
            } catch (Exception ignored) {
                // Column already present.
            }
            try {
                db.execSQL("ALTER TABLE upcoming_bills ADD COLUMN wallet_id INTEGER NOT NULL DEFAULT 1");
            } catch (Exception ignored) {
                // Column already present.
            }
            // Version 1 derived balances from opening_balance_sen plus transactions.
            // Version 2 treats opening_balance_sen as the live balance, so fold the
            // old transaction effect into it once to keep existing totals stable.
            try {
                db.execSQL("UPDATE wallets SET opening_balance_sen = opening_balance_sen + " +
                        "COALESCE((SELECT SUM(CASE WHEN t.type='income' THEN t.amount_sen " +
                        "ELSE -t.amount_sen END) FROM transactions t " +
                        "WHERE t.wallet_id = wallets.id), 0)");
            } catch (Exception ignored) {
                // Older schema without wallet_id; nothing to migrate.
            }
        }
    }

    // ---------------------------------------------------------------- wallets

    public ArrayList<Wallet> getWallets() {
        ArrayList<Wallet> wallets = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,name,kind,opening_balance_sen FROM wallets ORDER BY id", null)) {
            while (c.moveToNext()) {
                wallets.add(new Wallet(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3)));
            }
        }
        return wallets;
    }

    public long getNetBalanceSen() {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(opening_balance_sen),0) FROM wallets", null)) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    private void adjustWallet(SQLiteDatabase db, long walletId, long deltaSen) {
        db.execSQL("UPDATE wallets SET opening_balance_sen = opening_balance_sen + ? WHERE id=?",
                new Object[]{deltaSen, walletId});
    }

    public ArrayList<String> getWalletNames() {
        ArrayList<String> names = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT name FROM wallets ORDER BY id", null)) {
            while (c.moveToNext()) names.add(c.getString(0));
        }
        return names;
    }

    public long getWalletIdByName(String name) {
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM wallets WHERE name=?", new String[]{name})) {
            return c.moveToFirst() ? c.getLong(0) : 1L;
        }
    }

    // ----------------------------------------------------------- transactions

    public ArrayList<TransactionItem> getTransactions() {
        ArrayList<TransactionItem> items = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT t.id,t.type,t.amount_sen,t.category,t.wallet_id,w.name,t.note,t.transaction_date " +
                "FROM transactions t JOIN wallets w ON w.id=t.wallet_id ORDER BY t.id DESC", null)) {
            while (c.moveToNext()) {
                items.add(new TransactionItem(c.getLong(0), c.getString(1), c.getLong(2),
                        c.getString(3), c.getLong(4), c.getString(5), c.getString(6), c.getString(7)));
            }
        }
        return items;
    }

    public long addTransaction(String type, long amountSen, String category,
                               long walletId, String note) {
        ContentValues v = new ContentValues();
        v.put("type", type);
        v.put("amount_sen", amountSen);
        v.put("category", category);
        v.put("wallet_id", walletId);
        v.put("note", note == null ? "" : note);
        v.put("transaction_date", ISO.format(new Date()));
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert("transactions", null, v);
        if (id != -1L) {
            adjustWallet(db, walletId, "income".equals(type) ? amountSen : -amountSen);
        }
        return id;
    }

    public boolean deleteTransaction(TransactionItem tx) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete("transactions", "id=?", new String[]{String.valueOf(tx.id)});
        if (rows > 0) {
            adjustWallet(db, tx.walletId, "income".equals(tx.type) ? -tx.amountSen : tx.amountSen);
        }
        return rows > 0;
    }

    public boolean restoreTransaction(TransactionItem tx) {
        ContentValues v = new ContentValues();
        v.put("id", tx.id);
        v.put("type", tx.type);
        v.put("amount_sen", tx.amountSen);
        v.put("category", tx.category);
        v.put("wallet_id", tx.walletId);
        v.put("note", tx.note == null ? "" : tx.note);
        v.put("transaction_date", tx.date);
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert("transactions", null, v);
        if (id != -1L) {
            adjustWallet(db, tx.walletId, "income".equals(tx.type) ? tx.amountSen : -tx.amountSen);
        }
        return id != -1L;
    }

    public long getMonthTotal(String type) {
        String month = MONTH.format(new Date());
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount_sen),0) FROM transactions " +
                "WHERE type=? AND substr(transaction_date,1,7)=?",
                new String[]{type, month})) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    public long getCategorySpentSen(String category) {
        String month = MONTH.format(new Date());
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(amount_sen),0) FROM transactions " +
                "WHERE type='expense' AND category=? AND substr(transaction_date,1,7)=?",
                new String[]{category, month})) {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        }
    }

    // ---------------------------------------------------------------- budgets

    public long getBudgetSen(String category) {
        String month = MONTH.format(new Date());
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT limit_sen FROM budgets WHERE category=? AND month_key=? LIMIT 1",
                new String[]{category, month})) {
            if (c.moveToFirst()) return c.getLong(0);
        }
        return CategoryInfo.get(category).budgetSen;
    }

    public long getTotalBudgetSen() {
        String month = MONTH.format(new Date());
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT COALESCE(SUM(limit_sen),0) FROM budgets WHERE month_key=?",
                new String[]{month})) {
            long total = c.moveToFirst() ? c.getLong(0) : 0L;
            return total > 0L ? total : 320000L;
        }
    }

    // ------------------------------------------------------------------ bills

    public ArrayList<Bill> getBills() {
        ArrayList<Bill> bills = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT b.id,b.title,b.due_date,b.amount_sen,b.category,b.wallet_id,w.name,b.paid " +
                "FROM upcoming_bills b LEFT JOIN wallets w ON w.id=b.wallet_id " +
                "ORDER BY b.id", null)) {
            while (c.moveToNext()) {
                bills.add(new Bill(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3),
                        c.getString(4), c.getLong(5), c.getString(6), c.getInt(7) == 1));
            }
        }
        return bills;
    }

    /** Marks a bill paid and posts the matching expense transaction. */
    public Bill markBillPaid(long billId) {
        Bill bill = null;
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT b.id,b.title,b.due_date,b.amount_sen,b.category,b.wallet_id,w.name,b.paid " +
                "FROM upcoming_bills b LEFT JOIN wallets w ON w.id=b.wallet_id WHERE b.id=?",
                new String[]{String.valueOf(billId)})) {
            if (c.moveToFirst()) {
                bill = new Bill(c.getLong(0), c.getString(1), c.getString(2), c.getLong(3),
                        c.getString(4), c.getLong(5), c.getString(6), c.getInt(7) == 1);
            }
        }
        if (bill == null || bill.paid) {
            return null;
        }
        ContentValues paid = new ContentValues();
        paid.put("paid", 1);
        getWritableDatabase().update("upcoming_bills", paid, "id=?",
                new String[]{String.valueOf(billId)});
        addTransaction("expense", bill.amountSen, bill.category, bill.walletId,
                bill.title + " (Auto-Bill)");
        return bill;
    }

    // ----------------------------------------------------------- debts, goals

    public ArrayList<Debt> getDebts() {
        ArrayList<Debt> debts = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,person,kind,total_sen,paid_sen,due_date FROM debts ORDER BY id", null)) {
            while (c.moveToNext()) {
                debts.add(new Debt(c.getLong(0), c.getString(1), c.getString(2),
                        c.getLong(3), c.getLong(4), c.getString(5)));
            }
        }
        return debts;
    }

    public ArrayList<Goal> getGoals() {
        ArrayList<Goal> goals = new ArrayList<>();
        try (Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,name,target_sen,saved_sen,deadline FROM savings_goals ORDER BY id", null)) {
            while (c.moveToNext()) {
                goals.add(new Goal(c.getLong(0), c.getString(1), c.getLong(2),
                        c.getLong(3), c.getString(4)));
            }
        }
        return goals;
    }

    // ---------------------------------------------------------------- helpers

    public static String formatRM(long sen) {
        boolean negative = sen < 0;
        long abs = Math.abs(sen);
        return (negative ? "-" : "") + String.format(Locale.US, "%,d.%02d", abs / 100, abs % 100);
    }

    public static String formatRM(long sen, boolean showSign) {
        return (showSign && sen > 0 ? "+" : "") + formatRM(sen);
    }

    /** Converts stored ISO dates into the prototype's friendly labels. */
    public static String displayDate(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return "";
        }
        Date date;
        try {
            date = ISO.parse(raw);
        } catch (ParseException e) {
            return raw;
        }
        if (date == null) {
            return raw;
        }
        Calendar then = Calendar.getInstance();
        then.setTime(date);
        Calendar now = Calendar.getInstance();

        String time = new SimpleDateFormat("h:mm a", Locale.US).format(date);
        if (sameDay(then, now)) {
            return "Today, " + time;
        }
        Calendar yesterday = (Calendar) now.clone();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);
        if (sameDay(then, yesterday)) {
            return "Yesterday, " + time;
        }
        long diff = now.getTimeInMillis() - then.getTimeInMillis();
        if (diff >= 0L && diff < 7L * 24L * 60L * 60L * 1000L) {
            return new SimpleDateFormat("EEE", Locale.US).format(date) + ", " + time;
        }
        return new SimpleDateFormat("d MMM", Locale.US).format(date) + ", " + time;
    }

    private static boolean sameDay(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.MONTH) == b.get(Calendar.MONTH)
                && a.get(Calendar.DAY_OF_MONTH) == b.get(Calendar.DAY_OF_MONTH);
    }
}
