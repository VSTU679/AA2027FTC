package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDCoefficients;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;

@TeleOp
public class FlyWheelTuning extends OpMode {
    public DcMotorEx flywheelmotor;
    public double highvelocity = 5000;

    public double lowvelocty = 900;

    double curTargetVelocity = highvelocity;

    double F = 0;
    double P = 0;

    double[] stepSizes = {10.0, 1.0, 0.1, 0.001, 0.0001};
    int stepIndex = 0;

    @Override
    public void init(){
        flywheelmotor = hardwareMap.get(DcMotorEx.class, "flywheel");
        flywheelmotor.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        flywheelmotor.setDirection(DcMotorSimple.Direction.REVERSE);
        PIDFCoefficients pidfCoefficents = new PIDFCoefficients(P,0,0,F);
        flywheelmotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,pidfCoefficents);


    }
    @Override
    public void loop(){
        if (gamepad1.yWasPressed()) {
            if (curTargetVelocity == highvelocity) {
                curTargetVelocity = lowvelocty;

            }
            else {curTargetVelocity = highvelocity;
            }
        }

        if (gamepad1.aWasPressed()) {
            stepIndex = (stepIndex + 1) % stepSizes.length;

        }

        if (gamepad1.dpadLeftWasPressed()) {
            F += stepSizes[stepIndex];
        }
        if (gamepad1.dpadRightWasPressed()){
            F -= stepSizes[stepIndex];
        }
        if (gamepad1.dpadDownWasPressed()){
            P += stepSizes[stepIndex];
        }
        if (gamepad1.dpadUpWasPressed()){
            P -= stepSizes[stepIndex];
        }

        PIDFCoefficients pidfCoefficents = new PIDFCoefficients(P,0,0,F);
        flywheelmotor.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER,pidfCoefficents);

        flywheelmotor.setVelocity(curTargetVelocity);

        double curVelocity = flywheelmotor.getVelocity();
        double error = curTargetVelocity - curVelocity;

        telemetry.addData("Target Velocity", curTargetVelocity);
        telemetry.addData("Current Velocity", "%.2f", curVelocity);
        telemetry.addData("Error", "%.2f", error);
        telemetry.addLine("-------------------------------------");
        telemetry.addData("Tuning P", "%.2f (D-Pad U/D)", P );
        telemetry.addData("Tuning F", "%.2f (D-Pad U/D", F );
        telemetry.addData("Step Size", "%.4f (B Button)", stepSizes[stepIndex]);


    }
}
