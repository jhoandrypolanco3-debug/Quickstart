package org.firstinspires.ftc.teamcode.auto;

import com.qualcomm.robotcore.eventloop.opmode.Autonomous;

/** Blue alliance: start LEFT (audience wall) or RIGHT (back wall), picked with the D-pad in INIT; shoot the preloads into the blue HIVE, park in the blue LOADING ZONE. */
@Autonomous(name = "BLUE Shoot then Park", group = "2. AUTO")
public class BlueStartToPark extends StartToParkAuto {
    @Override
    protected boolean isRed() {
        return false;
    }
}
