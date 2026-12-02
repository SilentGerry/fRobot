package frobot.application;

import frobot.types.Result;
import java.time.Instant;
import java.util.Optional;
import java.util.Set;

/** C01 skeleton of A03 Alert (Alert Management).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class Alert {
    // Modeled attributes (A03).
    private String alertId;
    private String eventId;
    private String robotId;
    private Optional<String> taskId;
    private Instant createdAt;
    private String message;
    private Set<String> recipientIds;
    private Set<String> acknowledgedBy;

    // Modeled operations (A03).
    public Result acknowledge(String userId) {
        throw new UnsupportedOperationException("Alert.acknowledge is not implemented");
    }

    public boolean isForRecipient(String userId) {
        throw new UnsupportedOperationException("Alert.isForRecipient is not implemented");
    }

}
