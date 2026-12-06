package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;

@Disabled
public class Launcher2 extends OpMode {
    private DcMotor rightFront, leftFront, rightBack, leftBack, rightLauncher, leftLauncher;
    private double power;
    private double theta;
    private double sin;
    private double cos;
    private double max;
    private double turn;

    private double rightFrontPower, leftFrontPower, rightBackPower, leftBackPower, launcher;

    @Override
    public void init() {
        hardwareInit();
    }

    @Override
    public void loop() {
        power = (Math.sqrt(gamepad1.left_stick_x * gamepad1.left_stick_x) + (gamepad1.left_stick_y * gamepad1.left_stick_y));
        theta = Math.atan2(gamepad1.left_stick_y, gamepad1.left_stick_x);
        sin = Math.sin(theta - Math.PI / 4);
        cos = Math.cos(theta - Math.PI / 4);
        max = Math.max(Math.abs(sin), Math.abs(cos));
        turn = gamepad1.right_stick_x; //setting the variable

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

        if (gamepad2.a) {
            launcher = 1;
        } else if (gamepad2.b) {
            launcher = 0.75;
        } else if (gamepad2.y) {
            launcher = 0.5;
        } else if (gamepad2.x) {
            launcher = 0.25;
        } else {
            launcher = 0;
        }

        rightLauncher.setPower(-launcher);
        leftLauncher.setPower(launcher);

        //two motors need to be negative
        leftFront.setPower(leftFrontPower);
        rightFront.setPower(-rightFrontPower);
        leftBack.setPower(-leftBackPower);
        rightBack.setPower(rightBackPower);

    }

    public void hardwareInit() {
        rightFront = hardwareMap.get(DcMotor.class, "rightFront");
        leftFront = hardwareMap.get(DcMotor.class, "leftFront");
        rightBack = hardwareMap.get(DcMotor.class, "rightBack");
        leftBack = hardwareMap.get(DcMotor.class, "leftBack");

        rightLauncher = hardwareMap.get(DcMotor.class,"rightLauncher");
        leftLauncher = hardwareMap.get(DcMotor.class,"leftLauncher");

        rightLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftLauncher.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);

        rightFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftFront.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        rightBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
        leftBack.setZeroPowerBehavior(DcMotor.ZeroPowerBehavior.BRAKE);
    }
}

