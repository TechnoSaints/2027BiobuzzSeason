package org.firstinspires.ftc.teamcode.common;

import android.content.Context;

import com.pedropathing.math.Pose;

/** Stores pose and trims in-memory between opmode runs within the current app process. */
public final class PoseStorage {
    private static Pose savedPose;
    private static double savedAimTrimX;
    private static double savedFlywheelTrimRpm;

    private PoseStorage() {
    }

    public static boolean hasSavedPose(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }
        return savedPose != null;
    }

    public static Pose load(Context context, Pose fallback) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }
        if (fallback == null) {
            throw new IllegalArgumentException("Fallback pose must be provided.");
        }

        if (savedPose == null) {
            return fallback;
        }
        return new Pose(savedPose.x(), savedPose.y(), savedPose.heading());
    }

    public static double loadAimTrimX(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }
        return savedAimTrimX;
    }

    public static double loadFlywheelTrimRpm(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }
        return savedFlywheelTrimRpm;
    }

    public static void save(Context context, Pose pose) {
        save(context, pose, loadAimTrimX(context), loadFlywheelTrimRpm(context));
    }

    public static void save(Context context, Pose pose, double aimTrimX) {
        save(context, pose, aimTrimX, loadFlywheelTrimRpm(context));
    }

    public static void save(
            Context context, Pose pose, double aimTrimX, double flywheelTrimRpm) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }
        if (pose == null) {
            throw new IllegalArgumentException("Pose must be provided.");
        }
        if (Double.isNaN(aimTrimX) || Double.isInfinite(aimTrimX)) {
            throw new IllegalArgumentException("Aim trim must be finite.");
        }
        if (Double.isNaN(flywheelTrimRpm) || Double.isInfinite(flywheelTrimRpm)) {
            throw new IllegalArgumentException("Flywheel trim must be finite.");
        }

        savedPose = new Pose(pose.x(), pose.y(), pose.heading());
        savedAimTrimX = aimTrimX;
        savedFlywheelTrimRpm = flywheelTrimRpm;
    }
}
