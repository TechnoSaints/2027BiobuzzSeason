package org.firstinspires.ftc.teamcode.pedroPathing;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.controllers.Controller;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Matrix;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.robotcore.hardware.HardwareMap;

import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

public class Constants {
    private static final double MAX_FORWARD_VELOCITY = 47.5;
    private static final double MAX_LATERAL_VELOCITY = 45.18;
    private static final double FORWARD_DECELERATION = 105.0;
    private static final double LATERAL_DECELERATION = 63.0;

    public static Follower createFollower(HardwareMap hardwareMap) {
        Mecanum drivetrain = new Mecanum(hardwareMap, createMecanumConfig());
        PinpointLocalizer localizer = new PinpointLocalizer(hardwareMap, createPinpointConfig());
        return new Follower(localizer, drivetrain, new Foresight(createForesightConfig()));
    }

    private static MecanumConfig createMecanumConfig() {
        return new MecanumConfig(config -> {
            config.frontLeftName.set(RobotConstants.Drivetrain.LEFT_FRONT_NAME);
            config.backLeftName.set(RobotConstants.Drivetrain.LEFT_REAR_NAME);
            config.frontRightName.set(RobotConstants.Drivetrain.RIGHT_FRONT_NAME);
            config.backRightName.set(RobotConstants.Drivetrain.RIGHT_REAR_NAME);
            config.frontLeftDirection.set(RobotConstants.Drivetrain.leftFrontMotorDirection);
            config.backLeftDirection.set(RobotConstants.Drivetrain.leftRearMotorDirection);
            config.frontRightDirection.set(RobotConstants.Drivetrain.rightFrontMotorDirection);
            config.backRightDirection.set(RobotConstants.Drivetrain.rightRearMotorDirection);
            config.manualBrakeMode.set(true);
        });
    }

    private static PinpointConfig createPinpointConfig() {
        return new PinpointConfig(config -> {
            config.name.set("pinpoint");
            config.xPodOffset.set(0.0);
            config.yPodOffset.set(6.25);
            config.offsetUnits.set(DistanceUnit.INCH);
            config.globalDistanceUnit.set(DistanceUnit.INCH);
            config.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD);
            config.xPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
            config.yPodDirection.set(GoBildaPinpointDriver.EncoderDirection.FORWARD);
        });
    }

    private static ForesightConfig createForesightConfig() {
        return new ForesightConfig(config -> {
            config.headingFeedback.set(Controller.pid(2.0, 0.0, 0.1));
            config.forwardTranslational.set(Controller.pid(0.15, 0.0, 0.02));
            config.strafeTranslational.set(Controller.pid(0.15, 0.0, 0.02));
            config.brake.set(Controller.proportionalFeedforward(1.0 / MAX_FORWARD_VELOCITY));
            config.coast.set(Controller.proportionalFeedforward(1.0 / MAX_FORWARD_VELOCITY));
            config.linearBrakeCoefficients.set(Matrix.zero(2));
            config.quadraticBrakeCoefficients.set(new Matrix(new double[][] {
                    {1.0 / (2.0 * FORWARD_DECELERATION), 0.0},
                    {0.0, 1.0 / (2.0 * LATERAL_DECELERATION)}
            }));
            config.headingBrakeCoefficients.set(
                    com.pedropathing.math.Vector2D.zero());
            config.maxAchievableForwardVelocity.set(MAX_FORWARD_VELOCITY);
            config.maxAchievableStrafeVelocity.set(MAX_LATERAL_VELOCITY);
            config.naturalForwardDeceleration.set(FORWARD_DECELERATION);
            config.naturalStrafeDeceleration.set(LATERAL_DECELERATION);
            config.maxPathSpeed.set(RobotConstants.Drivetrain.maxAutoPower);
        });
    }
}
