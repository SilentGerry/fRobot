package frobot.application;

import frobot.types.Role;
import frobot.types.Settings;
import java.util.List;

/** C01 skeleton of A03 User (User & Access Management).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class User {
    // Modeled attributes (A03).
    private String userId;
    private String name;
    private Role role;
    private String credentialHash;
    private Settings settings;
    private String language;

    // Supplemental relationship fields (not counted as A03 attributes).
    // Owned bindings; A03 §5 User — ControlBinding.
    private List<ControlBinding> controlBindings;

    /** Fixture initialization only; authentication and settings remain skeletal. */
    protected User(String id, String name, Role role) {
        this.userId=java.util.Objects.requireNonNull(id); this.name=java.util.Objects.requireNonNull(name);
        this.role=java.util.Objects.requireNonNull(role); this.controlBindings=List.of();
    }
    public User() {} // retain C01 construction compatibility
    public String id() { return userId; }

    // Modeled operations (A03).
    public Settings getSettings() {
        throw new UnsupportedOperationException("User.getSettings is not implemented");
    }

    public void updateSettings(Settings settings) {
        throw new UnsupportedOperationException("User.updateSettings is not implemented");
    }

    public void setLanguage(String language) {
        throw new UnsupportedOperationException("User.setLanguage is not implemented");
    }

    public Role getRole() {
        throw new UnsupportedOperationException("User.getRole is not implemented");
    }

}
