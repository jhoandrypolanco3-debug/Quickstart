package org.firstinspires.ftc.teamcode.pedro;

import com.pedropathing.algorithm.Foresight;
import com.pedropathing.revhub.drivetrains.Mecanum;
import com.pedropathing.revhub.localizers.PinpointLocalizer;
import com.pedropathing.tuning.autotune.Procedure;
import com.pedropathing.tuning.autotune.Tuner;

import org.firstinspires.ftc.teamcode.pedro.procedures.ForesightTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.MecanumTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.PinpointTuner;
import org.firstinspires.ftc.teamcode.pedro.procedures.Tests;

/**
 * Procedures shown in AutoTune (http://192.168.43.1:10158). Each must be a static,
 * no-argument method marked @Tuner that returns Procedure. Run them in this order.
 */
public class Tuning {

    /** 1. Motor names and directions -> Constants.drivetrainConfig */
    @Tuner(name = "1. Mecanum")
    public static Procedure mecanum() {
        return new MecanumTuner();
    }

    /** 2. Pod directions and offsets -> Constants.localizerConfig.
     *  Uses the drivetrain to spin the robot for the "automatic" offsets option. */
    @Tuner(name = "2. Pinpoint")
    public static Procedure pinpoint() {
        return new PinpointTuner(h -> new Mecanum(h, Constants.drivetrainConfig));
    }

    /** 3. Speeds, braking and correction -> Constants.foresightConfig. Needs steps 1 and 2. */
    @Tuner(name = "3. Foresight")
    public static Procedure foresight() {
        return new ForesightTuner(
                h -> new PinpointLocalizer(h, Constants.localizerConfig),
                h -> new Mecanum(h, Constants.drivetrainConfig));
    }

    /** 4. Driving, Localization, Odometry, Pose, Line, Curve, Hold and Interpolation tests. */
    @Tuner(name = "4. Tests")
    public static Procedure tests() {
        return new Tests(
                h -> new Mecanum(h, Constants.drivetrainConfig),
                h -> new PinpointLocalizer(h, Constants.localizerConfig),
                () -> new Foresight(Constants.foresightConfig));
    }
}
