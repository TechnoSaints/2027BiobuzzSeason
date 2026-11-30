package org.firstinspires.ftc.teamcode.common.constants;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.AtomicPath;
import com.pedropathing.paths.curves.Line;
import com.pedropathing.paths.curves.CompoundCurve;
import com.pedropathing.paths.curves.bezier.BezierCurve;
import com.pedropathing.paths.Path;
import com.pedropathing.paths.interpolator.Interpolator;

import java.util.Arrays;

public class Paths {
    private static final Line RED_START_TO_GARDEN_SETUP = new Line(
            FieldConstants.redUpStartPose,
            FieldConstants.redGardenSetupPose);
    private static final Line RED_GARDEN_SETUP_TO_INTAKE = new Line(
            FieldConstants.redGardenSetupPose,
            FieldConstants.redGardenIntakePose);
    private static final CompoundCurve RED_GARDEN_INTAKE_CURVE = new CompoundCurve(
            Arrays.asList(RED_START_TO_GARDEN_SETUP, RED_GARDEN_SETUP_TO_INTAKE));
    private static final double RED_GARDEN_SETUP_COMPLETION =
            RED_START_TO_GARDEN_SETUP.length() / RED_GARDEN_INTAKE_CURVE.length();
    public static final Path redUpStartToGardenSetupToGardenIntake =
            new AtomicPath(
                    RED_GARDEN_INTAKE_CURVE,
                    Interpolator.piecewise()
                            .until(
                                    RED_GARDEN_SETUP_COMPLETION,
                                    Interpolator.linear(
                                            FieldConstants.redUpStartPose,
                                            FieldConstants.redGardenSetupPose))
                            .until(
                                    1.0,
                                    Interpolator.constant(
                                            FieldConstants.redGardenSetupPose)),
                    java.util.Collections.emptyList());
    public static final Path redGardenIntakeToUpStartShortCornerShoot =
            new AtomicPath(new Line(
                    FieldConstants.redGardenIntakePose,
                    FieldConstants.redUpStartShortCornerShootPose))
                    .linear(
                            FieldConstants.redGardenIntakePose,
                            FieldConstants.redUpStartShortCornerShootPose);
    public static final Path redUpStartShortCornerShootToPark =
            new AtomicPath(new Line(
                    FieldConstants.redUpStartShortCornerShootPose,
                    FieldConstants.redParkPose))
                    .linear(
                            FieldConstants.redUpStartShortCornerShootPose,
                            FieldConstants.redParkPose);
    private static final Line RED_UPSTART_STRAIGHT_SHOOT_TO_SIDE_WALL_SETUP = new Line(
            FieldConstants.redUpStartStraightShootPose,
            FieldConstants.redSideWallFlowerSetupPose);
    private static final Line RED_SIDE_WALL_SETUP_TO_PICKUP = new Line(
            FieldConstants.redSideWallFlowerSetupPose,
            FieldConstants.redSideWallFlowerPickupPose);
    private static final CompoundCurve RED_UPSTART_STRAIGHT_SHOOT_TO_SIDE_WALL_PICKUP_CURVE =
            new CompoundCurve(Arrays.asList(
                    RED_UPSTART_STRAIGHT_SHOOT_TO_SIDE_WALL_SETUP,
                    RED_SIDE_WALL_SETUP_TO_PICKUP));
    private static final double RED_SIDE_WALL_SETUP_COMPLETION =
            RED_UPSTART_STRAIGHT_SHOOT_TO_SIDE_WALL_SETUP.length()
                    / RED_UPSTART_STRAIGHT_SHOOT_TO_SIDE_WALL_PICKUP_CURVE.length();
    public static final Path redUpStartStraightShootToSideWallFlowerSetupToPickup =
            new AtomicPath(
                    RED_UPSTART_STRAIGHT_SHOOT_TO_SIDE_WALL_PICKUP_CURVE,
                    Interpolator.piecewise()
                            .until(
                                    RED_SIDE_WALL_SETUP_COMPLETION,
                                    Interpolator.linear(
                                            FieldConstants.redUpStartStraightShootPose,
                                            FieldConstants.redSideWallFlowerSetupPose))
                            .until(
                                    1.0,
                                    Interpolator.constant(
                                            FieldConstants.redSideWallFlowerSetupPose)),
                    java.util.Collections.emptyList());
    public static final Path redSideWallFlowerPickupToUpStartStraightShoot =
            new AtomicPath(new Line(
                    FieldConstants.redSideWallFlowerPickupPose,
                    FieldConstants.redUpStartStraightShootPose))
                    .linear(
                            FieldConstants.redSideWallFlowerPickupPose,
                            FieldConstants.redUpStartStraightShootPose);

    /*
    public static Path startToCornerIntake;
    public static Path cornerIntakeToSideFlowerSetup;
    public static Path sideFlowerSetupToSideFlowerPickup;
    public static Path sideFlowerPickupToFarFlowerSetup;
    public static Path farFlowerSetupToFarFlowerPickup;
    public static Path farFlowerPickupToTeamSetup;
    public static Path teamSetupToTeamPickup;
    public static Path teamPickupToTeamShoot;
    public static Path teamShootToParkStrafe;
    public static Path parkStrafeToParkSetup;
    public static Path parkSetupToPark;

    public static Path cornerIntakeToTeamSetup;

    public static void buildPaths() {
        startToCornerIntake = buildLine(FieldConstants.autoStartPose, FieldConstants.cornerIntakePose);
        cornerIntakeToSideFlowerSetup = buildLine(FieldConstants.cornerIntakePose, FieldConstants.sideFlowerSetupPose);
        sideFlowerSetupToSideFlowerPickup = buildLine(FieldConstants.sideFlowerSetupPose, FieldConstants.sideFlowerPickupPose);
        sideFlowerPickupToFarFlowerSetup = new AtomicPath(new BezierCurve(
                        FieldConstants.sideFlowerPickupPose,
                        FieldConstants.controlPoint1,
                        FieldConstants.controlPoint2,
                        FieldConstants.controlPoint3,
                        FieldConstants.controlPose4,
                        FieldConstants.controlPoint5,
                        FieldConstants.controlPoint6,
                        FieldConstants.controlPoint7,
                        FieldConstants.controlPoint8,
                        FieldConstants.controlPoint9,
                        FieldConstants.controlPoint10,
                        FieldConstants.farFlowerSetupPose
                )).linear(FieldConstants.sideFlowerPickupPose, FieldConstants.farFlowerSetupPose);
        farFlowerSetupToFarFlowerPickup = buildLine(FieldConstants.farFlowerSetupPose, FieldConstants.farFlowerPickupPose);
        farFlowerPickupToTeamSetup = buildLine(FieldConstants.farFlowerPickupPose, FieldConstants.teamSetupPose);
        teamSetupToTeamPickup = buildLine(FieldConstants.teamSetupPose, FieldConstants.teamPickupPose);
        teamPickupToTeamShoot = buildLine(FieldConstants.teamPickupPose, FieldConstants.teamShootPose);
        teamShootToParkStrafe = buildLine(FieldConstants.teamShootPose, FieldConstants.parkStrafePose);
        parkStrafeToParkSetup = buildLine(FieldConstants.parkStrafePose, FieldConstants.parkSetupPose);
        parkSetupToPark = buildLine(FieldConstants.teamSetupPose, FieldConstants.parkPose);
        cornerIntakeToTeamSetup = new AtomicPath(new BezierCurve(
                        FieldConstants.cornerIntakePose,
                        FieldConstants.sideFlowerSetupPose,
                        FieldConstants.parkSetupPose
                )).linear(FieldConstants.cornerIntakePose, FieldConstants.parkSetupPose);
    }

    private static Path buildLine(Pose start, Pose end) {
        return new AtomicPath(new Line(start, end)).linear(start, end);
    }
    */
}