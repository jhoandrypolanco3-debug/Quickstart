package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/** Blue alliance: start against the wall facing the audience, park in the blue LOADING ZONE. */
@Autonomous(name = "BLUE Start to Park", group = "2. AUTO")
public class BlueStartToPark extends StartToParkAuto {
    @Override
    protected boolean isRed() {
        return false;
    }
}
