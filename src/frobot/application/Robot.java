package frobot.application;

import frobot.types.ConnectionStatus;
import frobot.types.GeoPoint;
import frobot.types.HealthStatus;
import frobot.types.Result;
import frobot.types.RobotMode;
import frobot.types.Telemetry;
import frobot.types.TaskStatus;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

/** C02 bounded implementation; unrelated operations remain skeletal. */
public class Robot {
    // Modeled attributes (A03).
    private String robotId;
    private String name;
    private Optional<Task> currentTask;
    private HealthStatus healthStatus;
    private GeoPoint location;
    private RobotMode mode;
    private boolean manualOverride;
    private ConnectionStatus connectionStatus;
    private Optional<Instant> lastSeen;
    private List<Task> taskQueue;

    // Derived attributes are retained as declarations; derivation is not implemented.

    // Implementation-only report ordering and dispatch inhibition; not additional A03 attributes.
    private final java.time.Clock clock;
    private long reportRevision = -1;
    private boolean safetyBlocked;
    private boolean reconciled;
    public Robot(String id, String name, java.time.Clock clock) {
        robotId=java.util.Objects.requireNonNull(id); this.name=java.util.Objects.requireNonNull(name); this.clock=java.util.Objects.requireNonNull(clock);
        currentTask=Optional.empty(); taskQueue=new java.util.ArrayList<>(); healthStatus=new HealthStatus("UNKNOWN");
        location=new GeoPoint(0,0); mode=RobotMode.FAULT; connectionStatus=ConnectionStatus.OFFLINE; lastSeen=Optional.empty();
    }
    public Robot(Robot other) {
        robotId=other.robotId; name=other.name; clock=other.clock; currentTask=other.currentTask.map(Task::new);
        healthStatus=other.healthStatus; location=other.location; mode=other.mode; manualOverride=other.manualOverride;
        connectionStatus=other.connectionStatus; lastSeen=other.lastSeen; taskQueue=new java.util.ArrayList<>();
        other.taskQueue.forEach(t -> taskQueue.add(new Task(t))); reportRevision=other.reportRevision;
        safetyBlocked=other.safetyBlocked; reconciled=other.reconciled;
    }
    public String id() { return robotId; }
    public RobotMode mode() { return mode; }
    public Optional<Task> currentTask() { return currentTask.map(Task::new); }
    public List<String> queueIds() { return taskQueue.stream().map(Task::id).toList(); }
    public boolean acceptsReport(Telemetry data) {
        return data != null && data.authoritative() && robotId.equals(data.robotId()) && data.revision() > reportRevision
            && !data.time().isAfter(clock.instant()) && lastSeen.map(t -> !data.time().isBefore(t)).orElse(true);
    }
    /** Refresh reserved task snapshot after a committed status change. */
    public void refreshReservation(Task task) {
        if (currentTask.filter(t -> t.id().equals(task.id())).isEmpty()) throw new IllegalStateException("Reservation mismatch");
        currentTask=Optional.of(new Task(task));
    }

    // Modeled operations (A03).
    public void updateTelemetry(Telemetry data) {
        if (!acceptsReport(data)) return;
        healthStatus=data.health(); location=data.location(); mode=data.mode(); connectionStatus=data.connection();
        lastSeen=Optional.of(data.time()); reportRevision=data.revision(); manualOverride=data.manualBlocked(); safetyBlocked=data.safetyBlocked();
        reconciled=true;
    }

    public boolean isAvailable() {
        return connectionStatus == ConnectionStatus.ONLINE && mode == RobotMode.IDLE && healthStatus.permitsDispatch()
            && !manualOverride && !safetyBlocked && reconciled && currentTask.isEmpty()
            && lastSeen.filter(t -> !t.isAfter(clock.instant()) && !t.isBefore(clock.instant().minusSeconds(30))).isPresent();
    }

    public Result enqueue(Task task) {
        if (task == null || !robotId.equals(task.robotId()) || task.status() != TaskStatus.QUEUED ||
            currentTask.filter(t -> t.id().equals(task.id())).isPresent() || taskQueue.stream().anyMatch(t -> t.id().equals(task.id())))
            return Result.reject("Invalid or duplicate waiting task");
        taskQueue.add(new Task(task)); return Result.ok("Appended to FIFO");
    }

    public Optional<Task> peekNextTask() {
        return taskQueue.stream().findFirst().map(Task::new);
    }

    public Result removeQueuedTask(String taskId) {
        return taskQueue.removeIf(t -> t.id().equals(taskId)) ? Result.ok("Removed waiting task") : Result.reject("Task not queued");
    }

    public Result setCurrentTask(Task task) {
        if (task == null || !robotId.equals(task.robotId()) || !isAvailable() || (task.status() != TaskStatus.CREATED && task.status() != TaskStatus.QUEUED))
            return Result.reject("Cannot reserve robot");
        currentTask=Optional.of(new Task(task)); return Result.ok("Reserved");
    }

    public void clearCurrentTask(String taskId) {
        if (currentTask.filter(t -> t.id().equals(taskId)).isPresent()) currentTask=Optional.empty();
    }

}
