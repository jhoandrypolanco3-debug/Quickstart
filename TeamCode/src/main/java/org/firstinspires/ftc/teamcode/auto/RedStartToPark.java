package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/** Red alliance: start against the audience wall, park in the red LOADING ZONE. */
@Autonomous(name = "RED Start to Park", group = "2. AUTO")
public class RedStartToPark extends StartToParkAuto {
    @Override
    protected boolean isRed() {
        return true;
    }
}
