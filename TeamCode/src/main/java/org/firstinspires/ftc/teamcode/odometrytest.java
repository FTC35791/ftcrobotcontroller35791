package org.firstinspires.ftc.teamcode;

import com.qualcomm.robotcore.eventloop.opmode.Disabled;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

import java.util.Timer;

@Disabled
public class odometrytest extends BaseCodeTeleop {

    private double speed = 1;
    private double launcherSpeed = 0;
    private boolean firstIntakeOn, launcherOn;
    Timer secondIntakeTime = new Timer();


    @Override
    public void init() {
        super.hardwareInit();
        launcherOn = false;
        firstIntakeOn = false;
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

        pinpoint.update();
        telemetry.addData("launcher", launcherSpeed * 100);
        telemetry.addData("y",pinpoint.getPosY(DistanceUnit.INCH));
        telemetry.addData("x",pinpoint.getPosX(DistanceUnit.INCH));
        telemetry.addData("heading",pinpoint.getHeading(AngleUnit.RADIANS));
        telemetry.update();


    }

    public void setLauncher() {
        if(gamepad2.aWasReleased()) {
            if(launcherOn) {
                launcherOn = false;
            } else {
                launcherOn = true;
                launcherSpeed = PERFECTLAUNCHER;
            }
        }

        if(launcherOn) {
            if(gamepad2.leftBumperWasReleased()) {
                launcherSpeed = super.CLOSELAUNCHER;
            } else if(gamepad2.rightBumperWasReleased()) {
                launcherSpeed = FARLAUNCHER;
            }
        }

        if(gamepad2.dpadUpWasReleased() && launcherOn) {
            launcherSpeed += 0.01;
        } else if(gamepad2.dpadDownWasReleased() && launcherOn) {
            launcherSpeed -= 0.01;
        }

        if(launcherOn) {
            rightLauncher.setPower(-launcherSpeed);
            leftLauncher.setPower(launcherSpeed);
        } else {
            rightLauncher.setPower(0);
            leftLauncher.setPower(0);
        }


    }
    public void setIntake() {
        if (gamepad2.bWasReleased()) {
            if(firstIntakeOn) {
                firstIntakeOn = false;
                intake.setPower(-0);
            } else {
                firstIntakeOn = true;
                intake.setPower(-0.75);
            }
        }

        if(gamepad2.x) {
            secondIntake.setPower(1);
        } else {
            secondIntake.setPower(0);
        }

//        if(gamepad2.y) {
//            secondIntake.setPower(0.5);
//            secondIntakeTime.
//        }
    }
    public void setServo() {

    }
    public void setSpeed() {
        if(gamepad1.left_trigger > 0.5) {
            speed = 0.5;
        } else {
            speed = 1;
        }
    }
}
