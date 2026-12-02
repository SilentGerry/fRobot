package frobot.types;

import java.util.Objects;

/** C02 immutable primitive subset; nested collections and serialization are deferred. */
public record Value(Object value) {
    public Value {
        Objects.requireNonNull(value);
        if (!(value instanceof String || value instanceof Boolean || value instanceof Integer || value instanceof Double))
            throw new IllegalArgumentException("Unsupported C02 value type");
    }
    public double decimal() { return (Double) value; }
}
