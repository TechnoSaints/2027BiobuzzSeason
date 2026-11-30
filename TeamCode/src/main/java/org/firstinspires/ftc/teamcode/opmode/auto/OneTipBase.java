package org.firstinspires.ftc.teamcode.opmode.auto;

import org.firstinspires.ftc.teamcode.common.Bot;
import org.firstinspires.ftc.teamcode.common.constants.Paths;

public abstract class OneTipBase extends AllianceAutoOpMode {
    private static final long SHOOT_DURATION_NANOS = 3_000_000_000L;
    private static final long INTAKE_WAIT_NANOS = 2_000_000_000L;
    private static final long CELL_CHECK_WAIT_NANOS = 2_000_000_000L;

    private enum State {
        WAIT_FOR_INITIAL_FLYWHEEL,
        INITIAL_SHOOT,
        MOVE_TO_GARDEN_INTAKE,
        WAIT_AT_GARDEN_INTAKE,
        MOVE_TO_SHORT_CORNER_SHOOT,
        WAIT_BEFORE_CELL_CHECK,
        CHECK_CELL,
        WAIT_FOR_FINAL_FLYWHEEL,
        FINAL_SHOOT,
        MOVE_TO_PARK,
        DONE
    }

    @Override
    public void runOpMode() {
        if (!initializeAuto()) {
            return;
        }

        State state = State.WAIT_FOR_INITIAL_FLYWHEEL;
        long shootStartedAt = 0L;
        long intakeWaitStartedAt = 0L;
        long cellCheckWaitStartedAt = 0L;

        try {
            while (opModeIsActive() && state != State.DONE) {
                bot.update();

                switch (state) {
                    case WAIT_FOR_INITIAL_FLYWHEEL:
                        if (bot.isLauncherAtTargetVelocity()) {
                            bot.runKickerForward();
                            shootStartedAt = System.nanoTime();
                            state = State.INITIAL_SHOOT;
                        }
                        break;

                    case INITIAL_SHOOT:
                        bot.runKickerForward();
                        if (System.nanoTime() - shootStartedAt >= SHOOT_DURATION_NANOS) {
                            bot.stopKicker();
                            bot.followPath(
                                    Paths.redUpStartToGardenSetupToGardenIntake,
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
                                    Paths.redGardenIntakeToUpStartShortCornerShoot,
                                    false);
                            state = State.MOVE_TO_SHORT_CORNER_SHOOT;
                        }
                        break;

                    case MOVE_TO_SHORT_CORNER_SHOOT:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            cellCheckWaitStartedAt = System.nanoTime();
                            state = State.WAIT_BEFORE_CELL_CHECK;
                        }
                        break;

                    case WAIT_BEFORE_CELL_CHECK:
                        if (System.nanoTime() - cellCheckWaitStartedAt
                                >= CELL_CHECK_WAIT_NANOS) {
                            state = State.CHECK_CELL;
                        }
                        break;

                    case CHECK_CELL:
                        if (bot.isClosestColorMatchedCellUp()) {
                            state = State.WAIT_FOR_FINAL_FLYWHEEL;
                        } else {
                            bot.followPath(Paths.redUpStartShortCornerShootToPark, false);
                            state = State.MOVE_TO_PARK;
                        }
                        break;

                    case WAIT_FOR_FINAL_FLYWHEEL:
                        if (bot.runKickerForward()) {
                            shootStartedAt = System.nanoTime();
                            state = State.FINAL_SHOOT;
                        }
                        break;

                    case FINAL_SHOOT:
                        bot.runKickerForward();
                        if (System.nanoTime() - shootStartedAt >= SHOOT_DURATION_NANOS) {
                            bot.stopKicker();
                            bot.followPath(Paths.redUpStartShortCornerShootToPark, false);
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
