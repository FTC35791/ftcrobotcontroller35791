package org.firstinspires.ftc.teamcode;

import static com.pedropathing.ivy.groups.Groups.sequential;

import com.pedropathing.ivy.Command;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;




// this is a test
// everything here will be abstract while it's a WIP
// basically no actual code so we can map it out

public class LimelightAuto4 extends LinearOpMode {
    public void runOpMode() {

        //these will hopefully be methods later

        Command seeAprilTag;

        //if they tip it, we shoot right away
        Command shoot;
        Command tip_park;

        //if they don't we move to shoot
        Command noTip_toShoot; //drive under the hive
        //we shoot here
        Command noTip_park; //us going to park


        Command tip_routine = sequential(shoot,tip_park);
        Command noTip_routine = sequential(noTip_toShoot,shoot,noTip_park);
    }
}
