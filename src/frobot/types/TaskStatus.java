package frobot.types;

/** A03 categorical values; no transition or permission logic. */
public enum TaskStatus {
    CREATED,
    QUEUED,
    DISPATCHED,
    RUNNING,
    INTERRUPTED,
    COMPLETED,
    FAILED,
    CANCELED
}
