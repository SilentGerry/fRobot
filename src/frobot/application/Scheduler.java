package frobot.application;

import frobot.types.Result;
import java.time.Duration;
import java.time.Instant;

/** C01 skeleton of A03 Scheduler (Scheduling).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class Scheduler {
    // Modeled attributes (A03).
    private Duration checkInterval;

    // Modeled operations (A03).
    public Result saveEvent(User user, Schedule schedule, ScheduleEvent event) {
        throw new UnsupportedOperationException("Scheduler.saveEvent is not implemented");
    }

    public Result removeEvent(User user, String scheduleId, String eventId) {
        throw new UnsupportedOperationException("Scheduler.removeEvent is not implemented");
    }

    public void processDueEvents(Instant now) {
        throw new UnsupportedOperationException("Scheduler.processDueEvents is not implemented");
    }

    public Result triggerEvent(ScheduleEvent event, Instant occurrence) {
        throw new UnsupportedOperationException("Scheduler.triggerEvent is not implemented");
    }

}
