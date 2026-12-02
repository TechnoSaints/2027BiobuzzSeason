package org.firstinspires.ftc.teamcode.opmode.auto;

import org.firstinspires.ftc.teamcode.common.constants.Paths;

public abstract class OneTipBase extends AllianceAutoOpMode {
    private static final long INTAKE_WAIT_NANOS = 1_000_000_000L;

    private enum State {
        WAIT_FOR_FIRST_FLYWHEEL,
        FIRST_SHOOT,
        MOVE_TO_GARDEN_INTAKE,
        WAIT_AT_GARDEN_INTAKE,
        MOVE_TO_UP_START,
        WAIT_FOR_SECOND_FLYWHEEL,
        SECOND_SHOOT,
        MOVE_TO_PARK,

        MOVE_TO_SECOND_SHOOT,
        DONE
    }

    @Override
    public void runOpMode() {
        if (!initializeAuto()) {
            return;
        }

        bot.setLauncherRpmOverride(3500.0);
        bot.setTurretAimDegrees(190);

        State state = State.WAIT_FOR_FIRST_FLYWHEEL;
        long intakeWaitStartedAt = 0L;

        try {
            while (opModeIsActive() && state != State.DONE) {
                bot.update();

                switch (state) {
                    case WAIT_FOR_FIRST_FLYWHEEL:
                        controlTimer.reset();
                        if (bot.fire() && controlTimer.milliseconds() > 2000) {
                            controlTimer.reset();
                            state = State.FIRST_SHOOT;
                        }
                        break;

                    case FIRST_SHOOT:
                        if (!bot.isFiring()) {
                            bot.followPath(
                                    alliancePath(
                                            Paths.redUpStartToGardenIntake,
                                            Paths.blueUpStartToGardenIntake),
                                    false);
                            state = State.MOVE_TO_GARDEN_INTAKE;
                        }
                        break;

                    case MOVE_TO_GARDEN_INTAKE:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            intakeWaitStartedAt = System.nanoTime();
                            state = State.WAIT_AT_GARDEN_INTAKE;
                        }
                        break;

                    case WAIT_AT_GARDEN_INTAKE:
                        if (System.nanoTime() - intakeWaitStartedAt >= INTAKE_WAIT_NANOS) {
                            bot.followPath(
                                    alliancePath(
                                            Paths.gardenIntakePoseToGardenIntakeFinal,
                                            Paths.blueGardenIntakePoseToGardenIntakeFinal),
                                    false);
                            state = State.MOVE_TO_SECOND_SHOOT;
                        }
                        break;

                    case MOVE_TO_SECOND_SHOOT:
                        bot.followPath(Paths.gardenIntakeFinalToShoot, false);
                        if (!bot.isBusy()) {
                            state = State.MOVE_TO_UP_START;
                        }
                        break;

                    case MOVE_TO_UP_START:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            state = State.WAIT_FOR_SECOND_FLYWHEEL;
                        }

                        break;

                    case WAIT_FOR_SECOND_FLYWHEEL:
                        controlTimer.reset();
                        if (bot.fire() && controlTimer.milliseconds() > 2000) {
                            state = State.SECOND_SHOOT;
                        }
                        break;

                    case SECOND_SHOOT:
                        if (!bot.isFiring()) {
                            bot.followPath(
                                    alliancePath(
                                            Paths.redUpStartToParkSetupToPark,
                                            Paths.blueUpStartToParkSetupToPark),
                                    false);
                            state = State.MOVE_TO_PARK;
                        }
                        break;

                    case MOVE_TO_PARK:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            state = State.DONE;
                        }
                        break;

                    default:
                        state = State.DONE;
                        break;
                }

                telemetry.addData("Alliance", alliance);
                telemetry.addData("State", state);
//                telemetry.addData("Pose", bot.getPose());
                telemetry.addData("Auto Aim", bot.isAutoAimEnabled() ? "ON" : "OFF");
                telemetry.update();
                sleep(10);
            }
        } finally {
            stopBot();
        }
    }
}
