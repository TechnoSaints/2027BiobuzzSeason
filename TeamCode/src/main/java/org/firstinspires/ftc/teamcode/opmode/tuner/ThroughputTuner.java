package org.firstinspires.ftc.teamcode.opmode.tuner;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.teamcode.common.components.SoftwarePidfController;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

/**
 * Independent incremental control of flywheel (velocity), kicker (power) and intake (power).
 *
 * Gamepad 1:
 *   D-pad Up / Down    flywheel target velocity +/- step
 *   D-pad Right / Left flywheel velocity step larger / smaller
 *   Y / A              kicker power +/- 0.05
 *   X / B              intake power -/+ 0.05
 *   Right bumper       zero all targets
 */
@TeleOp(name = "ThroughputTuner", group = "Tuner")
public class ThroughputTuner extends OpMode {
    private static final double POWER_STEP = 0.05;
    private static final double[] VELOCITY_STEPS = {10, 25, 50, 100, 250};

    private DcMotorEx flywheel;
    private DcMotorEx kicker;
    private DcMotorEx intake;
    private SoftwarePidfController flywheelController;

    private double flywheelVelocity = 0;
    private double kickerPower = 0;
    private double intakePower = 0;
    private int stepIndex = 2;

    @Override
    public void init() {
        flywheel = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheel.setDirection(RobotConstants.TurretConstants.LAUNCHER_MOTOR_DIRECTION);
        flywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        flywheelController = new SoftwarePidfController(
                RobotConstants.TurretConstants.LAUNCHER_PID_P,
                RobotConstants.TurretConstants.LAUNCHER_PID_I,
                RobotConstants.TurretConstants.LAUNCHER_PID_D,
                RobotConstants.TurretConstants.LAUNCHER_PID_F);

        kicker = hardwareMap.get(DcMotorEx.class, "kicker");
        kicker.setDirection(RobotConstants.TurretConstants.KICKER_MOTOR_DIRECTION);
        kicker.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        kicker.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intake = hardwareMap.get(DcMotorEx.class, "intake");
        intake.setDirection(RobotConstants.Intake.MOTOR_DIRECTION);
        intake.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);

        telemetry.addLine("Init Complete");
    }

    @Override
    public void loop() {
        double ticksPerRev = RobotConstants.TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV;
        double maxRpm = RobotConstants.TurretConstants.LAUNCHER_RATED_RPM;
        double maxVelocity = maxRpm * ticksPerRev / 60.0;
        double step = VELOCITY_STEPS[stepIndex];

        if (gamepad1.dpadUpWasPressed()) flywheelVelocity += step;
        if (gamepad1.dpadDownWasPressed()) flywheelVelocity -= step;
        if (gamepad1.dpadRightWasPressed()) {
            stepIndex = Math.min(stepIndex + 1, VELOCITY_STEPS.length - 1);
        }
        if (gamepad1.dpadLeftWasPressed()) stepIndex = Math.max(stepIndex - 1, 0);

        if (gamepad1.yWasPressed()) kickerPower += POWER_STEP;
        if (gamepad1.aWasPressed()) kickerPower -= POWER_STEP;
        if (gamepad1.bWasPressed()) intakePower += POWER_STEP;
        if (gamepad1.xWasPressed()) intakePower -= POWER_STEP;

        if (gamepad1.rightBumperWasPressed()) {
            flywheelVelocity = 0;
            kickerPower = 0;
            intakePower = 0;
        }

        flywheelVelocity = Range.clip(flywheelVelocity, 0, maxVelocity);
        kickerPower = Range.clip(Math.round(kickerPower / POWER_STEP) * POWER_STEP, -1, 1);
        intakePower = Range.clip(Math.round(intakePower / POWER_STEP) * POWER_STEP, -1, 1);

        double targetRpm = flywheelVelocity * 60.0 / ticksPerRev;
        double actualVelocity = flywheel.getVelocity();
        double actualRpm = actualVelocity * 60.0 / ticksPerRev;
        flywheel.setPower(flywheelController.calculatePower(targetRpm, actualRpm, maxRpm));
        kicker.setPower(kickerPower);
        intake.setPower(intakePower);

        telemetry.addData("Flywheel target (ticks/s)", "%.0f", flywheelVelocity);
        telemetry.addData("Flywheel actual (ticks/s)", "%.0f", actualVelocity);
        telemetry.addData("Flywheel step", "%.0f (Dpad L/R)", step);
        telemetry.addData("Kicker power", "%.2f (Y+/A-)", kickerPower);
        telemetry.addData("Intake power", "%.2f (B+/X-)", intakePower);
        telemetry.addLine("Right bumper: zero all");
        telemetry.update();
    }

    @Override
    public void stop() {
        flywheel.setPower(0);
        kicker.setPower(0);
        intake.setPower(0);
    }
}
