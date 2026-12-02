package frobot.types;
import java.util.Objects;
/** Only HEALTHY permits C02 dispatch; unknown codes fail closed. */
public record HealthStatus(String code) {
    public static final HealthStatus HEALTHY = new HealthStatus("HEALTHY");
    public HealthStatus { Objects.requireNonNull(code); }
    public boolean permitsDispatch() { return equals(HEALTHY); }
}
