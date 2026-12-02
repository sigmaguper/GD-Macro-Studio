package app.sigma.fpsmonitor;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.Choreographer;
import android.widget.TextView;

import java.util.Locale;

public class OverlayService extends Service implements Choreographer.FrameCallback {
    private WindowManager windowManager;
    private WindowManager.LayoutParams params;
    private TextView badge;
    private boolean active;
    private long lastFrame;
    private long secondStart;
    private int frames;
    private int fps;

    @Override public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        badge = new TextView(this);
        badge.setTextColor(Color.WHITE);
        badge.setTextSize(12);
        badge.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        badge.setPadding(18, 12, 18, 12);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(0xE6192036);
        bg.setCornerRadius(28f);
        bg.setStroke(2, 0xFF7890FF);
        badge.setBackground(bg);
        badge.setText("SIGMA  •  FPS UI: --");
        int type = Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 24;
        params.y = 120;
        badge.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY;
            private float downX, downY;
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = params.x; startY = params.y;
                    downX = e.getRawX(); downY = e.getRawY();
                    return true;
                }
                if (e.getAction() == MotionEvent.ACTION_MOVE) {
                    params.x = startX + (int)(e.getRawX() - downX);
                    params.y = startY + (int)(e.getRawY() - downY);
                    windowManager.updateViewLayout(badge, params);
                    return true;
                }
                return e.getAction() == MotionEvent.ACTION_UP;
            }
        });
        try { windowManager.addView(badge, params); } catch (Exception ignored) { stopSelf(); }
        active = true;
        Choreographer.getInstance().postFrameCallback(this);
    }

    @Override public void doFrame(long time) {
        if (!active) return;
        if (lastFrame != 0L) {
            frames++;
            if (secondStart == 0L) secondStart = time;
            if (time - secondStart >= 1_000_000_000L) {
                fps = frames;
                frames = 0;
                secondStart = time;
                float hz = windowManager.getDefaultDisplay().getRefreshRate();
                badge.setText(String.format(Locale.US, "SIGMA  •  FPS UI: %d  •  %.0f Hz", fps, hz));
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
        Choreographer.getInstance().removeFrameCallback(this);
        if (badge != null && badge.getParent() != null) {
            try { windowManager.removeView(badge); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
