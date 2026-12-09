package org.firstinspires.ftc.teamcode.AopModes;

import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.teamcode.subSystem.Drivetrain;
import org.firstinspires.ftc.teamcode.subSystem.Flower;
import org.firstinspires.ftc.teamcode.subSystem.Intake;
import org.firstinspires.ftc.teamcode.subSystem.Shooter;
import org.firstinspires.ftc.teamcode.subSystem.Turret;

/**
 * PreSeason TeleOp.
 * Gamepad 1 (driver):
 *   Left stick: drive / strafe. Right stick X: turn.
 * Gamepad 2 (operator):
 *   A: shooter start forward (holds TARGET_RPM). Y: shooter start reverse. B: shooter stop.
 *   RB (hold): intake in.        LB (hold): intake out.
 *   D-pad up (hold): flower forward.  D-pad down (hold): flower reverse.
 *   D-pad right (hold): turret clockwise.  D-pad left (hold): turret counterclockwise.
 */
@TeleOp(name = "PreSeason TeleOp", group = "PreSeason")
public class PreSeasonTeleOp extends LinearOpMode {

    @Override
    public void runOpMode() {
        Drivetrain drivetrain = new Drivetrain(hardwareMap);
        Shooter shooter = new Shooter(hardwareMap);
        Intake intake = new Intake(hardwareMap);
        Flower flower = new Flower(hardwareMap);
        Turret turret = new Turret(hardwareMap);

        telemetry.addLine("PreSeason TeleOp ready");
        telemetry.update();
        waitForStart();

        try {
            while (opModeIsActive()) {
                // ---------- Gamepad 1: drive ----------
                drivetrain.drive(-gamepad1.left_stick_y, gamepad1.left_stick_x, gamepad1.right_stick_x);

                // ---------- Gamepad 2: shooter (press once, keeps spinning) ----------
                if (gamepad2.b) {
                    shooter.stop();
                } else if (gamepad2.a && shooter.getState() != Shooter.State.FORWARD) {
                    shooter.startForward();
                } else if (gamepad2.y && shooter.getState() != Shooter.State.REVERSE) {
                    shooter.startReverse();
                }

                // ---------- Gamepad 2: intake ----------
                if (gamepad2.right_bumper) {
                    intake.in();
                } else if (gamepad2.left_bumper) {
                    intake.out();
                } else {
                    intake.stop();
                }

                // ---------- Gamepad 2: flower arm ----------
                if (gamepad2.dpad_up) {
                    flower.forward();
                } else if (gamepad2.dpad_down) {
                    flower.reverse();
                } else {
                    flower.stop();
                }

                // ---------- Gamepad 2: turret ----------
                if (gamepad2.dpad_right) {
                    turret.clockwise();
                } else if (gamepad2.dpad_left) {
                    turret.counterClockwise();
                } else {
                    turret.stop();
                }

                // ---------- Telemetry ----------
                telemetry.addData("FL / FR", "%.2f / %.2f", drivetrain.getFlPower(), drivetrain.getFrPower());
                telemetry.addData("BL / BR", "%.2f / %.2f", drivetrain.getBlPower(), drivetrain.getBrPower());
                telemetry.addData("Shooter", "%s  target %.0f  actual %.0f RPM%s",
                        shooter.getState(), shooter.getTargetRpm(), shooter.getCurrentRpm(),
                        shooter.isAtSpeed() ? "  READY" : "");
                telemetry.addData("Intake power", "%.2f", intake.getPower());
                telemetry.addData("Flower power", "%.2f", flower.getPower());
                telemetry.addData("Turret power", "%.2f", turret.getPower());
                telemetry.update();
            }
        } finally {
            drivetrain.stop();
            shooter.stop();
            intake.stop();
            flower.stop();
            turret.stop();
        }
    }
}
