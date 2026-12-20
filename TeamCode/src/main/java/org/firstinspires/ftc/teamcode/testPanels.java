package org.firstinspires.ftc.teamcode;

import com.bylazar.configurables.annotations.Configurable;
import com.bylazar.telemetry.PanelsTelemetry;
import com.bylazar.telemetry.TelemetryManager;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;

@Configurable
@TeleOp(name = "Launch_Motors_PIDF_Tuner2", group = "Tuning")
public class testPanels extends LinearOpMode {
    // Live-tunable variables in Panels (192.168.43.1:8001)
    public static double TARGET_VELOCITY = 650.0; // Ticks per second
    public static double kP = 10.0;
    public static double kI = 0.0;
    public static double kD = 0.0;
    public static double kF = 12.0;
    public static boolean MOTOR_ENABLED = true;
    public static boolean INTAKE = false;
    @Override
    public void runOpMode() {


        TelemetryManager panelsTelemetry = PanelsTelemetry.INSTANCE.getTelemetry();
        DcMotorEx leftLauncher = hardwareMap.get(DcMotorEx.class, "leftLauncher");
        DcMotorEx rightLauncher = hardwareMap.get(DcMotorEx.class, "rightLauncher");
        DcMotor secondIntake = hardwareMap.get(DcMotor.class, "secondIntake");
        DcMotor firstIntake = hardwareMap.get(DcMotor.class,"intake");

        leftLauncher.setDirection(DcMotorSimple.Direction.FORWARD);
        rightLauncher.setDirection(DcMotorSimple.Direction.REVERSE);
        leftLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);
        rightLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.FLOAT);

        leftLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        rightLauncher.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        leftLauncher.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        rightLauncher.setVelocityPIDFCoefficients(kP, kI, kD, kF);
        double lastP = kP, lastI = kI, lastD = kD, lastF = kF;
        double leftVelocity;
        double rightVelocity;
        double activeTarget = TARGET_VELOCITY;
        panelsTelemetry.debug("Ready. Press Play to start intake and launcher.");
        panelsTelemetry.update(telemetry);
        waitForStart();
        secondIntake.setPower(1.0);
        while (opModeIsActive()) {
            // Update the hub only when a PIDF value changes

            leftLauncher.setVelocity(activeTarget);
            rightLauncher.setVelocity(activeTarget);

            leftVelocity = leftLauncher.getVelocity();
            rightVelocity = rightLauncher.getVelocity();
            panelsTelemetry.addData("Left Velocity", leftVelocity);
            panelsTelemetry.addData("Right Velocity", rightVelocity);
            panelsTelemetry.update(telemetry);

            if (kP != lastP || kI != lastI || kD != lastD || kF != lastF) {
                leftLauncher.setVelocityPIDFCoefficients(kP, kI, kD, kF);
                rightLauncher.setVelocityPIDFCoefficients(kP, kI, kD, kF);
                lastP = kP;
                lastI = kI;
                lastD = kD;
                lastF = kF;
            }

            leftVelocity = leftLauncher.getVelocity();
            rightVelocity = rightLauncher.getVelocity();
            panelsTelemetry.addData("Left Velocity", leftVelocity);
            panelsTelemetry.addData("Right Velocity", rightVelocity);
            panelsTelemetry.update(telemetry);

            activeTarget = MOTOR_ENABLED ? TARGET_VELOCITY : 0.0;

            leftVelocity = leftLauncher.getVelocity();
            rightVelocity = rightLauncher.getVelocity();
            panelsTelemetry.addData("Left Velocity", leftVelocity);
            panelsTelemetry.addData("Right Velocity", rightVelocity);
            panelsTelemetry.update(telemetry);

            panelsTelemetry.addData("MOTOR_ENABLED", MOTOR_ENABLED);
            panelsTelemetry.addData("Target Velocity", activeTarget);

            leftVelocity = leftLauncher.getVelocity();
            rightVelocity = rightLauncher.getVelocity();
            panelsTelemetry.addData("Left Velocity", leftVelocity);
            panelsTelemetry.addData("Right Velocity", rightVelocity);
            panelsTelemetry.update(telemetry);

            if (INTAKE) {
                firstIntake.setPower(-1);
                secondIntake.setPower(1);
            } else {
                firstIntake.setPower(0);
                secondIntake.setPower(0);
            }

            leftVelocity = leftLauncher.getVelocity();
            rightVelocity = rightLauncher.getVelocity();
            panelsTelemetry.addData("Left Velocity", leftVelocity);
            panelsTelemetry.addData("Right Velocity", rightVelocity);
            panelsTelemetry.update(telemetry);

            panelsTelemetry.addData("Left Error", activeTarget - leftVelocity);
            panelsTelemetry.addData("Right Error", activeTarget - rightVelocity);
            panelsTelemetry.addData("kP/kI/kD/kF",
            String.format("%.2f / %.2f / %.2f / %.2f", kP, kI, kD, kF));

            leftVelocity = leftLauncher.getVelocity();
            rightVelocity = rightLauncher.getVelocity();
            panelsTelemetry.addData("Left Velocity", leftVelocity);
            panelsTelemetry.addData("Right Velocity", rightVelocity);
            panelsTelemetry.update(telemetry);

        }
    }
}