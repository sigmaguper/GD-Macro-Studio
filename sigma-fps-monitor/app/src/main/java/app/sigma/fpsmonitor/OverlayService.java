package app.sigma.fpsmonitor;

import android.app.Service;\nimport android.app.Notification;\nimport android.app.NotificationChannel;\nimport android.app.NotificationManager;\nimport android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.view.Choreographer;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

import java.util.Locale;

public class OverlayService extends Service implements Choreographer.FrameCallback {
    private static final String PREFS = "sigma_monitor";
    private WindowManager wm;
    private WindowManager.LayoutParams params;
    private TextView badge;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean active;
    private long lastFrame;
    private long secondStart;
    private int frameCount;
    private int fps;

    private final Runnable refresh = new Runnable() {
        @Override public void run() {
            if (!active || badge == null) return;
            badge.setText(buildText());
            handler.postDelayed(this, 1000);
        }
    };

    @Override public void onCreate() {
        super.onCreate();
        startMonitorNotification();\n        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        badge = new TextView(this);
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(11);
        badge.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
        badge.setPadding(12, 9, 12, 9);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xD9162038);
        bg.setCornerRadius(15f);
        bg.setStroke(1, 0xFF718BFF);
        badge.setBackground(bg);
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.END;
        params.x = 12;
        params.y = 90;
        try {
            wm.addView(badge, params);
        } catch (Exception e) {
            stopSelf();
            return;
        }
        active = true;
        Choreographer.getInstance().postFrameCallback(this);
        handler.post(refresh);
    }

    private void startMonitorNotification() {
        String channelId = "sigma_monitor";
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(channelId, "Sigma Monitor", NotificationManager.IMPORTANCE_LOW);
            channel.setDescription("Плавающий системный монитор активен");
            manager.createNotificationChannel(channel);
        }
        Intent open = new Intent(this, MainActivity.class);
        PendingIntent pending = PendingIntent.getActivity(this, 0, open,
                PendingIntent.FLAG_UPDATE_CURRENT | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0));
        Notification notification = new Notification.Builder(this, Build.VERSION.SDK_INT >= 26 ? channelId : "")
                .setContentTitle("Sigma Monitor работает")
                .setContentText("Плавающий виджет показателей активен")
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setContentIntent(pending)
                .setOngoing(true)
                .build();
        startForeground(41, notification);
    }

    private boolean enabled(String key, boolean fallback) {
        return getSharedPreferences(PREFS, MODE_PRIVATE).getBoolean(key, fallback);
    }

    private String buildText() {
        StringBuilder out = new StringBuilder();
        if (enabled("metric_fps", true)) out.append("FPS  ").append(fps).append('\n');
        if (enabled("metric_cpu", false)) out.append("CPU  ").append(MetricsReader.cpuUsage()).append('\n');
        if (enabled("metric_gpu", false)) out.append("GPU  ").append(MetricsReader.gpuUsage()).append('\n');
        if (enabled("metric_cpu_temp", false)) out.append("CPU T  ").append(MetricsReader.temperature(false)).append('\n');
        if (enabled("metric_gpu_temp", false)) out.append("GPU T  ").append(MetricsReader.temperature(true)).append('\n');
        if (enabled("metric_ram", false)) out.append("RAM  ").append(MetricsReader.ram(this));
        String text = out.toString().trim();
        return text.isEmpty() ? "SIGMA  •  OFF" : text;
    }

    @Override public void doFrame(long time) {
        if (!active) return;
        if (lastFrame != 0L) {
            frameCount++;
            if (secondStart == 0L) secondStart = time;
            if (time - secondStart >= 1_000_000_000L) {
                fps = frameCount;
                frameCount = 0;
                secondStart = time;
            }
        }
        lastFrame = time;
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override public void onDestroy() {
        active = false;
        handler.removeCallbacksAndMessages(null);
        Choreographer.getInstance().removeFrameCallback(this);
        if (badge != null && badge.getParent() != null) {
            try { wm.removeView(badge); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
