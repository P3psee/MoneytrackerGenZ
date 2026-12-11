package com.duitku.app.ui;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.duitku.app.database.DatabaseHelper;
import com.duitku.app.model.Bill;
import com.duitku.app.model.CategoryInfo;
import com.duitku.app.model.Debt;
import com.duitku.app.model.Goal;
import com.duitku.app.model.TransactionItem;
import com.duitku.app.model.Wallet;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    private static final int MATCH = ViewGroup.LayoutParams.MATCH_PARENT;
    private static final int WRAP = ViewGroup.LayoutParams.WRAP_CONTENT;

    private DatabaseHelper db;
    private SharedPreferences prefs;
    private Palette c;
    private String lang = "en";
    private boolean dark;

    private String currentTab = "home";
    private String txFilter = "all";
    private String searchQuery = "";

    private FrameLayout root;
    private FrameLayout contentHost;
    private FrameLayout overlay;
    private LinearLayout toastView;
    private TextView toastMsg;
    private TextView toastUndo;
    private TextView greetingView;
    private TextView langPill;
    private TextView themeButton;
    private TextView fabLabel;
    private final LinkedHashMap<String, NavItem> navItems = new LinkedHashMap<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Runnable toastHide;
    private TransactionItem lastDeleted;

    private static class NavItem {
        final LinearLayout container;
        final FrameLayout pill;
        final TextView icon;
        final TextView label;

        NavItem(LinearLayout container, FrameLayout pill, TextView icon, TextView label) {
            this.container = container;
            this.pill = pill;
            this.icon = icon;
            this.label = label;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("duitku", MODE_PRIVATE);
        lang = prefs.getString("lang", "en");
        dark = prefs.getBoolean("dark", false);
        c = dark ? Palette.dark() : Palette.light();
        if (savedInstanceState != null) {
            currentTab = savedInstanceState.getString("tab", "home");
            txFilter = savedInstanceState.getString("filter", "all");
            searchQuery = savedInstanceState.getString("query", "");
        }
        db = new DatabaseHelper(this);
        applySystemBars();
        buildShell();
        setContentView(root);
        installInsets();
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString("tab", currentTab);
        outState.putString("filter", txFilter);
        outState.putString("query", searchQuery);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void onBackPressed() {
        if (overlay != null && overlay.getVisibility() == View.VISIBLE) {
            closeOverlay();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (db != null) {
            db.close();
        }
    }

    private void applySystemBars() {
        Window window = getWindow();
        window.setBackgroundDrawable(new android.graphics.drawable.ColorDrawable(c.surface));
        window.setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            // Android 15+ is edge-to-edge anyway; draw behind the bars and pad the root.
            window.setDecorFitsSystemWindows(false);
            window.setStatusBarColor(Color.TRANSPARENT);
            window.setNavigationBarColor(Color.TRANSPARENT);
        } else {
            window.setStatusBarColor(c.surface);
            window.setNavigationBarColor(c.surface);
        }
        View decor = window.getDecorView();
        int flags = decor.getSystemUiVisibility();
        if (dark) {
            flags &= ~(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        } else {
            flags |= View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
        }
        decor.setSystemUiVisibility(flags);
    }

    @SuppressWarnings("deprecation")
    private void installInsets() {
        if (android.os.Build.VERSION.SDK_INT < 30) {
            return;
        }
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            android.graphics.Insets bars = insets.getInsets(
                    android.view.WindowInsets.Type.systemBars()
                            | android.view.WindowInsets.Type.ime());
            view.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        root.requestApplyInsets();
    }

    // ------------------------------------------------------------- app shell

    private void buildShell() {
        root = new FrameLayout(this);
        root.setBackgroundColor(c.surface);

        LinearLayout main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        root.addView(main, new FrameLayout.LayoutParams(MATCH, MATCH));

        main.addView(buildHeader(), new LinearLayout.LayoutParams(MATCH, WRAP));

        contentHost = new FrameLayout(this);
        main.addView(contentHost, new LinearLayout.LayoutParams(MATCH, 0, 1f));

        main.addView(buildBottomNav(), new LinearLayout.LayoutParams(MATCH, WRAP));

        FrameLayout.LayoutParams fabParams =
                new FrameLayout.LayoutParams(WRAP, dp(56), Gravity.BOTTOM | Gravity.END);
        fabParams.rightMargin = dp(16);
        fabParams.bottomMargin = dp(86);
        root.addView(buildFab(), fabParams);

        toastView = buildToast();
        FrameLayout.LayoutParams toastParams =
                new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM);
        toastParams.leftMargin = dp(16);
        toastParams.rightMargin = dp(16);
        toastParams.bottomMargin = dp(98);
        root.addView(toastView, toastParams);

        overlay = new FrameLayout(this);
        overlay.setVisibility(View.GONE);
        root.addView(overlay, new FrameLayout.LayoutParams(MATCH, MATCH));
    }

    private LinearLayout buildHeader() {
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(16), dp(10), dp(16), dp(10));
        header.setBackgroundColor(c.surface);

        LogoView logo = new LogoView(this);
        header.addView(logo, new LinearLayout.LayoutParams(dp(36), dp(36)));

        LinearLayout titles = new LinearLayout(this);
        titles.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams titlesParams =
                new LinearLayout.LayoutParams(0, WRAP, 1f);
        titlesParams.leftMargin = dp(10);
        header.addView(titles, titlesParams);

        LinearLayout titleRow = new LinearLayout(this);
        titleRow.setOrientation(LinearLayout.HORIZONTAL);
        titleRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView title = text("DuitKu", 16, c.onSurface, true);
        titleRow.addView(title, new LinearLayout.LayoutParams(WRAP, WRAP));
        View dot = new View(this);
        dot.setBackground(round(c.income, 99));
        LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(6), dp(6));
        dotParams.leftMargin = dp(6);
        titleRow.addView(dot, dotParams);
        titles.addView(titleRow, new LinearLayout.LayoutParams(MATCH, WRAP));

        greetingView = text(t("greeting"), 11, Palette.alpha(c.onSurface, 0.7f), false);
        titles.addView(greetingView, new LinearLayout.LayoutParams(MATCH, WRAP));

        themeButton = text(dark ? "\u2600" : "\u263E", 16, c.onSurface, false);
        themeButton.setGravity(Gravity.CENTER);
        themeButton.setBackground(ripple(Color.TRANSPARENT, 99));
        themeButton.setOnClickListener(v -> toggleTheme());
        header.addView(themeButton, new LinearLayout.LayoutParams(dp(36), dp(36)));

        langPill = text(lang.toUpperCase(Locale.US), 11, c.primary, true);
        langPill.setGravity(Gravity.CENTER);
        langPill.setBackground(roundStroke(Color.TRANSPARENT, 99, c.outline, 1));
        langPill.setOnClickListener(v -> toggleLanguage());
        LinearLayout.LayoutParams pillParams = new LinearLayout.LayoutParams(dp(40), dp(30));
        pillParams.leftMargin = dp(4);
        header.addView(langPill, pillParams);

        return header;
    }

    private LinearLayout buildBottomNav() {
        LinearLayout outer = new LinearLayout(this);
        outer.setOrientation(LinearLayout.VERTICAL);
        outer.setBackgroundColor(c.surfaceContainer);

        View topLine = new View(this);
        topLine.setBackgroundColor(Palette.alpha(c.outline, 0.15f));
        outer.addView(topLine, new LinearLayout.LayoutParams(MATCH, dp(1)));

        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(dp(8), dp(8), dp(8), dp(2));
        outer.addView(row, new LinearLayout.LayoutParams(MATCH, WRAP));

        String[][] tabs = {
                {"home", "nav_home", "\u2302"},
                {"transactions", "nav_tx", "\u21C4"},
                {"reports", "nav_reports", "\u25D4"},
                {"budgets", "nav_budgets", "\u25CE"},
                {"more", "nav_more", "\u25A6"}
        };

        for (String[] tab : tabs) {
            final String key = tab[0];
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setPadding(0, dp(2), 0, dp(2));
            item.setClickable(true);
            item.setFocusable(true);
            item.setBackground(ripple(Color.TRANSPARENT, 16));
            item.setOnClickListener(v -> {
                currentTab = key;
                render();
            });

            FrameLayout pill = new FrameLayout(this);
            TextView icon = text(tab[2], 16, c.onSurfaceVariant, false);
            icon.setGravity(Gravity.CENTER);
            pill.addView(icon, new FrameLayout.LayoutParams(MATCH, MATCH));
            item.addView(pill, new LinearLayout.LayoutParams(dp(56), dp(28)));

            TextView label = text(t(tab[1]), 10, c.onSurfaceVariant, true);
            label.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(MATCH, WRAP);
            labelParams.topMargin = dp(2);
            item.addView(label, labelParams);

            row.addView(item, new LinearLayout.LayoutParams(0, WRAP, 1f));
            navItems.put(key, new NavItem(item, pill, icon, label));
        }

        LinearLayout gesture = new LinearLayout(this);
        gesture.setGravity(Gravity.CENTER);
        gesture.setPadding(0, dp(4), 0, dp(8));
        View bar = new View(this);
        bar.setBackground(round(Palette.alpha(c.onSurface, 0.35f), 99));
        gesture.addView(bar, new LinearLayout.LayoutParams(dp(112), dp(4)));
        outer.addView(gesture, new LinearLayout.LayoutParams(MATCH, WRAP));

        return outer;
    }

    private LinearLayout buildFab() {
        LinearLayout fab = new LinearLayout(this);
        fab.setOrientation(LinearLayout.HORIZONTAL);
        fab.setGravity(Gravity.CENTER);
        fab.setPadding(dp(18), 0, dp(18), 0);
        fab.setBackground(ripple(c.primary, 16));
        fab.setElevation(dp(10));
        fab.setClickable(true);
        fab.setFocusable(true);
        fab.setOnClickListener(v -> openQuickAdd());

        TextView plus = text("+", 24, c.onPrimary, true);
        plus.setGravity(Gravity.CENTER);
        fab.addView(plus, new LinearLayout.LayoutParams(WRAP, WRAP));

        fabLabel = text(t("fab"), 14, c.onPrimary, true);
        LinearLayout.LayoutParams labelParams = new LinearLayout.LayoutParams(WRAP, WRAP);
        labelParams.leftMargin = dp(6);
        fab.addView(fabLabel, labelParams);
        return fab;
    }

    private LinearLayout buildToast() {
        LinearLayout toast = new LinearLayout(this);
        toast.setOrientation(LinearLayout.HORIZONTAL);
        toast.setGravity(Gravity.CENTER_VERTICAL);
        toast.setPadding(dp(16), dp(12), dp(16), dp(12));
        toast.setBackground(round(0xFF1E2622, 16));
        toast.setElevation(dp(8));
        toast.setVisibility(View.GONE);

        toastMsg = text("", 12, 0xFFF2F7F4, false);
        toast.addView(toastMsg, new LinearLayout.LayoutParams(0, WRAP, 1f));

        toastUndo = text(t("undo"), 11, 0xFF34D399, true);
        toastUndo.setPadding(dp(12), dp(2), 0, dp(2));
        toastUndo.setOnClickListener(v -> undoLastDelete());
        LinearLayout.LayoutParams undoParams = new LinearLayout.LayoutParams(WRAP, WRAP);
        undoParams.leftMargin = dp(8);
        toast.addView(toastUndo, undoParams);
        return toast;
    }

    private void updateNav() {
        for (Map.Entry<String, NavItem> entry : navItems.entrySet()) {
            NavItem item = entry.getValue();
            boolean active = entry.getKey().equals(currentTab);
            item.pill.setBackground(active ? round(c.primaryContainer, 99) : round(Color.TRANSPARENT, 99));
            item.icon.setTextColor(active ? c.onPrimaryContainer : c.onSurfaceVariant);
            item.label.setTextColor(active ? c.onSurface : c.onSurfaceVariant);
        }
    }

    private void toggleTheme() {
        prefs.edit().putBoolean("dark", !dark).apply();
        recreate();
    }

    private void toggleLanguage() {
        lang = "en".equals(lang) ? "ms" : "en";
        prefs.edit().putString("lang", lang).apply();
        recreate();
    }

    // ------------------------------------------------------------- rendering

    private void render() {
        if (contentHost == null) {
            return;
        }
        contentHost.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(16), dp(8), dp(16), dp(112));
        scroll.addView(page, new FrameLayout.LayoutParams(MATCH, WRAP));
        contentHost.addView(scroll, new FrameLayout.LayoutParams(MATCH, MATCH));

        if ("home".equals(currentTab)) {
            renderHome(page);
        } else if ("transactions".equals(currentTab)) {
            renderHistory(page);
        } else if ("reports".equals(currentTab)) {
            renderReports(page);
        } else if ("budgets".equals(currentTab)) {
            renderBudgets(page);
        } else {
            renderMore(page);
        }

        updateNav();
        if (fabLabel != null) {
            fabLabel.setText(t("fab"));
        }
    }

    // --------------------------------------------------------------- helpers

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private float dpf(float value) {
        return value * getResources().getDisplayMetrics().density;
    }

    private String t(String key) {
        return I18n.t(lang, key);
    }

    private int a(int color, float fraction) {
        return Palette.alpha(color, fraction);
    }

    private TextView text(String value, float sizeSp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value == null ? "" : value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setIncludeFontPadding(false);
        view.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        return view;
    }

    private TextView display(String value, float sizeSp, int color) {
        TextView view = text(value, sizeSp, color, true);
        view.setLetterSpacing(-0.02f);
        return view;
    }

    private LinearLayout row() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.HORIZONTAL);
        layout.setGravity(Gravity.CENTER_VERTICAL);
        return layout;
    }

    private LinearLayout col() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private LinearLayout.LayoutParams lp(int width, int height, float weight) {
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(width, height);
        params.weight = weight;
        return params;
    }

    private FrameLayout.LayoutParams flp(int width, int height) {
        return new FrameLayout.LayoutParams(width, height);
    }

    private void space(LinearLayout parent, float heightDp) {
        View view = new View(this);
        parent.addView(view, lp(1, dp(heightDp)));
    }

    private void addBottom(LinearLayout parent, View child, float bottomDp) {
        LinearLayout.LayoutParams params = lp(MATCH, WRAP);
        params.bottomMargin = dp(bottomDp);
        parent.addView(child, params);
    }

    private GradientDrawable round(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dpf(radiusDp));
        return drawable;
    }

    private GradientDrawable roundStroke(int color, float radiusDp, int strokeColor, float strokeDp) {
        GradientDrawable drawable = round(color, radiusDp);
        drawable.setStroke(Math.max(1, dp(strokeDp)), strokeColor);
        return drawable;
    }

    private GradientDrawable roundTop(int color, float radiusDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        float r = dpf(radiusDp);
        drawable.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        return drawable;
    }

    private GradientDrawable ring(int color, float strokeDp) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.OVAL);
        drawable.setColor(Color.TRANSPARENT);
        drawable.setStroke(Math.max(1, dp(strokeDp)), color);
        return drawable;
    }

    private Drawable ripple(int color, float radiusDp) {
        Drawable content = round(color, radiusDp);
        Drawable mask = round(0xFFFFFFFF, radiusDp);
        return new RippleDrawable(ColorStateList.valueOf(a(c.onSurface, 0.12f)), content, mask);
    }

    private Drawable rippleStroke(int color, float radiusDp) {
        Drawable content = roundStroke(color, radiusDp, a(c.outline, 0.18f), 1);
        Drawable mask = round(0xFFFFFFFF, radiusDp);
        return new RippleDrawable(ColorStateList.valueOf(a(c.onSurface, 0.12f)), content, mask);
    }

    private TextView badge(String glyph, int backgroundColor, int sizeDp, float textSp) {
        TextView view = text(glyph, textSp, Color.WHITE, true);
        view.setGravity(Gravity.CENTER);
        view.setBackground(round(backgroundColor, sizeDp * 0.34f));
        return view;
    }

    private void addSectionHeader(LinearLayout page, String title, String actionLabel,
                                  Runnable onAction) {
        LinearLayout header = row();

        TextView label = text(title.toUpperCase(Locale.US), 11,
                a(c.onSurface, 0.7f), true);
        label.setLetterSpacing(0.08f);
        header.addView(label, lp(0, WRAP, 1f));

        if (actionLabel != null) {
            TextView action = text(actionLabel, 11, c.primary, true);
            action.setPadding(dp(8), dp(4), 0, dp(4));
            action.setOnClickListener(v -> onAction.run());
            header.addView(action, lp(WRAP, WRAP));
        }

        LinearLayout.LayoutParams params = lp(MATCH, WRAP);
        params.bottomMargin = dp(8);
        page.addView(header, params);
    }

    private TextView emptyText(String value) {
        TextView view = text(value, 11, a(c.onSurface, 0.6f), false);
        view.setGravity(Gravity.CENTER);
        view.setPadding(0, dp(16), 0, dp(16));
        return view;
    }

    // ------------------------------------------------------------- messaging

    private void showToast(String message, boolean canUndo) {
        if (toastView == null) {
            return;
        }
        toastMsg.setText(message);
        toastUndo.setVisibility(canUndo ? View.VISIBLE : View.GONE);
        toastView.setVisibility(View.VISIBLE);
        if (toastHide != null) {
            handler.removeCallbacks(toastHide);
        }
        toastHide = () -> toastView.setVisibility(View.GONE);
        handler.postDelayed(toastHide, 3500L);
    }

    private void hideToast() {
        if (toastHide != null) {
            handler.removeCallbacks(toastHide);
        }
        if (toastView != null) {
            toastView.setVisibility(View.GONE);
        }
    }

    private void hideKeyboard() {
        View focus = getCurrentFocus();
        if (focus == null) {
            return;
        }
        InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(focus.getWindowToken(), 0);
        }
    }

    private void closeOverlay() {
        if (overlay != null) {
            overlay.removeAllViews();
            overlay.setVisibility(View.GONE);
        }
        hideKeyboard();
    }

    // ------------------------------------------------------------------ home

    private void renderHome(LinearLayout page) {
        page.addView(heroCard(), lp(MATCH, WRAP));
        space(page, 14);
        buildWallets(page);
        space(page, 14);
        buildBudgetHealth(page);
        space(page, 14);
        buildInsight(page);
        space(page, 14);
        buildBills(page);
        space(page, 14);
        buildRecent(page);
    }

    private FrameLayout heroCard() {
        FrameLayout hero = new FrameLayout(this);
        GradientDrawable background = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF006C4C, 0xFF004630});
        background.setCornerRadius(dpf(28));
        hero.setBackground(background);
        hero.setClipToOutline(true);
        hero.setElevation(dp(6));

        View glow = new View(this);
        GradientDrawable glowDrawable = new GradientDrawable();
        glowDrawable.setShape(GradientDrawable.OVAL);
        glowDrawable.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        glowDrawable.setColors(new int[]{0x33D4AF37, 0x00D4AF37});
        glowDrawable.setGradientRadius(dpf(80));
        glow.setBackground(glowDrawable);
        FrameLayout.LayoutParams glowParams =
                new FrameLayout.LayoutParams(dp(170), dp(170), Gravity.TOP | Gravity.END);
        glowParams.topMargin = -dp(50);
        glowParams.rightMargin = -dp(40);
        hero.addView(glow, glowParams);

        LinearLayout content = col();
        content.setPadding(dp(20), dp(18), dp(20), dp(18));

        LinearLayout topRow = row();
        TextView label = text(t("total_balance"), 12, 0xE6D7F5E8, false);
        topRow.addView(label, lp(0, WRAP, 1f));
        TextView currency = text("MYR \u2022 RM", 9, 0xFFF7DC79, true);
        currency.setPadding(dp(8), dp(3), dp(8), dp(3));
        currency.setBackground(roundStroke(0x38D4AF37, 99, 0x66D4AF37, 1));
        topRow.addView(currency, lp(WRAP, WRAP));
        content.addView(topRow, lp(MATCH, WRAP));

        LinearLayout balanceRow = row();
        balanceRow.setGravity(Gravity.BOTTOM);
        balanceRow.setPadding(0, dp(8), 0, dp(16));
        TextView rm = text("RM", 18, 0xFFA7F3D0, true);
        balanceRow.addView(rm, lp(WRAP, WRAP));
        TextView amount = display(DatabaseHelper.formatRM(db.getNetBalanceSen()), 30, Color.WHITE);
        LinearLayout.LayoutParams amountParams = lp(WRAP, WRAP);
        amountParams.leftMargin = dp(5);
        balanceRow.addView(amount, amountParams);
        content.addView(balanceRow, lp(MATCH, WRAP));

        View divider = new View(this);
        divider.setBackgroundColor(0x26FFFFFF);
        content.addView(divider, lp(MATCH, dp(1)));

        LinearLayout stats = row();
        stats.setPadding(0, dp(12), 0, 0);
        stats.addView(heroStat("\u2199", t("income_mo"), db.getMonthTotal("income"),
                0xFFA7F3D0, 0x33A7F3D0), lp(0, WRAP, 1f));
        stats.addView(heroStat("\u2197", t("expense_mo"), db.getMonthTotal("expense"),
                0xFFFDE68A, 0x33FBBF24), lp(0, WRAP, 1f));
        content.addView(stats, lp(MATCH, WRAP));

        hero.addView(content, new FrameLayout.LayoutParams(MATCH, WRAP));
        return hero;
    }

    private LinearLayout heroStat(String glyph, String label, long amountSen,
                                  int accent, int iconBackground) {
        LinearLayout layout = row();
        TextView icon = text(glyph, 15, accent, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(iconBackground, 10));
        layout.addView(icon, lp(dp(32), dp(32)));

        LinearLayout copy = col();
        LinearLayout.LayoutParams copyParams = lp(0, WRAP, 1f);
        copyParams.leftMargin = dp(10);
        layout.addView(copy, copyParams);
        copy.addView(text(label, 9, 0xBFD1FAE5, false), lp(MATCH, WRAP));
        copy.addView(text("RM " + DatabaseHelper.formatRM(amountSen), 12, accent, true),
                lp(MATCH, WRAP));
        return layout;
    }

    private void buildWallets(LinearLayout page) {
        ArrayList<Wallet> wallets = db.getWallets();
        addSectionHeader(page, t("wallets"),
                wallets.size() + " " + t("active"), () -> { });

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        LinearLayout row = row();

        for (Wallet wallet : wallets) {
            LinearLayout card = col();
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

            LinearLayout top = row();
            TextView icon = text(walletEmoji(wallet.kind), 13, Color.WHITE, false);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(round(walletColor(wallet.kind), 10));
            top.addView(icon, lp(dp(28), dp(28)));
            top.addView(new View(this), lp(0, 1, 1f));
            TextView kind = text(wallet.kind.toUpperCase(Locale.US), 9,
                    a(c.onSurface, 0.5f), true);
            top.addView(kind, lp(WRAP, WRAP));
            card.addView(top, lp(MATCH, WRAP));

            TextView name = text(wallet.name, 11, a(c.onSurface, 0.8f), true);
            name.setMaxLines(1);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams nameParams = lp(MATCH, WRAP);
            nameParams.topMargin = dp(8);
            card.addView(name, nameParams);

            TextView balance = text("RM " + DatabaseHelper.formatRM(wallet.balanceSen), 12,
                    wallet.balanceSen < 0 ? c.expense : c.onSurface, true);
            LinearLayout.LayoutParams balanceParams = lp(MATCH, WRAP);
            balanceParams.topMargin = dp(2);
            card.addView(balance, balanceParams);

            LinearLayout.LayoutParams cardParams = lp(dp(136), WRAP);
            cardParams.rightMargin = dp(10);
            row.addView(card, cardParams);
        }

        scroll.addView(row, new FrameLayout.LayoutParams(WRAP, WRAP));
        page.addView(scroll, lp(MATCH, WRAP));
    }

    private int walletColor(String kind) {
        if ("ewallet".equals(kind)) return 0xFF2563EB;
        if ("cash".equals(kind)) return 0xFF059669;
        if ("credit".equals(kind)) return 0xFFDC2626;
        return 0xFFF59E0B;
    }

    private String walletEmoji(String kind) {
        if ("ewallet".equals(kind)) return "\uD83D\uDCF1";
        if ("cash".equals(kind)) return "\uD83D\uDCB5";
        if ("credit".equals(kind)) return "\uD83D\uDCB3";
        return "\uD83C\uDFE6";
    }

    private void buildBudgetHealth(LinearLayout page) {
        long spent = db.getMonthTotal("expense");
        long limit = db.getTotalBudgetSen();
        int percent = limit <= 0 ? 0 : (int) Math.min(100,
                Math.round(spent * 100.0 / limit));
        boolean warning = percent >= 80;

        LinearLayout card = col();
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

        LinearLayout header = row();
        TextView icon = text("\u25D4", 14, c.primary, true);
        header.addView(icon, lp(WRAP, WRAP));
        TextView title = text(t("budget_health"), 12, c.onSurface, true);
        LinearLayout.LayoutParams titleParams = lp(0, WRAP, 1f);
        titleParams.leftMargin = dp(8);
        header.addView(title, titleParams);
        TextView pill = text(percent + "%", 10, warning ? c.warning : c.income, true);
        pill.setPadding(dp(8), dp(2), dp(8), dp(2));
        pill.setBackground(round(a(warning ? c.warning : c.income, 0.15f), 99));
        header.addView(pill, lp(WRAP, WRAP));
        card.addView(header, lp(MATCH, WRAP));

        ProgressView bar = new ProgressView(this);
        bar.setColors(a(c.onSurface, 0.1f), warning ? c.warning : c.primary);
        bar.setProgress(percent);
        LinearLayout.LayoutParams barParams = lp(MATCH, dp(3));
        barParams.topMargin = dp(10);
        barParams.bottomMargin = dp(8);
        card.addView(bar, barParams);

        LinearLayout foot = row();
        foot.addView(text(t("spent") + ": RM " + DatabaseHelper.formatRM(spent),
                10, a(c.onSurface, 0.75f), false), lp(0, WRAP, 1f));
        foot.addView(text(t("limit") + ": RM " + DatabaseHelper.formatRM(limit),
                10, a(c.onSurface, 0.75f), false), lp(WRAP, WRAP));
        card.addView(foot, lp(MATCH, WRAP));

        addBottom(page, card, 0);
    }

    private void buildInsight(LinearLayout page) {
        LinearLayout card = row();
        card.setGravity(Gravity.TOP);
        card.setPadding(dp(14), dp(12), dp(14), dp(12));
        card.setBackground(roundStroke(a(c.secondary, 0.12f), 16,
                a(c.secondary, 0.35f), 1));

        TextView icon = text("\u2726", 15, c.amber, true);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(round(a(c.amber, 0.2f), 10));
        card.addView(icon, lp(dp(32), dp(32)));

        LinearLayout copy = col();
        LinearLayout.LayoutParams copyParams = lp(0, WRAP, 1f);
        copyParams.leftMargin = dp(10);
        card.addView(copy, copyParams);

        copy.addView(text(t("smart_insight"), 12, c.warning, true), lp(MATCH, WRAP));
        TextView body = text(t("insight_text"), 11, a(c.onSurface, 0.85f), false);
        body.setLineSpacing(dpf(2), 1.15f);
        LinearLayout.LayoutParams bodyParams = lp(MATCH, WRAP);
        bodyParams.topMargin = dp(3);
        copy.addView(body, bodyParams);

        addBottom(page, card, 0);
    }

    private void buildBills(LinearLayout page) {
        addSectionHeader(page, t("upcoming_bills"), t("auto_recurring"), () -> { });

        ArrayList<Bill> bills = db.getBills();
        if (bills.isEmpty()) {
            addBottom(page, emptyText(t("upcoming_bills")), 0);
            return;
        }

        for (Bill bill : bills) {
            LinearLayout card = row();
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

            TextView icon = text("\u25F7", 15, c.purple, true);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(round(a(c.purple, 0.15f), 10));
            card.addView(icon, lp(dp(36), dp(36)));

            LinearLayout copy = col();
            LinearLayout.LayoutParams copyParams = lp(0, WRAP, 1f);
            copyParams.leftMargin = dp(10);
            card.addView(copy, copyParams);
            TextView title = text(bill.title, 12, c.onSurface, true);
            title.setMaxLines(1);
            title.setEllipsize(android.text.TextUtils.TruncateAt.END);
            copy.addView(title, lp(MATCH, WRAP));
            TextView due = text(bill.due + " \u2022 RM " + DatabaseHelper.formatRM(bill.amountSen),
                    10, a(c.onSurface, 0.65f), false);
            copy.addView(due, lp(MATCH, WRAP));

            if (bill.paid) {
                TextView paid = text("\u2713 " + t("paid"), 10, c.income, true);
                paid.setPadding(dp(9), dp(4), dp(9), dp(4));
                paid.setBackground(round(a(c.income, 0.15f), 12));
                card.addView(paid, lp(WRAP, WRAP));
            } else {
                TextView action = text(t("mark_paid"), 10, c.onPrimary, true);
                action.setPadding(dp(10), dp(6), dp(10), dp(6));
                action.setBackground(ripple(c.primary, 12));
                action.setOnClickListener(v -> {
                    Bill result = db.markBillPaid(bill.id);
                    if (result != null) {
                        render();
                        showToast(t("paid") + " " + result.title + " \u2022 RM "
                                + DatabaseHelper.formatRM(result.amountSen), false);
                    }
                });
                card.addView(action, lp(WRAP, WRAP));
            }

            addBottom(page, card, 8);
        }
    }

    private void buildRecent(LinearLayout page) {
        addSectionHeader(page, t("recent_tx"), t("see_all"), () -> {
            currentTab = "transactions";
            render();
        });
        ArrayList<TransactionItem> transactions = db.getTransactions();
        int count = Math.min(4, transactions.size());
        for (int i = 0; i < count; i++) {
            addBottom(page, transactionRow(transactions.get(i), false), 8);
        }
        if (count == 0) {
            addBottom(page, emptyText(t("no_tx")), 0);
        }
    }

    // --------------------------------------------------------------- history

    private void renderHistory(LinearLayout page) {
        LinearLayout search = row();
        search.setPadding(dp(14), dp(10), dp(14), dp(10));
        search.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.18f), 1));

        TextView searchIcon = text("\uD83D\uDD0D", 14, a(c.onSurface, 0.5f), false);
        LinearLayout.LayoutParams iconParams = lp(WRAP, WRAP);
        iconParams.rightMargin = dp(8);
        search.addView(searchIcon, iconParams);

        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setBackground(null);
        input.setHint(t("search_ph"));
        input.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        input.setTextColor(c.onSurface);
        input.setHintTextColor(a(c.onSurface, 0.5f));
        input.setPadding(0, 0, 0, 0);
        input.setText(searchQuery);
        input.setSelection(input.getText().length());
        search.addView(input, lp(0, WRAP, 1f));

        LinearLayout.LayoutParams searchParams = lp(MATCH, WRAP);
        searchParams.bottomMargin = dp(10);
        page.addView(search, searchParams);

        final LinearLayout list = col();
        LinearLayout chipsRow = row();
        String[] filters = {"all", "expense", "income"};
        TextView[] chips = new TextView[filters.length];
        for (int i = 0; i < filters.length; i++) {
            final String filter = filters[i];
            TextView chip = text(t("filter_" + filter), 11, c.onSurface, true);
            chip.setPadding(dp(12), dp(6), dp(12), dp(6));
            chip.setOnClickListener(v -> {
                txFilter = filter;
                styleFilterChips(chips, filters);
                fillHistoryList(list);
            });
            LinearLayout.LayoutParams chipParams = lp(WRAP, WRAP);
            chipParams.rightMargin = dp(6);
            chipsRow.addView(chip, chipParams);
            chips[i] = chip;
        }
        LinearLayout.LayoutParams chipsParams = lp(MATCH, WRAP);
        chipsParams.bottomMargin = dp(12);
        page.addView(chipsRow, chipsParams);

        page.addView(list, lp(MATCH, WRAP));

        Runnable refresh = () -> fillHistoryList(list);
        input.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable s) {
                searchQuery = s.toString();
                refresh.run();
            }
        });

        styleFilterChips(chips, filters);
        refresh.run();
    }

    private void styleFilterChips(TextView[] chips, String[] filters) {
        for (int i = 0; i < chips.length; i++) {
            boolean active = filters[i].equals(txFilter);
            chips[i].setBackground(active
                    ? ripple(c.primary, 12)
                    : rippleStroke(c.surfaceContainer, 12));
            chips[i].setTextColor(active ? c.onPrimary : c.onSurface);
        }
    }

    private void fillHistoryList(LinearLayout list) {
        list.removeAllViews();
        ArrayList<TransactionItem> items = filteredTransactions();
        if (items.isEmpty()) {
            list.addView(emptyText(t("no_tx")), lp(MATCH, WRAP));
            return;
        }
        for (TransactionItem tx : items) {
            addBottom(list, transactionRow(tx, true), 8);
        }
    }

    private ArrayList<TransactionItem> filteredTransactions() {
        ArrayList<TransactionItem> result = new ArrayList<>();
        String query = searchQuery.trim().toLowerCase(Locale.US);
        for (TransactionItem tx : db.getTransactions()) {
            if (!"all".equals(txFilter) && !txFilter.equals(tx.type)) {
                continue;
            }
            if (!query.isEmpty()) {
                CategoryInfo cat = CategoryInfo.get(tx.category);
                String haystack = (tx.note + " " + cat.label("en") + " " + cat.label("ms")
                        + " " + tx.wallet + " " + cat.key).toLowerCase(Locale.US);
                if (!haystack.contains(query)) {
                    continue;
                }
            }
            result.add(tx);
        }
        return result;
    }

    private LinearLayout transactionRow(TransactionItem tx, boolean actions) {
        CategoryInfo cat = CategoryInfo.get(tx.category);
        boolean income = "income".equals(tx.type);
        boolean transfer = "transfer".equals(tx.type);

        LinearLayout row = row();
        row.setPadding(dp(12), dp(10), dp(12), dp(10));
        row.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

        TextView tile = text(cat.emoji, 16, Color.WHITE, false);
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(round(cat.color, 14));
        row.addView(tile, lp(dp(40), dp(40)));

        LinearLayout copy = col();
        LinearLayout.LayoutParams copyParams = lp(0, WRAP, 1f);
        copyParams.leftMargin = dp(12);
        row.addView(copy, copyParams);

        String titleValue = tx.note == null || tx.note.trim().isEmpty()
                ? cat.label(lang) : tx.note;
        TextView title = text(titleValue, 12, c.onSurface, true);
        title.setMaxLines(1);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        copy.addView(title, lp(MATCH, WRAP));

        String meta = cat.label(lang) + " \u2022 " + tx.wallet + " \u2022 "
                + DatabaseHelper.displayDate(tx.date);
        TextView metaView = text(meta, 10, a(c.onSurface, 0.65f), false);
        metaView.setMaxLines(1);
        metaView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        copy.addView(metaView, lp(MATCH, WRAP));

        LinearLayout right = row();
        String sign = income ? "+" : transfer ? "\u21C4 " : "-";
        TextView amount = text(sign + "RM " + DatabaseHelper.formatRM(tx.amountSen), 12,
                income ? c.income : c.onSurface, true);
        right.addView(amount, lp(WRAP, WRAP));

        if (actions) {
            TextView delete = text("\uD83D\uDDD1", 14, a(c.onSurface, 0.55f), false);
            delete.setGravity(Gravity.CENTER);
            delete.setPadding(dp(6), 0, 0, 0);
            delete.setOnClickListener(v -> deleteTransaction(tx));
            right.addView(delete, lp(dp(28), dp(28)));
        }

        row.addView(right, lp(WRAP, WRAP));
        return row;
    }

    private void deleteTransaction(TransactionItem tx) {
        if (db.deleteTransaction(tx)) {
            lastDeleted = tx;
            render();
            showToast(t("deleted"), true);
        }
    }

    private void undoLastDelete() {
        if (lastDeleted == null) {
            return;
        }
        if (db.restoreTransaction(lastDeleted)) {
            lastDeleted = null;
            hideToast();
            render();
        }
    }

    // --------------------------------------------------------------- reports

    private void renderReports(LinearLayout page) {
        LinkedHashMap<String, Long> byCategory = new LinkedHashMap<>();
        long totalExpense = 0L;
        for (TransactionItem tx : db.getTransactions()) {
            if ("expense".equals(tx.type)) {
                Long current = byCategory.get(tx.category);
                byCategory.put(tx.category, (current == null ? 0L : current) + tx.amountSen);
                totalExpense += tx.amountSen;
            }
        }
        List<Map.Entry<String, Long>> entries = new ArrayList<>(byCategory.entrySet());
        entries.sort((left, right) -> Long.compare(right.getValue(), left.getValue()));

        LinearLayout donutCard = col();
        donutCard.setPadding(dp(14), dp(14), dp(14), dp(14));
        donutCard.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

        LinearLayout heading = row();
        heading.addView(text(t("cat_breakdown"), 12, c.onSurface, true), lp(0, WRAP, 1f));
        String monthLabel = new java.text.SimpleDateFormat("MMM yyyy", Locale.US)
                .format(Calendar.getInstance().getTime());
        TextView monthPill = text(monthLabel, 9, c.income, true);
        monthPill.setPadding(dp(8), dp(3), dp(8), dp(3));
        monthPill.setBackground(round(a(c.income, 0.15f), 8));
        heading.addView(monthPill, lp(WRAP, WRAP));
        donutCard.addView(heading, lp(MATCH, WRAP));

        LinearLayout donutRow = row();
        LinearLayout.LayoutParams donutRowParams = lp(MATCH, WRAP);
        donutRowParams.topMargin = dp(12);
        donutCard.addView(donutRow, donutRowParams);

        FrameLayout donutWrap = new FrameLayout(this);
        List<Long> values = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        for (Map.Entry<String, Long> entry : entries) {
            values.add(entry.getValue());
            colors.add(CategoryInfo.get(entry.getKey()).color);
        }
        DonutChartView chart = new DonutChartView(this);
        chart.setData(values, colors, a(c.onSurface, 0.12f));
        donutWrap.addView(chart, new FrameLayout.LayoutParams(MATCH, MATCH));

        LinearLayout center = col();
        center.setGravity(Gravity.CENTER);
        TextView totalLabel = text("TOTAL", 8, a(c.onSurface, 0.6f), true);
        totalLabel.setLetterSpacing(0.08f);
        center.addView(totalLabel, lp(WRAP, WRAP));
        long roundedRinggit = Math.round(totalExpense / 100.0);
        center.addView(text("RM " + roundedRinggit, 11, c.onSurface, true), lp(WRAP, WRAP));
        FrameLayout.LayoutParams centerParams =
                new FrameLayout.LayoutParams(WRAP, WRAP, Gravity.CENTER);
        donutWrap.addView(center, centerParams);
        donutRow.addView(donutWrap, lp(dp(112), dp(112)));

        LinearLayout legend = col();
        LinearLayout.LayoutParams legendParams = lp(0, WRAP, 1f);
        legendParams.leftMargin = dp(16);
        donutRow.addView(legend, legendParams);
        if (entries.isEmpty()) {
            legend.addView(text("No expenses this month.", 10, a(c.onSurface, 0.6f), false));
        } else {
            for (Map.Entry<String, Long> entry : entries) {
                CategoryInfo cat = CategoryInfo.get(entry.getKey());
                int percent = (int) Math.round(entry.getValue() * 100.0 / totalExpense);
                LinearLayout legendRow = row();
                LinearLayout.LayoutParams legendRowParams = lp(MATCH, WRAP);
                legendRowParams.bottomMargin = dp(7);
                legend.addView(legendRow, legendRowParams);

                View dot = new View(this);
                dot.setBackground(round(cat.color, 99));
                legendRow.addView(dot, lp(dp(10), dp(10)));

                TextView name = text(cat.label(lang), 10, c.onSurface, false);
                name.setMaxLines(1);
                name.setEllipsize(android.text.TextUtils.TruncateAt.END);
                LinearLayout.LayoutParams nameParams = lp(0, WRAP, 1f);
                nameParams.leftMargin = dp(6);
                legendRow.addView(name, nameParams);

                legendRow.addView(text(percent + "%", 10, c.onSurface, true), lp(WRAP, WRAP));
            }
        }
        addBottom(page, donutCard, 14);

        LinearLayout barsCard = col();
        barsCard.setPadding(dp(14), dp(14), dp(14), dp(12));
        barsCard.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));
        barsCard.addView(text(t("inc_vs_exp"), 12, c.onSurface, true), lp(MATCH, WRAP));

        String[] months = {"Sep", "Oct", "Nov", "Dec"};
        int[] incomeHeights = {78, 78, 82, 85};
        int[] expenseHeights = {52, 64, 49, 42};

        LinearLayout chartRow = row();
        chartRow.setGravity(Gravity.BOTTOM);
        LinearLayout.LayoutParams chartParams = lp(MATCH, WRAP);
        chartParams.topMargin = dp(14);
        barsCard.addView(chartRow, chartParams);

        for (int i = 0; i < months.length; i++) {
            LinearLayout monthColumn = col();
            monthColumn.setGravity(Gravity.CENTER_HORIZONTAL);

            LinearLayout pair = row();
            pair.setGravity(Gravity.BOTTOM);
            View incomeBar = new View(this);
            incomeBar.setBackground(round(0xFF059669, 4));
            pair.addView(incomeBar, lp(dp(12), dp(incomeHeights[i] * 0.8f)));
            View expenseBar = new View(this);
            expenseBar.setBackground(round(0xFFF59E0B, 4));
            LinearLayout.LayoutParams expenseBarParams = lp(dp(12), dp(expenseHeights[i] * 0.8f));
            expenseBarParams.leftMargin = dp(4);
            pair.addView(expenseBar, expenseBarParams);
            monthColumn.addView(pair, lp(MATCH, dp(80)));

            TextView label = text(months[i], 10, a(c.onSurface, 0.7f), true);
            label.setGravity(Gravity.CENTER);
            monthColumn.addView(label, lp(MATCH, WRAP));

            chartRow.addView(monthColumn, lp(0, WRAP, 1f));
        }

        View divider = new View(this);
        divider.setBackgroundColor(a(c.outline, 0.12f));
        LinearLayout.LayoutParams dividerParams = lp(MATCH, dp(1));
        dividerParams.topMargin = dp(10);
        dividerParams.bottomMargin = dp(10);
        barsCard.addView(divider, dividerParams);

        LinearLayout legendRow = row();
        legendRow.setGravity(Gravity.CENTER);
        legendRow.addView(legendItem(0xFF059669, t("income")), lp(WRAP, WRAP));
        LinearLayout.LayoutParams secondLegend = lp(WRAP, WRAP);
        secondLegend.leftMargin = dp(16);
        legendRow.addView(legendItem(0xFFF59E0B, t("expense")), secondLegend);
        barsCard.addView(legendRow, lp(MATCH, WRAP));

        addBottom(page, barsCard, 0);
    }

    private LinearLayout legendItem(int color, String label) {
        LinearLayout row = row();
        View dot = new View(this);
        dot.setBackground(round(color, 3));
        row.addView(dot, lp(dp(10), dp(10)));
        TextView labelView = text(label, 10, c.onSurface, true);
        LinearLayout.LayoutParams params = lp(WRAP, WRAP);
        params.leftMargin = dp(6);
        row.addView(labelView, params);
        return row;
    }

    // --------------------------------------------------------------- budgets

    private void renderBudgets(LinearLayout page) {
        addSectionHeader(page, t("cat_budgets"), null, null);

        String[] budgetKeys = {"makan", "transport", "groceries", "bills"};
        for (String key : budgetKeys) {
            CategoryInfo cat = CategoryInfo.get(key);
            long spent = db.getCategorySpentSen(key);
            long limit = db.getBudgetSen(key);
            int percent = limit <= 0 ? 0 : (int) Math.min(100,
                    Math.round(spent * 100.0 / limit));
            boolean warning = percent >= 80;

            LinearLayout card = col();
            card.setPadding(dp(12), dp(10), dp(12), dp(10));
            card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

            LinearLayout header = row();
            TextView icon = text(cat.emoji, 11, Color.WHITE, false);
            icon.setGravity(Gravity.CENTER);
            icon.setBackground(round(cat.color, 8));
            header.addView(icon, lp(dp(24), dp(24)));

            TextView name = text(cat.label(lang), 12, c.onSurface, true);
            LinearLayout.LayoutParams nameParams = lp(0, WRAP, 1f);
            nameParams.leftMargin = dp(8);
            header.addView(name, nameParams);

            TextView amount = text("RM " + DatabaseHelper.formatRM(spent) + " / "
                    + DatabaseHelper.formatRM(limit), 10,
                    warning ? c.warning : c.onSurface, true);
            header.addView(amount, lp(WRAP, WRAP));
            card.addView(header, lp(MATCH, WRAP));

            ProgressView bar = new ProgressView(this);
            bar.setColors(a(c.onSurface, 0.1f), warning ? c.warning : cat.color);
            bar.setProgress(percent);
            LinearLayout.LayoutParams barParams = lp(MATCH, dp(2));
            barParams.topMargin = dp(8);
            card.addView(bar, barParams);

            addBottom(page, card, 8);
        }

        space(page, 6);
        addSectionHeader(page, t("goals_title"), null, null);

        ArrayList<Goal> goals = db.getGoals();
        if (goals.isEmpty()) {
            addBottom(page, emptyText(t("goals_title")), 0);
            return;
        }
        for (Goal goal : goals) {
            LinearLayout card = row();
            card.setPadding(dp(12), dp(12), dp(12), dp(12));
            card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

            LinearLayout copy = col();
            card.addView(copy, lp(0, WRAP, 1f));
            copy.addView(text(goal.name, 12, c.onSurface, true), lp(MATCH, WRAP));
            TextView detail = text("RM " + DatabaseHelper.formatRM(goal.savedSen) + " of RM "
                    + DatabaseHelper.formatRM(goal.targetSen) + " \u2022 " + goal.deadline,
                    10, a(c.onSurface, 0.65f), false);
            LinearLayout.LayoutParams detailParams = lp(MATCH, WRAP);
            detailParams.topMargin = dp(2);
            copy.addView(detail, detailParams);

            TextView ringView = text(goal.percent() + "%", 11, c.primary, true);
            ringView.setGravity(Gravity.CENTER);
            ringView.setBackground(ring(c.primary, 4));
            card.addView(ringView, lp(dp(44), dp(44)));

            addBottom(page, card, 8);
        }
    }

    // ------------------------------------------------------------------ more

    private void renderMore(LinearLayout page) {
        LinearLayout setup = row();
        setup.setPadding(dp(14), dp(12), dp(14), dp(12));
        setup.setBackground(roundStroke(a(c.primary, 0.08f), 16, a(c.primary, 0.25f), 1));
        setup.setClickable(true);
        setup.setFocusable(true);
        setup.setOnClickListener(v -> openOnboarding());

        TextView setupIcon = text("\u2726", 15, c.primary, true);
        setupIcon.setGravity(Gravity.CENTER);
        setupIcon.setBackground(round(a(c.primary, 0.15f), 10));
        setup.addView(setupIcon, lp(dp(32), dp(32)));

        LinearLayout setupCopy = col();
        LinearLayout.LayoutParams setupCopyParams = lp(0, WRAP, 1f);
        setupCopyParams.leftMargin = dp(10);
        setup.addView(setupCopy, setupCopyParams);
        setupCopy.addView(text(t("setup_title"), 12, c.onSurface, true), lp(MATCH, WRAP));
        setupCopy.addView(text(t("setup_sub"), 10, a(c.onSurface, 0.65f), false),
                lp(MATCH, WRAP));
        setup.addView(text("\u203A", 18, a(c.onSurface, 0.5f), false), lp(WRAP, WRAP));
        addBottom(page, setup, 14);

        addSectionHeader(page, t("debts_title"), null, null);

        ArrayList<Debt> debts = db.getDebts();
        if (debts.isEmpty()) {
            addBottom(page, emptyText(t("debts_title")), 10);
        } else {
            for (Debt debt : debts) {
                boolean lent = "lent".equals(debt.kind);
                LinearLayout card = row();
                card.setPadding(dp(12), dp(10), dp(12), dp(10));
                card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));

                LinearLayout copy = col();
                card.addView(copy, lp(0, WRAP, 1f));

                LinearLayout nameRow = row();
                TextView kind = text(t(lent ? "lent" : "borrowed"), 8,
                        lent ? c.income : c.expense, true);
                kind.setPadding(dp(5), dp(2), dp(5), dp(2));
                kind.setBackground(round(a(lent ? c.income : c.expense, 0.15f), 4));
                nameRow.addView(kind, lp(WRAP, WRAP));
                TextView person = text(debt.person, 12, c.onSurface, true);
                LinearLayout.LayoutParams personParams = lp(WRAP, WRAP);
                personParams.leftMargin = dp(6);
                nameRow.addView(person, personParams);
                copy.addView(nameRow, lp(MATCH, WRAP));

                TextView detail = text(t("due") + " " + debt.due + " \u2022 "
                        + t("paid_amt") + " RM " + DatabaseHelper.formatRM(debt.paidSen),
                        10, a(c.onSurface, 0.65f), false);
                LinearLayout.LayoutParams detailParams = lp(MATCH, WRAP);
                detailParams.topMargin = dp(2);
                copy.addView(detail, detailParams);

                card.addView(text("RM " + DatabaseHelper.formatRM(debt.remainingSen()),
                        12, c.onSurface, true), lp(WRAP, WRAP));
                addBottom(page, card, 8);
            }
        }

        space(page, 6);
        addSectionHeader(page, t("security_backup"), null, null);

        LinearLayout security = col();
        security.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.14f), 1));
        security.setClipToOutline(true);

        security.addView(securityRow("\uD83D\uDD12", c.primary, t("pin_title"), t("pin_sub"),
                        onBadge(), () -> showToast(t("toast_pin"), false)),
                lp(MATCH, WRAP));
        security.addView(securityDivider(), lp(MATCH, dp(1)));
        security.addView(securityRow("\uD83D\uDCE4", 0xFFD97706, t("export_title"),
                        t("export_sub"), chevron(),
                        () -> showToast(t("toast_export"), false)),
                lp(MATCH, WRAP));
        security.addView(securityDivider(), lp(MATCH, dp(1)));
        security.addView(securityRow("\uD83D\uDCBE", 0xFF0284C7, t("backup_title"),
                        t("backup_sub"), chevron(),
                        () -> showToast(t("toast_backup"), false)),
                lp(MATCH, WRAP));

        addBottom(page, security, 0);
    }

    private LinearLayout securityRow(String glyph, int glyphColor, String title, String subtitle,
                                     View trailing, Runnable onClick) {
        LinearLayout row = row();
        row.setPadding(dp(14), dp(12), dp(14), dp(12));
        row.setClickable(true);
        row.setFocusable(true);
        row.setBackground(ripple(Color.TRANSPARENT, 0));
        row.setOnClickListener(v -> onClick.run());

        TextView icon = text(glyph, 15, glyphColor, false);
        icon.setGravity(Gravity.CENTER);
        row.addView(icon, lp(dp(28), dp(28)));

        LinearLayout copy = col();
        LinearLayout.LayoutParams copyParams = lp(0, WRAP, 1f);
        copyParams.leftMargin = dp(10);
        row.addView(copy, copyParams);
        copy.addView(text(title, 12, c.onSurface, true), lp(MATCH, WRAP));
        copy.addView(text(subtitle, 10, a(c.onSurface, 0.65f), false), lp(MATCH, WRAP));

        row.addView(trailing, lp(WRAP, WRAP));
        return row;
    }

    private View securityDivider() {
        View divider = new View(this);
        divider.setBackgroundColor(a(c.outline, 0.12f));
        return divider;
    }

    private TextView onBadge() {
        TextView badge = text(t("on"), 9, c.income, true);
        badge.setPadding(dp(8), dp(2), dp(8), dp(2));
        badge.setBackground(round(a(c.income, 0.15f), 99));
        return badge;
    }

    private TextView chevron() {
        return text("\u203A", 18, a(c.onSurface, 0.5f), false);
    }

    // -------------------------------------------------------------- quick add

    private void openQuickAdd() {
        closeOverlay();
        overlay.setVisibility(View.VISIBLE);

        FrameLayout scrim = new FrameLayout(this);
        scrim.setBackgroundColor(0x8C000000);
        scrim.setClickable(true);
        scrim.setOnClickListener(v -> closeOverlay());
        overlay.addView(scrim, new FrameLayout.LayoutParams(MATCH, MATCH));

        LinearLayout sheet = col();
        sheet.setBackground(roundTop(c.surface, 32));
        sheet.setPadding(dp(16), dp(14), dp(16), dp(20));
        sheet.setElevation(dp(16));
        sheet.setClickable(true);
        FrameLayout.LayoutParams sheetParams =
                new FrameLayout.LayoutParams(MATCH, WRAP, Gravity.BOTTOM);
        overlay.addView(sheet, sheetParams);

        final String[] qaType = {"expense"};
        final long[] qaAmount = {0L};
        final String[] qaCat = {"makan"};
        final ArrayList<Wallet> wallets = db.getWallets();
        final Wallet[] selectedWallet = {wallets.isEmpty() ? null : wallets.get(0)};
        final TextView[] amountView = new TextView[1];
        final TextView[] walletView = new TextView[1];
        final LinearLayout[] chipsRow = new LinearLayout[1];
        final Runnable[] updateAmount = new Runnable[1];
        final Runnable[] styleTypes = new Runnable[1];
        final Runnable[] rebuildChips = new Runnable[1];

        // Header: expense / income / transfer + close
        LinearLayout head = row();
        LinearLayout segment = row();
        segment.setPadding(dp(4), dp(4), dp(4), dp(4));
        segment.setBackground(round(a(c.onSurface, 0.05f), 12));

        final String[] typeKeys = {"expense", "income", "transfer"};
        final String[] typeLabels = {t("expense_type"), t("income_type"), t("transfer_type")};
        final TextView[] typeViews = new TextView[3];
        for (int i = 0; i < typeKeys.length; i++) {
            final int index = i;
            TextView type = text(typeLabels[i], 10, a(c.onSurface, 0.7f), true);
            type.setPadding(dp(9), dp(6), dp(9), dp(6));
            type.setGravity(Gravity.CENTER);
            type.setOnClickListener(v -> {
                qaType[0] = typeKeys[index];
                if ("income".equals(qaType[0])) {
                    qaCat[0] = "salary";
                } else if ("salary".equals(qaCat[0])) {
                    qaCat[0] = "makan";
                }
                styleTypes[0].run();
                rebuildChips[0].run();
            });
            typeViews[i] = type;
            segment.addView(type, lp(WRAP, WRAP));
        }
        head.addView(segment, lp(WRAP, WRAP));
        head.addView(new View(this), lp(0, 1, 1f));

        TextView close = text("\u2715", 14, c.onSurface, false);
        close.setGravity(Gravity.CENTER);
        close.setBackground(ripple(a(c.onSurface, 0.06f), 99));
        close.setOnClickListener(v -> closeOverlay());
        head.addView(close, lp(dp(32), dp(32)));
        sheet.addView(head, lp(MATCH, WRAP));

        space(sheet, 10);

        LinearLayout amountBox = row();
        amountBox.setPadding(dp(12), dp(10), dp(12), dp(10));
        amountBox.setBackground(round(c.surfaceContainer, 16));
        TextView amountHint = text(t("myr_sen"), 10, a(c.onSurface, 0.65f), true);
        amountBox.addView(amountHint, lp(0, WRAP, 1f));
        LinearLayout amountRow = row();
        amountRow.setGravity(Gravity.BOTTOM);
        amountRow.addView(text("RM", 14, a(c.onSurface, 0.7f), true), lp(WRAP, WRAP));
        amountView[0] = display("0.00", 26, c.onSurface);
        LinearLayout.LayoutParams amountParams = lp(WRAP, WRAP);
        amountParams.leftMargin = dp(4);
        amountRow.addView(amountView[0], amountParams);
        amountBox.addView(amountRow, lp(WRAP, WRAP));
        sheet.addView(amountBox, lp(MATCH, WRAP));

        space(sheet, 10);

        LinearLayout categoryHeader = row();
        categoryHeader.addView(text(t("category_wallet"), 10, a(c.onSurface, 0.7f), true),
                lp(0, WRAP, 1f));
        walletView[0] = text(walletLabel(selectedWallet[0]) + " \u25BE", 11, c.primary, true);
        walletView[0].setOnClickListener(v -> pickWallet(selectedWallet, walletView[0]));
        categoryHeader.addView(walletView[0], lp(WRAP, WRAP));
        sheet.addView(categoryHeader, lp(MATCH, WRAP));

        HorizontalScrollView categoryScroll = new HorizontalScrollView(this);
        categoryScroll.setHorizontalScrollBarEnabled(false);
        chipsRow[0] = row();
        LinearLayout.LayoutParams chipsParams = lp(MATCH, WRAP);
        chipsParams.topMargin = dp(6);
        categoryScroll.addView(chipsRow[0], new FrameLayout.LayoutParams(WRAP, WRAP));
        sheet.addView(categoryScroll, chipsParams);

        space(sheet, 8);

        LinearLayout noteRow = row();
        EditText noteInput = new EditText(this);
        noteInput.setSingleLine(true);
        noteInput.setHint(t("note_hint"));
        noteInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
        noteInput.setTextColor(c.onSurface);
        noteInput.setHintTextColor(a(c.onSurface, 0.5f));
        noteInput.setPadding(dp(10), dp(8), dp(10), dp(8));
        noteInput.setBackground(roundStroke(Color.TRANSPARENT, 12, a(c.outline, 0.25f), 1));
        noteRow.addView(noteInput, lp(0, WRAP, 1f));

        TextView template = text("\u26A1 RM6.50", 10, c.onPrimaryContainer, true);
        template.setPadding(dp(10), dp(8), dp(10), dp(8));
        template.setBackground(ripple(c.primaryContainer, 12));
        template.setOnClickListener(v -> {
            qaType[0] = "expense";
            qaCat[0] = "makan";
            qaAmount[0] = 650L;
            noteInput.setText(t("template_note"));
            styleTypes[0].run();
            rebuildChips[0].run();
            updateAmount[0].run();
        });
        LinearLayout.LayoutParams templateParams = lp(WRAP, WRAP);
        templateParams.leftMargin = dp(8);
        noteRow.addView(template, templateParams);
        sheet.addView(noteRow, lp(MATCH, WRAP));

        space(sheet, 10);

        LinearLayout keypad = col();
        String[] keys = {"1", "2", "3", "4", "5", "6", "7", "8", "9", "00", "0", "\u232B"};
        for (int rowIndex = 0; rowIndex < 4; rowIndex++) {
            LinearLayout keyRow = row();
            for (int column = 0; column < 3; column++) {
                String key = keys[rowIndex * 3 + column];
                TextView button = keypadButton(key);
                button.setOnClickListener(v -> {
                    if ("\u232B".equals(key)) {
                        qaAmount[0] /= 10L;
                    } else {
                        try {
                            long next = Long.parseLong(String.valueOf(qaAmount[0]) + key);
                            if (next <= 99999999L) {
                                qaAmount[0] = next;
                            }
                        } catch (NumberFormatException ignored) {
                            // Ignore impossible input.
                        }
                    }
                    updateAmount[0].run();
                });
                LinearLayout.LayoutParams keyParams = lp(0, dp(44), 1f);
                if (column < 2) keyParams.rightMargin = dp(6);
                if (rowIndex < 3) keyParams.bottomMargin = dp(6);
                keyRow.addView(button, keyParams);
            }
            keypad.addView(keyRow, lp(MATCH, WRAP));
        }
        sheet.addView(keypad, lp(MATCH, WRAP));

        space(sheet, 12);

        TextView save = text("\u2713  " + t("save_tx"), 14, c.onPrimary, true);
        save.setGravity(Gravity.CENTER);
        save.setBackground(ripple(c.primary, 16));
        save.setOnClickListener(v -> {
            if (qaAmount[0] <= 0L) {
                showToast(t("enter_amount"), false);
                return;
            }
            if (selectedWallet[0] == null) {
                showToast(t("save_error"), false);
                return;
            }
            String note = noteInput.getText().toString().trim();
            if (note.isEmpty()) {
                note = CategoryInfo.get(qaCat[0]).label(lang);
            }
            long result = db.addTransaction(qaType[0], qaAmount[0], qaCat[0],
                    selectedWallet[0].id, note);
            if (result == -1L) {
                showToast(t("save_error"), false);
                return;
            }
            long saved = qaAmount[0];
            closeOverlay();
            render();
            showToast(t("added") + " RM " + DatabaseHelper.formatRM(saved) + " (" + note + ")", false);
        });
        sheet.addView(save, lp(MATCH, dp(48)));

        updateAmount[0] = () -> amountView[0].setText(DatabaseHelper.formatRM(qaAmount[0]));
        styleTypes[0] = () -> {
            for (int i = 0; i < typeKeys.length; i++) {
                boolean active = typeKeys[i].equals(qaType[0]);
                int fill = "expense".equals(typeKeys[i]) ? 0xFFE11D48
                        : "income".equals(typeKeys[i]) ? 0xFF059669 : 0xFF0284C7;
                typeViews[i].setBackground(active ? round(fill, 9) : round(Color.TRANSPARENT, 9));
                typeViews[i].setTextColor(active ? Color.WHITE : a(c.onSurface, 0.7f));
            }
        };
        rebuildChips[0] = () -> {
            LinearLayout chips = chipsRow[0];
            chips.removeAllViews();
            String[] categoryKeys = "income".equals(qaType[0])
                    ? CategoryInfo.INCOME_KEYS : CategoryInfo.EXPENSE_KEYS;
            for (String key : categoryKeys) {
                CategoryInfo cat = CategoryInfo.get(key);
                boolean active = key.equals(qaCat[0]);
                TextView chip = text(cat.emoji + "  " + cat.shortLabel(lang), 10,
                        active ? Color.WHITE : c.onSurface, true);
                chip.setPadding(dp(10), dp(7), dp(10), dp(7));
                chip.setBackground(active
                        ? round(cat.color, 12)
                        : roundStroke(c.surfaceContainer, 12, a(c.outline, 0.2f), 1));
                chip.setOnClickListener(v -> {
                    qaCat[0] = key;
                    rebuildChips[0].run();
                });
                LinearLayout.LayoutParams chipParams = lp(WRAP, WRAP);
                chipParams.rightMargin = dp(6);
                chips.addView(chip, chipParams);
            }
        };

        styleTypes[0].run();
        rebuildChips[0].run();
        updateAmount[0].run();
    }

    private String walletLabel(Wallet wallet) {
        return wallet == null ? "\u2014" : wallet.name;
    }

    private void pickWallet(final Wallet[] selected, final TextView walletView) {
        final ArrayList<Wallet> wallets = db.getWallets();
        if (wallets.isEmpty()) {
            return;
        }
        String[] names = new String[wallets.size()];
        for (int i = 0; i < wallets.size(); i++) {
            names[i] = wallets.get(i).name;
        }
        new AlertDialog.Builder(this)
                .setTitle(t("category_wallet"))
                .setItems(names, (dialog, which) -> {
                    selected[0] = wallets.get(which);
                    walletView.setText(names[which] + " \u25BE");
                })
                .show();
    }

    private TextView keypadButton(String key) {
        boolean backspace = "\u232B".equals(key);
        TextView button = display(key, backspace ? 16 : 18, c.onSurface);
        button.setGravity(Gravity.CENTER);
        button.setBackground(ripple(backspace ? c.surfaceContainerHigh : c.surfaceContainer, 12));
        return button;
    }

    // ------------------------------------------------------------- onboarding

    private void openOnboarding() {
        closeOverlay();
        overlay.setVisibility(View.VISIBLE);

        LinearLayout page = col();
        page.setBackgroundColor(c.surface);
        page.setPadding(dp(24), dp(20), dp(24), dp(24));
        overlay.addView(page, new FrameLayout.LayoutParams(MATCH, MATCH));

        LinearLayout top = row();
        LinearLayout dots = row();
        final View[] dotViews = new View[3];
        for (int i = 0; i < 3; i++) {
            View dot = new View(this);
            dotViews[i] = dot;
            LinearLayout.LayoutParams dotParams = lp(dp(i == 0 ? 24 : 8), dp(6));
            if (i > 0) dotParams.leftMargin = dp(6);
            dots.addView(dot, dotParams);
        }
        top.addView(dots, lp(0, WRAP, 1f));
        TextView skip = text("Skip", 11, a(c.onSurface, 0.7f), true);
        skip.setPadding(dp(8), dp(4), 0, dp(4));
        skip.setOnClickListener(v -> closeOverlay());
        top.addView(skip, lp(WRAP, WRAP));
        page.addView(top, lp(MATCH, WRAP));

        final LinearLayout body = col();
        body.setGravity(Gravity.CENTER_VERTICAL);
        page.addView(body, lp(MATCH, 0, 1f));

        final TextView next = text("", 14, c.onPrimary, true);
        next.setGravity(Gravity.CENTER);
        next.setBackground(ripple(c.primary, 16));
        page.addView(next, lp(MATCH, dp(48)));

        final int[] step = {1};
        final Runnable[] renderStep = new Runnable[1];
        renderStep[0] = () -> {
            for (int i = 0; i < 3; i++) {
                boolean active = i + 1 == step[0];
                LinearLayout.LayoutParams params = lp(dp(active ? 24 : 8), dp(6));
                if (i > 0) params.leftMargin = dp(6);
                dotViews[i].setLayoutParams(params);
                dotViews[i].setBackground(round(active ? c.primary : a(c.primary, 0.3f), 99));
            }

            body.removeAllViews();
            if (step[0] == 1) {
                next.setText("Next: First Wallet");
                body.addView(onboardingIcon("\uD83C\uDF10", c.primary), lp(dp(48), dp(48)));
                body.addView(onboardingTitle("Step 1: Currency & Language"));
                body.addView(onboardingDescription("All amounts are stored as exact integer sen offline on your device."));

                LinearLayout card = row();
                card.setPadding(dp(14), dp(12), dp(14), dp(12));
                card.setBackground(roundStroke(Color.TRANSPARENT, 16, c.primary, 2));
                card.addView(text("Malaysian Ringgit (MYR / RM)", 11, c.onSurface, true),
                        lp(0, WRAP, 1f));
                card.addView(text("Default", 11, c.primary, true), lp(WRAP, WRAP));
                LinearLayout.LayoutParams cardParams = lp(MATCH, WRAP);
                cardParams.topMargin = dp(14);
                body.addView(card, cardParams);

                LinearLayout second = row();
                second.setPadding(dp(14), dp(12), dp(14), dp(12));
                second.setBackground(roundStroke(Color.TRANSPARENT, 16, a(c.outline, 0.2f), 1));
                second.addView(text("English / Bahasa Malaysia", 11, c.onSurface, true),
                        lp(0, WRAP, 1f));
                second.addView(text("Bilingual", 11, a(c.onSurface, 0.65f), false),
                        lp(WRAP, WRAP));
                LinearLayout.LayoutParams secondParams = lp(MATCH, WRAP);
                secondParams.topMargin = dp(8);
                body.addView(second, secondParams);
            } else if (step[0] == 2) {
                next.setText("Next: Optional PIN");
                body.addView(onboardingIcon("\uD83D\uDC5B", c.amber), lp(dp(48), dp(48)));
                body.addView(onboardingTitle("Step 2: Create First Wallet"));
                body.addView(onboardingDescription("Track cash, bank accounts, or Malaysian e-wallets like Touch 'n Go and MAE."));

                LinearLayout card = col();
                card.setPadding(dp(16), dp(14), dp(16), dp(14));
                card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.2f), 1));
                TextView label = text("SELECTED PRESET", 9, a(c.onSurface, 0.6f), true);
                label.setLetterSpacing(0.08f);
                card.addView(label, lp(MATCH, WRAP));
                card.addView(text("Maybank MAE \u2022 Bank", 14, c.onSurface, true),
                        lp(MATCH, WRAP));
                card.addView(text("Opening Balance: RM 4,850.40", 11,
                        a(c.onSurface, 0.75f), false), lp(MATCH, WRAP));
                LinearLayout.LayoutParams cardParams = lp(MATCH, WRAP);
                cardParams.topMargin = dp(14);
                body.addView(card, cardParams);
            } else {
                next.setText("Start Tracking");
                body.addView(onboardingIcon("\uD83D\uDEE1", c.primary), lp(dp(48), dp(48)));
                body.addView(onboardingTitle("Step 3: Biometric & PIN Lock"));
                body.addView(onboardingDescription("100% offline - zero cloud sync, zero ads, zero account registration. Protect your ledger locally."));

                LinearLayout card = row();
                card.setPadding(dp(14), dp(12), dp(14), dp(12));
                card.setBackground(roundStroke(c.surfaceContainer, 16, a(c.outline, 0.2f), 1));
                card.addView(text("Enable Fingerprint + 6-Digit PIN", 11, c.onSurface, true),
                        lp(0, WRAP, 1f));
                TextView enabled = text("Enabled", 9, c.onPrimary, true);
                enabled.setPadding(dp(8), dp(3), dp(8), dp(3));
                enabled.setBackground(round(c.primary, 99));
                card.addView(enabled, lp(WRAP, WRAP));
                LinearLayout.LayoutParams cardParams = lp(MATCH, WRAP);
                cardParams.topMargin = dp(14);
                body.addView(card, cardParams);
            }
        };

        next.setOnClickListener(v -> {
            if (step[0] < 3) {
                step[0]++;
                renderStep[0].run();
            } else {
                closeOverlay();
                showToast(t("setup_done"), false);
            }
        });

        renderStep[0].run();
    }

    private TextView onboardingIcon(String emoji, int color) {
        TextView view = text(emoji, 22, color, false);
        view.setGravity(Gravity.CENTER);
        view.setBackground(round(a(color, 0.15f), 16));
        return view;
    }

    private TextView onboardingTitle(String value) {
        TextView view = display(value, 20, c.onSurface);
        LinearLayout.LayoutParams params = lp(MATCH, WRAP);
        params.topMargin = dp(16);
        view.setLayoutParams(params);
        return view;
    }

    private TextView onboardingDescription(String value) {
        TextView view = text(value, 12, a(c.onSurface, 0.75f), false);
        view.setLineSpacing(dpf(3), 1.15f);
        LinearLayout.LayoutParams params = lp(MATCH, WRAP);
        params.topMargin = dp(6);
        view.setLayoutParams(params);
        return view;
    }
}
