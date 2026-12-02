package frobot.types;
import java.util.Objects;
import java.util.Optional;
/** Explicit C02 outcome; never infer robot start from transport success. */
public final class Result {
    public enum Code { SUCCESS, REJECTED, NOT_DISPATCHED, START_CONFIRMED, NON_START_CONFIRMED, PENDING, FAILED }
    public record TaskRef(String taskId, TaskStatus status) {}
    private final Code code;
    private final String reason;
    private final Object payload;
    private final TaskRef task;
    private Result(Code code, String reason, Object payload, TaskRef task) {
        this.code = Objects.requireNonNull(code); this.reason = Objects.requireNonNull(reason); this.payload = payload; this.task = task;
    }
    public static Result of(Code code, String reason) { return new Result(code, reason, null, null); }
    public static Result ok(String reason) { return of(Code.SUCCESS, reason); }
    public static Result reject(String reason) { return of(Code.REJECTED, reason); }
    public static Result packaged(TaskPackage value) { return new Result(Code.SUCCESS,"Package built",Objects.requireNonNull(value),null); }
    public static Result receipt(Code code, Telemetry value) {
        if (code != Code.START_CONFIRMED && code != Code.NON_START_CONFIRMED) throw new IllegalArgumentException("Not a receipt code");
        return new Result(code,"Simulated correlated receipt",Objects.requireNonNull(value),null);
    }
    public Result withTask(String id, TaskStatus status) { return new Result(code,reason,payload,new TaskRef(id,status)); }
    public Code code() { return code; }
    public String reason() { return reason; }
    public boolean successful() { return code == Code.SUCCESS; }
    public Optional<TaskRef> task() { return Optional.ofNullable(task); }
    public <T> Optional<T> payload(Class<T> type) { return type.isInstance(payload) ? Optional.of(type.cast(payload)) : Optional.empty(); }
    @Override public String toString() { return code + " | " + reason + (task == null ? "" : " | " + task.taskId() + " " + task.status()); }
}
