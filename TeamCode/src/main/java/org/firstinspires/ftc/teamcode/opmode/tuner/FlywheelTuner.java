package org.firstinspires.ftc.teamcode.opmode.tuner;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.teamcode.common.constants.RobotConstants.TurretConstants;

@TeleOp(name = "Flywheel Tuner", group = "Tuner")
public class FlywheelTuner extends OpMode{

    private static final double TICKS_PER_SECOND_PER_RPM =
            TurretConstants.LAUNCHER_ENCODER_TICKS_PER_REV / 60.0;

    public DcMotorEx flywheel;
    public double highVelocity = 3500;
    public double lowVelocity = 2500;
    double curTargetVelocity = lowVelocity;

    double F = TurretConstants.LAUNCHER_VELOCITY_F;
    double P = TurretConstants.LAUNCHER_VELOCITY_P;

    double[] stepSizes = {10.0,1.0, 0.1, 0.01, 0.001};
    int stepIndex = 1;


    @Override
    public void init() {
        flywheel = hardwareMap.get(DcMotorEx.class, TurretConstants.LAUNCHER_MOTOR_NAME);
        flywheel.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheel.setDirection(TurretConstants.LAUNCHER_MOTOR_DIRECTION);

        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(
                P, TurretConstants.LAUNCHER_VELOCITY_I, TurretConstants.LAUNCHER_VELOCITY_D, F);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        telemetry.addLine("Init Complete");
    }

    public void loop(){
        //Gamepad Commands
        //Set Target Velocity
        //Update Telemetry

        if (gamepad1.leftBumperWasPressed()) {
            curTargetVelocity = lowVelocity;
        } else if (gamepad1.rightBumperWasPressed()) {
            curTargetVelocity = highVelocity;
        }

        if (gamepad1.bWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;
        }

        if (gamepad1.dpadLeftWasPressed()) {
            F -= stepSizes[stepIndex];
        } else if (gamepad1.dpadRightWasPressed()) {
            F += stepSizes[stepIndex];
        }

        if (gamepad1.dpadDownWasPressed()) {
            P -= stepSizes[stepIndex];
        } else if (gamepad1.dpadUpWasPressed()) {
            P += stepSizes[stepIndex];
        }

        //Set new
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(
                P, TurretConstants.LAUNCHER_VELOCITY_I, TurretConstants.LAUNCHER_VELOCITY_D, F);
        flywheel.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        flywheel.setVelocity(curTargetVelocity * TICKS_PER_SECOND_PER_RPM);

        double curVelocity = flywheel.getVelocity() / TICKS_PER_SECOND_PER_RPM;
        double error = curTargetVelocity-curVelocity;

        telemetry.addData("Target Velocity (RPM)", "%.0f", curTargetVelocity);
        telemetry.addData("Current Velocity (RPM)", "%.2f", curVelocity);
        telemetry.addData("Error (RPM)", "%.2f", error);
        telemetry.addLine("-----------------");
        telemetry.addData("Tuning P", "%.4f (D-Pad U/D)", P);
        telemetry.addData("Tuning F", "%.4f (D-Pad L/R)", F);
        telemetry.addData("Step Size", "%.4f (B)", stepSizes[stepIndex]);

    }

}
