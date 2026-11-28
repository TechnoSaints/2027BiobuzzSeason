package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@TeleOp(name = "Pedro Localization Test", group = "Pedro Pathing")
public class Tuning extends OpMode {
    private Follower follower;

    @Override
    public void init() {
        follower = Constants.createFollower(hardwareMap);
        follower.setPose(new Pose(72.0, 72.0, 0.0));
        telemetry.addLine("Left stick: drive | Right stick X: turn");
        telemetry.addLine("Start: reset heading");
        telemetry.update();
    }

    @Override
    public void loop() {
        if (gamepad1.startWasPressed()) {
            follower.setHeading(0.0);
        }

        double speedScale = gamepad1.left_bumper ? 0.3 : 1.0;
        follower.manual(
                -gamepad1.left_stick_y * speedScale,
                -gamepad1.left_stick_x * speedScale,
                -gamepad1.right_stick_x * speedScale);
        follower.update();

        Pose pose = follower.pose();
        telemetry.addData("Pose", pose);
        telemetry.addData("Heading", "%.1f degrees", Math.toDegrees(pose.heading()));
        telemetry.addData("Slow Mode", gamepad1.left_bumper ? "ON" : "OFF");
        telemetry.update();
    }

    @Override
    public void stop() {
        if (follower != null) {
            follower.stop();
            follower.update();
        }
    }
}
