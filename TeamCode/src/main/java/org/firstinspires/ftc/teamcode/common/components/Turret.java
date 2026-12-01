package org.firstinspires.ftc.teamcode.common.components;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PwmControl;
import com.qualcomm.robotcore.hardware.ServoImplEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

/** Launcher turret with a 6000 RPM motor and an aim servo. */
public class Turret extends Component {
    private static final double AIM_POSITION_CHANGE_EPSILON = 0.0001;

    private final DcMotorEx launcherMotor;
    private final DcMotorEx kickerMotor;
    private final ServoImplEx aimServo;
    private double lastAimPosition;
    private long aimPositionStableSinceNanos;

    public Turret(HardwareMap hardwareMap, Telemetry telemetry) {
        super(telemetry);
        launcherMotor = hardwareMap.get(
                DcMotorEx.class, RobotConstants.TurretConstants.LAUNCHER_MOTOR_NAME);
        launcherMotor.setDirection(RobotConstants.TurretConstants.LAUNCHER_MOTOR_DIRECTION);
        launcherMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        launcherMotor.setVelocityPIDFCoefficients(
                RobotConstants.TurretConstants.LAUNCHER_VELOCITY_P,
                RobotConstants.TurretConstants.LAUNCHER_VELOCITY_I,
                RobotConstants.TurretConstants.LAUNCHER_VELOCITY_D,
                RobotConstants.TurretConstants.LAUNCHER_VELOCITY_F);

        kickerMotor = hardwareMap.get(
                DcMotorEx.class, RobotConstants.TurretConstants.KICKER_MOTOR_NAME);
        kickerMotor.setDirection(RobotConstants.TurretConstants.KICKER_MOTOR_DIRECTION);
        kickerMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        kickerMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        aimServo = hardwareMap.get(
                ServoImplEx.class, RobotConstants.TurretConstants.AIM_SERVO_NAME);
        aimServo.setPwmRange(new PwmControl.PwmRange(
                RobotConstants.TurretConstants.AIM_SERVO_PWM_MIN_MICROSECONDS,
                RobotConstants.TurretConstants.AIM_SERVO_PWM_MAX_MICROSECONDS));
        lastAimPosition = aimServo.getPosition();
        aimPositionStableSinceNanos = System.nanoTime();
    }

    /** Sets launcher output from -1.0 to 1.0. */
    public void setLauncherPower(double power) {
        if (!Double.isFinite(power)) {
            throw new IllegalArgumentException("Launcher power must be finite.");
        }
        launcherMotor.setPower(Range.clip(power, -1.0, 1.0));
    }

    /** Sets the launcher target speed in RPM. */
    public void setLauncherRpm(double rpm) {
        if (!Double.isFinite(rpm)) {
            throw new IllegalArgumentException("Launcher speed must be finite.");
        }
        double maxRpm = RobotConstants.TurretConstants.LAUNCHER_RATED_RPM;
        double clippedRpm = Range.clip(rpm, -maxRpm, maxRpm);
        double ticksPerSecond = clippedRpm
                * RobotConstants.TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV / 60.0;
        launcherMotor.setVelocity(ticksPerSecond);
    }

    /** Returns the measured launcher speed in RPM. */
    public double getLauncherRpm() {
        return launcherMotor.getVelocity()
                * 60.0 / RobotConstants.TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV;
    }

    public double getMaxLauncherRpm() {
        return RobotConstants.TurretConstants.LAUNCHER_RATED_RPM;
    }

    public void stopLauncher() {
        launcherMotor.setPower(0.0);
    }

    /** Runs the kicker wheel at 40% power to feed balls into the launcher. */
    public void runKickerForward() {kickerMotor.setPower(RobotConstants.TurretConstants.KICKER_POWER_PROPORTION);
    }

    /** Runs the kicker wheel at 40% power in reverse. */
    public void runKickerReverse() {kickerMotor.setPower(-RobotConstants.TurretConstants.KICKER_POWER_PROPORTION);
    }

    /** Stops the kicker wheel. */
    public void stopKicker() {
        kickerMotor.setPower(0.0);
    }

    /** Sets turret aim-servo position from 0.0 to 1.0. */
    public void setAimPosition(double position) {
        double clippedPosition = clampServoPosition(position);
        aimServo.setPosition(clippedPosition);
        if (Math.abs(clippedPosition - lastAimPosition) > AIM_POSITION_CHANGE_EPSILON) {
            lastAimPosition = clippedPosition;
            aimPositionStableSinceNanos = System.nanoTime();
        }
    }

    public double getAimPosition() {
        return aimServo.getPosition();
    }

    public boolean isAimStationaryFor(long durationNanos) {
        return System.nanoTime() - aimPositionStableSinceNanos >= durationNanos;
    }

    private double clampServoPosition(double position) {
        if (!Double.isFinite(position)) {
            throw new IllegalArgumentException("Servo position must be finite.");
        }
        return Range.clip(position, 0.0, 1.0);
    }

    @Override
    protected boolean isBusy() {
        return false;
    }

    @Override
    protected void update() {
        // The launcher and positional servos are controlled directly by their setters.
    }
}
