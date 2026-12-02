package org.firstinspires.ftc.teamcode.opmode.auto;

import org.firstinspires.ftc.teamcode.common.constants.Paths;

public abstract class TwoTipBase extends AllianceAutoOpMode {
    private static final long INTAKE_WAIT_NANOS = 1_000_000_000L;
    private static final long SIDE_WALL_WAIT_NANOS = 2_500_000_000L;
    private static final long BACK_WALL_WAIT_NANOS = 2_500_000_000L;

    private enum State {
        WAIT_FOR_FIRST_FLYWHEEL,
        FIRST_SHOOT,
        MOVE_TO_GARDEN_INTAKE,
        WAIT_AT_GARDEN_INTAKE,
        MOVE_TO_UP_START,
        WAIT_FOR_SECOND_FLYWHEEL,
        SECOND_SHOOT,
        MOVE_TO_SIDE_WALL_INTAKE,
        WAIT_AT_SIDE_WALL_INTAKE,
        MOVE_TO_DOWN_START,
        WAIT_FOR_THIRD_FLYWHEEL,
        THIRD_SHOOT,
        MOVE_TO_BACK_WALL_INTAKE,
        WAIT_AT_BACK_WALL_INTAKE,
        MOVE_TO_FINAL_DOWN_START,
        WAIT_FOR_FOURTH_FLYWHEEL,
        FOURTH_SHOOT,
        MOVE_TO_PARK,
        DONE
    }

    @Override
    public void runOpMode() {
        if (!initializeAuto()) {
            return;
        }

        State state = State.WAIT_FOR_FIRST_FLYWHEEL;
        long intakeWaitStartedAt = 0L;
        long sideWallWaitStartedAt = 0L;
        long backWallWaitStartedAt = 0L;

        try {
            while (opModeIsActive() && state != State.DONE) {
                bot.update();

                switch (state) {
                    case WAIT_FOR_FIRST_FLYWHEEL:
                        if (bot.fire()) {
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
                                            Paths.redGardenIntakeToUpStart,
                                            Paths.blueGardenIntakeToUpStart),
                                    false);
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
                        if (bot.fire()) {
                            state = State.SECOND_SHOOT;
                        }
                        break;

                    case SECOND_SHOOT:
                        if (!bot.isFiring()) {
                            bot.downFlower();
                            bot.followPath(
                                    alliancePath(
                                            Paths.redUpStartToSideWallSetupToIntake,
                                            Paths.blueUpStartToSideWallSetupToIntake),
                                    false);
                            state = State.MOVE_TO_SIDE_WALL_INTAKE;
                        }
                        break;

                    case MOVE_TO_SIDE_WALL_INTAKE:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            sideWallWaitStartedAt = System.nanoTime();
                            state = State.WAIT_AT_SIDE_WALL_INTAKE;
                        }
                        break;

                    case WAIT_AT_SIDE_WALL_INTAKE:
                        if (System.nanoTime() - sideWallWaitStartedAt
                                >= SIDE_WALL_WAIT_NANOS) {
                            bot.followPath(
                                    alliancePath(
                                            Paths.redSideWallIntakeToDownStart,
                                            Paths.blueSideWallIntakeToDownStart),
                                    false);
                            state = State.MOVE_TO_DOWN_START;
                        }
                        break;

                    case MOVE_TO_DOWN_START:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            bot.storeFlower();
                            state = State.WAIT_FOR_THIRD_FLYWHEEL;
                        }
                        break;

                    case WAIT_FOR_THIRD_FLYWHEEL:
                        if (bot.fire()) {
                            state = State.THIRD_SHOOT;
                        }
                        break;

                    case THIRD_SHOOT:
                        if (!bot.isFiring()) {
                            bot.downFlower();
                            bot.followPath(
                                    alliancePath(
                                            Paths.redDownStartToBackWallSetupToIntake,
                                            Paths.blueDownStartToBackWallSetupToIntake),
                                    false);
                            state = State.MOVE_TO_BACK_WALL_INTAKE;
                        }
                        break;

                    case MOVE_TO_BACK_WALL_INTAKE:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            backWallWaitStartedAt = System.nanoTime();
                            state = State.WAIT_AT_BACK_WALL_INTAKE;
                        }
                        break;

                    case WAIT_AT_BACK_WALL_INTAKE:
                        if (System.nanoTime() - backWallWaitStartedAt
                                >= BACK_WALL_WAIT_NANOS) {
                            bot.followPath(
                                    alliancePath(
                                            Paths.redBackWallIntakeToDownStart,
                                            Paths.blueBackWallIntakeToDownStart),
                                    false);
                            state = State.MOVE_TO_FINAL_DOWN_START;
                        }
                        break;

                    case MOVE_TO_FINAL_DOWN_START:
                        if (!bot.isBusy()) {
                            bot.stopDrive();
                            bot.storeFlower();
                            state = State.WAIT_FOR_FOURTH_FLYWHEEL;
                        }
                        break;

                    case WAIT_FOR_FOURTH_FLYWHEEL:
                        if (bot.fire()) {
                            state = State.FOURTH_SHOOT;
                        }
                        break;

                    case FOURTH_SHOOT:
                        if (!bot.isFiring()) {
                            bot.followPath(
                                    alliancePath(
                                            Paths.redDownStartToPark,
                                            Paths.blueDownStartToPark),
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
                telemetry.addData("Auto Aim", bot.isAutoAimEnabled() ? "ON" : "OFF");
                telemetry.update();
                sleep(10);
            }
        } finally {
            stopBot();
        }
    }
}
