package frobot.types;
import java.time.Instant;
import java.util.Objects;
/** Trusted only within the simulation. A task report must match the reserved package. */
public record Telemetry(String robotId, String taskId, String packageId, TaskStatus taskStatus,
                        RobotMode mode, HealthStatus health, GeoPoint location, ConnectionStatus connection,
                        Instant time, long revision, boolean authoritative, boolean executionObserved, boolean safelyTerminated,
                        boolean nonStartFenced, boolean manualBlocked, boolean safetyBlocked) {
    public Telemetry {
        Objects.requireNonNull(robotId); Objects.requireNonNull(mode); Objects.requireNonNull(health);
        Objects.requireNonNull(location); Objects.requireNonNull(connection); Objects.requireNonNull(time);
        if (revision < 0) throw new IllegalArgumentException("Negative report revision");
    }
}
