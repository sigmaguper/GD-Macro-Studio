package app.sigma.fpsmonitor;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final String PREFS = "sigma_monitor";
    private LinearLayout root;
    private TextView permissionStatus;

    private int dp(float v) {
        return (int) (v * getResources().getDisplayMetrics().density + 0.5f);
    }

    private GradientDrawable background(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(radius));
        return d;
    }

    private TextView label(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Color.rgb(10, 14, 27));
        getWindow().setNavigationBarColor(Color.rgb(10, 14, 27));
        buildUi();
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(Color.rgb(10, 14, 27));
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(28), dp(20), dp(28));
        scroll.addView(root);

        root.addView(label("SIGMA  /  SYSTEM MONITOR", 12, 0xFF91A6FF, true));
        TextView title = label("Sigma Monitor", 30, Color.WHITE, true);
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(-1, -2);
        titleLp.topMargin = dp(8);
        root.addView(title, titleLp);
        TextView subtitle = label("Компактный плавающий виджет показателей", 14, 0xFF9AA6C2, false);
        root.addView(subtitle);

        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(16), dp(16), dp(16), dp(12));
        panel.setBackground(background(0xFF151D34, 20));
        LinearLayout.LayoutParams panelLp = new LinearLayout.LayoutParams(-1, -2);
        panelLp.topMargin = dp(24);
        root.addView(panel, panelLp);
        panel.addView(label("ЧТО ПОКАЗЫВАТЬ", 12, 0xFF91A6FF, true));
        panel.addView(label("Отметь нужные показатели. Можно включить несколько.", 13, 0xFF9AA6C2, false));

        addToggle(panel, "FPS", "metric_fps", true);
        addToggle(panel, "CPU · загрузка процессора", "metric_cpu", false);
        addToggle(panel, "GPU · загрузка графики", "metric_gpu", false);
        addToggle(panel, "CPU TEMP · температура процессора", "metric_cpu_temp", false);
        addToggle(panel, "GPU TEMP · температура графики", "metric_gpu_temp", false);
        addToggle(panel, "RAM · использование памяти", "metric_ram", false);

        permissionStatus = label("", 12, 0xFF9AA6C2, false);
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(-1, -2);
        statusLp.topMargin = dp(18);
        root.addView(permissionStatus, statusLp);

        Button start = makeButton("Включить плавающий виджет");
        LinearLayout.LayoutParams startLp = new LinearLayout.LayoutParams(-1, dp(52));
        startLp.topMargin = dp(16);
        root.addView(start, startLp);
        start.setOnClickListener(v -> startOverlay());

        Button stop = makeButton("Выключить виджет");
        LinearLayout.LayoutParams stopLp = new LinearLayout.LayoutParams(-1, dp(48));
        stopLp.topMargin = dp(10);
        root.addView(stop, stopLp);
        stop.setOnClickListener(v -> {
            stopService(new Intent(this, OverlayService.class));
            permissionStatus.setText("Виджет выключен.");
        });

        TextView limitations = label(
                "Ограничения Android: FPS здесь означает частоту кадров самого виджета, а не гарантированный FPS игры. Доступность CPU/GPU и температур зависит от прошивки. Если система закрывает доступ к датчику, будет показано «н/д». RAM — память устройства.",
                12, 0xFF9AA6C2, false);
        limitations.setLineSpacing(dp(3), 1f);
        LinearLayout.LayoutParams infoLp = new LinearLayout.LayoutParams(-1, -2);
        infoLp.topMargin = dp(20);
        root.addView(limitations, infoLp);

        setContentView(scroll);
        updatePermissionStatus();
    }

    private void addToggle(LinearLayout panel, String title, String key, boolean defaultValue) {
        CheckBox cb = new CheckBox(this);
        cb.setText(title);
        cb.setTextSize(14);
        cb.setTextColor(Color.WHITE);
        cb.setButtonTintList(android.content.res.ColorStateList.valueOf(0xFF8DA0FF));
        cb.setPadding(0, dp(5), 0, dp(5));
        boolean value = getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(key, defaultValue);
        cb.setChecked(value);
        cb.setOnCheckedChangeListener((button, checked) ->
                getSharedPreferences(PREFS, MODE_PRIVATE).edit().putBoolean(key, checked).apply());
        panel.addView(cb);
    }

    private Button makeButton(String title) {
        Button b = new Button(this);
        b.setText(title);
        b.setTextColor(Color.WHITE);
        b.setTextSize(14);
        b.setTransformationMethod(null);
        b.setBackground(background(0xFF526DFF, 16));
        return b;
    }

    private void startOverlay() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Intent i = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(i);
            permissionStatus.setText("Разреши «Поверх других приложений», затем снова нажми «Включить».");
            permissionStatus.setTextColor(0xFFFFC56E);
            return;
        }
        boolean any = false;
        for (String key : new String[]{"metric_fps","metric_cpu","metric_gpu","metric_cpu_temp","metric_gpu_temp","metric_ram"}) {
            any |= getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(key, key.equals("metric_fps"));
        }
        if (!any) {
            permissionStatus.setText("Сначала выбери хотя бы один показатель.");
            permissionStatus.setTextColor(0xFFFFC56E);
            return;
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) startForegroundService(new Intent(this, OverlayService.class));
        else startService(new Intent(this, OverlayService.class));
        permissionStatus.setText("Виджет включён. Он закреплён в правом верхнем углу.");
        permissionStatus.setTextColor(0xFF70D6A4);
    }

    private void updatePermissionStatus() {
        boolean allowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.M || Settings.canDrawOverlays(this);
        permissionStatus.setText(allowed ? "Разрешение поверх приложений: включено" : "Для виджета потребуется разрешение поверх приложений.");
        permissionStatus.setTextColor(allowed ? 0xFF70D6A4 : 0xFF9AA6C2);
    }

    @Override protected void onResume() {
        super.onResume();
        if (permissionStatus != null) updatePermissionStatus();
    }
}
