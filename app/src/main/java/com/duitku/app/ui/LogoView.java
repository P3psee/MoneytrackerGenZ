package com.duitku.app.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

/** Small adaptive-icon style DuitKu logo badge used in the app bar. */
public class LogoView extends View {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF rect = new RectF();
    private final Path path = new Path();

    public LogoView(Context context) {
        super(context);
    }

    public LogoView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public LogoView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float radius = Math.min(w, h) * 0.24f;

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new LinearGradient(0, 0, w, h, 0xFF006C4C, 0xFF004630, Shader.TileMode.CLAMP));
        rect.set(0, 0, w, h);
        canvas.drawRoundRect(rect, radius, radius, paint);
        paint.setShader(null);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(1f, w * 0.018f));
        paint.setColor(0x2E89F8C7);
        float d = w * 0.37f;
        path.reset();
        path.moveTo(w / 2f, h / 2f - d);
        path.lineTo(w / 2f + d, h / 2f);
        path.lineTo(w / 2f, h / 2f + d);
        path.lineTo(w / 2f - d, h / 2f);
        path.close();
        canvas.drawPath(path, paint);

        paint.setColor(0x4DD4AF37);
        paint.setStrokeWidth(Math.max(1f, w * 0.013f));
        d = w * 0.27f;
        path.reset();
        path.moveTo(w / 2f, h / 2f - d);
        path.lineTo(w / 2f + d, h / 2f);
        path.lineTo(w / 2f, h / 2f + d);
        path.lineTo(w / 2f - d, h / 2f);
        path.close();
        canvas.drawPath(path, paint);

        paint.setColor(0xFFD4AF37);
        paint.setStrokeWidth(Math.max(2f, w * 0.07f));
        paint.setStrokeJoin(Paint.Join.ROUND);
        paint.setStyle(Paint.Style.STROKE);
        Typeface bold = Typeface.create("sans-serif", Typeface.BOLD);
        paint.setTypeface(bold);
        paint.setTextSize(w * 0.54f);
        paint.setTextAlign(Paint.Align.CENTER);
        float baseline = h / 2f - (paint.descent() + paint.ascent()) / 2f;
        canvas.drawText("D", w / 2f, baseline, paint);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xFF89F8C7);
        canvas.drawCircle(w / 2f, h * 0.52f, w * 0.14f, paint);

        paint.setColor(0xFF003826);
        paint.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
        paint.setTextSize(w * 0.115f);
        canvas.drawText("RM", w / 2f, h * 0.55f, paint);
    }
}
