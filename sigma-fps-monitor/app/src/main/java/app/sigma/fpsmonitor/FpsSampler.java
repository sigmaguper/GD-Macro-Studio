package app.sigma.fpsmonitor;

import android.view.Choreographer;
import java.util.ArrayDeque;

final class FpsSampler implements Choreographer.FrameCallback {
    static final class Stats {
        final float fps, min, max, frameMs;
        final int frames;
        final float[] history;
        Stats(float fps, float min, float max, float frameMs, int frames, float[] history) {
            this.fps = fps; this.min = min; this.max = max; this.frameMs = frameMs;
            this.frames = frames; this.history = history;
        }
    }

    private boolean active;
    private long lastFrame;
    private long lastSecond;
    private int frameCount;
    private float currentFps;
    private float min = Float.MAX_VALUE;
    private float max;
    private float frameMs;
    private final ArrayDeque<Float> samples = new ArrayDeque<>();

    void start() {
        if (active) return;
        active = true;
        lastFrame = 0L;
        Choreographer.getInstance().postFrameCallback(this);
    }

    void stop() {
        active = false;
        Choreographer.getInstance().removeFrameCallback(this);
        lastFrame = 0L;
    }

    void reset() {
        min = Float.MAX_VALUE;
        max = 0f;
        frameCount = 0;
        samples.clear();
    }

    @Override public void doFrame(long frameTimeNanos) {
        if (!active) return;
        if (lastFrame != 0L) {
            long delta = frameTimeNanos - lastFrame;
            if (delta > 0L) {
                frameMs = delta / 1_000_000f;
                float instant = 1_000_000_000f / delta;
                if (lastSecond == 0L) lastSecond = frameTimeNanos;
                frameCount++;
                if (frameTimeNanos - lastSecond >= 1_000_000_000L) {
                    currentFps = frameCount;
                    min = Math.min(min, currentFps);
                    max = Math.max(max, currentFps);
                    samples.addLast(currentFps);
                    while (samples.size() > 48) samples.removeFirst();
                    frameCount = 0;
                    lastSecond = frameTimeNanos;
                }
            }
        }
        lastFrame = frameTimeNanos;
        Choreographer.getInstance().postFrameCallback(this);
    }

    synchronized Stats snapshot() {
        float[] h = new float[samples.size()];
        int i = 0;
        for (Float f : samples) h[i++] = f;
        return new Stats(currentFps, min == Float.MAX_VALUE ? 0f : min, max, frameMs, frameCount, h);
    }
}
