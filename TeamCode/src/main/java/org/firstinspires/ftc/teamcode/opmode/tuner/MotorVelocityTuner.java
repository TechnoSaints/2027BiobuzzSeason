package org.firstinspires.ftc.teamcode.opmode.tuner;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.common.constants.RobotConstants.TurretConstants;

@TeleOp(name = "Motor Velocity Tuner", group = "Tuner")
public class MotorVelocityTuner extends LinearOpMode {
    private static final double SPEED_STEP = 0.05;

    @Override
    public void runOpMode() {
        DcMotorEx motor = hardwareMap.get(DcMotorEx.class, TurretConstants.LAUNCHER_MOTOR_NAME);
        motor.setDirection(TurretConstants.LAUNCHER_MOTOR_DIRECTION);
        motor.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(
                        TurretConstants.LAUNCHER_VELOCITY_P,
                        TurretConstants.LAUNCHER_VELOCITY_I,
                        TurretConstants.LAUNCHER_VELOCITY_D,
                        TurretConstants.LAUNCHER_VELOCITY_F));

        double ticksPerRev = TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV;
        double maxRpm = TurretConstants.LAUNCHER_RATED_RPM;

        telemetry.addLine("Motor Velocity Tuner initialized: " + TurretConstants.LAUNCHER_MOTOR_NAME);
        telemetry.addLine("A/B: change target speed by 5%");
        telemetry.addLine("X: stop motor");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) {
            return;
        }

        double speedPercentage = 0.0;
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        try {
            while (opModeIsActive()) {
                if (gamepad1.aWasPressed()) {
                    speedPercentage = Math.min(1.0, speedPercentage + SPEED_STEP);
                } else if (gamepad1.bWasPressed()) {
                    speedPercentage = Math.max(-1.0, speedPercentage - SPEED_STEP);
                }
                if (gamepad1.xWasPressed()) {
                    speedPercentage = 0.0;
                }

                double targetRpm = speedPercentage * maxRpm;
                motor.setVelocity(targetRpm * ticksPerRev / 60.0);
                double currentRpm = motor.getVelocity() * 60.0 / ticksPerRev;

                telemetry.addData("Motor", TurretConstants.LAUNCHER_MOTOR_NAME);
                telemetry.addData("Target Speed", "%.0f%%", speedPercentage * 100);
                telemetry.addData("Target Velocity", "%.0f RPM", targetRpm);
                telemetry.addData(
                        "Current Velocity",
                        "%.1f RPM",
                        currentRpm);
                telemetry.addLine("A/B: +/- 5% | X: stop");
                telemetry.update();
            }
        } finally {
            motor.setPower(0);
        }
    }
}
