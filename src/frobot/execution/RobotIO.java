package frobot.execution;

import frobot.types.Action;
import frobot.types.GeoPoint;
import frobot.types.HealthStatus;
import frobot.types.Media;
import frobot.types.Parameters;
import frobot.types.Result;
import java.util.List;

/** C01 skeleton of A03 RobotIO (Hardware Interface).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class RobotIO {
    // Modeled attributes (A03).
    private Media cameraFeed;
    private Media audioFeed;
    private Media audioInput;
    private Media audioOutput;
    private List<Sensor> sensors;

    // Supplemental relationship fields (not counted as A03 attributes).
    // Locally owned claw interface.
    private RobotClaw robotClaw;

    // Modeled operations (A03).
    public Media captureCamera() {
        throw new UnsupportedOperationException("RobotIO.captureCamera is not implemented");
    }

    public Media captureAudio() {
        throw new UnsupportedOperationException("RobotIO.captureAudio is not implemented");
    }

    public List<Parameters> readSensors() {
        throw new UnsupportedOperationException("RobotIO.readSensors is not implemented");
    }

    public GeoPoint getLocation() {
        throw new UnsupportedOperationException("RobotIO.getLocation is not implemented");
    }

    public HealthStatus getHealth() {
        throw new UnsupportedOperationException("RobotIO.getHealth is not implemented");
    }

    public Result move(Action action) {
        throw new UnsupportedOperationException("RobotIO.move is not implemented");
    }

    public Result operateClaw(Action action) {
        throw new UnsupportedOperationException("RobotIO.operateClaw is not implemented");
    }

    public Result playAudio(Media audio) {
        throw new UnsupportedOperationException("RobotIO.playAudio is not implemented");
    }

    public Result displayText(String text) {
        throw new UnsupportedOperationException("RobotIO.displayText is not implemented");
    }

    public Result displaySignLanguage(Media media) {
        throw new UnsupportedOperationException("RobotIO.displaySignLanguage is not implemented");
    }

    public Result safeStop() {
        throw new UnsupportedOperationException("RobotIO.safeStop is not implemented");
    }

}
