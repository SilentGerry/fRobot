package frobot.application;

import frobot.types.ParameterSchema;
import frobot.types.Parameters;
import frobot.types.Result;
import frobot.types.TaskBounds;

/** C02 bounded implementation; unrelated operations remain skeletal. */
public class TaskTemplate {
    // Modeled attributes (A03).
    private String taskTemplateId;
    private String taskType;
    private String createdBy;
    private String description;
    private int version;
    private ParameterSchema requiredParameters;
    private String instructionRef;
    private TaskBounds defaultBounds;

    public TaskTemplate(String id, String type, String creator, String description, int version,
                        ParameterSchema schema, String instruction, TaskBounds bounds) {
        this.taskTemplateId = java.util.Objects.requireNonNull(id); this.taskType = java.util.Objects.requireNonNull(type);
        this.createdBy = java.util.Objects.requireNonNull(creator); this.description = java.util.Objects.requireNonNull(description);
        if (version < 1 || id.isBlank() || instruction.isBlank()) throw new IllegalArgumentException("Invalid template provenance");
        this.version = version; this.requiredParameters = java.util.Objects.requireNonNull(schema);
        this.instructionRef = instruction; this.defaultBounds = java.util.Objects.requireNonNull(bounds);
    }
    public String id() { return taskTemplateId; }
    public int version() { return version; }
    public String type() { return taskType; }
    public TaskBounds defaultBounds() { return defaultBounds; }

    // Modeled operations (A03).
    public Result validateParameters(Parameters values) {
        return requiredParameters.validate(values);
    }

    public void updateDefinition(ParameterSchema schema, String instructionRef, TaskBounds bounds) {
        throw new UnsupportedOperationException("TaskTemplate.updateDefinition is not implemented");
    }

    public String getInstructionRef() {
        return instructionRef;
    }

}
