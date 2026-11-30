package org.firstinspires.ftc.teamcode.opmode.auto;

import com.pedropathing.math.Pose;

public abstract class OneTipBase extends AllianceAutoOpMode {
    private static final double MOVE_DISTANCE_INCHES = 6.0;
    private static final long SHOOT_DURATION_NANOS = 2_000_000_000L;

    private enum State {
        MOVE_FORWARD,
        WAIT_FOR_FLYWHEEL,
        SHOOT,
        MOVE_TOWARD_MIDDLE,
        DONE
    }

    @Override
    public void runOpMode() {
        if (!initializeAuto()) {
            return;
        }

        State state = State.MOVE_FORWARD;
        long shootStartedAt = 0L;
        Pose moveStart = null;
        Pose moveTarget = null;
        double targetHeading = 0.0;

        try {
            bot.update();
            moveStart = bot.getPose();
            targetHeading = moveStart.heading();
            moveTarget = targetForward(moveStart, MOVE_DISTANCE_INCHES);

            while (opModeIsActive() && state != State.DONE) {
                bot.update();

                switch (state) {
                    case MOVE_FORWARD:
                        if (driveToPose(moveStart, moveTarget, targetHeading, targetHeading)) {
                            bot.stopDrive();
                            if (bot.runKickerForward()) {
                                shootStartedAt = System.nanoTime();
                                state = State.SHOOT;
                            } else {
                                state = State.WAIT_FOR_FLYWHEEL;
                            }
                        }
                        break;

                    case WAIT_FOR_FLYWHEEL:
                        if (bot.runKickerForward()) {
                            shootStartedAt = System.nanoTime();
                            state = State.SHOOT;
                        }
                        break;

                    case SHOOT:
                        if (System.nanoTime() - shootStartedAt >= SHOOT_DURATION_NANOS) {
                            bot.stopKicker();
                            bot.stopLauncher();

                            Pose currentPose = bot.getPose();
                            moveStart = currentPose;
                            targetHeading = currentPose.heading();
                            moveTarget = targetTowardCenter(currentPose, MOVE_DISTANCE_INCHES);
                            state = State.MOVE_TOWARD_MIDDLE;
                        }
                        break;

                    case MOVE_TOWARD_MIDDLE:
                        if (driveToPose(moveStart, moveTarget, targetHeading, targetHeading)) {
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
                telemetry.update();
                sleep(10);
            }
        } finally {
            stopBot();
        }
    }
}
