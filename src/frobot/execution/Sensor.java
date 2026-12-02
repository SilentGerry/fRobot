package frobot.execution;

import frobot.types.HealthStatus;
import frobot.types.Parameters;

/** C01 skeleton of A03 Sensor (Hardware Interface).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class Sensor {
    // Modeled attributes (A03).
    private String sensorId;
    private String type;
    private HealthStatus health;
    private Parameters feed;

    // Modeled operations (A03).
    public Parameters read() {
        throw new UnsupportedOperationException("Sensor.read is not implemented");
    }

    public HealthStatus getHealth() {
        throw new UnsupportedOperationException("Sensor.getHealth is not implemented");
    }

    public String getType() {
        throw new UnsupportedOperationException("Sensor.getType is not implemented");
    }

}
