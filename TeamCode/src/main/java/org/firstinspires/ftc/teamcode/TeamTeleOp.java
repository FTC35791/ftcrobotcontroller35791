package org.firstinspires.ftc.teamcode;

import static java.lang.Math.PI;

import com.qualcomm.robotcore.eventloop.opmode.TeleOp;

import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;
import org.firstinspires.ftc.robotcore.external.navigation.Pose2D;

import java.util.Timer;

@TeleOp
public class TeamTeleOp extends BaseCodeTeleop {

    private double speed = 1;
    private double launcherSpeed = 0;
    private double differenceInHeading,goalX,goalY,x,y;
    private boolean firstIntakeOn, launcherOn, autoAlign, armDown;
    Timer secondIntakeTime = new Timer();


    @Override
    public void init() {
        super.hardwareInit();
        pinpoint.resetPosAndIMU();
        pinpoint.update();
        pinpoint.setPosition(new Pose2D(DistanceUnit.INCH,3,3,AngleUnit.RADIANS,0));
        // added 12/04/2026
        pinpoint.setOffsets(-116,0,DistanceUnit.MM);
        launcherOn = false;
        firstIntakeOn = false;
        autoAlign = false;
        armDown = false;
        goalX = AUDIENCE_RED_X;
        goalY = AUDIENCE_RED_Y;


    }
    /*
    0- left front
    1-right front
    2-left back
    3- right back
     */
    @Override
    public void loop() {
        pinpoint.update();

        x = -1*pinpoint.getPosY(DistanceUnit.INCH); //cartesian
        y = pinpoint.getPosX(DistanceUnit.INCH); //Cartesian

        setSpeed();
        setWheels();
        setLauncher();
        setIntake();
        setArm();

        telemetry.addData("launcher", launcherSpeed * 100);
        telemetry.addData("y",y);
        telemetry.addData("x",x);
        telemetry.addData("heading",pinpoint.getHeading(AngleUnit.RADIANS));
        telemetry.addData("target angle (from horizontal)",Math.atan2(goalY-y, goalX - x));
        telemetry.addData("difference in heading",differenceInHeading);
        telemetry.addData("goalX",goalX);
        telemetry.addData("goalY",goalY);
        telemetry.addData("goal",(goalY == AUDIENCE_RED_Y) ? "Audience" : "Back" );
        telemetry.addData("arm",armDown);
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
                intake.setPower(-0.9);
            }
        }
        if(firstIntakeOn) {
            if(gamepad2.y) {
                intake.setPower(0.75); //reverse
            } else {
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
        if (gamepad1.left_trigger > 0.5) {
            speed = 0.5;
        } else {
            speed = 1;
        }

    }
    public void setWheels() {
        pinpoint.update();
        differenceInHeading = wrapAngle(pinpoint.getHeading(AngleUnit.RADIANS)+PI/2)
                -Math.atan2(goalY-y,
                goalX - x);


        //left is y
        // forward is x

        if(gamepad1.leftBumperWasReleased()) {
            if(goalY == AUDIENCE_RED_Y && goalX == AUDIENCE_RED_X) {
                    goalY = BACK_RED_Y;
                    goalX = BACK_RED_X;
            } else if(goalY == BACK_RED_Y && goalX == BACK_RED_X) {
                    goalY = AUDIENCE_RED_Y;
                    goalX = AUDIENCE_RED_X;
            } else {
                    goalY = AUDIENCE_RED_Y;
                    goalX = AUDIENCE_RED_X;
            }
        }




        if(gamepad1.aWasReleased() && (Math.abs(differenceInHeading) > 0.02)) {
            autoAlign = !autoAlign;
        }


        if(!autoAlign) {
            leftFront.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[0]);
            rightFront.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[1]);
            leftBack.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[2]);
            rightBack.setPower(speed * super.getSpeeds(gamepad1.left_stick_x, gamepad1.left_stick_y, gamepad1.right_stick_x)[3]);
        } else {
            if(differenceInHeading < -0.02) {
                leftFront.setPower(super.getSpeeds(0,0,-0.25)[0]);
                rightFront.setPower(super.getSpeeds(0,0,-0.25)[1]);
                leftBack.setPower(super.getSpeeds(0,0,-0.25)[2]);
                rightBack.setPower(super.getSpeeds(0,0,-0.25)[3]);
            } else if(differenceInHeading > 0.02) {
                leftFront.setPower(super.getSpeeds(0,0,0.25)[0]);
                rightFront.setPower(super.getSpeeds(0,0,0.25)[1]);
                leftBack.setPower(super.getSpeeds(0,0,0.25)[2]);
                rightBack.setPower(super.getSpeeds(0,0,0.25)[3]);
            } else {
                autoAlign = false;
                gamepad2.rumble(100);
            }
        }
    }

    public void setArm() {
        if (gamepad1.rightBumperWasReleased()) {
            if(!armDown) {
                arm.setPosition(0.29);
                armDown = true;
            } else {
                arm.setPosition(0.025);
                armDown = false;
            }
        }
    }
    public double wrapAngle(double angle) {
        return Math.atan2(Math.sin(angle), Math.cos(angle));
    }
}
