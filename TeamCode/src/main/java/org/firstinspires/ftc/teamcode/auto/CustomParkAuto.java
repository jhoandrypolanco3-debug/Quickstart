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
 * Autónomo de Parqueo personalizado usando las trayectorias exportadas de PedroPathing.
 */
@Autonomous(name = "Custom Start to Park", group = "2. AUTO")
public class CustomParkAuto extends OpMode {

    private final PoseFactory poseFactory = PoseFactory.degrees();

    // Poses exportadas desde Pedro Visualizer
    private final Pose start = poseFactory.of(122.3465, 0, 90);
    private final Pose point1 = poseFactory.of(122.3465, 31.5965, 180);
    private final Pose point2 = poseFactory.of(141.5, 32.4469, -177.4577);

    private Follower follower;
    private Path parkPath;

    private enum State {
        WAITING,
        DRIVING,
        PARKED
    }

    private State state = State.WAITING;

    @Override
    public void init() {
        follower = Constants.create(hardwareMap);

        // Construcción de los tramos de trayectoria
        Path path1 = Paths.line(start, point1).linear(start, point1);
        Path path2 = Paths.line(point1, point2).reverseTangent();

        // Encadenamiento de rutas
        parkPath = Paths.path(path1, path2);

        if (follower != null) {
            follower.setPose(start);
            follower.update();
        }
    }

    @Override
    public void init_loop() {
        telemetry.addData("Status", "Inicializado - Listo para ejecutar autónomo");
        telemetry.addData("Start Pose", poseText(start));
        telemetry.update();
    }

    @Override
    public void start() {
        if (follower != null) {
            follower.setPose(start);
            follower.update();
            follower.follow(parkPath);
        }
        state = State.DRIVING;
    }

    @Override
    public void loop() {
        if (follower != null) {
            follower.update();
            PoseStorage.pose = follower.pose();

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
