package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.opmode.AllianceSelectableLinearOpMode;

@TeleOp(name = "Meet2Teleop", group = "TeleOp")
public class Meet2Teleop extends AllianceSelectableLinearOpMode {
    private static final double FLYWHEEL_STEP = 0.05;
    private static final double TRIGGER_THRESHOLD = 0.25;

    @Override
    public void runOpMode() {
        Bot.Alliance alliance = selectAlliance();
        if (isStopRequested()) {
            return;
        }
        Bot bot = new Bot(this, telemetry, alliance, FieldConstants.teleopStartPose);
        double maxLauncherRpm = bot.getMaxLauncherRpm();
        double targetLauncherRpm = 0.0;

        telemetry.addLine("Meet2Teleop initialized");
        telemetry.addData("Alliance", alliance);
        telemetry.addLine("Left stick: drive | Right stick X: turn");
        telemetry.addLine("X: feeder forward | Circle: stop | Triangle: feeder reverse");
        telemetry.addLine("Right/Left trigger: kicker forward/reverse");
        telemetry.addLine("D-pad up/down: flywheel velocity +/- 5%");
        telemetry.addLine("Left bumper: toggle auto-aim");
        telemetry.update();

        waitForStart();
        if (isStopRequested()) {
            return;
        }

        bot.startTeleopDrive();
        try {
            while (opModeIsActive()) {
                bot.setDrivePowers(
                        -gamepad1.left_stick_y,
                        -gamepad1.left_stick_x,
                        -gamepad1.right_stick_x);

                if (gamepad1.leftBumperWasPressed()) {
                    if (bot.isAutoAimEnabled()) {
                        bot.disableAutoAim();
                    } else {
                        bot.enableAutoAim();
                    }
                }
                if (gamepad1.crossWasPressed()) {
                    bot.runIntakeFeederForward(1.0);
                } else if (gamepad1.circleWasPressed()) {
                    bot.stopIntakeFeeder();
                } else if (gamepad1.triangleWasPressed()) {
                    bot.runIntakeFeederReverse(1.0);
                }

                if (gamepad1.right_trigger > TRIGGER_THRESHOLD) {
                    bot.runKickerForward();
                } else if (gamepad1.left_trigger > TRIGGER_THRESHOLD) {
                    bot.runKickerReverse();
                } else {
                    bot.stopKicker();
                }

                if (gamepad1.dpadUpWasPressed()) {
                    targetLauncherRpm = Math.min(
                            maxLauncherRpm,
                            targetLauncherRpm + maxLauncherRpm * FLYWHEEL_STEP);
                } else if (gamepad1.dpadDownWasPressed()) {
                    targetLauncherRpm = Math.max(
                            0.0, targetLauncherRpm - maxLauncherRpm * FLYWHEEL_STEP);
                }
                if (!bot.isAutoAimEnabled()) {
                    bot.setLauncherRpm(targetLauncherRpm);
                }
                bot.update();

                telemetry.addData("Auto Aim", bot.isAutoAimEnabled() ? "ON" : "OFF");
                telemetry.addData("Flywheel Target", "%.0f RPM", targetLauncherRpm);
                telemetry.addData(
                        "Flywheel Current", "%.0f RPM", bot.getLauncherRpm());
                telemetry.update();
            }
        } finally {
            bot.stopDrive();
            bot.stopIntakeFeeder();
            bot.stopKicker();
            bot.stopLauncher();
        }
    }
}
