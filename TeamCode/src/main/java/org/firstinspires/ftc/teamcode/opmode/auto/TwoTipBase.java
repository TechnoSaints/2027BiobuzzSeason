package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.math.Pose;

import org.firstinspires.ftc.teamcode.common.Bot;

public abstract class TwoTipBase extends AllianceAutoOpMode {
    private static final double SIDE_WALL_DISTANCE_INCHES = 24.0;
    private static final double FORWARD_DISTANCE_INCHES = 48.0;
    private static final double CENTER_DISTANCE_INCHES = 24.0;
    private static final long SHOOT_DURATION_NANOS = 2_000_000_000L;

    private enum State {
        WAIT_FOR_FLYWHEEL,
        SHOOT,
        MOVE_TO_SIDE_WALL,
        FORWARD_AND_TURN,
        MOVE_TOWARD_CENTER,
        DONE
    }

    @Override
    public void runOpMode() {
        if (!initializeAuto()) {
            return;
        }

        State state = State.WAIT_FOR_FLYWHEEL;
        long shootStartedAt = 0L;
        Pose moveStart = null;
        Pose moveTarget = null;
        double moveStartHeading = 0.0;
        double moveTargetHeading = 0.0;

        try {
            while (opModeIsActive() && state != State.DONE) {
                bot.update();

                switch (state) {
                    case WAIT_FOR_FLYWHEEL:
                        if (bot.runKickerForward()) {
                            shootStartedAt = System.nanoTime();
                            state = State.SHOOT;
                        }
                        break;

                    case SHOOT:
                        if (System.nanoTime() - shootStartedAt >= SHOOT_DURATION_NANOS) {
                            bot.stopKicker();
                            moveStart = bot.getPose();
                            moveTarget = targetTowardNearestSideWall(
                                    moveStart, SIDE_WALL_DISTANCE_INCHES);
                            moveStartHeading = moveStart.heading();
                            moveTargetHeading = moveStartHeading;
                            state = State.MOVE_TO_SIDE_WALL;
                        }
                        break;

                    case MOVE_TO_SIDE_WALL:
                        if (driveToPose(moveStart, moveTarget,
                                moveStartHeading, moveTargetHeading)) {
                            moveStart = bot.getPose();
                            moveTarget = targetForward(moveStart, FORWARD_DISTANCE_INCHES);
                            moveStartHeading = moveStart.heading();
                            moveTargetHeading = normalizeAngle(moveStartHeading + Math.PI);
                            state = State.FORWARD_AND_TURN;
                        }
                        break;

                    case FORWARD_AND_TURN:
                        if (driveToPose(moveStart, moveTarget,
                                moveStartHeading, moveTargetHeading)) {
                            moveStart = bot.getPose();
                            moveTarget = targetTowardCenter(moveStart, CENTER_DISTANCE_INCHES);
                            moveStartHeading = moveStart.heading();
                            moveTargetHeading = moveStartHeading;
                            state = State.MOVE_TOWARD_CENTER;
                        }
                        break;

                    case MOVE_TOWARD_CENTER:
                        if (driveToPose(moveStart, moveTarget,
                                moveStartHeading, moveTargetHeading)) {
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
                telemetry.addData("Pose", bot.getPose());
                telemetry.addData("Auto Aim", bot.isAutoAimEnabled() ? "ON" : "OFF");
                telemetry.update();
                sleep(10);
            }
        } finally {
            stopBot();
        }
    }
}
