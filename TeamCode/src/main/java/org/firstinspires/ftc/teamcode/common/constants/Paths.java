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
    private static final Line RED_START_TO_PARK_SETUP = new Line(
            FieldConstants.redUpStartPose,
            FieldConstants.redParkSetupPose);
    private static final Line RED_PARK_SETUP_TO_PARK = new Line(
            FieldConstants.redParkSetupPose,
            FieldConstants.redParkPose);
    private static final CompoundCurve RED_START_TO_PARK_CURVE = new CompoundCurve(
            Arrays.asList(RED_START_TO_PARK_SETUP, RED_PARK_SETUP_TO_PARK));
    private static final double RED_PARK_SETUP_COMPLETION =
            RED_START_TO_PARK_SETUP.length() / RED_START_TO_PARK_CURVE.length();
    public static final Path redUpStartToParkSetupToPark =
            new AtomicPath(
                    RED_START_TO_PARK_CURVE,
                    Interpolator.piecewise()
                            .until(
                                    RED_PARK_SETUP_COMPLETION,
                                    Interpolator.linear(
                                            FieldConstants.redUpStartPose,
                                            FieldConstants.redParkSetupPose))
                            .until(
                                    1.0,
                                    Interpolator.linear(
                                            FieldConstants.redParkSetupPose,
                                            FieldConstants.redParkPose)),
                    java.util.Collections.emptyList());
    private static final Line RED_PARK_SETUP_TO_DOWN_START = new Line(
            FieldConstants.redParkSetupPose,
            FieldConstants.redDownStartPose);
    private static final CompoundCurve RED_UP_START_TO_DOWN_START_CURVE = new CompoundCurve(
            Arrays.asList(RED_START_TO_PARK_SETUP, RED_PARK_SETUP_TO_DOWN_START));
    private static final double RED_DOWN_START_PARK_SETUP_COMPLETION =
            RED_START_TO_PARK_SETUP.length() / RED_UP_START_TO_DOWN_START_CURVE.length();
    public static final Path redUpStartToParkSetupToDownStart =
            new AtomicPath(
                    RED_UP_START_TO_DOWN_START_CURVE,
                    Interpolator.piecewise()
                            .until(
                                    RED_DOWN_START_PARK_SETUP_COMPLETION,
                                    Interpolator.linear(
                                            FieldConstants.redUpStartPose,
                                            FieldConstants.redParkSetupPose))
                            .until(
                                    1.0,
                                    Interpolator.linear(
                                            FieldConstants.redParkSetupPose,
                                            FieldConstants.redDownStartPose)),
                    java.util.Collections.emptyList());
    public static final Path redUpStartToGardenIntake =
            new AtomicPath(new Line(
                    FieldConstants.redUpStartPose,
                    FieldConstants.redGardenIntakePose))
                    .linear(
                            FieldConstants.redUpStartPose,
                            FieldConstants.redGardenIntakePose);
    public static final Path redGardenIntakeToUpStart =
            new AtomicPath(new Line(
                    FieldConstants.redGardenIntakePose,
                    FieldConstants.redUpStartPose))
                    .linear(
                            FieldConstants.redGardenIntakePose,
                            FieldConstants.redUpStartPose);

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