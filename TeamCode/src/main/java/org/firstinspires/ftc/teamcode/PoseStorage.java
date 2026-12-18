package org.firstinspires.ftc.teamcode;

import com.pedropathing.math.Pose;

/**
 * Hands the robot's field pose and alliance from AUTO to TeleOp.
 * Static fields keep their values between OpModes until the robot app restarts.
 */
public class PoseStorage {
    /** Last pose AUTO saw, or null if AUTO hasn't run since the app started. */
    public static Pose pose = null;
    /** Alliance of the last AUTO that ran. */
    public static boolean red = true;
}
