package org.firstinspires.ftc.teamcode.subSystem;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

/**
 * Mecanum drivetrain (same code as Robot2TeleOp).
 * Config names: "fl", "fr", "bl", "br".
 */
public class Drivetrain {

    // Wheel directions. If a wheel spins backward when driving forward, flip only that line.
    private static final DcMotorSimple.Direction FL_DIR = DcMotorSimple.Direction.REVERSE;
    private static final DcMotorSimple.Direction FR_DIR = DcMotorSimple.Direction.FORWARD;
    private static final DcMotorSimple.Direction BL_DIR = DcMotorSimple.Direction.REVERSE;
    private static final DcMotorSimple.Direction BR_DIR = DcMotorSimple.Direction.FORWARD;

    private final DcMotor fl, fr, bl, br;

    public Drivetrain(HardwareMap hardwareMap) {
        fl = initDriveMotor(hardwareMap, "fl", FL_DIR);
        fr = initDriveMotor(hardwareMap, "fr", FR_DIR);
        bl = initDriveMotor(hardwareMap, "bl", BL_DIR);
        br = initDriveMotor(hardwareMap, "br", BR_DIR);
    }

    private static DcMotor initDriveMotor(HardwareMap hardwareMap, String name, DcMotorSimple.Direction direction) {
        DcMotor motor = hardwareMap.get(DcMotor.class, name);
        motor.setDirection(direction);
        motor.setMode(DcMotor.RunMode.RUN_WITHOUT_ENCODER);
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        return motor;
    }

    /** forward: + is forward, strafe: + is right, turn: + is clockwise. */
    public void drive(double forward, double strafe, double turn) {
        double flPower = forward + strafe + turn;
        double frPower = forward - strafe - turn;
        double blPower = forward - strafe + turn;
        double brPower = forward + strafe - turn;

        double max = Math.max(1.0, Math.max(
                Math.max(Math.abs(flPower), Math.abs(frPower)),
                Math.max(Math.abs(blPower), Math.abs(brPower))));

        fl.setPower(flPower / max);
        fr.setPower(frPower / max);
        bl.setPower(blPower / max);
        br.setPower(brPower / max);
    }

    public void stop() {
        drive(0, 0, 0);
    }

    public double getFlPower() { return fl.getPower(); }
    public double getFrPower() { return fr.getPower(); }
    public double getBlPower() { return bl.getPower(); }
    public double getBrPower() { return br.getPower(); }
}
