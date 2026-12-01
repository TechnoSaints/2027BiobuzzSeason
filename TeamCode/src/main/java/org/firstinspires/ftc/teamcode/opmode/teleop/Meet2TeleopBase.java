package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.PoseStorage;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;

public abstract class Meet2TeleopBase extends LinearOpMode {
    private static final double FLYWHEEL_STEP = 0.05;
    private static final double TRIGGER_THRESHOLD = 0.25;
    private static final double CREEP_POWER = 0.25;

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

        Pose allianceStartPose = alliance == Bot.Alliance.BLUE
                ? FieldConstants.bottomRightStartPose
                : FieldConstants.bottomLeftStartPose;
        Pose startingPose = useSavedPose
                ? PoseStorage.load(hardwareMap.appContext, allianceStartPose)
                : allianceStartPose;
        Bot bot = new Bot(this, telemetry, alliance, startingPose);
        bot.setAimTrimX(PoseStorage.loadAimTrimX(hardwareMap.appContext));
        bot.setFlywheelTrimRpm(PoseStorage.loadFlywheelTrimRpm(hardwareMap.appContext));
        boolean fireTriggerWasPressed = false;
        boolean relocalizeComboWasPressed = false;

        try {
            updateInitializedTelemetry(alliance, startingPose, bot);

            waitForStart();
            if (isStopRequested()) {
                return;
            }

            bot.storeFlower();
            bot.startTeleopDrive();
            while (opModeIsActive()) {
                double forward = -gamepad1.left_stick_y;
                double strafe = -gamepad1.left_stick_x;
                if (gamepad1.dpad_up || gamepad1.dpad_down
                        || gamepad1.dpad_left || gamepad1.dpad_right) {
                    forward = (gamepad1.dpad_up ? CREEP_POWER : 0.0)
                            - (gamepad1.dpad_down ? CREEP_POWER : 0.0);
                    strafe = (gamepad1.dpad_left ? CREEP_POWER : 0.0)
                            - (gamepad1.dpad_right ? CREEP_POWER : 0.0);
                }
                bot.setDrivePowers(forward, strafe, -gamepad1.right_stick_x);

                if (gamepad1.leftBumperWasPressed()) {
                    if (bot.isAutoAimEnabled()) {
                        bot.disableAutoAim();
                        bot.stopLauncher();
                    } else {
                        bot.enableAutoAim();
                    }
                }
                if (gamepad2.dpadRightWasPressed()) {
                    bot.adjustAimTrimX(1.0);
                } else if (gamepad2.dpadLeftWasPressed()) {
                    bot.adjustAimTrimX(-1.0);
                }

                boolean relocalizeComboPressed = gamepad1.touchpad && gamepad1.options;
                if (relocalizeComboPressed && !relocalizeComboWasPressed) {
                    bot.setPose(allianceStartPose);
                }
                relocalizeComboWasPressed = relocalizeComboPressed;

                if (gamepad1.crossWasPressed()) {
                    bot.runIntakeForward(1.0);
                } else if (gamepad1.circleWasPressed()) {
                    bot.stopIntake();
                } else if (gamepad1.triangleWasPressed()) {
                    bot.runIntakeReverse(1.0);
                }

                boolean fireTriggerPressed = gamepad1.right_trigger > TRIGGER_THRESHOLD;
                if (fireTriggerPressed && !fireTriggerWasPressed) {
                    bot.fire();
                }
                fireTriggerWasPressed = fireTriggerPressed;
                if (gamepad1.left_trigger > TRIGGER_THRESHOLD) {
                    bot.runKickerReverse();
                } else if (!bot.isFiring()) {
                    bot.stopKicker();
                }

                if (gamepad2.dpadUpWasPressed()) {
                    bot.adjustFlywheelTrimRpm(bot.getMaxLauncherRpm() * FLYWHEEL_STEP);
                } else if (gamepad2.dpadDownWasPressed()) {
                    bot.adjustFlywheelTrimRpm(-bot.getMaxLauncherRpm() * FLYWHEEL_STEP);
                }
                bot.update();

                updateTeleopTelemetry(bot);
            }
        } finally {
            bot.stopDrive();
            bot.stopIntake();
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
        telemetry.addLine("Gamepad 1 D-pad: creep (forward/back/strafe)");
        telemetry.addLine("Gamepad 2 D-pad up/down: flywheel trim +/- 5% max RPM");
        telemetry.addLine("Gamepad 2 D-pad left/right: adjust target X trim by 1 inch");
        telemetry.addData("Aim X Trim", "%.1f in", bot.getAimTrimX());
        telemetry.addData("Flywheel Trim", "%.0f RPM", bot.getFlywheelTrimRpm());
        telemetry.addLine("Touchpad + Options: reset pose to alliance start corner");
        telemetry.addLine("Left bumper: toggle auto-aim");
        telemetry.update();
    }

    private void updateTeleopTelemetry(Bot bot) {
        telemetry.addData("Auto Aim", bot.isAutoAimEnabled() ? "ON" : "OFF");
        telemetry.addData("Aim X Trim", "%.1f in", bot.getAimTrimX());
        telemetry.addData("Flywheel Trim", "%.0f RPM", bot.getFlywheelTrimRpm());
        telemetry.addData("Visible cell tags", bot.getVisibleCellTagIds());
        telemetry.addData("Flywheel Current", "%.0f RPM", bot.getLauncherRpm());
        telemetry.addData(
                "Flywheel at speed",
                bot.isLauncherAtTargetVelocity() ? "YES" : "NO");
        telemetry.update();
    }
}
