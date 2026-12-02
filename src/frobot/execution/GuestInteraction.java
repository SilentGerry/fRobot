package frobot.execution;

import frobot.types.InputKind;
import frobot.types.Media;
import frobot.types.Result;

/** C01 skeleton of A03 GuestInteraction (Guest Interaction).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class GuestInteraction {
    // Modeled attributes (A03).
    private String outputLanguage;

    // Modeled operations (A03).
    public Result handleVoice(Media audio) {
        throw new UnsupportedOperationException("GuestInteraction.handleVoice is not implemented");
    }

    public Result handleSignLanguage(Media video) {
        throw new UnsupportedOperationException("GuestInteraction.handleSignLanguage is not implemented");
    }

    public Result processRequest(String text) {
        throw new UnsupportedOperationException("GuestInteraction.processRequest is not implemented");
    }

    public Result respond(String text, InputKind kind) {
        throw new UnsupportedOperationException("GuestInteraction.respond is not implemented");
    }

}
