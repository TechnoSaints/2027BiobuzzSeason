package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.PoseStorage;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;

public abstract class Meet2TeleopBase extends LinearOpMode {
    private static final double FLYWHEEL_STEP = 0.05;
    private static final double TRIGGER_THRESHOLD = 0.25;

    protected abstract Bot.Alliance getAlliance();

    @Override
    public void runOpMode() {
        Bot.Alliance alliance = getAlliance();
        if (isStopRequested()) {
            return;
        }
        boolean savedPoseAvailable = PoseStorage.hasSavedPose(hardwareMap.appContext);
        boolean useSavedPose = savedPoseAvailable;
        while (!isStarted() && !isStopRequested()) {
            if (gamepad1.dpadLeftWasPressed()) {
                useSavedPose = false;
            } else if (gamepad1.dpadRightWasPressed() && savedPoseAvailable) {
                useSavedPose = true;
            }

            updateStartingPoseTelemetry(alliance, savedPoseAvailable, useSavedPose);
            idle();
        }
        if (isStopRequested()) {
            return;
        }

        Pose startingPose = useSavedPose
                ? PoseStorage.load(
                hardwareMap.appContext, FieldConstants.bottomLeftStartPose)
                : FieldConstants.bottomLeftStartPose;
        Bot bot = new Bot(this, telemetry, alliance, startingPose);
        bot.setAimTrimX(PoseStorage.loadAimTrimX(hardwareMap.appContext));
        bot.setFlywheelTrimRpm(PoseStorage.loadFlywheelTrimRpm(hardwareMap.appContext));
        boolean relocalizeComboWasPressed = false;
        String relocalizationStatus = "Touchpad + Options to relocalize";

        try {
            updateInitializedTelemetry(alliance, startingPose, bot);

            waitForStart();
            if (isStopRequested()) {
                return;
            }

            bot.startTeleopDrive();
            while (opModeIsActive()) {
                bot.setDrivePowers(
                        -gamepad1.left_stick_y,
                        -gamepad1.left_stick_x,
                        -gamepad1.right_stick_x);

                if (gamepad1.leftBumperWasPressed()) {
                    if (bot.isAutoAimEnabled()) {
                        bot.disableAutoAim();
                        bot.stopLauncher();
                    } else {
                        bot.enableAutoAim();
                    }
                }
                if (gamepad1.dpadRightWasPressed()) {
                    bot.adjustAimTrimX(1.0);
                } else if (gamepad1.dpadLeftWasPressed()) {
                    bot.adjustAimTrimX(-1.0);
                }
                boolean relocalizeComboPressed = gamepad1.touchpad && gamepad1.options;
                if (relocalizeComboPressed && !relocalizeComboWasPressed) {
                    relocalizationStatus = bot.relocalizeWithLimelight()
                            ? "Relocalized from cell AprilTag"
                            : "Relocalization skipped: no pose or not stationary";
                }
                relocalizeComboWasPressed = relocalizeComboPressed;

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
                    bot.adjustFlywheelTrimRpm(bot.getMaxLauncherRpm() * FLYWHEEL_STEP);
                } else if (gamepad1.dpadDownWasPressed()) {
                    bot.adjustFlywheelTrimRpm(-bot.getMaxLauncherRpm() * FLYWHEEL_STEP);
                }
                bot.update();

                updateTeleopTelemetry(bot, relocalizationStatus);
            }
        } finally {
            bot.stopDrive();
            bot.stopIntakeFeeder();
            bot.stopKicker();
            bot.stopLauncher();
            bot.stopAprilTagCamera();
            PoseStorage.save(
                    hardwareMap.appContext,
                    bot.getPose(),
                    bot.getAimTrimX(),
                    bot.getFlywheelTrimRpm());
        }
    }

    private void updateStartingPoseTelemetry(
            Bot.Alliance alliance, boolean savedPoseAvailable, boolean useSavedPose) {
        telemetry.addData("Alliance", alliance);
        telemetry.addLine("Select starting pose: D-pad left = configured | D-pad right = saved");
        telemetry.addData("Saved pose available", savedPoseAvailable ? "Yes" : "No");
        telemetry.addData(
                "Selected pose",
                useSavedPose ? "Saved Pedro pose" : "Configured start pose");
        telemetry.update();
    }

    private void updateInitializedTelemetry(Bot.Alliance alliance, Pose startingPose, Bot bot) {
        telemetry.addLine("Meet2Teleop initialized");
        telemetry.addData("Alliance", alliance);
        telemetry.addData("Starting Pose", startingPose);
        telemetry.addLine("Left stick: drive | Right stick X: turn");
        telemetry.addLine("X: feeder forward | Circle: stop | Triangle: feeder reverse");
        telemetry.addLine("Right/Left trigger: kicker forward/reverse");
        telemetry.addLine("D-pad up/down: flywheel trim +/- 5% max RPM");
        telemetry.addLine("D-pad left/right: adjust target X trim by 1 inch");
        telemetry.addData("Aim X Trim", "%.1f in", bot.getAimTrimX());
        telemetry.addData("Flywheel Trim", "%.0f RPM", bot.getFlywheelTrimRpm());
        telemetry.addLine("Touchpad + Options: request Limelight relocalization");
        telemetry.addLine("Left bumper: toggle auto-aim");
        telemetry.update();
    }

    private void updateTeleopTelemetry(Bot bot, String relocalizationStatus) {
        telemetry.addData("Auto Aim", bot.isAutoAimEnabled() ? "ON" : "OFF");
        telemetry.addData("Aim X Trim", "%.1f in", bot.getAimTrimX());
        telemetry.addData("Flywheel Trim", "%.0f RPM", bot.getFlywheelTrimRpm());
        telemetry.addData("Relocalization", relocalizationStatus);
        telemetry.addData("Flywheel Current", "%.0f RPM", bot.getLauncherRpm());
        telemetry.addData(
                "Kicker Gate",
                bot.isLauncherAtTargetVelocity() ? "READY" : "WAITING FOR RPM");
        telemetry.update();
    }
}
