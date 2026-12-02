package app.sigma.fpsmonitor;

import android.app.ActivityManager;
import android.content.Context;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.util.Locale;

final class MetricsReader {
    private static long previousTotal;
    private static long previousIdle;

    private MetricsReader() {}

    static synchronized String cpuUsage() {
        try (BufferedReader r = new BufferedReader(new FileReader("/proc/stat"))) {
            String line = r.readLine();
            if (line == null || !line.startsWith("cpu ")) return "н/д";
            String[] p = line.trim().split("\\s+");
            long total = 0;
            for (int i = 1; i < p.length; i++) total += Long.parseLong(p[i]);
            long idle = Long.parseLong(p[4]) + (p.length > 5 ? Long.parseLong(p[5]) : 0);
            if (previousTotal == 0) {
                previousTotal = total;
                previousIdle = idle;
                return "…";
            }
            long dt = total - previousTotal;
            long di = idle - previousIdle;
            previousTotal = total;
            previousIdle = idle;
            if (dt <= 0) return "н/д";
            return String.format(Locale.US, "%.0f%%", Math.max(0, Math.min(100, 100.0 * (dt - di) / dt)));
        } catch (Exception e) {
            return "н/д";
        }
    }

    static String ram(Context context) {
        try {
            ActivityManager am = (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
            ActivityManager.MemoryInfo info = new ActivityManager.MemoryInfo();
            am.getMemoryInfo(info);
            long used = info.totalMem - info.availMem;
            return String.format(Locale.US, "%.1f/%.1f GB", used / 1073741824.0, info.totalMem / 1073741824.0);
        } catch (Exception e) {
            return "н/д";
        }
    }

    static String temperature(boolean gpu) {
        File root = new File("/sys/class/thermal");
        File[] zones = root.listFiles((dir, name) -> name.startsWith("thermal_zone"));
        if (zones == null) return "н/д";
        float best = Float.NaN;
        for (File zone : zones) {
            try {
                String type = read(new File(zone, "type")).toLowerCase(Locale.US);
                boolean matches = gpu
                        ? type.contains("gpu") || type.contains("mali")
                        : type.contains("cpu") || type.contains("soc") || type.contains("ap") || type.contains("cluster");
                if (!matches) continue;
                float value = Float.parseFloat(read(new File(zone, "temp")).trim());
                if (Math.abs(value) > 1000) value /= 1000f;
                if (value > -20 && value < 150 && (Float.isNaN(best) || value > best)) best = value;
            } catch (Exception ignored) {}
        }
        return Float.isNaN(best) ? "н/д" : String.format(Locale.US, "%.0f°C", best);
    }

    static String gpuUsage() {
        String[] paths = {
                "/sys/class/misc/mali0/device/utilization",
                "/sys/class/misc/mali0/utilization",
                "/sys/devices/platform/13000000.mali/utilization",
                "/sys/kernel/gpu/gpu_busy",
                "/sys/class/devfreq/gpufreq/gpu_busy"
        };
        for (String path : paths) {
            try {
                String s = read(new File(path)).trim();
                String digits = s.replaceAll("[^0-9.]", "");
                if (digits.isEmpty()) continue;
                float v = Float.parseFloat(digits);
                if (v >= 0 && v <= 100) return String.format(Locale.US, "%.0f%%", v);
            } catch (Exception ignored) {}
        }
        return "н/д";
    }

    private static String read(File f) throws Exception {
        try (BufferedReader r = new BufferedReader(new FileReader(f))) {
            return r.readLine();
        }
    }
}
