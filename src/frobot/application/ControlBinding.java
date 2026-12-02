package frobot.application;

import frobot.types.Action;
import frobot.types.BindingKind;
import frobot.types.DispatchMode;
import frobot.types.Parameters;
import java.util.Optional;

/** C01 skeleton of A03 ControlBinding (User & Access Management).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class ControlBinding {
    // Modeled attributes (A03).
    private String bindingId;
    private String label;
    private BindingKind kind;
    private Optional<Action> action;
    private Optional<String> templateId;
    private Parameters presetValues;
    private DispatchMode dispatchMode;

    // Modeled operations (A03).
    public void configureAction(Action action) {
        throw new UnsupportedOperationException("ControlBinding.configureAction is not implemented");
    }

    public void configureShortcut(String templateId, Parameters values, DispatchMode mode) {
        throw new UnsupportedOperationException("ControlBinding.configureShortcut is not implemented");
    }

    public boolean isValid() {
        throw new UnsupportedOperationException("ControlBinding.isValid is not implemented");
    }

}
