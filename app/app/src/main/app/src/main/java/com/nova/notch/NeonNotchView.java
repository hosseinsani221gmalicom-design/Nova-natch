package com.nova.notch;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.SweepGradient;
import android.view.View;
import android.widget.FrameLayout;

public class NeonNotchView extends FrameLayout {

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float phase = 0;

    public NeonNotchView(Context context) {
        super(context);
        setWillNotDraw(false);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float w = getWidth();
        float h = getHeight();

        if (w <= 0 || h <= 0) return;

        float radius = h / 2f;

        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(8, 10, 18));
        canvas.drawRoundRect(0, 0, w, h, radius, radius, paint);

        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(3.2f);

        paint.setShader(new SweepGradient(
            w / 2f, h / 2f,
            new int[]{
                Color.CYAN,
                Color.BLUE,
                Color.MAGENTA,
                Color.RED,
                Color.YELLOW,
                Color.GREEN,
                Color.CYAN
            },
            null
        ));

        canvas.save();
        canvas.rotate(phase, w / 2f, h / 2f);
        canvas.drawRoundRect(
            1.8f, 1.8f,
            w - 1.8f, h - 1.8f,
            radius, radius, paint
        );
        canvas.restore();

        paint.setShader(null);
        paint.setStyle(Paint.Style.FILL);

        phase = (phase + 2.2f) % 360;
        postInvalidateDelayed(32);
    }
}
