package com.duitku.app.ui;

/**
 * Material 3 colour roles copied from the DuitKu HTML prototype.
 * Kept in code so light/dark switching can rebuild the screen instantly.
 */
public final class Palette {

    public final int primary;
    public final int onPrimary;
    public final int primaryContainer;
    public final int onPrimaryContainer;
    public final int secondary;
    public final int surface;
    public final int surfaceContainer;
    public final int surfaceContainerHigh;
    public final int onSurface;
    public final int onSurfaceVariant;
    public final int outline;
    public final int error;
    public final int income;
    public final int expense;
    public final int warning;
    public final int purple;
    public final int sky;
    public final int amber;

    private Palette(int primary, int onPrimary, int primaryContainer, int onPrimaryContainer,
                    int secondary, int surface, int surfaceContainer, int surfaceContainerHigh,
                    int onSurface, int onSurfaceVariant, int outline, int error,
                    int income, int expense, int warning, int purple, int sky, int amber) {
        this.primary = primary;
        this.onPrimary = onPrimary;
        this.primaryContainer = primaryContainer;
        this.onPrimaryContainer = onPrimaryContainer;
        this.secondary = secondary;
        this.surface = surface;
        this.surfaceContainer = surfaceContainer;
        this.surfaceContainerHigh = surfaceContainerHigh;
        this.onSurface = onSurface;
        this.onSurfaceVariant = onSurfaceVariant;
        this.outline = outline;
        this.error = error;
        this.income = income;
        this.expense = expense;
        this.warning = warning;
        this.purple = purple;
        this.sky = sky;
        this.amber = amber;
    }

    public static Palette light() {
        return new Palette(
                0xFF006C4C, 0xFFFFFFFF, 0xFF89F8C7, 0xFF002114,
                0xFFD4AF37, 0xFFFBFDF9, 0xFFEFF5F0, 0xFFE5ECE6,
                0xFF191C1A, 0xFF404943, 0xFF707973, 0xFFBA1A1A,
                0xFF059669, 0xFFE11D48, 0xFFD97706,
                0xFF7C3AED, 0xFF0284C7, 0xFFD97706);
    }

    public static Palette dark() {
        return new Palette(
                0xFF6CDBAC, 0xFF003826, 0xFF005138, 0xFF89F8C7,
                0xFFF2CA50, 0xFF0F1512, 0xFF19211D, 0xFF232C27,
                0xFFDFE4DF, 0xFFBFC9C2, 0xFF8A938C, 0xFFFFB4AB,
                0xFF34D399, 0xFFFB7185, 0xFFFBBF24,
                0xFFA78BFA, 0xFF38BDF8, 0xFFFBBF24);
    }

    /** Apply an alpha (0..1) to an opaque colour. */
    public static int alpha(int color, float fraction) {
        int a = Math.max(0, Math.min(255, Math.round(fraction * 255f)));
        return (color & 0x00FFFFFF) | (a << 24);
    }
}
