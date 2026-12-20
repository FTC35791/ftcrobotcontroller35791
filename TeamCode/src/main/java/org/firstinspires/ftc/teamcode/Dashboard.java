package org.firstinspires.ftc.teamcode;
import com.acmerobotics.dashboard.*;
import com.acmerobotics.dashboard.configto.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.DcMotorEx;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.PIDFCoefficients;
import com.acmerobotics.dashboard.FtcDashboard;
import com.acmerobotics.dashboard.config.Config;
import com.acmerobotics.dashboard.telemetry.TelemetryPacket;

@Config
@TeleOp
public class Dashboard extends OpMode {
    public DcMotorEx motorLeft;
    public DcMotorEx motorRight;
    public static double errorR;
    public static double errorL;
    public static double curLeftVelocity;
    public static double curRightVelocity;
    public static double target;
    TelemetryPacket packet = new TelemetryPacket();
    public static double F;
    public static double P;

    public double highVelocity = 1500;
    double lowVelocity = 900;
    double curTargetVelocity = highVelocity;
    double[] stepSizes = {10.0, 1.0, 0.1, 0.001, 0.0001};



    @Override
    public void init() {
        motorLeft = hardwareMap.get(DcMotorEx.class, "leftLauncher");
        motorRight = hardwareMap.get(DcMotorEx.class, "rightLauncher");
        motorLeft.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        motorRight.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        motorLeft.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        motorRight.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);



    }
    @Override
    public void loop() {
        PIDFCoefficients pidfCoefficients = new PIDFCoefficients(P, 0, 0, F);
        motorLeft.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);
        motorRight.setPIDFCoefficients(DcMotor.RunMode.RUN_USING_ENCODER, pidfCoefficients);

        motorLeft.setVelocity(target);
        motorRight.setVelocity(target);

        curLeftVelocity = motorLeft.getVelocity();
        curRightVelocity = motorRight.getVelocity();

        errorR = curTargetVelocity - curRightVelocity;
        errorL = curTargetVelocity - curLeftVelocity;


    }


}
