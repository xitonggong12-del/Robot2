package org.firstinspires.ftc.teamcode.subSystem;

import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

/**
 * Flywheel shooter: goBILDA 5203 Yellow Jacket 6000 RPM (1:1).
 * Closed-loop velocity control with setVelocity(): once started it holds the same RPM
 * until stop() is called. Config name: "shooter".
 */
public class Shooter {

    // goBILDA 5203 1:1 encoder: 28 ticks per output revolution, free speed 6000 RPM.
    public static final double TICKS_PER_REV = 28.0;
    public static final double MAX_RPM = 6000.0;

    // Target flywheel speed. Tune this for your shot distance.
    public static double TARGET_RPM = 4000.0;
    // Reverse (unjam) speed.
    public static double REVERSE_RPM = 2000.0;
    // Counts as "at speed" when within this many RPM of the target.
    public static double READY_TOLERANCE_RPM = 100.0;

    // Velocity PIDF. F = 32767 / max ticks per second; P = 0.1 * F; I = 0.1 * P; D = 0.
    private static final double MAX_TICKS_PER_SEC = MAX_RPM / 60.0 * TICKS_PER_REV; // 2800
    public static double F = 32767.0 / MAX_TICKS_PER_SEC;
    public static double P = 0.1 * F;
    public static double I = 0.1 * P;
    public static double D = 0.0;

    // If "forward" spins the flywheel the wrong way, change this to REVERSE.
    private static final DcMotorSimple.Direction DIRECTION = DcMotorSimple.Direction.FORWARD;

    public enum State { STOPPED, FORWARD, REVERSE }

    private final DcMotorEx motor;
    private State state = State.STOPPED;

    public Shooter(HardwareMap hardwareMap) {
        motor = hardwareMap.get(DcMotorEx.class, "shooter");
        motor.setDirection(DIRECTION);
        motor.setMode(DcMotor.RunMode.STOP_AND_RESET_ENCODER);
        motor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        // Flywheel coasts down instead of slamming to a stop.
        motor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        motor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, new PIDFCoefficients(P, I, D, F));
    }

    /** Spin forward and hold TARGET_RPM. */
    public void startForward() {
        state = State.FORWARD;
        motor.setVelocity(rpmToTicksPerSec(TARGET_RPM));
    }

    /** Spin backward and hold REVERSE_RPM. */
    public void startReverse() {
        state = State.REVERSE;
        motor.setVelocity(-rpmToTicksPerSec(REVERSE_RPM));
    }

    public void stop() {
        state = State.STOPPED;
        motor.setVelocity(0);
        motor.setPower(0);
    }

    public State getState() { return state; }

    public double getTargetRpm() {
        switch (state) {
            case FORWARD: return TARGET_RPM;
            case REVERSE: return -REVERSE_RPM;
            default:      return 0;
        }
    }

    public double getCurrentRpm() {
        return motor.getVelocity() / TICKS_PER_REV * 60.0;
    }

    /** True when spinning forward and within READY_TOLERANCE_RPM of TARGET_RPM. */
    public boolean isAtSpeed() {
        return state == State.FORWARD && Math.abs(getCurrentRpm() - TARGET_RPM) < READY_TOLERANCE_RPM;
    }

    private static double rpmToTicksPerSec(double rpm) {
        return rpm / 60.0 * TICKS_PER_REV;
    }
}
