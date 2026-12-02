package frobot.types;
import java.util.Objects;
/** C02 named permission; other permission policy deferred. */
public record Operation(String name) {
    public static final Operation ASSIGN_TASK = new Operation("ASSIGN_TASK");
    public Operation { Objects.requireNonNull(name); if (name.isBlank()) throw new IllegalArgumentException("Empty permission"); }
}
