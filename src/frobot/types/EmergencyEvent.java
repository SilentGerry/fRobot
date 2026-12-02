package frobot.types;

import java.time.Instant;
import java.util.Optional;

/** Provisional C01 value representation. Known event shape; no validation, persistence or delivery. */
public record EmergencyEvent(String eventId, String robotId, Instant time, Optional<String> taskId, String reason) {}
