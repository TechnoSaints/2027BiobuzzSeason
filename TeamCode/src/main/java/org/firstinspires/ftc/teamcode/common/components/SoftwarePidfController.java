package org.firstinspires.ftc.teamcode.common.components;

import com.qualcomm.robotcore.util.Range;

/** PIDF controller that converts normalized RPM error into a motor power command. */
public class SoftwarePidfController {
    private static final double MAX_INTEGRAL_ERROR = 5.0;
    private static final double MAX_INTEGRATION_INTERVAL_SECONDS = 0.25;

    private double p;
    private double i;
    private double d;
    private double f;
    private double integralError;
    private double previousNormalizedMeasurement;
    private long previousUpdateNanos;
    private boolean hasPreviousMeasurement;

    public SoftwarePidfController(double p, double i, double d, double f) {
        setCoefficients(p, i, d, f);
    }

    public void setCoefficients(double p, double i, double d, double f) {
        requireFinite(p, "P");
        requireFinite(i, "I");
        requireFinite(d, "D");
        requireFinite(f, "F");
        this.p = p;
        this.i = i;
        this.d = d;
        this.f = f;
    }

    public double calculatePower(double targetRpm, double measuredRpm, double maxRpm) {
        requireFinite(targetRpm, "Target RPM");
        requireFinite(measuredRpm, "Measured RPM");
        if (!Double.isFinite(maxRpm) || maxRpm <= 0.0) {
            throw new IllegalArgumentException("Maximum RPM must be finite and positive.");
        }

        if (targetRpm == 0.0) {
            reset();
            return 0.0;
        }

        long now = System.nanoTime();
        double normalizedTarget = targetRpm / maxRpm;
        double normalizedMeasurement = measuredRpm / maxRpm;
        double error = normalizedTarget - normalizedMeasurement;
        double intervalSeconds = previousUpdateNanos == 0L
                ? 0.0
                : (now - previousUpdateNanos) / 1_000_000_000.0;
        boolean validInterval = intervalSeconds > 0.0
                && intervalSeconds <= MAX_INTEGRATION_INTERVAL_SECONDS;

        double derivative = 0.0;
        if (hasPreviousMeasurement && validInterval) {
            derivative = -(normalizedMeasurement - previousNormalizedMeasurement)
                    / intervalSeconds;
        }

        double outputWithoutIntegral = p * error + d * derivative + f * normalizedTarget;
        double candidateIntegral = integralError;
        if (validInterval) {
            candidateIntegral = Range.clip(
                    integralError + error * intervalSeconds,
                    -MAX_INTEGRAL_ERROR,
                    MAX_INTEGRAL_ERROR);
        }
        double candidateOutput = outputWithoutIntegral + i * candidateIntegral;
        if (candidateOutput >= -1.0 && candidateOutput <= 1.0
                || candidateOutput > 1.0 && error < 0.0
                || candidateOutput < -1.0 && error > 0.0) {
            integralError = candidateIntegral;
        }

        previousNormalizedMeasurement = normalizedMeasurement;
        previousUpdateNanos = now;
        hasPreviousMeasurement = true;
        return Range.clip(outputWithoutIntegral + i * integralError, -1.0, 1.0);
    }

    public void reset() {
        integralError = 0.0;
        previousUpdateNanos = 0L;
        hasPreviousMeasurement = false;
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite.");
        }
    }
}
