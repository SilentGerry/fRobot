package frobot.application;

import frobot.types.Action;
import frobot.types.Result;
import frobot.types.Telemetry;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** C01 skeleton of A03 RobotManager (Robot & Group Management).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class RobotManager {
    // Modeled attributes (A03).
    private Map<String, Robot> registeredRobots;

    // Modeled operations (A03).
    public Result registerRobot(User user, Robot robot) {
        throw new UnsupportedOperationException("RobotManager.registerRobot is not implemented");
    }

    public Optional<Robot> getRobot(String robotId) {
        throw new UnsupportedOperationException("RobotManager.getRobot is not implemented");
    }

    public List<Robot> listAccessibleRobots(User user) {
        throw new UnsupportedOperationException("RobotManager.listAccessibleRobots is not implemented");
    }

    public Result createGroup(User user, RobotGroup group) {
        throw new UnsupportedOperationException("RobotManager.createGroup is not implemented");
    }

    public Result reassignRobot(User user, Robot robot, RobotGroup group) {
        throw new UnsupportedOperationException("RobotManager.reassignRobot is not implemented");
    }

    public void updateTelemetry(Telemetry data) {
        throw new UnsupportedOperationException("RobotManager.updateTelemetry is not implemented");
    }

    public Result requestManualControl(User user, Robot robot) {
        throw new UnsupportedOperationException("RobotManager.requestManualControl is not implemented");
    }

    public Result sendManualAction(User user, Robot robot, Action action) {
        throw new UnsupportedOperationException("RobotManager.sendManualAction is not implemented");
    }

    public Result releaseManualControl(User user, Robot robot) {
        throw new UnsupportedOperationException("RobotManager.releaseManualControl is not implemented");
    }

    public Result requestCamera(User user, Robot robot) {
        throw new UnsupportedOperationException("RobotManager.requestCamera is not implemented");
    }

}
