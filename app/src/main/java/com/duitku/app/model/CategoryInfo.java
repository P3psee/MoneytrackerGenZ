package com.duitku.app.model;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/** Category metadata mirrored from the prototype's state.categories map. */
public final class CategoryInfo {

    public static final String[] EXPENSE_KEYS = {"makan", "transport", "groceries", "bills", "shopping"};
    public static final String[] INCOME_KEYS = {"salary", "makan"};

    private static final Map<String, CategoryInfo> ALL = new LinkedHashMap<>();

    public final String key;
    public final String en;
    public final String ms;
    public final String emoji;
    public final int color;
    public final long budgetSen;

    private CategoryInfo(String key, String en, String ms, String emoji, int color, long budgetSen) {
        this.key = key;
        this.en = en;
        this.ms = ms;
        this.emoji = emoji;
        this.color = color;
        this.budgetSen = budgetSen;
    }

    static {
        add(new CategoryInfo("makan", "Makan & Minum", "Makan & Minum", "\uD83C\uDF5C", 0xFF059669, 90000L));
        add(new CategoryInfo("transport", "Transport & Tol", "Pengangkutan & Tol", "\uD83D\uDE97", 0xFF0284C7, 55000L));
        add(new CategoryInfo("groceries", "Groceries (Barang Dapur)", "Barang Dapur", "\uD83D\uDED2", 0xFFD97706, 65000L));
        add(new CategoryInfo("bills", "Bills & Utilities", "Bil & Utiliti", "\u26A1", 0xFF7C3AED, 60000L));
        add(new CategoryInfo("shopping", "Shopping", "Beli-belah", "\uD83C\uDFF7", 0xFFDB2777, 50000L));
        add(new CategoryInfo("salary", "Salary (Gaji)", "Gaji Bulanan", "\uD83D\uDCBC", 0xFF006C4C, 0L));
    }

    private static void add(CategoryInfo info) {
        ALL.put(info.key, info);
    }

    public String label(String lang) {
        return "ms".equals(lang) ? ms : en;
    }

    public String shortLabel(String lang) {
        String value = label(lang);
        int space = value.indexOf(' ');
        return space > 0 ? value.substring(0, space) : value;
    }

    public static Collection<CategoryInfo> all() {
        return ALL.values();
    }

    /**
     * Resolves a stored key. Older DuitKu databases stored display names
     * ("Makan", "Transport"...) so those are matched too.
     */
    public static CategoryInfo get(String keyOrLabel) {
        if (keyOrLabel == null) {
            return ALL.get("makan");
        }
        CategoryInfo direct = ALL.get(keyOrLabel);
        if (direct != null) {
            return direct;
        }
        String needle = keyOrLabel.toLowerCase(Locale.US);
        for (CategoryInfo info : ALL.values()) {
            if (info.en.toLowerCase(Locale.US).equals(needle)
                    || info.ms.toLowerCase(Locale.US).equals(needle)
                    || info.en.toLowerCase(Locale.US).startsWith(needle)
                    || needle.startsWith(info.key)) {
                return info;
            }
        }
        return ALL.get("makan");
    }
}
