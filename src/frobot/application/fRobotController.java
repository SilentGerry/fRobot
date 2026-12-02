package frobot.application;

import frobot.types.Action;
import frobot.types.Credential;
import frobot.types.DispatchMode;
import frobot.types.HealthStatus;
import frobot.types.Media;
import frobot.types.Parameters;
import frobot.types.Result;
import frobot.types.Role;
import frobot.types.SessionToken;
import frobot.types.Settings;
import frobot.types.TaskBounds;

/** C01 skeleton of A03 fRobotController (Application Control).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class fRobotController {
    // Modeled attributes (A03).
    private HealthStatus systemHealth;

    // Modeled operations (A03).
    public Result authenticate(Credential credentials) {
        throw new UnsupportedOperationException("fRobotController.authenticate is not implemented");
    }

    public Result submitCommand(SessionToken session, String robotId, String text, DispatchMode mode) {
        throw new UnsupportedOperationException("fRobotController.submitCommand is not implemented");
    }

    public Result submitVoice(SessionToken session, String robotId, Media audio, DispatchMode mode) {
        throw new UnsupportedOperationException("fRobotController.submitVoice is not implemented");
    }

    public Result createTask(SessionToken session, String robotId, String templateId, Parameters values, DispatchMode mode, TaskBounds bounds, Role overrideRole) {
        throw new UnsupportedOperationException("fRobotController.createTask is not implemented");
    }

    public Result requestManualControl(SessionToken session, String robotId) {
        throw new UnsupportedOperationException("fRobotController.requestManualControl is not implemented");
    }

    public Result sendManualAction(SessionToken session, String robotId, Action action) {
        throw new UnsupportedOperationException("fRobotController.sendManualAction is not implemented");
    }

    public Result releaseManualControl(SessionToken session, String robotId) {
        throw new UnsupportedOperationException("fRobotController.releaseManualControl is not implemented");
    }

    public Result activateBinding(SessionToken session, String robotId, String bindingId) {
        throw new UnsupportedOperationException("fRobotController.activateBinding is not implemented");
    }

    public Result getRobotStatus(SessionToken session, String robotId) {
        throw new UnsupportedOperationException("fRobotController.getRobotStatus is not implemented");
    }

    public Result listRobots(SessionToken session) {
        throw new UnsupportedOperationException("fRobotController.listRobots is not implemented");
    }

    public Result updateSettings(SessionToken session, Settings settings) {
        throw new UnsupportedOperationException("fRobotController.updateSettings is not implemented");
    }

    public Result getSettings(SessionToken session) {
        throw new UnsupportedOperationException("fRobotController.getSettings is not implemented");
    }

    public Result saveScheduleEvent(SessionToken session, String scheduleId, ScheduleEvent event) {
        throw new UnsupportedOperationException("fRobotController.saveScheduleEvent is not implemented");
    }

    public Result saveBinding(SessionToken session, ControlBinding binding) {
        throw new UnsupportedOperationException("fRobotController.saveBinding is not implemented");
    }

    public Result getAlerts(SessionToken session) {
        throw new UnsupportedOperationException("fRobotController.getAlerts is not implemented");
    }

    public Result requestCamera(SessionToken session, String robotId) {
        throw new UnsupportedOperationException("fRobotController.requestCamera is not implemented");
    }

    public Result downloadTask(SessionToken session, String taskId) {
        throw new UnsupportedOperationException("fRobotController.downloadTask is not implemented");
    }

}
