package frobot.types;

/** A03 categorical values; no transition or permission logic. */
public enum RobotMode {
    IDLE,
    EXECUTING,
    MANUAL,
    SAFE_STOPPED,
    FAULT
}
