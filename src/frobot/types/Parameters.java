package frobot.types;
import java.util.Map;
/** Immutable snapshot of C02 primitive parameter values. */
public record Parameters(Map<String, Value> values) {
    public Parameters { values = Map.copyOf(values); }
}
