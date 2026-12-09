package org.firstinspires.ftc.teamcode.subSystem;

import com.qualcomm.robotcore.hardware.CRServo;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Turret: REV Smart Robot Servo set to continuous-rotation mode (use the REV SRS Programmer).
 * In the Driver Station config, add it as "Continuous Rotation Servo" named "turret".
 */
public class Turret {

    // Slow on purpose. Range 0..1; raise it if the turret is too slow.
    public static double SPEED = 0.3;

    // If "clockwise" turns the turret the wrong way, change this to REVERSE.
    private static final DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.FORWARD;

    private final CRServo servo;

    public Turret(HardwareMap hardwareMap) {
        servo = hardwareMap.get(CRServo.class, "turret");
        servo.setDirection(DIRECTION);
        servo.setPower(0);
    }

    public void clockwise() { servo.setPower(SPEED); }

    public void counterClockwise() { servo.setPower(-SPEED); }

    public void stop() { servo.setPower(0); }

    public double getPower() { return servo.getPower(); }
}
