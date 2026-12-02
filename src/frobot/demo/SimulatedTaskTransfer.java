package frobot.demo;
import frobot.application.Task;
import frobot.integration.TaskTransfer;
import frobot.types.*;
/** In-memory snapshot only, not a wire/file format. */
public final class SimulatedTaskTransfer extends TaskTransfer {
    @Override public Result buildPackage(Task task) {
        if (task==null || !task.validate().successful()) return Result.reject("Invalid snapshot");
        return Result.packaged(new TaskPackage(task.packageId(),task.id(),task.robotId(),task.templateId(),task.templateVersion(),
            task.instructionRef(),task.parameters(),task.bounds(),task.overrideRole()));
    }
}
