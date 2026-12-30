package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import com.qualcomm.hardware.limelightvision.Limelight3A;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.hardware.*;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;


abstract public class BaseCodeTeleop extends OpMode {
    protected enum basket {
        CLOSE,
        FAR
    }
    protected DcMotor rightFront;
    protected DcMotor leftFront;
    protected DcMotor rightBack;
    protected DcMotor secondIntake;

    protected Limelight3A limelight;

    protected DcMotor leftBack;

    protected CRServo rightServo,leftServo;
    protected Servo arm;
    protected DcMotor leftLauncher, rightLauncher;

    protected DcMotor intake;
    protected GoBildaPinpointDriver pinpoint;

    final protected boolean LAUNCHEREVERSED = false;
    final protected double PERFECTLAUNCHER = 0.3;
    final protected double FARLAUNCHER = 0.31;
    final protected double CLOSELAUNCHER = 0.29;

//    final protected double AUDIENCE_RED_X = 55;
//    final protected double AUDIENCE_RED_Y = 50;
//    final protected double BACK_RED_X = 55;
//    final protected double BACK_RED_Y = 88;
    final protected Pose2D CLOSEBASKET = new Pose2D(DistanceUnit.INCH,87,50, AngleUnit.RADIANS,0);
    final protected Pose2D FARBASKET = new Pose2D(DistanceUnit.INCH,87,90,AngleUnit.RADIANS,0);

    protected static Pose endPoint = new Pose(0,0,0);

    //near the stairs is audience
    // 0,0 is red audience corner - forward (+y) is toward back
    // constants to be adjusted




    public double[] getSpeeds(double x1, double y1, double x2) {

        double power,theta,sin,cos,max,turn,leftFrontPower,leftBackPower,rightFrontPower,rightBackPower;

        power = (Math.sqrt(x1 * x1) + (y1*y1));
        theta = Math.atan2(y1, x1);
        sin = Math.sin(theta - Math.PI / 4);
        cos = Math.cos(theta - Math.PI / 4);
        max = Math.max(Math.abs(sin), Math.abs(cos));
        turn = x2; //setting the variable

        leftFrontPower = (power * sin / max - turn);
        rightFrontPower = (power * cos / max + turn);
        leftBackPower = (power * cos / max - turn);
        rightBackPower = (power * sin / max + turn);

        if((power + Math.abs(turn)) > 1) {
            leftFrontPower /= power + turn;
            leftBackPower /= power + turn;
            rightFrontPower /= power + turn;
            rightBackPower /= power + turn;
        }

        //two motors need to be negative

        return new double[]{leftFrontPower,-rightFrontPower,-leftBackPower,rightBackPower};
    }
    public double SetServosSpeed(boolean Power){
        return (Power? 0.5:0);
    }
    public void hardwareInit() {
        rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        rightBack = hardwareMap.get(DcMotor.class, "rightBack");
        leftBack = hardwareMap.get(DcMotor.class, "leftBack");

        arm = hardwareMap.get(Servo.class,"arm");
        arm.setDirection(Servo.Direction.REVERSE);

        pinpoint = hardwareMap.get(GoBildaPinpointDriver.class,"pinpoint");

        rightLauncher = hardwareMap.get(DcMotor.class,"rightLauncher");
        leftLauncher = hardwareMap.get(DcMotor.class,"leftLauncher");

        intake = hardwareMap.get(DcMotor.class, "intake");
        secondIntake = hardwareMap.get(DcMotor.class, "secondIntake");

        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightServo= hardwareMap.get(CRServo.class,"rightServo");
        leftServo= hardwareMap.get(CRServo.class,"leftServo");
        secondIntake.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        limelight = hardwareMap.get(Limelight3A.class, "limelight");


        pinpoint.setOffsets(-3.1712158082977053,-5.826240599624754, DistanceUnit.INCH);
        arm.setPosition(0);
    }
}
