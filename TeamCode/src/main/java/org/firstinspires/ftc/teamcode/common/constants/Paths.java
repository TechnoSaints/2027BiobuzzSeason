package org.firstinspires.ftc.teamcode.common.constants;

import com.pedropathing.math.Pose;
import com.pedropathing.paths.AtomicPath;
import com.pedropathing.paths.curves.Line;
import com.pedropathing.paths.curves.bezier.BezierCurve;
import com.pedropathing.paths.Path;

public class Paths {
    // Corner-cutting curve: the setup pose is the control point, so the robot blends smoothly
    // into the intake approach instead of stopping at a sharp corner.
    public static final Path redUpStartToParkSetupToPark =
            smoothVia(
                    FieldConstants.redUpStartPose,
                    FieldConstants.redParkSetupPose,
                    FieldConstants.redParkPose);
    public static final Path blueUpStartToParkSetupToPark =
            smoothVia(
                    FieldConstants.blueUpStartPose,
                    FieldConstants.blueParkSetupPose,
                    FieldConstants.blueParkPose);
    public static final Path redDownStartToBackWallSetupToIntake =
            smoothVia(
                    FieldConstants.redDownStartPose,
                    FieldConstants.redBackWallFlowerSetupPose,
                    FieldConstants.redBackWallFlowerPickupPose);
    public static final Path blueDownStartToBackWallSetupToIntake =
            smoothVia(
                    FieldConstants.blueDownStartPose,
                    FieldConstants.blueBackWallFlowerSetupPose,
                    FieldConstants.blueBackWallFlowerPickupPose);
    public static final Path redBackWallIntakeToDownStart =
            new AtomicPath(new Line(
                    FieldConstants.redBackWallFlowerPickupPose,
                    FieldConstants.redDownStartPose))
                    .linear(
                            FieldConstants.redBackWallFlowerPickupPose,
                            FieldConstants.redDownStartPose);
    public static final Path blueBackWallIntakeToDownStart =
            new AtomicPath(new Line(
                    FieldConstants.blueBackWallFlowerPickupPose,
                    FieldConstants.blueDownStartPose))
                    .linear(
                            FieldConstants.blueBackWallFlowerPickupPose,
                            FieldConstants.blueDownStartPose);
    public static final Path redDownStartToPark =
            new AtomicPath(new Line(
                    FieldConstants.redDownStartPose,
                    FieldConstants.redParkPose))
                    .linear(
                            FieldConstants.redDownStartPose,
                            FieldConstants.redParkPose);
    public static final Path blueDownStartToPark =
            new AtomicPath(new Line(
                    FieldConstants.blueDownStartPose,
                    FieldConstants.blueParkPose))
                    .linear(
                            FieldConstants.blueDownStartPose,
                            FieldConstants.blueParkPose);
    public static final Path redUpStartToSideWallSetupToIntake =
            smoothVia(
                    FieldConstants.redUpStartPose,
                    FieldConstants.redSideWallFlowerSetupPose,
                    FieldConstants.redSideWallFlowerPickupPose);
    public static final Path blueUpStartToSideWallSetupToIntake =
            smoothVia(
                    FieldConstants.blueUpStartPose,
                    FieldConstants.blueSideWallFlowerSetupPose,
                    FieldConstants.blueSideWallFlowerPickupPose);
    public static final Path redSideWallIntakeToDownStart =
            new AtomicPath(new Line(
                    FieldConstants.redSideWallFlowerPickupPose,
                    FieldConstants.redDownStartPose))
                    .linear(
                            FieldConstants.redSideWallFlowerPickupPose,
                            FieldConstants.redDownStartPose);
    public static final Path blueSideWallIntakeToDownStart =
            new AtomicPath(new Line(
                    FieldConstants.blueSideWallFlowerPickupPose,
                    FieldConstants.blueDownStartPose))
                    .linear(
                            FieldConstants.blueSideWallFlowerPickupPose,
                            FieldConstants.blueDownStartPose);
    public static final Path redUpStartToGardenIntake =
            new AtomicPath(new Line(
                    FieldConstants.redUpStartPose,
                    FieldConstants.redGardenIntakePose))
                    .linear(
                            FieldConstants.redUpStartPose,
                            FieldConstants.redGardenIntakePose);
    public static final Path blueUpStartToGardenIntake =
            new AtomicPath(new Line(
                    FieldConstants.blueUpStartPose,
                    FieldConstants.blueGardenIntakePose))
                    .linear(
                            FieldConstants.blueUpStartPose,
                            FieldConstants.blueGardenIntakePose);

    public static final Path gardenIntakePoseToGardenIntakeFinal =
            new AtomicPath(new Line(
                    FieldConstants.redGardenIntakePose,
                    FieldConstants.redGardenIntakeFinalPose))
                    .linear(
                            FieldConstants.redGardenIntakePose,
                            FieldConstants.redGardenIntakeFinalPose);
    public static final Path blueGardenIntakePoseToGardenIntakeFinal =
            new AtomicPath(new Line(
                    FieldConstants.blueGardenIntakePose,
                    FieldConstants.blueGardenIntakeFinalPose))
                    .linear(
                            FieldConstants.blueGardenIntakePose,
                            FieldConstants.blueGardenIntakeFinalPose);
    public static final Path redGardenIntakeToUpStart =
            new AtomicPath(new Line(
                    FieldConstants.redGardenIntakePose,
                    FieldConstants.redUpStartPose))
                    .linear(
                            FieldConstants.redGardenIntakePose,
                            FieldConstants.redUpStartPose);
    public static final Path blueGardenIntakeToUpStart =
            new AtomicPath(new Line(
                    FieldConstants.blueGardenIntakePose,
                    FieldConstants.blueUpStartPose))
                    .linear(
                            FieldConstants.blueGardenIntakePose,
                            FieldConstants.blueUpStartPose);

    private static Path smoothVia(Pose start, Pose via, Pose end) {
        return new AtomicPath(new BezierCurve(start, via, end)).linear(start, end);
    }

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