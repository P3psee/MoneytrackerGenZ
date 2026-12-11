package com.duitku.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

/** Thin rounded progress bar used by the budget cards. */
public class ProgressView extends View {

    private final Paint trackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private float progress;
    private int trackColor = 0x22000000;
    private int barColor = 0xFF006C4C;

    public ProgressView(Context context) {
        super(context);
    }

    public ProgressView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ProgressView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setColors(int track, int bar) {
        this.trackColor = track;
        this.barColor = bar;
        invalidate();
    }

    /** Progress as 0..100. */
    public void setProgress(float percent) {
        this.progress = Math.max(0f, Math.min(100f, percent));
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float h = getHeight();
        float radius = h / 2f;
        trackPaint.setColor(trackColor);
        barPaint.setColor(barColor);

        rect.set(0f, 0f, getWidth(), h);
        canvas.drawRoundRect(rect, radius, radius, trackPaint);

        float width = getWidth() * progress / 100f;
        if (width > 0f) {
            rect.set(0f, 0f, Math.max(width, h), h);
            canvas.drawRoundRect(rect, radius, radius, barPaint);
        }
    }
}
