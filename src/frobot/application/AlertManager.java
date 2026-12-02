package frobot.application;

import frobot.types.EmergencyEvent;
import frobot.types.Result;
import java.util.List;
import java.util.Set;

/** C01 skeleton of A03 AlertManager (Alert Management).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class AlertManager {
    // Modeled attributes (A03).
    private List<Alert> pendingAlerts;

    // Modeled operations (A03).
    public Result handleEmergency(EmergencyEvent event) {
        throw new UnsupportedOperationException("AlertManager.handleEmergency is not implemented");
    }

    public Set<String> resolveRecipients(String robotId) {
        throw new UnsupportedOperationException("AlertManager.resolveRecipients is not implemented");
    }

    public Result publish(Alert alert) {
        throw new UnsupportedOperationException("AlertManager.publish is not implemented");
    }

    public List<Alert> getAlerts(User user) {
        throw new UnsupportedOperationException("AlertManager.getAlerts is not implemented");
    }

    public Result acknowledge(User user, String alertId) {
        throw new UnsupportedOperationException("AlertManager.acknowledge is not implemented");
    }

}
