package org.firstinspires.ftc.teamcode.common.components;

import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.util.Range;

import org.firstinspires.ftc.robotcore.external.Telemetry;
import org.firstinspires.ftc.teamcode.common.constants.RobotConstants;

/** Controls the Axon Max "flowerPower" servo in servo mode. */
public class FlowerManager extends Component {
    public static final String SERVO_NAME = "flowerPower";

    private final Servo servo;

    public FlowerManager(HardwareMap hardwareMap, Telemetry telemetry) {
        super(telemetry);
        servo = hardwareMap.get(Servo.class, SERVO_NAME);
    }

    /** Sets the servo position from 0.0 to 1.0. */
    public void setPosition(double position) {
        if (!Double.isFinite(position)) {
            throw new IllegalArgumentException("Servo position must be finite.");
        }
        servo.setPosition(Range.clip(position, 0.0, 1.0));
    }

    public void start() {
        setPosition(RobotConstants.Intake.FLOWER_START_POSITION);
    }

    public void store() {
        setPosition(RobotConstants.Intake.FLOWER_STORE_POSITION);
    }

    public void down() {
        setPosition(RobotConstants.Intake.FLOWER_DOWN_POSITION);
    }

    public double getPosition() {
        return servo.getPosition();
    }

    @Override
    protected void update() {
        // The servo is controlled directly by setPosition.
    }
}
