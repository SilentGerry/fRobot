package frobot.types;
import java.time.Instant;
import java.util.Objects;
import java.util.Set;
/** C02 rectangular, non-antimeridian region and half-open time window. */
public record TaskBounds(Set<String> actions, double south, double north, double west, double east, Instant from, Instant until) {
    public TaskBounds {
        actions = Set.copyOf(actions); Objects.requireNonNull(from); Objects.requireNonNull(until);
        if (actions.isEmpty() || !Double.isFinite(south) || !Double.isFinite(north) || !Double.isFinite(west) || !Double.isFinite(east)
            || south < -90 || north > 90 || south > north || west < -180 || east > 180 || west > east || !from.isBefore(until)) throw new IllegalArgumentException("Invalid bounds");
    }
    public boolean contains(Parameters p) {
        if (!ParameterSchema.navigation().validate(p).successful()) return false;
        double lat = p.values().get("latitude").decimal(), lon = p.values().get("longitude").decimal();
        return actions.contains("Navigation") && lat >= south && lat <= north && lon >= west && lon <= east;
    }
    public boolean validAt(Instant now) { return !now.isBefore(from) && now.isBefore(until); }
    public boolean within(TaskBounds limit) {
        return limit.actions.containsAll(actions) && south >= limit.south && north <= limit.north && west >= limit.west && east <= limit.east
            && !from.isBefore(limit.from) && !until.isAfter(limit.until);
    }
}
