package org.firstinspires.ftc.teamcode.common;

import android.content.Context;
import android.content.SharedPreferences;

import com.pedropathing.math.Pose;

/** Persists the latest Pedro Pathing pose between opmode runs. */
public final class PoseStorage {
    private static final String PREFERENCES_NAME = "pedro_pose";
    private static final String X_KEY = "x";
    private static final String Y_KEY = "y";
    private static final String HEADING_KEY = "heading";
    private static final String AIM_TRIM_X_KEY = "aim_trim_x";
    private static final String FLYWHEEL_TRIM_RPM_KEY = "flywheel_trim_rpm";

    private PoseStorage() {
    }

    public static boolean hasSavedPose(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        return preferences.contains(X_KEY)
                && preferences.contains(Y_KEY)
                && preferences.contains(HEADING_KEY);
    }

    public static Pose load(Context context, Pose fallback) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }
        if (fallback == null) {
            throw new IllegalArgumentException("Fallback pose must be provided.");
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        boolean hasX = preferences.contains(X_KEY);
        boolean hasY = preferences.contains(Y_KEY);
        boolean hasHeading = preferences.contains(HEADING_KEY);
        if (!hasX && !hasY && !hasHeading) {
            return fallback;
        }
        if (!hasX || !hasY || !hasHeading) {
            throw new IllegalStateException("Stored Pedro pose is incomplete.");
        }

        double x = parseCoordinate(preferences.getString(X_KEY, null), X_KEY);
        double y = parseCoordinate(preferences.getString(Y_KEY, null), Y_KEY);
        double heading = parseCoordinate(preferences.getString(HEADING_KEY, null), HEADING_KEY);
        return new Pose(x, y, heading);
    }

    public static double loadAimTrimX(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        String value = preferences.getString(AIM_TRIM_X_KEY, null);
        return value == null ? 0.0 : parseCoordinate(value, AIM_TRIM_X_KEY);
    }

    public static double loadFlywheelTrimRpm(Context context) {
        if (context == null) {
            throw new IllegalArgumentException("Context must be provided.");
        }

        SharedPreferences preferences =
                context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        String value = preferences.getString(FLYWHEEL_TRIM_RPM_KEY, null);
        return value == null ? 0.0 : parseCoordinate(value, FLYWHEEL_TRIM_RPM_KEY);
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

        SharedPreferences preferences =
                context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE);
        boolean saved = preferences.edit()
                .putString(X_KEY, Double.toString(pose.x()))
                .putString(Y_KEY, Double.toString(pose.y()))
                .putString(HEADING_KEY, Double.toString(pose.heading()))
                .putString(AIM_TRIM_X_KEY, Double.toString(aimTrimX))
                .putString(FLYWHEEL_TRIM_RPM_KEY, Double.toString(flywheelTrimRpm))
                .commit();
        if (!saved) {
            throw new IllegalStateException("Failed to save Pedro pose.");
        }
    }

    private static double parseCoordinate(String value, String key) {
        if (value == null) {
            throw new IllegalStateException("Stored Pedro pose is missing " + key + ".");
        }
        double coordinate;
        try {
            coordinate = Double.parseDouble(value);
        } catch (NumberFormatException exception) {
            throw new IllegalStateException(
                    "Stored Pedro pose has an invalid " + key + " value.", exception);
        }
        if (Double.isNaN(coordinate) || Double.isInfinite(coordinate)) {
            throw new IllegalStateException(
                    "Stored Pedro pose has a non-finite " + key + " value.");
        }
        return coordinate;
    }
}
