
package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.hardware.Servo;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "Robot: Field Relative Mecanum Drive", group = "Robot")

public class TeleOp_v1 extends OpMode {

    // =====================================
    // HARDWARE
    // =====================================

    // Drive motors
    DcMotor frontLeftDrive;
    DcMotor frontRightDrive;
    DcMotor backLeftDrive;
    DcMotor backRightDrive;

    // Intake and transfer
    DcMotor intakeLeft;
    DcMotor transferMotor;

    // Flywheel
    DcMotorEx shooter;

    // Servos
    Servo servoGate;
    Servo turret;

    // IMU
    IMU imu;


    // =====================================
    // FLYWHEEL SETTINGS
    // =====================================

    // Replace these with your tuned values later
    final double SHOOTER_P = 0.0;
    final double SHOOTER_I = 0.0;
    final double SHOOTER_D = 0.0;
    final double SHOOTER_F = 0.0;

    final double SHOOTER_VELOCITY = 1500;


    // =====================================
    // SERVO SETTINGS
    // =====================================

    final double GATE_CLOSED = 0.0;
    final double GATE_OPEN = 0.45;

    double turretPosition = 0.5;

    final double TURRET_SPEED = 0.5;
    final double TURRET_MIN = 0.0;
    final double TURRET_MAX = 1.0;


    // =====================================
    // INITIALIZATION
    // =====================================

    @Override
    public void init() {

        // Hardware mapping

        frontLeftDrive = hardwareMap.get(DcMotor.class, "leftFront");
        frontRightDrive = hardwareMap.get(DcMotor.class, "rightFront");
        backLeftDrive = hardwareMap.get(DcMotor.class, "leftBack");
        backRightDrive = hardwareMap.get(DcMotor.class, "rightBack");

        intakeLeft = hardwareMap.get(DcMotor.class, "intakeLeft");
        transferMotor = hardwareMap.get(DcMotor.class, "intakeRight");

        shooter = hardwareMap.get(DcMotorEx.class, "Flywheel");

        servoGate = hardwareMap.get(Servo.class, "servoGate");
        turret = hardwareMap.get(Servo.class, "turret");


        // =====================================
        // MOTOR DIRECTIONS
        // =====================================

        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);

        intakeLeft.setDirection(DcMotor.Direction.FORWARD);
        transferMotor.setDirection(DcMotorSimple.Direction.REVERSE);

        shooter.setDirection(DcMotorSimple.Direction.REVERSE);


        // =====================================
        // MOTOR MODES
        // =====================================

        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        intakeLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        transferMotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        shooter.setMode(DcMotor.RunMode.RUN_USING_ENCODER);


        // =====================================
        // FLYWHEEL PIDF
        // =====================================

        shooter.setPIDFCoefficients(
                DcMotor.RunMode.RUN_USING_ENCODER,
                new PIDFCoefficients(
                        SHOOTER_P,
                        SHOOTER_I,
                        SHOOTER_D,
                        SHOOTER_F
                )
        );


        // =====================================
        // BRAKE SETTINGS
        // =====================================

        frontLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        frontRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backLeftDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        backRightDrive.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        intakeLeft.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        transferMotor.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        shooter.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);


        // =====================================
        // SERVO INITIALIZATION
        // =====================================

        servoGate.setPosition(GATE_CLOSED);

        turretPosition = 0.5;
        turret.setPosition(turretPosition);


        // =====================================
        // IMU INITIALIZATION
        // =====================================

        imu = hardwareMap.get(IMU.class, "imu");

        RevHubOrientationOnRobot orientationOnRobot =
                new RevHubOrientationOnRobot(
                        RevHubOrientationOnRobot.LogoFacingDirection.UP,
                        RevHubOrientationOnRobot.UsbFacingDirection.FORWARD
                );

        imu.initialize(new IMU.Parameters(orientationOnRobot));
    }


    // =====================================
    // MAIN LOOP
    // =====================================

    @Override
    public void loop() {


        // =====================================
        // GAMEPAD 1: DRIVING
        // =====================================

        // Reset yaw
        if (gamepad1.a) {
            imu.resetYaw();
        }

        // Robot-centric driving when B is held
        if (gamepad1.b) {

            drive(
                    -gamepad1.left_stick_y,
                    gamepad1.left_stick_x,
                    gamepad1.right_stick_x
            );

        }

        // Otherwise field-centric
        else {

            driveFieldRelative(
                    -gamepad1.left_stick_y,
                    gamepad1.left_stick_x,
                    gamepad1.right_stick_x
            );

        }


        // =====================================
        // GAMEPAD 1: INTAKE
        // =====================================

        if (gamepad1.left_bumper) {

            intakeLeft.setPower(1.0);

        }

        else if (gamepad1.right_bumper) {

            intakeLeft.setPower(-1.0);

        }

        else {

            intakeLeft.setPower(0.0);

        }


        // =====================================
        // GAMEPAD 2: FLYWHEEL
        // =====================================

        if (gamepad2.a) {

            shooter.setVelocity(SHOOTER_VELOCITY);

        }

        else {

            shooter.setVelocity(0);

        }


        // =====================================
        // GAMEPAD 2: SHOOTING
        // =====================================

        // Hold A + B to shoot
        if (gamepad2.a && gamepad2.b) {

            servoGate.setPosition(GATE_OPEN);
            transferMotor.setPower(1.0);

        }

        else {

            servoGate.setPosition(GATE_CLOSED);
            transferMotor.setPower(0.0);

        }


        // =====================================
        // GAMEPAD 2: TURRET
        // =====================================

        double turretInput = gamepad2.right_stick_x;

        // Deadzone
        if (Math.abs(turretInput) < 0.05) {
            turretInput = 0.0;
        }

        // Change turret target position
        turretPosition += turretInput * TURRET_SPEED * 0.02;

        // Keep within servo range
        turretPosition = Math.max(
                TURRET_MIN,
                Math.min(TURRET_MAX, turretPosition)
        );

        turret.setPosition(turretPosition);


        // =====================================
        // TELEMETRY
        // =====================================

        telemetry.addLine("GAMEPAD 1: DRIVE AND INTAKE");

        telemetry.addData("Drive Mode",
                gamepad1.b ? "Robot Centric" : "Field Centric");

        telemetry.addData("Intake Power", intakeLeft.getPower());

        telemetry.addLine("GAMEPAD 2: SHOOTER AND TURRET");

        telemetry.addData("Target Velocity", SHOOTER_VELOCITY);
        telemetry.addData("Actual Velocity", shooter.getVelocity());

        telemetry.addData(
                "Velocity Error",
                SHOOTER_VELOCITY - shooter.getVelocity()
        );

        telemetry.addData("Shooter P", SHOOTER_P);
        telemetry.addData("Shooter I", SHOOTER_I);
        telemetry.addData("Shooter D", SHOOTER_D);
        telemetry.addData("Shooter F", SHOOTER_F);

        telemetry.addData("Transfer Power", transferMotor.getPower());
        telemetry.addData("Turret Position", turretPosition);

        telemetry.update();
    }


    // =====================================
    // FIELD-CENTRIC DRIVE
    // =====================================

    private void driveFieldRelative(
            double forward,
            double right,
            double rotate
    ) {

        double theta = Math.atan2(forward, right);
        double r = Math.hypot(right, forward);

        theta = AngleUnit.normalizeRadians(
                theta - imu.getRobotYawPitchRollAngles()
                        .getYaw(AngleUnit.RADIANS)
        );

        double newForward = r * Math.sin(theta);
        double newRight = r * Math.cos(theta);

        drive(newForward, newRight, rotate);
    }


    // =====================================
    // MECANUM DRIVE
    // =====================================

    public void drive(
            double forward,
            double right,
            double rotate
    ) {

        double frontLeftPower = forward + right + rotate;
        double frontRightPower = forward - right - rotate;
        double backRightPower = forward + right - rotate;
        double backLeftPower = forward - right + rotate;

        double maxPower = 1.0;
        double maxSpeed = 0.5;

        maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
        maxPower = Math.max(maxPower, Math.abs(frontRightPower));
        maxPower = Math.max(maxPower, Math.abs(backRightPower));
        maxPower = Math.max(maxPower, Math.abs(backLeftPower));

        frontLeftDrive.setPower(
                maxSpeed * frontLeftPower / maxPower
        );

        frontRightDrive.setPower(
                maxSpeed * frontRightPower / maxPower
        );

        backLeftDrive.setPower(
                maxSpeed * backLeftPower / maxPower
        );

        backRightDrive.setPower(
                maxSpeed * backRightPower / maxPower
        );
    }

}
