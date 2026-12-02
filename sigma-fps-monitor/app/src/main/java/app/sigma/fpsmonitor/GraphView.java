package app.sigma.fpsmonitor;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;

final class GraphView extends View {
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint grid = new Paint(Paint.ANTI_ALIAS_FLAG);
    private float[] samples = new float[0];

    GraphView(Context context) {
        super(context);
        line.setColor(0xFF7890FF);
        line.setStrokeWidth(4f);
        line.setStyle(Paint.Style.STROKE);
        line.setStrokeCap(Paint.Cap.ROUND);
        line.setStrokeJoin(Paint.Join.ROUND);
        grid.setColor(0xFF293451);
        grid.setStrokeWidth(1f);
    }

    void setSamples(float[] values) {
        samples = values == null ? new float[0] : values.clone();
        invalidate();
    }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c);
        float w = getWidth(), h = getHeight();
        for (int i = 1; i <= 3; i++) {
            float y = h * i / 4f;
            c.drawLine(0, y, w, y, grid);
        }
        if (samples.length < 2) return;
        float max = 120f;
        for (float v : samples) max = Math.max(max, v);
        Path p = new Path();
        for (int i = 0; i < samples.length; i++) {
            float x = w * i / (samples.length - 1f);
            float y = h - (Math.min(samples[i], max) / max) * (h - 8f) - 4f;
            if (i == 0) p.moveTo(x, y); else p.lineTo(x, y);
        }
        c.drawPath(p, line);
    }
}
