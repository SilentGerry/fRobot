package frobot.application;

import frobot.types.Action;
import frobot.types.DispatchMode;
import frobot.types.Parameters;
import frobot.types.Result;
import frobot.types.Role;
import frobot.types.TaskBounds;
import frobot.types.TaskStatus;
import java.time.Instant;
import java.util.Optional;

/** C02 bounded implementation; unrelated operations remain skeletal. */
public class Task {
    // Modeled attributes (A03).
    private String taskId;
    private int templateVersion;
    private Parameters parameters;
    private String instructionRef;
    private String originatorId;
    private String robotId;
    private TaskStatus status;
    private DispatchMode dispatchMode;
    private Role overrideRole;
    private TaskBounds bounds;
    private Instant createdAt;
    private Optional<Instant> startTime;
    private Optional<Instant> endTime;
    private Optional<String> sourceEventId;
    private Optional<Instant> occurrenceTime;
    private boolean isScheduled;

    // Supplemental relationship fields (not counted as A03 attributes).
    // Versioned template association identity; supplements modeled templateVersion; no mutable template reference.
    private String taskTemplateId;

    // Derived attributes are retained as declarations; derivation is not implemented.

    private Optional<String> failureReason = Optional.empty(); // implementation-only history
    public Task(String id, TaskTemplate template, Parameters parameters, String originator, String robot,
                DispatchMode mode, Role override, TaskBounds bounds, Instant time) {
        taskId = java.util.Objects.requireNonNull(id); taskTemplateId = template.id(); templateVersion = template.version();
        this.parameters = java.util.Objects.requireNonNull(parameters); instructionRef = template.getInstructionRef();
        originatorId = java.util.Objects.requireNonNull(originator); robotId = java.util.Objects.requireNonNull(robot);
        status = TaskStatus.CREATED; dispatchMode = java.util.Objects.requireNonNull(mode); overrideRole = java.util.Objects.requireNonNull(override);
        this.bounds = java.util.Objects.requireNonNull(bounds); createdAt = java.util.Objects.requireNonNull(time);
        startTime = Optional.empty(); endTime = Optional.empty(); sourceEventId = Optional.empty(); occurrenceTime = Optional.empty(); isScheduled = false;
    }
    /** Detached persistence snapshot; immutable value members can be shared. */
    public Task(Task other) {
        taskId=other.taskId; templateVersion=other.templateVersion; parameters=other.parameters; instructionRef=other.instructionRef;
        originatorId=other.originatorId; robotId=other.robotId; status=other.status; dispatchMode=other.dispatchMode;
        overrideRole=other.overrideRole; bounds=other.bounds; createdAt=other.createdAt; startTime=other.startTime;
        endTime=other.endTime; sourceEventId=other.sourceEventId; occurrenceTime=other.occurrenceTime; isScheduled=other.isScheduled;
        taskTemplateId=other.taskTemplateId; failureReason=other.failureReason;
    }
    public String id() { return taskId; }
    public String robotId() { return robotId; }
    public String originatorId() { return originatorId; }
    public String templateId() { return taskTemplateId; }
    public int templateVersion() { return templateVersion; }
    public TaskStatus status() { return status; }
    public DispatchMode dispatchMode() { return dispatchMode; }
    public Parameters parameters() { return parameters; }
    public TaskBounds bounds() { return bounds; }
    public Role overrideRole() { return overrideRole; }
    public String instructionRef() { return instructionRef; }
    public Instant createdAt() { return createdAt; }
    public Optional<Instant> startTime() { return startTime; }
    public Optional<Instant> endTime() { return endTime; }
    public Optional<String> failureReason() { return failureReason; }
    void recordFailure(String reason) { if (status!=TaskStatus.FAILED) throw new IllegalStateException("Not failed"); failureReason=Optional.of(reason); }
    public String packageId() { return "C02-" + taskId; }

    // Modeled operations (A03).
    public Result validate() {
        if (taskId.isBlank() || robotId.isBlank() || originatorId.isBlank() || taskTemplateId.isBlank() || templateVersion < 1 || instructionRef.isBlank())
            return Result.reject("Invalid task provenance");
        return bounds.contains(parameters) ? Result.ok("Task valid") : Result.reject("Destination or action outside bounds");
    }

    public boolean canPerform(Action action) {
        throw new UnsupportedOperationException("Task.canPerform is not implemented");
    }

    public Result setStatus(TaskStatus status) {
        if (status == null) return Result.reject("Missing status");
        if (this.status == status) return Result.ok("Status unchanged");
        boolean allowed = switch (this.status) {
            case CREATED -> status == TaskStatus.QUEUED || status == TaskStatus.DISPATCHED || status == TaskStatus.FAILED;
            case QUEUED -> status == TaskStatus.DISPATCHED || status == TaskStatus.FAILED;
            case DISPATCHED -> status == TaskStatus.RUNNING || status == TaskStatus.FAILED || status == TaskStatus.INTERRUPTED || status == TaskStatus.COMPLETED;
            case RUNNING -> status == TaskStatus.COMPLETED || status == TaskStatus.FAILED || status == TaskStatus.INTERRUPTED;
            default -> false;
        };
        if (!allowed) return Result.reject("Illegal status transition: " + this.status + " -> " + status);
        this.status = status; return Result.ok("Status updated");
    }

    public void markStarted(Instant time) {
        java.util.Objects.requireNonNull(time);
        if (time.isBefore(createdAt) || status != TaskStatus.DISPATCHED) throw new IllegalStateException("Invalid start");
        setStatus(TaskStatus.RUNNING); startTime = Optional.of(time);
    }

    public void markFinished(TaskStatus status, Instant time) {
        java.util.Objects.requireNonNull(time);
        if (status != TaskStatus.COMPLETED && status != TaskStatus.FAILED && status != TaskStatus.INTERRUPTED)
            throw new IllegalArgumentException("Not a C02 finish status");
        if (time.isBefore(startTime.orElse(createdAt)) || this.status == status || !setStatus(status).successful()) throw new IllegalStateException("Invalid finish");
        endTime = Optional.of(time);
    }

}
