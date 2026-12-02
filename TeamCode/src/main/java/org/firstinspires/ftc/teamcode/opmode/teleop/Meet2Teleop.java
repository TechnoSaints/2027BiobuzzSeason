package org.firstinspires.ftc.teamcode.opmode.teleop;

import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.constants.FieldConstants;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

@TeleOp(name = "Meet2Teleop", group = "TeleOp")
public class Meet2Teleop extends LinearOpMode {
    private static final double TRIGGER_THRESHOLD = 0.25;
    private static final double DRIVE_INPUT_DEADBAND = 0.05;
    private static final double FLYWHEEL_TRIM_STEP_RPM = 50.0;
    private static final double TURRET_TRIM_STEP_DEGREES = 1.0;

    @Override
    public void runOpMode() {
        Bot.Alliance alliance = Bot.Alliance.RED;
        if (isStopRequested()) {
            return;
        }
        while (!isStarted() && !isStopRequested()) {
            updateStartingPoseTelemetry();
            idle();
        }
        if (isStopRequested()) {
            return;
        }

        Pose allianceStartPose = FieldConstants.bottomLeftStartPose;
        Pose startingPose = allianceStartPose;
        Bot bot = new Bot(this, telemetry, alliance, startingPose);
        String activeLauncherPreset = RobotConstants.TeleopPresets.DISTANCE_AUTO_NAME;
        double activePresetTurretDegrees = Double.NaN;
        double activePresetFlywheelRpm = Double.NaN;
        double flywheelTrimRpm = 0.0;
        double turretTrimDegrees = 0.0;
        boolean relocalizeComboWasPressed = false;

        try {
            updateInitializedTelemetry(startingPose, bot);

            waitForStart();
            if (isStopRequested()) {
                return;
            }

            bot.storeFlower();
            bot.startTeleopDrive();
            while (opModeIsActive()) {
                double forward = applyDriveDeadband(-gamepad1.left_stick_y);
                double strafe = applyDriveDeadband(gamepad1.left_stick_x);
                double turn = applyDriveDeadband(gamepad1.right_stick_x);
                boolean drivetrainMoving = forward != 0.0 || strafe != 0.0 || turn != 0.0;
                if (drivetrainMoving) {
                    flywheelTrimRpm = 0.0;
                } else {
                    if (gamepad1.dpadUpWasPressed()) {
                        flywheelTrimRpm += FLYWHEEL_TRIM_STEP_RPM;
                    } else if (gamepad1.dpadDownWasPressed()) {
                        flywheelTrimRpm -= FLYWHEEL_TRIM_STEP_RPM;
                    }
                    if (gamepad1.dpadRightWasPressed()) {
                        turretTrimDegrees += TURRET_TRIM_STEP_DEGREES;
                    } else if (gamepad1.dpadLeftWasPressed()) {
                        turretTrimDegrees -= TURRET_TRIM_STEP_DEGREES;
                    }
                }
                bot.setDrivePowersOpenLoop(forward, strafe, turn);
                if (gamepad1.crossWasPressed()) {
                    bot.runIntakeForward(1.0);
                } else if (gamepad1.circleWasPressed()) {
                    bot.stopIntake();
                } else if (gamepad1.optionsWasPressed()) {
                    bot.runIntakeReverse(1.0);
                }

                if (gamepad1.triangleWasPressed()) {
                    bot.storeFlower();
                } else if (gamepad1.squareWasPressed()) {
                    bot.downFlower();
                }

                if (gamepad2.crossWasPressed()) {
                    if (alliance == Bot.Alliance.RED) {
                        activeLauncherPreset = RobotConstants.TeleopPresets.BOTTOM_STRAIGHT_NAME;
                        activePresetTurretDegrees =
                                RobotConstants.TeleopPresets.BOTTOM_STRAIGHT_TURRET_DEGREES;
                        activePresetFlywheelRpm =
                                RobotConstants.TeleopPresets.BOTTOM_STRAIGHT_FLYWHEEL_RPM;
                    }
                    flywheelTrimRpm = 0.0;
                } else if (gamepad2.squareWasPressed()) {
                    activeLauncherPreset = RobotConstants.TeleopPresets.BOTTOM_SHORT_CORNER_NAME;
                    activePresetTurretDegrees =
                            RobotConstants.TeleopPresets.BOTTOM_SHORT_CORNER_TURRET_DEGREES;
                    activePresetFlywheelRpm =
                            RobotConstants.TeleopPresets.BOTTOM_SHORT_CORNER_FLYWHEEL_RPM;
                    flywheelTrimRpm = 0.0;
                } else if (gamepad2.triangleWasPressed()) {
                    activeLauncherPreset = RobotConstants.TeleopPresets.TOP_SHORT_CORNER_NAME;
                    activePresetTurretDegrees =
                            RobotConstants.TeleopPresets.TOP_SHORT_CORNER_TURRET_DEGREES;
                    activePresetFlywheelRpm =
                            RobotConstants.TeleopPresets.TOP_SHORT_CORNER_FLYWHEEL_RPM;
                    flywheelTrimRpm = 0.0;
                }
                applyPresetAndTrim(
                        bot,
                        activePresetTurretDegrees,
                        activePresetFlywheelRpm,
                        turretTrimDegrees,
                        flywheelTrimRpm);


                boolean forwardTriggerPressed = gamepad1.right_trigger > TRIGGER_THRESHOLD;
                boolean reverseTriggerPressed = gamepad1.left_trigger > TRIGGER_THRESHOLD;

                if (forwardTriggerPressed) {
                    bot.runKickerForward();
                } else if (reverseTriggerPressed) {
                    bot.runKickerReverse();
                } else {
                    bot.stopKicker();
                }

                bot.updateWithoutOdometry();

                updateTeleopTelemetry(
                        bot,
                        activeLauncherPreset,
                        activePresetTurretDegrees,
                        activePresetFlywheelRpm,
                        turretTrimDegrees,
                        flywheelTrimRpm);
            }
        } finally {
            bot.stopDrive();
            bot.stopIntake();
            bot.stopKicker();
            bot.stopLauncher();
            bot.stopAprilTagCamera();
        }
    }

    private void updateStartingPoseTelemetry() {
        telemetry.addData(
                "Starting Pose",
                FieldConstants.bottomLeftStartPose);
        telemetry.update();
    }

    private double applyDriveDeadband(double value) {
        return Math.abs(value) > DRIVE_INPUT_DEADBAND ? value : 0.0;
    }

    private void updateInitializedTelemetry(Pose startingPose, Bot bot) {
        telemetry.addLine("Meet2Teleop initialized");
        telemetry.addData("Starting Pose", startingPose);
        telemetry.addLine("Left stick: drive | Right stick X: turn");
        telemetry.addLine("X: feeder forward | Circle: stop | Options: feeder reverse");
        telemetry.addLine("Triangle: flower store | Square: flower down");
        telemetry.addLine("Hold right/left trigger: kicker forward/reverse (release stops)");
        telemetry.addLine("Gamepad 2 X: alliance bottom straight preset");
        telemetry.addLine("Gamepad 2 Square: alliance bottom short corner preset");
        telemetry.addLine("Gamepad 2 Triangle: alliance top short corner preset");
        telemetry.addLine("Gamepad 1 D-pad: flywheel trim +/- and turret trim +/-");
        telemetry.addLine("Moving drivetrain sticks clears flywheel trim");
        telemetry.addLine("Touchpad + Options: reset pose to alliance start corner");
        telemetry.update();
    }

    private void updateTeleopTelemetry(
            Bot bot,
            String activeLauncherPreset,
            double activePresetTurretDegrees,
            double activePresetFlywheelRpm,
            double turretTrimDegrees,
            double flywheelTrimRpm) {
        boolean forwardTriggerPressed = gamepad1.right_trigger > TRIGGER_THRESHOLD;
        boolean reverseTriggerPressed = gamepad1.left_trigger > TRIGGER_THRESHOLD;
        String kickerState = forwardTriggerPressed
                ? "FORWARD"
                : (reverseTriggerPressed ? "REVERSE" : "STOPPED");

        telemetry.addData("Launcher Preset", activeLauncherPreset);
        telemetry.addData(
                "Preset Turret",
                Double.isNaN(activePresetTurretDegrees)
                        ? "Distance-based auto"
                        : String.format("%.0f deg", activePresetTurretDegrees));
        telemetry.addData(
                "Preset Flywheel",
                Double.isNaN(activePresetFlywheelRpm)
                        ? "Distance-based auto"
                        : String.format("%.0f RPM", activePresetFlywheelRpm));
        telemetry.addData("Turret Trim", "%.1f deg", turretTrimDegrees);
        telemetry.addData("Flywheel Trim", "%.0f RPM", flywheelTrimRpm);
        telemetry.addData(
                "Target Turret",
                Double.isNaN(activePresetTurretDegrees)
                        ? "Distance-based auto"
                        : String.format("%.1f deg", activePresetTurretDegrees + turretTrimDegrees));
        telemetry.addData(
                "Target Flywheel",
                Double.isNaN(activePresetFlywheelRpm)
                        ? "Distance-based auto"
                        : String.format("%.0f RPM", activePresetFlywheelRpm + flywheelTrimRpm));
        telemetry.addData("Kicker", kickerState);
        telemetry.addData("Flower Pos", "%.2f", bot.getFlowerPosition());
        telemetry.addData("Visible cell tags", bot.getVisibleCellTagIds());
        telemetry.addData("Flywheel Current", "%.0f RPM", bot.getLauncherRpm());
        telemetry.addData(
                "Flywheel at speed",
                bot.isLauncherAtTargetVelocity() ? "YES" : "NO");
        telemetry.update();
    }

    private void applyPresetAndTrim(
            Bot bot,
            double activePresetTurretDegrees,
            double activePresetFlywheelRpm,
            double turretTrimDegrees,
            double flywheelTrimRpm) {
        if (Double.isNaN(activePresetTurretDegrees) || Double.isNaN(activePresetFlywheelRpm)) {
            return;
        }
        bot.setTurretAimDegrees(activePresetTurretDegrees + turretTrimDegrees);
        bot.setLauncherRpmOverride(activePresetFlywheelRpm + flywheelTrimRpm);
    }
}
