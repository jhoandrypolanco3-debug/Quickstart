package org.firstinspires.ftc.teamcode.auto;

import com.pedropathing.api.Paths;
import com.pedropathing.api.PoseFactory;
import com.pedropathing.follower.Follower;
import com.pedropathing.math.Pose;
import com.pedropathing.paths.Path;
import com.qualcomm.robotcore.eventloop.opmode.Autonomous;
import com.qualcomm.robotcore.eventloop.opmode.OpMode;

import org.firstinspires.ftc.teamcode.PoseStorage;
import org.firstinspires.ftc.teamcode.pedro.Constants;

import java.util.Locale;

/**
 * Autónomo Alianza Roja - Posición 1.
 */
@Autonomous(name = "RED Position 1", group = "2. AUTO")
public class RedPosition1Auto extends OpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // Poses exportadas para Alianza Roja (Posición 1)
    private final Pose start = poseFactory.of(28.5271, 132.071, 90);
    private final Pose point1 = poseFactory.of(29.118, 133.2286, 180);
    private final Pose point2 = poseFactory.of(29.6651, 112.1191, 0);
    private final Pose point3 = poseFactory.of(29.9391, 94.6641, 90.8996);
    private final Pose point4 = poseFactory.of(4.731, 95.2159, -1.254);
    private final Pose point5 = poseFactory.of(4.9926, 109.726, -91.0329);

    private Follower follower;
    private Path autoPath;

    private enum State {
        WAITING,
        DRIVING,
        PARKED
    }

    private State state = State.WAITING;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        // Construcción de los 5 tramos de trayectoria respetando las interpolaciones exportadas
        Path path1 = Paths.line(start, point1).linear(start, point1);
        Path path2 = Paths.line(point1, point2).constant(point2);
        Path path3 = Paths.line(point2, point3).reverseTangent();
        Path path4 = Paths.line(point3, point4).reverseTangent();
        Path path5 = Paths.line(point4, point5).reverseTangent();

        // Encadenamiento de todas las rutas
        autoPath = Paths.path(path1, path2, path3, path4, path5);

        if (follower != null) {
            follower.setPose(start);
            follower.update();
        }
    }

    @Override
    public void init_loop() {
        telemetry.addData("Alliance", "RED - Position 1");
        telemetry.addData("Status", "Inicializado - Listo para ejecutar autónomo");
        telemetry.addData("Start Pose", poseText(start));
        telemetry.update();
    }

    @Override
    public void start() {
        if (follower != null) {
            follower.setPose(start);
            follower.update();
            follower.follow(autoPath);
        }
        state = State.DRIVING;
    }

    @Override
    public void loop() {
        if (follower != null) {
            follower.update();
            PoseStorage.pose = follower.pose(); // Guarda la pose final para TeleOp

            if (state == State.DRIVING && !follower.isBusy()) {
                state = State.PARKED;
            }

            telemetry.addData("State", state);
            telemetry.addData("Current Pose", poseText(follower.pose()));
            telemetry.addData("Path Completion", "%.0f%%", follower.completion() * 100);
        } else {
            telemetry.addData("Error", "Follower es null. Revisa pedro/Constants.java");
        }
        telemetry.update();
    }

    private String poseText(Pose p) {
        return String.format(Locale.US, "x %.1f  y %.1f  heading %.0f deg", p.x(), p.y(), Math.toDegrees(p.heading()));
    }
}
