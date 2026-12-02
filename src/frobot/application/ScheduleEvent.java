package frobot.application;

import frobot.types.DispatchMode;
import frobot.types.Parameters;
import frobot.types.Recurrence;
import frobot.types.Role;
import frobot.types.TaskBounds;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

/** C01 skeleton of A03 ScheduleEvent (Scheduling).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class ScheduleEvent {
    // Modeled attributes (A03).
    private String eventId;
    private String taskTemplateId;
    private int templateVersion;
    private String originatorId;
    private Parameters parameters;
    private Instant startTime;
    private Optional<Duration> duration;
    private Recurrence recurrence;
    private DispatchMode dispatchMode;
    private Role overrideRole;
    private TaskBounds bounds;
    private boolean enabled;
    private Optional<Instant> nextOccurrence;

    // Modeled operations (A03).
    public boolean isDue(Instant now) {
        throw new UnsupportedOperationException("ScheduleEvent.isDue is not implemented");
    }

    public Optional<Instant> calculateNextOccurrence(Instant after) {
        throw new UnsupportedOperationException("ScheduleEvent.calculateNextOccurrence is not implemented");
    }

    public void advanceOccurrence(Instant processed) {
        throw new UnsupportedOperationException("ScheduleEvent.advanceOccurrence is not implemented");
    }

    public void setEnabled(boolean enabled) {
        throw new UnsupportedOperationException("ScheduleEvent.setEnabled is not implemented");
    }

}
