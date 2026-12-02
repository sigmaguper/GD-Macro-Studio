# Sigma FPS Monitor

A lightweight Android app with a live frame-cadence display, rolling graph, min/max values, frame-time readout, and a movable floating overlay.

## Build

The Android project is in this directory. GitHub Actions builds a debug APK on pushes to this branch and on manual workflow dispatch.

The APK is uploaded as the workflow artifact **Sigma-FPS-Monitor-debug**.

## Measurement limits

Android's public SDK does not let a normal third-party app read the real FPS of another app or game. This project measures the frame cadence of its own UI/overlay using Choreographer. The DISPLAY value is the screen's reported refresh rate, not the game's FPS.

The overlay requires the Android permission **Display over other apps**. It can be moved by dragging it. Stop the overlay by force-stopping the app or using Android's app settings.

## Requirements

- Android 8.0 (API 26) or newer
- JDK 17 for building
- Android SDK platform 35
