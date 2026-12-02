package org.firstinspires.ftc.teamcode.common.constants;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

/**
 * RobotConstants holds all the hardware configuration and tuning values.
 * Centralizing these values makes it easy to update names and constants in one place.
 */
public class RobotConstants {

    // Drivetrain-specific constants
    public static class Drivetrain {
        // Motor names must match your Hardware Config on the Driver Station
        public static final String LEFT_FRONT_NAME = "leftFrontDrive";
        public static final String LEFT_REAR_NAME = "leftRearDrive";
        public static final String RIGHT_FRONT_NAME = "rightFrontDrive";
        public static final String RIGHT_REAR_NAME = "rightRearDrive";

        // Measurement constants for distance calculations
        public static double wheelDiameterMM = 110.0;
        public static double wheelDiameterInches = wheelDiameterMM / 25.4;
        public static double wheelCircumferenceInches = Math.PI * wheelDiameterInches;

        // Motor directions: If the robot moves backward, flip these!
        public static DcMotorSimple.Direction leftFrontMotorDirection = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction leftRearMotorDirection = DcMotorSimple.Direction.REVERSE;
        public static DcMotorSimple.Direction rightFrontMotorDirection = DcMotorSimple.Direction.FORWARD;
        public static DcMotorSimple.Direction rightRearMotorDirection = DcMotorSimple.Direction.FORWARD;

        public static double maxAutoPower = 0.55;
        /** Maximum change in normalized drivetrain command per second. */
        public static double maxDriveAcceleration = 2.0;
        public static double aimP = .023;
        public static double aimI = 0.0;
        public static double aimD = 0.0005;
        public static double aimF = 0.09;
        public static double targetError = 0.5;
    }

    // Intake-specific constants
    public static class Intake {
        public static final String Flower_Servo_Name = "flowerPower";
        
        // Power levels for different intake actions
        public static double maxMovePower = 1.0;
        public static double stopPower = 0.0;
        public static double lockPower = 0.98;
        public static final double FLOWER_START_POSITION = 0.0;
        public static final double FLOWER_STORE_POSITION = 0.08;
        public static final double FLOWER_DOWN_POSITION = 0.32;

        public static final String MOTOR_NAME = "intake";
        public static final DcMotorSimple.Direction MOTOR_DIRECTION =
                DcMotorSimple.Direction.REVERSE;
        public static final double MOTOR_RATED_RPM = 1150.0;
    }

    public static class LimelightConstants {
        public static final String LIMELIGHT_NAME = "limelight";
        public static final int LIMELIGHT_PIPELINE = 0;
        public static final int FIRST_CELL_TAG_ID = 30;
        public static final int LAST_CELL_TAG_ID = 45;
        public static final int RED_OPPOSITE_CELL_FIRST_TAG_ID = 30;
        public static final int RED_AUDIENCE_CELL_FIRST_TAG_ID = 34;
        public static final int BLUE_AUDIENCE_CELL_FIRST_TAG_ID = 38;
        public static final int BLUE_OPPOSITE_CELL_FIRST_TAG_ID = 42;
        public static final int TAGS_PER_CELL = 4;
        public static final double LENS_HEIGHT_ABOVE_FLOOR_MM = 423.2356049242;
        public static final double LENS_ANGLE_ABOVE_HORIZONTAL_DEGREES = 35.0;
        public static final double aimError = 1.0; //Degrees
        public static final double AIM_GAIN = 0.025;
        public static final double MAX_AIM_TURN = 0.35;
    }

    public static class TurretConstants {
        public static final String LAUNCHER_MOTOR_NAME = "flywheel";
        public static final String KICKER_MOTOR_NAME = "kicker";
        public static final String AIM_SERVO_NAME = "turretAim";
        public static final DcMotorSimple.Direction LAUNCHER_MOTOR_DIRECTION =
                DcMotorSimple.Direction.REVERSE;
        public static final DcMotorSimple.Direction KICKER_MOTOR_DIRECTION =
                DcMotorSimple.Direction.REVERSE;
        public static final double LAUNCHER_RATED_RPM = 6000.0;
        public static final double KICKER_RATED_RPM = 1150.0;
        public static final double KICKER_POWER_PROPORTION = 1.0;
        public static final long KICKER_FIRE_ON_DURATION_NANOS = 100_000_000L;
        public static final long KICKER_FIRE_OFF_DURATION_NANOS = 200_000_000L;
        public static final int KICKER_FIRE_CYCLES = 5;
        public static final double LAUNCHER_ENCODER_TICKS_PER_REV = 28.0;
        public static final double AIM_FORWARD_POSITION = 0.22;
        public static final double AIM_SERVO_RANGE_DEGREES = 355.0;
        public static final double AIM_SERVO_PWM_MIN_MICROSECONDS = 500.0;
        public static final double AIM_SERVO_PWM_MAX_MICROSECONDS = 2500.0;
        public static final double LAUNCHER_NEAR_DISTANCE_INCHES = 36.0;
        public static final double LAUNCHER_FAR_DISTANCE_INCHES = 78.0;
        public static final double LAUNCHER_NEAR_RPM = 3500.0;
        public static final double LAUNCHER_FAR_RPM = 4000.0;
        public static final double LAUNCHER_VELOCITY_TOLERANCE_RPM = 100.0;
        public static final double LAUNCHER_VELOCITY_P = 69.5;
        public static final double LAUNCHER_VELOCITY_I = 0.0;
        public static final double LAUNCHER_VELOCITY_D = 0.0;
        public static final double LAUNCHER_VELOCITY_F = 12.36;
    }

    public static class TeleopPresets {
        public static final String DISTANCE_AUTO_NAME = "Distance Auto";
        public static final String BOTTOM_STRAIGHT_NAME = "Bottom Straight";
        public static final String BOTTOM_SHORT_CORNER_NAME = "Bottom Short Corner";
        public static final String TOP_SHORT_CORNER_NAME = "Top Short Corner";

        public static final double BOTTOM_STRAIGHT_TURRET_DEGREES = 180.0;
        public static final double BOTTOM_SHORT_CORNER_TURRET_DEGREES = 141.0;
        public static final double TOP_SHORT_CORNER_TURRET_DEGREES = 245.0;

        public static final double BOTTOM_STRAIGHT_FLYWHEEL_RPM = 3500.0;
        public static final double BOTTOM_SHORT_CORNER_FLYWHEEL_RPM = 3650.0;
        public static final double TOP_SHORT_CORNER_FLYWHEEL_RPM = 3650.0;


    }

}
