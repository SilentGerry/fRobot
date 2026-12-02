package frobot.execution;

import frobot.application.Task;
import frobot.types.Action;
import frobot.types.ControlGrant;
import frobot.types.EmergencyEvent;
import frobot.types.InputKind;
import frobot.types.Media;
import frobot.types.Parameters;
import frobot.types.Result;
import frobot.types.RobotMode;
import frobot.types.TaskPackage;
import frobot.types.Telemetry;
import java.util.Optional;

/** C01 skeleton of A03 OnboardController (Onboard Task Execution).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class OnboardController {
    // Modeled attributes (A03).
    private String robotId;
    private Optional<Task> activeTask;
    private RobotMode mode;
    private Optional<ControlGrant> manualGrant;
    private Optional<TaskPackage> localTaskFile;

    // Supplemental relationship fields (not counted as A03 attributes).
    // Locally owned I/O abstraction.
    private RobotIO robotIO;
    // Locally owned guest handler.
    private GuestInteraction guestInteraction;
    // Locally owned independent safety abstraction.
    private SafetyManager safetyManager;

    // Modeled operations (A03).
    public Result receiveTask(TaskPackage taskPackage) {
        throw new UnsupportedOperationException("OnboardController.receiveTask is not implemented");
    }

    public Result installTaskFile(TaskPackage file) {
        throw new UnsupportedOperationException("OnboardController.installTaskFile is not implemented");
    }

    public Result validatePackage(TaskPackage file) {
        throw new UnsupportedOperationException("OnboardController.validatePackage is not implemented");
    }

    public Result startTask(Task task) {
        throw new UnsupportedOperationException("OnboardController.startTask is not implemented");
    }

    public Result executePermittedAction(Action action) {
        throw new UnsupportedOperationException("OnboardController.executePermittedAction is not implemented");
    }

    public Result enterManualMode(ControlGrant grant) {
        throw new UnsupportedOperationException("OnboardController.enterManualMode is not implemented");
    }

    public Result executeManualAction(ControlGrant grant, Action action) {
        throw new UnsupportedOperationException("OnboardController.executeManualAction is not implemented");
    }

    public Result exitManualMode() {
        throw new UnsupportedOperationException("OnboardController.exitManualMode is not implemented");
    }

    public void completeTask(Result result) {
        throw new UnsupportedOperationException("OnboardController.completeTask is not implemented");
    }

    public void interruptTask(String reason) {
        throw new UnsupportedOperationException("OnboardController.interruptTask is not implemented");
    }

    public Telemetry reportStatus() {
        throw new UnsupportedOperationException("OnboardController.reportStatus is not implemented");
    }

    public void publishEmergency(EmergencyEvent event) {
        throw new UnsupportedOperationException("OnboardController.publishEmergency is not implemented");
    }

    public Result requestGuestAI(InputKind kind, Media input, Parameters context) {
        throw new UnsupportedOperationException("OnboardController.requestGuestAI is not implemented");
    }

    public Result openCameraStream(ControlGrant grant) {
        throw new UnsupportedOperationException("OnboardController.openCameraStream is not implemented");
    }

    public Result persistExecutionState() {
        throw new UnsupportedOperationException("OnboardController.persistExecutionState is not implemented");
    }

}
