package com.duitku.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

/** Donut chart matching the prototype's SVG category breakdown. */
public class DonutChartView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final List<Long> values = new ArrayList<>();
    private final List<Integer> colors = new ArrayList<>();
    private int trackColor = 0x22000000;

    public DonutChartView(Context context) {
        super(context);
    }

    public DonutChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public DonutChartView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setData(List<Long> values, List<Integer> colors, int trackColor) {
        this.values.clear();
        this.colors.clear();
        if (values != null && colors != null && values.size() == colors.size()) {
            this.values.addAll(values);
            this.colors.addAll(colors);
        }
        this.trackColor = trackColor;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float size = Math.min(getWidth(), getHeight());
        float stroke = getResources().getDisplayMetrics().density * 12f;
        float inset = stroke / 2f;
        oval.set((getWidth() - size) / 2f + inset, (getHeight() - size) / 2f + inset,
                (getWidth() + size) / 2f - inset, (getHeight() + size) / 2f - inset);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(trackColor);
        canvas.drawArc(oval, 0f, 360f, false, paint);

        long total = 0L;
        for (Long value : values) {
            total += value == null ? 0L : value;
        }
        if (total <= 0L) {
            return;
        }

        float start = -90f;
        for (int i = 0; i < values.size(); i++) {
            float sweep = values.get(i) * 360f / total;
            paint.setColor(colors.get(i));
            canvas.drawArc(oval, start, sweep, false, paint);
            start += sweep;
        }
    }
}
