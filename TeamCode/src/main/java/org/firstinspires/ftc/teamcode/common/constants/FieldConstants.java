package org.firstinspires.ftc.teamcode.common.constants;

import com.pedropathing.math.Pose;

public class FieldConstants {
    public static Pose autoStartPose = new Pose(11.5, 16, Math.toRadians(270));
    public static Pose teleopStartPose = new Pose(7.5, 8, Math.toRadians(90));
    public static Pose cornerIntakePose = new Pose(11.5,11,Math.toRadians(270));
    public static Pose sideFlowerSetupPose = new Pose(30, 37 , Math.toRadians(180));
    public static Pose sideFlowerPickupPose = new Pose(22,38,Math.toRadians(180));
    public static Pose farFlowerSetupPose = new Pose(47, 108, Math.toRadians(90));
    public static Pose farFlowerPickupPose = new Pose(48, 122, Math.toRadians(90));
    public static Pose teamSetupPose = new Pose(34, 83, Math.toRadians(180));
    public static Pose teamPickupPose = new Pose(25, 83, Math.toRadians(180));
    public static Pose teamShootPose = new Pose(35, 118, Math.toRadians(180));
    public static Pose parkStrafePose = new Pose(35, 63, Math.toRadians(270));
    public static Pose parkSetupPose = new Pose(9, 63, Math.toRadians(270));
    public static Pose parkPose = new Pose(13, 93, Math.toRadians(270));

    // Cell centers use Pedro field coordinates in inches: origin at the lower-left,
    // +X to the right, and +Y toward the top of the field.
    public static Pose blueAudienceCellPose = new Pose(84, 60);
    public static Pose blueOppositeAudienceCellPose = new Pose(84, 84);
    public static Pose redAudienceCellPose = new Pose(60, 60);
    public static Pose redOppositeAudienceCellPose = new Pose(60, 84);
    public static final double CELL_CENTER_UP_HEIGHT_INCHES = 59.0;


    // Control points for sideFlowerPickupPose to farFlowerSetupPose
    public static Pose controlPoint1 = new Pose(17, 47);
    public static Pose controlPoint2 = new Pose(34, 53);
    public static Pose controlPoint3 = new Pose(-9, 37);
    public static Pose controlPose4 = new Pose(178, 77);
    public static Pose controlPoint5 = new Pose(-214, 94);
    public static Pose controlPoint6 = new Pose(314,27);
    public static Pose controlPoint7 = new Pose(-192, 154);
    public static Pose controlPoint8 = new Pose(145, 59);
    public static Pose controlPoint9 = new Pose(6, 118);
    public static Pose controlPoint10 = new Pose(46, 111);
}
