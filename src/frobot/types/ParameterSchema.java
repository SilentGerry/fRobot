package frobot.types;
import java.util.Map;
import java.util.Objects;
/** C02 parameter descriptors; all declared parameters are required in this slice. */
public record ParameterSchema(Map<String, Rule> rules) {
    public record Rule(Class<?> type, double min, double max) {
        public Rule { Objects.requireNonNull(type); if (min > max || !Double.isFinite(min) || !Double.isFinite(max)) throw new IllegalArgumentException("Invalid range"); }
        boolean accepts(Value value) {
            if (value == null || !type.isInstance(value.value())) return false;
            if (value.value() instanceof Number number) {
                double d = number.doubleValue(); return Double.isFinite(d) && d >= min && d <= max;
            }
            return true;
        }
    }
    public ParameterSchema { rules = Map.copyOf(rules); }
    public Result validate(Parameters values) {
        if (values == null || !values.values().keySet().equals(rules.keySet())) return Result.reject("Missing or unexpected parameters");
        for (var entry : rules.entrySet()) if (!entry.getValue().accepts(values.values().get(entry.getKey()))) return Result.reject("Invalid parameter: " + entry.getKey());
        return Result.ok("Parameters valid");
    }
    public static ParameterSchema navigation() {
        return new ParameterSchema(Map.of("latitude", new Rule(Double.class,-90,90), "longitude", new Rule(Double.class,-180,180)));
    }
}
