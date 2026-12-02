package frobot.application;

import java.util.List;
import java.util.Set;

/** C01 skeleton of A03 RobotGroup (Robot & Group Management).
 * No functional behavior or valid initialized runtime state is provided.
 */
public class RobotGroup {
    // Modeled attributes (A03).
    private String groupId;
    private String name;
    private String description;

    // Supplemental relationship fields (not counted as A03 attributes).
    // Group-to-robot association; at most one group per robot, enforced later.
    private Set<Robot> robots;
    // Scoped many-to-many membership; permissions and manager presence deferred.
    private Set<User> members;

    // Modeled operations (A03).
    public void addRobot(Robot robot) {
        throw new UnsupportedOperationException("RobotGroup.addRobot is not implemented");
    }

    public void removeRobot(Robot robot) {
        throw new UnsupportedOperationException("RobotGroup.removeRobot is not implemented");
    }

    public void addMember(User user) {
        throw new UnsupportedOperationException("RobotGroup.addMember is not implemented");
    }

    public void removeMember(User user) {
        throw new UnsupportedOperationException("RobotGroup.removeMember is not implemented");
    }

    public List<User> getManagers() {
        throw new UnsupportedOperationException("RobotGroup.getManagers is not implemented");
    }

    public boolean containsRobot(String robotId) {
        throw new UnsupportedOperationException("RobotGroup.containsRobot is not implemented");
    }

}
