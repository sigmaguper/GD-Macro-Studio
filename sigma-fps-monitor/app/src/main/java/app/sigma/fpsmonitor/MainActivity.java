package app.sigma.fpsmonitor;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Locale;

public class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private FpsSampler sampler;
    private TextView fpsValue, minValue, maxValue, frameValue, refreshValue, statusValue;
    private GraphView graph;
    private boolean running = false;

    private final Runnable renderTask = new Runnable() {
        @Override public void run() {
            if (!running || sampler == null) return;
            FpsSampler.Stats s = sampler.snapshot();
            fpsValue.setText(String.format(Locale.US, "%.0f", s.fps));
            minValue.setText(s.frames == 0 ? "—" : String.format(Locale.US, "%.0f", s.min));
            maxValue.setText(s.frames == 0 ? "—" : String.format(Locale.US, "%.0f", s.max));
            frameValue.setText(s.frames == 0 ? "—" : String.format(Locale.US, "%.1f ms", s.frameMs));
            graph.setSamples(s.history);
            handler.postDelayed(this, 400);
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        sampler = new FpsSampler();
        buildUi();
    }

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w < 0 ? w : dp(w), h < 0 ? h : dp(h));
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(10, 14, 27));
        LinearLayout root = column();
        root.setPadding(dp(20), dp(28), dp(20), dp(24));
        scroll.addView(root);

        TextView brand = text("SIGMA  /  PERFORMANCE", 12, Color.rgb(115, 145, 255), true);
        root.addView(brand);
        TextView title = text("FPS Monitor", 30, Color.WHITE, true);
        LinearLayout.LayoutParams titleLp = lp(-1, -2);
        titleLp.topMargin = dp(8);
        root.addView(title, titleLp);
        TextView subtitle = text("Мониторинг плавности интерфейса", 14, 0xFF9AA6C2, false);
        root.addView(subtitle);

        LinearLayout hero = column();
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(dp(16), dp(22), dp(16), dp(20));
        hero.setBackground(roundBg(0xFF151D34, 24));
        LinearLayout.LayoutParams heroLp = lp(-1, -2);
        heroLp.topMargin = dp(24);
        root.addView(hero, heroLp);

        fpsValue = text("—", 64, Color.WHITE, true);
        hero.addView(fpsValue);
        TextView fpsLabel = text("FPS · текущий интерфейс приложения", 13, 0xFF9AA6C2, false);
        hero.addView(fpsLabel);

        graph = new GraphView(this);
        LinearLayout.LayoutParams graphLp = lp(-1, 120);
        graphLp.topMargin = dp(18);
        hero.addView(graph, graphLp);

        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams rowLp = lp(-1, -2);
        rowLp.topMargin = dp(14);
        root.addView(row1, rowLp);
        minValue = addStat(row1, "MIN FPS", "—");
        maxValue = addStat(row1, "MAX FPS", "—");

        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams row2Lp = lp(-1, -2);
        row2Lp.topMargin = dp(10);
        root.addView(row2, row2Lp);
        frameValue = addStat(row2, "FRAME TIME", "—");
        refreshValue = addStat(row2, "DISPLAY", getRefreshRate());

        TextView note = text("Важно: Android не предоставляет обычным приложениям доступ к FPS других игр. Здесь измеряется частота кадров самого монитора, а DISPLAY показывает частоту обновления экрана.", 12, 0xFF9AA6C2, false);
        note.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams noteLp = lp(-1, -2);
        noteLp.topMargin = dp(16);
        root.addView(note, noteLp);

        statusValue = text("●  Измерение включено при открытом приложении", 12, 0xFF70D6A4, true);
        LinearLayout.LayoutParams statusLp = lp(-1, -2);
        statusLp.topMargin = dp(18);
        root.addView(statusValue, statusLp);

        Button overlay = button("Включить плавающий монитор");
        LinearLayout.LayoutParams overlayLp = lp(-1, 52);
        overlayLp.topMargin = dp(18);
        root.addView(overlay, overlayLp);
        overlay.setOnClickListener(v -> enableOverlay());

        Button reset = button("Сбросить MIN / MAX");
        LinearLayout.LayoutParams resetLp = lp(-1, 48);
        resetLp.topMargin = dp(10);
        root.addView(reset, resetLp);
        reset.setOnClickListener(v -> {
            sampler.reset();
            graph.setSamples(new float[0]);
            minValue.setText("—");
            maxValue.setText("—");
        });

        setContentView(scroll);
    }

    private android.graphics.drawable.GradientDrawable roundBg(int color, int radius) {
        android.graphics.drawable.GradientDrawable d = new android.graphics.drawable.GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView addStat(LinearLayout row, String label, String initial) {
        LinearLayout card = column();
        card.setPadding(dp(15), dp(14), dp(12), dp(14));
        card.setBackground(roundBg(0xFF151D34, 18));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(82), 1f);
        p.setMargins(dp(4), 0, dp(4), 0);
        row.addView(card, p);
        card.addView(text(label, 10, 0xFF8493B5, true));
        TextView value = text(initial, 22, Color.WHITE, true);
        LinearLayout.LayoutParams v = lp(-1, -2);
        v.topMargin = dp(8);
        card.addView(value, v);
        return value;
    }

    private Button button(String label) {
        Button b = new Button(this);
        b.setText(label);
        b.setTransformationMethod(null);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setBackground(roundBg(0xFF526DFF, 16));
        return b;
    }

    private String getRefreshRate() {
        float hz = getWindowManager().getDefaultDisplay().getRefreshRate();
        return String.format(Locale.US, "%.0f Hz", hz);
    }

    private void enableOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            statusValue.setText("Разреши отображение поверх других приложений и нажми кнопку снова.");
            statusValue.setTextColor(0xFFFFC56E);
            return;
        }
        startService(new Intent(this, OverlayService.class));
        statusValue.setText("●  Плавающий монитор запущен");
        statusValue.setTextColor(0xFF70D6A4);
    }

    @Override protected void onResume() {
        super.onResume();
        if (sampler != null) {
            running = true;
            sampler.start();
            handler.removeCallbacks(renderTask);
            handler.post(renderTask);
        }
    }

    @Override protected void onPause() {
        running = false;
        handler.removeCallbacks(renderTask);
        if (sampler != null) sampler.stop();
        super.onPause();
    }
}
