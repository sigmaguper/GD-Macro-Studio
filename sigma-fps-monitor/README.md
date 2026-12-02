# Sigma Monitor

Android overlay for selected live device metrics.

## Features
- Small fixed overlay in the upper-right corner.
- Independent switches for FPS, CPU load, GPU load, CPU/GPU temperature, and RAM.
- Android asks for the Display over other apps permission when the overlay is enabled.
- RAM usage uses Android ActivityManager.
- CPU load is estimated from /proc/stat when readable.
- CPU/GPU temperature and GPU utilization are best-effort sysfs reads and may be unavailable on some firmware.

## Important measurement limits
The FPS value is the frame cadence of the overlay itself, not the FPS of another game. A regular Android app cannot reliably inspect another app's rendered FPS through public SDK APIs. GPU and thermal sensor access depends on kernel and vendor permissions; unavailable readings are shown as n/d rather than fabricated.

## Build
Pushes to the sigma-fps-monitor branch build a debug APK. The workflow uploads an artifact and publishes the APK as the Sigma Monitor v1.1.0 GitHub release asset.
