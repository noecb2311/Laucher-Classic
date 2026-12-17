package com.tu.launcher;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class GoogleLogoView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public GoogleLogoView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float density = getResources().getDisplayMetrics().density;
        float stroke = 6 * density;
        float inset = stroke / 2 + density;
        RectF ring = new RectF(inset, inset, getWidth() - inset, getHeight() - inset);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(stroke);
        paint.setStrokeCap(Paint.Cap.BUTT);

        drawArc(canvas, ring, -135, 90, 0xffea4335);
        drawArc(canvas, ring, 135, 90, 0xfffbbc05);
        drawArc(canvas, ring, 45, 90, 0xff34a853);
        drawArc(canvas, ring, -45, 90, 0xff4285f4);

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0xff4285f4);
        float centerY = ring.centerY();
        canvas.drawRect(ring.centerX(), centerY - stroke / 2,
                ring.right, centerY + stroke / 2, paint);
    }

    private void drawArc(Canvas canvas, RectF bounds, float start, float sweep, int color) {
        paint.setColor(color);
        canvas.drawArc(bounds, start, sweep, false, paint);
    }
}
