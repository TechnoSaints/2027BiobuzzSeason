package org.firstinspires.ftc.teamcode.opmode.tuner;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;

import org.firstinspires.ftc.teamcode.common.components.SoftwarePidfController;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

@TeleOp(name = "Turret Tuner", group = "Tuner")
public class TurretTuner extends LinearOpMode {
    private static final double ANGLE_STEP_DEGREES = 0.5;
    private static final double[] VELOCITY_STEPS_TICKS_PER_SECOND = {20.0, 100.0};

    @Override
    public void runOpMode() {
        DcMotorEx flywheel = hardwareMap.get(
                DcMotorEx.class, RobotConstants.TurretConstants.LAUNCHER_MOTOR_NAME);
        Servo aimServo = hardwareMap.get(
                Servo.class, RobotConstants.TurretConstants.AIM_SERVO_NAME);

        flywheel.setDirection(RobotConstants.TurretConstants.LAUNCHER_MOTOR_DIRECTION);
        flywheel.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        SoftwarePidfController controller = new SoftwarePidfController(
                RobotConstants.TurretConstants.LAUNCHER_PID_P,
                RobotConstants.TurretConstants.LAUNCHER_PID_I,
                RobotConstants.TurretConstants.LAUNCHER_PID_D,
                RobotConstants.TurretConstants.LAUNCHER_PID_F);
        aimServo.setPosition(RobotConstants.TurretConstants.AIM_FORWARD_POSITION);

        telemetry.addLine("Turret Test initialized");
        telemetry.addLine("A/B: increase/decrease flywheel velocity");
        telemetry.addLine("Left/Right Bumper: select velocity step");
        telemetry.addLine("X/Y: adjust turret heading by -/+ 0.5 degree");
        telemetry.addLine("Forward servo position is 0.22");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) {
            return;
        }

        double targetVelocity = 0.0;
        double servoPosition = RobotConstants.TurretConstants.AIM_FORWARD_POSITION;
        int velocityStepIndex = 0;
        double maxTicksPerSecond =
                flywheel.getMotorType().getAchieveableMaxTicksPerSecond();

        try {
            while (opModeIsActive()) {
                if (gamepad1.aWasPressed()) {
                    targetVelocity = Math.min(
                            maxTicksPerSecond,
                            targetVelocity + VELOCITY_STEPS_TICKS_PER_SECOND[velocityStepIndex]);
                } else if (gamepad1.bWasPressed()) {
                    targetVelocity = Math.max(
                            0.0,
                            targetVelocity - VELOCITY_STEPS_TICKS_PER_SECOND[velocityStepIndex]);
                }

                if (gamepad1.leftBumperWasPressed()) {
                    velocityStepIndex = Math.max(0, velocityStepIndex - 1);
                } else if (gamepad1.rightBumperWasPressed()) {
                    velocityStepIndex = Math.min(
                            VELOCITY_STEPS_TICKS_PER_SECOND.length - 1,
                            velocityStepIndex + 1);
                }

                if (gamepad1.xWasPressed()) {
                    servoPosition -= ANGLE_STEP_DEGREES
                            / RobotConstants.TurretConstants.AIM_SERVO_RANGE_DEGREES;
                } else if (gamepad1.yWasPressed()) {
                    servoPosition += ANGLE_STEP_DEGREES
                            / RobotConstants.TurretConstants.AIM_SERVO_RANGE_DEGREES;
                }
                servoPosition = Math.max(0.0, Math.min(1.0, servoPosition));

                double targetRpm = targetVelocity * 60.0
                        / RobotConstants.TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV;
                double currentRpm = flywheel.getVelocity() * 60.0
                        / RobotConstants.TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV;
                flywheel.setPower(controller.calculatePower(
                        targetRpm,
                        currentRpm,
                        RobotConstants.TurretConstants.LAUNCHER_RATED_RPM));
                aimServo.setPosition(servoPosition);

                double headingDegrees = (servoPosition
                        - RobotConstants.TurretConstants.AIM_FORWARD_POSITION)
                        * RobotConstants.TurretConstants.AIM_SERVO_RANGE_DEGREES;
                telemetry.addData("Target Flywheel Velocity", "%.1f ticks/s", targetVelocity);
                telemetry.addData(
                        "Current Flywheel Velocity",
                        "%.1f ticks/s",
                        currentRpm * RobotConstants.TurretConstants
                                .LAUNCHER_ENCODER_TICKS_PER_REV / 60.0);
                telemetry.addData(
                        "Velocity Step",
                        "%.0f ticks/s",
                        VELOCITY_STEPS_TICKS_PER_SECOND[velocityStepIndex]);
                telemetry.addData("Turret Heading", "%.1f degrees", headingDegrees);
                telemetry.addData("Aim Servo Position", "%.4f", servoPosition);
                telemetry.addLine("A/B: velocity +/- | Bumpers: velocity step | X/Y: angle -/+");
                telemetry.update();
            }
        } finally {
            flywheel.setPower(0.0);
        }
    }
}
