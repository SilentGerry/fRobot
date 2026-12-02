package frobot.application;

import frobot.types.Result;
import java.time.Instant;
import java.util.List;

/** C01 skeleton of A03 Schedule (Scheduling).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class Schedule {
    // Modeled attributes (A03).
    private String scheduleId;
    private String robotId;
    private List<ScheduleEvent> scheduledEvents;

    // Modeled operations (A03).
    public Result addEvent(ScheduleEvent event) {
        throw new UnsupportedOperationException("Schedule.addEvent is not implemented");
    }

    public Result removeEvent(String eventId) {
        throw new UnsupportedOperationException("Schedule.removeEvent is not implemented");
    }

    public List<ScheduleEvent> getDueEvents(Instant now) {
        throw new UnsupportedOperationException("Schedule.getDueEvents is not implemented");
    }

}
