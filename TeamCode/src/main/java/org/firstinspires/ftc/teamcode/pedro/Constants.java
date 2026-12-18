package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.algorithm.ForesightConfig;
import com.pedropathing.follower.Follower;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.drivetrains.MecanumConfig;
import com.pedropathing.revhub.localizers.PinpointConfig;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.qualcomm.robotcore.hardware.DcMotorSimple;
import com.qualcomm.robotcore.hardware.HardwareMap;

// Used by the code blocks AutoTune generates (keep them so pasted blocks compile).
import com.pedropathing.controllers.Controller;
import com.pedropathing.math.Matrix;
import com.pedropathing.math.Vector2D;
import com.qualcomm.hardware.gobilda.GoBildaPinpointDriver;
import org.firstinspires.ftc.robotcore.external.navigation.DistanceUnit;

/**
 * Pedro Pathing setup for the BioBuzz robot: mecanum drive + goBILDA Pinpoint with two odometry pods.
 *
 * Fill this in with AutoTune (http://192.168.43.1:10158 on the robot's Wi-Fi), in this order:
 *   1. Mecanum Procedure   -> replace drivetrainConfig
 *   2. Pinpoint Procedure  -> replace localizerConfig
 *   3. Foresight Procedure -> replace foresightConfig
 *   4. Tests Procedure     -> check Line, Curve and Hold
 * Each procedure prints a Java block in its "Java" tab: paste it over the matching block below.
 *
 * Until a step is done, anything that needs its values stops with
 * "IllegalStateException: Config variable has not been set".
 */
public class Constants {

    // Motor names match BioBuzzTeleOp. The directions are worked out from the TeleOp
    // (it inverts drive, strafe and turn). Confirm them with the Mecanum Procedure.
    public static MecanumConfig drivetrainConfig = new MecanumConfig(c -> {
        c.frontLeftName.set("frontLeft");
        c.frontRightName.set("frontRight");
        c.backLeftName.set("backLeft");
        c.backRightName.set("backRight");
        c.frontLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.frontRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.backLeftDirection.set(DcMotorSimple.Direction.REVERSE);
        c.backRightDirection.set(DcMotorSimple.Direction.FORWARD);
        c.manualBrakeMode.set(true); // brake when the sticks are released, like the TeleOp
    });

    // Robot configuration: add "goBILDA® Pinpoint Odometry Computer" on an I2C bus other than 0
    // (the hub's IMU uses bus 0) and name it "pinpoint". Forward pod -> X port, strafe pod -> Y port.
    // The Pinpoint Procedure prints pod directions and pod offsets (inches): paste its block here.
    // Pick "FOUR_BAR" when the procedure asks for the pod type.
    public static PinpointConfig localizerConfig = new PinpointConfig(c -> {
        c.name.set("pinpoint");
        c.podType.set(GoBildaPinpointDriver.GoBildaOdometryPods.goBILDA_4_BAR_POD); // goBILDA 4-bar pods
    });

    // The Foresight Procedure prints every value this needs: paste its whole block here.
    public static ForesightConfig foresightConfig = new ForesightConfig(c -> {
    });

    /** Builds the Follower. The order is Localizer, Drivetrain, Algorithm. */
    public static Follower create(HardwareMap h) {
        return new Follower(
                new PinpointLocalizer(h, localizerConfig),
                new Mecanum(h, drivetrainConfig),
                new Foresight(foresightConfig));
    }
}
