

package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp
public class Shooter extends OpMode {

    // =====================================
    // HARDWARE
    // =====================================

    private DcMotorEx shooter;
    private Servo gate;
    private Servo turret;

    // =====================================
    // FLYWHEEL SETTINGS
    // =====================================

    final double SHOOTER_P = 2.0;
    final double SHOOTER_I = 0.0;
    final double SHOOTER_D = 0.0;
    final double SHOOTER_F = 7.0;

    final double SHOOTER_VELOCITY = 2500;

    // =====================================
    // GATE SERVO SETTINGS
    // =====================================

    final double GATE_CLOSED = 0.0;
    final double GATE_OPEN = 0.25; // Approximately 45 degrees on a 180-degree servo

    // =====================================
    // TURRET SETTINGS
    // =====================================

    double turretAngle = 180.0;

    final double TURRET_MIN_ANGLE = 0.0;
    final double TURRET_MAX_ANGLE = 359.0;

    final double TURRET_SPEED = 100.0;

    // =====================================
    // INITIALIZATION
    // =====================================

    @Override
    public void init() {

        shooter = hardwareMap.get(
                DcMotorEx.class, "flywheel"
        );

        gate = hardwareMap.get(
                Servo.class, "servoGate"
        );

        turret = hardwareMap.get(
                Servo.class, "turret"
        );

        // Flywheel setup
        shooter.setDirection(
                DcMotorEx.Direction.FORWARD
        );

        shooter.setMode(
                DcMotorEx.RunMode.RUN_USING_ENCODER
        );

        shooter.setPIDFCoefficients(
                DcMotorEx.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(
                        SHOOTER_P,
                        SHOOTER_I,
                        SHOOTER_D,
                        SHOOTER_F
                )
        );

        shooter.setZeroPowerBehavior(
                DcMotorEx.ZeroPowerBehavior.BRAKE
        );

        // Servo initialization
        gate.setPosition(GATE_OPEN);

        turret.setPosition(
                turretAngle / 359.0
        );
    }

    // =====================================
    // MAIN LOOP
    // =====================================

    @Override
    public void loop() {

        // =====================================
        // GAMEPAD 1: FLYWHEEL
        // =====================================

        if (gamepad1.left_bumper) {

            shooter.setVelocity(SHOOTER_VELOCITY);

        } else {

            shooter.setVelocity(0);

        }

        // =====================================
        // GAMEPAD 1: GATE SERVO
        // =====================================

        if (gamepad1.a) {

            gate.setPosition(GATE_CLOSED);

        } else {

            gate.setPosition(GATE_OPEN);

        }

        // =====================================
        // GAMEPAD 1: TURRET
        // =====================================

        double turretInput = -gamepad1.right_stick_x;

        if (Math.abs(turretInput) > 0.05) {

            turretAngle +=
                    turretInput * TURRET_SPEED * 0.02;

            // Limit turret command to 0-359 degrees
            turretAngle = Math.max(
                    TURRET_MIN_ANGLE,
                    Math.min(TURRET_MAX_ANGLE, turretAngle)
            );

            turret.setPosition(turretAngle / 359.0);
        }

        // =====================================
        // TELEMETRY
        // =====================================

        telemetry.addData(
                "Target Velocity",
                SHOOTER_VELOCITY
        );

        telemetry.addData(
                "Actual Velocity",
                shooter.getVelocity()
        );

        telemetry.addData(
                "Gate Position",
                gate.getPosition()
        );

        telemetry.addData(
                "Turret Angle",
                turretAngle
        );

        telemetry.update();
    }
}
