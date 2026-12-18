package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/** Red alliance: start against the audience wall, shoot the preloads into the red HIVE, park in the red LOADING ZONE. */
@Autonomous(name = "RED Shoot then Park", group = "2. AUTO")
public class RedStartToPark extends StartToParkAuto {
    @Override
    protected boolean isRed() {
        return true;
    }
}
