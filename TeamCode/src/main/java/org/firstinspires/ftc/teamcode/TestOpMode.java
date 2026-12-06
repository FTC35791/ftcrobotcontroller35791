package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

@Disabled
public class TestOpMode extends BaseCodeTeleop {

    private basket goal;
    private double speed = 1;
    private double laucherSpeed = 0;
    private boolean reversedLauncher = false;
    private boolean rightServoOn, leftServoOn;

    @Override
    public void init() {
        super.hardwareInit();
        rightServoOn = false;
        leftServoOn = false;
    }
    /*
    0- left front
    1-right front
    2-left back
    3- right back
     */

    public void loop() {
        rightServo.setPower(super.SetServosSpeed(gamepad1.left_bumper));
        leftServo.setPower(-super.SetServosSpeed(gamepad1.right_bumper));

        leftFront.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[0]);
        rightFront.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[1]);
        leftBack.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[2]);
        rightBack.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[3]);

        setLauncher();
        setIntake();
        setSpeed();

        telemetry.addData("launcher",laucherSpeed);
        telemetry.addData("launcher reversed?",reversedLauncher);
        telemetry.update();
    }

    public void setLauncher() {
        if (gamepad2.aWasReleased() && laucherSpeed < 1) {
            laucherSpeed += 0.05;
        } else if (gamepad2.aWasReleased() && laucherSpeed == 1) {
            laucherSpeed = 0;
        } else if (gamepad2.dpadUpWasReleased() && laucherSpeed < 1) {
            laucherSpeed += 0.01;
        } else if (gamepad2.dpadUpWasReleased() && laucherSpeed == 1) {
            laucherSpeed = 0;
        }

        rightLauncher.setPower(-laucherSpeed);
        leftLauncher.setPower(laucherSpeed);

    }
    public void setIntake() {
        if (gamepad2.dpad_down) {
            intake.setPower(-0.75);
        } if (gamepad2.dpad_up) {
            intake.setPower(0);
        }

        if(gamepad2.x) {
            secondIntake.setPower(1);
        } else {
            secondIntake.setPower(0);
        }
    }
    public void setServo() {
        if (gamepad2.right_bumper) {
            rightServoOn = rightServoOn? false: true;
        }
        if (gamepad2.left_bumper) {
            leftServoOn = leftServoOn? false: true;
        }

        if (leftServoOn) {
            leftServo.setPower(1);
        } else {
            leftServo.setPower(0);
        }

        if (rightServoOn) {
            rightServo.setPower(1);
        } else {
            rightServo.setPower(0);
        }
    }
    public void setSpeed() {
        if(gamepad1.left_trigger > 0.5) {
            speed = 0.5;
        } else {
            speed = 1;
        }
    }
}
