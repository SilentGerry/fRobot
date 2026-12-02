package frobot.integration;

import frobot.application.Task;
import frobot.application.TaskTemplate;
import frobot.types.Result;

/** C01 skeleton of A03 TaskTransfer (Program & Task Transfer).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class TaskTransfer {
    // Modeled attributes (A03).
    private String toolsEndpoint;
    private String supportedFormat;

    // Modeled operations (A03).
    public Result resolveInstructionReference(TaskTemplate template) {
        throw new UnsupportedOperationException("TaskTransfer.resolveInstructionReference is not implemented");
    }

    public Result buildPackage(Task task) {
        throw new UnsupportedOperationException("TaskTransfer.buildPackage is not implemented");
    }

    public Result exportTaskFile(Task task) {
        throw new UnsupportedOperationException("TaskTransfer.exportTaskFile is not implemented");
    }

}
