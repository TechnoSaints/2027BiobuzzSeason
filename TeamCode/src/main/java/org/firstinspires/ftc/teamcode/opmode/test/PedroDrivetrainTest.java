package org.firstinspires.ftc.teamcode.opmode.test;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.common.PoseStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

@TeleOp(name = "Pedro Drivetrain Test", group = "Test")
public class PedroDrivetrainTest extends OpMode {
    private static final Pose DEFAULT_START_POSE = new Pose(0.0, 0.0, 0.0);

    private Follower follower;
    private boolean savedPoseAvailable;
    private boolean useSavedPose;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);
        savedPoseAvailable = PoseStorage.hasSavedPose(hardwareMap.appContext);
        useSavedPose = savedPoseAvailable;
        follower.setPose(useSavedPose
                ? PoseStorage.load(hardwareMap.appContext, DEFAULT_START_POSE)
                : DEFAULT_START_POSE);
        telemetry.addLine("Pedro drivetrain test initialized");
        updateInitTelemetry();
    }

    @Override
    public void init_loop() {
        if (gamepad1.dpadLeftWasPressed()) {
            useSavedPose = false;
            follower.setPose(DEFAULT_START_POSE);
        } else if (gamepad1.dpadRightWasPressed() && savedPoseAvailable) {
            useSavedPose = true;
            follower.setPose(PoseStorage.load(hardwareMap.appContext, DEFAULT_START_POSE));
        }
        follower.update();
        updateInitTelemetry();
    }

    @Override
    public void start() {
        follower.manual(0.0, 0.0, 0.0);
    }

    @Override
    public void loop() {
        if (gamepad1.startWasPressed()) {
            follower.setHeading(0);
        }

        double speedScale = gamepad1.left_bumper ? 0.3 : 1.0;
        follower.manual(
                -gamepad1.left_stick_y * speedScale,
                -gamepad1.left_stick_x * speedScale,
                -gamepad1.right_stick_x * speedScale);
        follower.update();

        telemetry.addData("Pose", follower.pose());
        telemetry.addData("Heading", "%.1f degrees",
                Math.toDegrees(follower.pose().heading()));
        telemetry.addData("Slow Mode", gamepad1.left_bumper ? "ON" : "OFF");
        telemetry.update();
    }

    @Override
    public void stop() {
        if (follower != null) {
            follower.stop();
            follower.update();
            PoseStorage.save(hardwareMap.appContext, follower.pose());
        }
    }

    private void updateInitTelemetry() {
        telemetry.addLine("Select starting pose: D-pad left = origin | D-pad right = saved");
        telemetry.addData("Saved pose available", savedPoseAvailable ? "Yes" : "No");
        telemetry.addData("Selected pose", useSavedPose ? "Saved Pedro pose" : "Origin");
        telemetry.addLine("Left stick: drive | Right stick X: turn");
        telemetry.addLine("Hold left bumper: slow mode | Start: reset heading");
        telemetry.update();
    }
}
