package com.duitku.app.ui;

import java.util.HashMap;
import java.util.Map;

/** English / Bahasa Malaysia strings from the prototype's i18n dictionary. */
public final class I18n {

    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> MS = new HashMap<>();

    static {
        en("greeting", "Good afternoon, Amirul");
        en("nav_home", "Home");
        en("nav_tx", "History");
        en("nav_reports", "Reports");
        en("nav_budgets", "Budgets");
        en("nav_more", "More");
        en("fab", "Add");
        en("total_balance", "Total Net Balance");
        en("income_mo", "This Month Income");
        en("expense_mo", "This Month Expense");
        en("wallets", "My Wallets");
        en("active", "active");
        en("budget_health", "Monthly Budget Health");
        en("spent", "Spent");
        en("limit", "Limit");
        en("smart_insight", "Smart Spending Insight");
        en("insight_text", "Your weekend daily spending averages RM 128.95 vs RM 47.85 on weekdays (+169%). Cooking at home on Sundays could save ~RM 240/mo.");
        en("upcoming_bills", "Upcoming Bills");
        en("auto_recurring", "Auto-recurring");
        en("mark_paid", "Mark Paid");
        en("paid", "Paid");
        en("recent_tx", "Recent Transactions");
        en("see_all", "See All");
        en("search_ph", "Search Makan, #tags, wallet...");
        en("filter_all", "All");
        en("filter_expense", "Expense");
        en("filter_income", "Income");
        en("no_tx", "No matching transactions found.");
        en("deleted", "Transaction deleted");
        en("undo", "UNDO");
        en("added", "Saved");
        en("cat_breakdown", "Category Breakdown");
        en("cat_budgets", "Category Budgets (Alert @ 80%)");
        en("inc_vs_exp", "Income vs Expense (4 Mo)");
        en("income", "Income");
        en("expense", "Expense");
        en("debts_title", "Debts (Lent & Borrowed)");
        en("lent", "LENT");
        en("borrowed", "BORROWED");
        en("due", "Due");
        en("paid_amt", "Paid");
        en("goals_title", "Savings Goals");
        en("security_backup", "Security, Notifications & Export");
        en("pin_title", "PIN & Biometric App Lock");
        en("pin_sub", "Active • Locks after 60s in background");
        en("on", "ON");
        en("export_title", "Export CSV, Excel & PDF");
        en("export_sub", "LHDN tax-ready category summary");
        en("backup_title", "Local Backup & Restore");
        en("backup_sub", "100% offline SQLite snapshot");
        en("save_tx", "Save Transaction");
        en("myr_sen", "MYR • Sen Keypad");
        en("category_wallet", "Category & Wallet");
        en("note_hint", "Add note or #tag (e.g. Nasi Lemak #breakfast)");
        en("template_note", "Kopi Ais + Roti Bakar #template");
        en("expense_type", "Expense");
        en("income_type", "Income");
        en("transfer_type", "Transfer");
        en("setup_title", "3-Step Setup");
        en("setup_sub", "Currency, first wallet, PIN & biometric preview");
        en("enter_amount", "Enter an amount in sen first");
        en("save_error", "Unable to save. Try again.");
        en("setup_done", "DuitKu setup complete!");
        en("toast_pin", "Biometric & 6-digit PIN Lock enabled (Auto-lock: 1 min)");
        en("toast_export", "Exported DuitKu_Dec2026.csv & PDF report!");
        en("toast_backup", "Encrypted local SQLite backup saved to Downloads");

        ms("greeting", "Selamat petang, Amirul");
        ms("nav_home", "Utama");
        ms("nav_tx", "Rekod");
        ms("nav_reports", "Laporan");
        ms("nav_budgets", "Bajet");
        ms("nav_more", "Lagi");
        ms("fab", "Tambah");
        ms("total_balance", "Jumlah Baki Bersih");
        ms("income_mo", "Pendapatan Bulan Ini");
        ms("expense_mo", "Perbelanjaan Bulan Ini");
        ms("wallets", "Dompet Saya");
        ms("active", "aktif");
        ms("budget_health", "Status Bajet Bulanan");
        ms("spent", "Belanja");
        ms("limit", "Had");
        ms("smart_insight", "Tip Pintar Perbelanjaan");
        ms("insight_text", "Purata belanja hujung minggu anda ialah RM 128.95/hari berbanding RM 47.85 pada hari bekerja (+169%). Masak di rumah pada Ahad boleh jimat ~RM 240/bulan.");
        ms("upcoming_bills", "Bil Akan Datang");
        ms("auto_recurring", "Auto-berulang");
        ms("mark_paid", "Tandakan Dibayar");
        ms("paid", "Dibayar");
        ms("recent_tx", "Transaksi Terkini");
        ms("see_all", "Lihat Semua");
        ms("search_ph", "Cari Makan, #tag, dompet...");
        ms("filter_all", "Semua");
        ms("filter_expense", "Belanja");
        ms("filter_income", "Masuk");
        ms("no_tx", "Tiada transaksi sepadan.");
        ms("deleted", "Transaksi dipadam");
        ms("undo", "BATAL");
        ms("added", "Disimpan");
        ms("cat_breakdown", "Pecahan Kategori");
        ms("cat_budgets", "Bajet Kategori (Amaran @ 80%)");
        ms("inc_vs_exp", "Pendapatan vs Belanja (4 Bln)");
        ms("income", "Pendapatan");
        ms("expense", "Belanja");
        ms("debts_title", "Hutang (Beri & Pinjam)");
        ms("lent", "DIBERI");
        ms("borrowed", "DIPINJAM");
        ms("due", "Tarikh");
        ms("paid_amt", "Dibayar");
        ms("goals_title", "Sasaran Simpanan");
        ms("security_backup", "Keselamatan, Notifikasi & Eksport");
        ms("pin_title", "Kunci PIN & Biometrik");
        ms("pin_sub", "Aktif • Dikunci selepas 60s di latar belakang");
        ms("on", "HIDUP");
        ms("export_title", "Eksport CSV, Excel & PDF");
        ms("export_sub", "Ringkasan kategori sedia LHDN");
        ms("backup_title", "Sandaran & Pulih Setempat");
        ms("backup_sub", "Snapshot SQLite 100% luar talian");
        ms("save_tx", "Simpan Transaksi");
        ms("myr_sen", "MYR • Papan Kekunci Sen");
        ms("category_wallet", "Kategori & Dompet");
        ms("note_hint", "Tambah nota atau #tag (cth. Nasi Lemak #sarapan)");
        ms("template_note", "Kopi Ais + Roti Bakar #templat");
        ms("expense_type", "Belanja");
        ms("income_type", "Masuk");
        ms("transfer_type", "Pindah");
        ms("setup_title", "Persediaan 3 Langkah");
        ms("setup_sub", "Mata wang, dompet pertama, pratonton PIN & biometrik");
        ms("enter_amount", "Masukkan jumlah dalam sen dahulu");
        ms("save_error", "Tidak dapat menyimpan. Cuba lagi.");
        ms("setup_done", "Persediaan DuitKu selesai!");
        ms("toast_pin", "Kunci Biometrik & PIN 6 digit dihidupkan (Auto-kunci: 1 min)");
        ms("toast_export", "DuitKu_Dec2026.csv & laporan PDF dieksport!");
        ms("toast_backup", "Sandaran SQLite setempat disimpan ke Downloads");
    }

    private static void en(String key, String value) {
        EN.put(key, value);
    }

    private static void ms(String key, String value) {
        MS.put(key, value);
    }

    public static String t(String lang, String key) {
        Map<String, String> table = "ms".equals(lang) ? MS : EN;
        String value = table.get(key);
        if (value == null) {
            value = EN.get(key);
        }
        return value == null ? key : value;
    }
}
