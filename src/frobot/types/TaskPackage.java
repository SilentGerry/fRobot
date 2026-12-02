package frobot.types;
import java.util.Objects;
/** In-memory immutable delivery snapshot, not a wire format or authentication token. */
public record TaskPackage(String packageId, String taskId, String robotId, String templateId, int templateVersion,
                          String instructionRef, Parameters parameters, TaskBounds bounds, Role overrideRole) {
    public TaskPackage {
        Objects.requireNonNull(packageId); Objects.requireNonNull(taskId); Objects.requireNonNull(robotId); Objects.requireNonNull(templateId);
        Objects.requireNonNull(instructionRef); Objects.requireNonNull(parameters); Objects.requireNonNull(bounds); Objects.requireNonNull(overrideRole);
    }
}
