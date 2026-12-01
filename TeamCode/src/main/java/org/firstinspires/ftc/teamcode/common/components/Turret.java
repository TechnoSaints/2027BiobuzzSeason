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
    private static final double VELOCITY_EMA_ALPHA = 2.0 / (3.0 + 1.0);

    private final DcMotorEx launcherMotor;
    private final DcMotorEx kickerMotor;
    private final ServoImplEx aimServo;
    private final SoftwarePidfController launcherController = new SoftwarePidfController(
            RobotConstants.TurretConstants.LAUNCHER_PID_P,
            RobotConstants.TurretConstants.LAUNCHER_PID_I,
            RobotConstants.TurretConstants.LAUNCHER_PID_D,
            RobotConstants.TurretConstants.LAUNCHER_PID_F);
    private double targetLauncherRpm;
    private boolean launcherVelocityControlEnabled;
    private double filteredLauncherRpm;

    public Turret(HardwareMap hardwareMap, Telemetry telemetry) {
        super(telemetry);
        launcherMotor = hardwareMap.get(
                DcMotorEx.class, RobotConstants.TurretConstants.LAUNCHER_MOTOR_NAME);
        launcherMotor.setDirection(RobotConstants.TurretConstants.LAUNCHER_MOTOR_DIRECTION);
        launcherMotor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        filteredLauncherRpm = readLauncherRpm();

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
    }

    /** Sets the launcher target speed in RPM. */
    public void setLauncherRpm(double rpm) {
        if (!Double.isFinite(rpm)) {
            throw new IllegalArgumentException("Launcher speed must be finite.");
        }
        double maxRpm = RobotConstants.TurretConstants.LAUNCHER_RATED_RPM;
        targetLauncherRpm = Range.clip(rpm, -maxRpm, maxRpm);
        launcherVelocityControlEnabled = true;
    }

    /** Returns the measured launcher speed in RPM. */
    public double getLauncherRpm() {
        return filteredLauncherRpm;
    }

    /** Returns whether the filtered launcher speed is within 100 RPM of its positive target. */
    public boolean isLauncherAtTargetVelocity() {
        return launcherVelocityControlEnabled
                && targetLauncherRpm > 0.0
                && Math.abs(getLauncherRpm() - targetLauncherRpm)
                <= RobotConstants.TurretConstants.LAUNCHER_VELOCITY_TOLERANCE_RPM;
    }

    public double getMaxLauncherRpm() {
        return RobotConstants.TurretConstants.LAUNCHER_RATED_RPM;
    }

    public void stopLauncher() {
        targetLauncherRpm = 0.0;
        launcherVelocityControlEnabled = false;
        launcherController.reset();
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
    }

    public double getAimPosition() {
        return aimServo.getPosition();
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
    public void update() {
        double measuredLauncherRpm = readLauncherRpm();
        filteredLauncherRpm += VELOCITY_EMA_ALPHA
                * (measuredLauncherRpm - filteredLauncherRpm);

        if (!launcherVelocityControlEnabled) {
            return;
        }
        launcherMotor.setPower(launcherController.calculatePower(
                targetLauncherRpm,
                filteredLauncherRpm,
                RobotConstants.TurretConstants.LAUNCHER_RATED_RPM));
    }

    private double readLauncherRpm() {
        return launcherMotor.getVelocity()
                * 60.0 / RobotConstants.TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV;
    }
}
