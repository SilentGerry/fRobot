package frobot.integration;

import frobot.types.Action;
import frobot.types.ConnectionStatus;
import frobot.types.ControlGrant;
import frobot.types.EmergencyEvent;
import frobot.types.InputKind;
import frobot.types.Media;
import frobot.types.Parameters;
import frobot.types.Result;
import frobot.types.TaskPackage;
import frobot.types.Telemetry;
import java.util.Map;

/** C01 skeleton of A03 RobotConnection (Robot Communication).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class RobotConnection {
    // Modeled attributes (A03).
    private Map<String, ConnectionStatus> connections;

    // Modeled operations (A03).
    public Result sendTask(String robotId, TaskPackage taskPackage) {
        throw new UnsupportedOperationException("RobotConnection.sendTask is not implemented");
    }

    public Result requestManualMode(String robotId, ControlGrant grant) {
        throw new UnsupportedOperationException("RobotConnection.requestManualMode is not implemented");
    }

    public Result sendManualAction(String robotId, ControlGrant grant, Action action) {
        throw new UnsupportedOperationException("RobotConnection.sendManualAction is not implemented");
    }

    public Result releaseManualMode(String robotId) {
        throw new UnsupportedOperationException("RobotConnection.releaseManualMode is not implemented");
    }

    public void receiveTelemetry(Telemetry data) {
        throw new UnsupportedOperationException("RobotConnection.receiveTelemetry is not implemented");
    }

    public void receiveEmergency(EmergencyEvent event) {
        throw new UnsupportedOperationException("RobotConnection.receiveEmergency is not implemented");
    }

    public Result requestVideoStream(String robotId, ControlGrant grant) {
        throw new UnsupportedOperationException("RobotConnection.requestVideoStream is not implemented");
    }

    public Result processGuestInput(String robotId, InputKind kind, Media input, Parameters context) {
        throw new UnsupportedOperationException("RobotConnection.processGuestInput is not implemented");
    }

    public void connectionLost(String robotId) {
        throw new UnsupportedOperationException("RobotConnection.connectionLost is not implemented");
    }

}
