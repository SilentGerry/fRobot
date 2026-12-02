package frobot.demo;

import frobot.application.*;
import frobot.types.*;
import java.util.*;

/** Explicit fixture permissions; no production authentication or role-rank assumptions. */
public final class SimulatedAccessManager extends AccessManager {
    public static final class FixtureUser extends User {
        private final Role fixtureRole;
        public FixtureUser(String id,String name,Role role) { super(id,name,role); fixtureRole=role; }
        @Override public Role getRole() { return fixtureRole; }
    }
    private final SimulatedDataManager lock;
    private final Map<String,Set<String>> grants=new HashMap<>();
    private final Map<String,Set<Role>> overrideGrants=new HashMap<>();
    public SimulatedAccessManager(SimulatedDataManager lock) { this.lock=lock; }
    public void grant(User user,String robotId,Set<Role> thresholds) {
        synchronized(lock) { grants.computeIfAbsent(user.id(),k->new HashSet<>()).add(robotId); overrideGrants.put(user.id(),Set.copyOf(thresholds)); }
    }
    public void revoke(User user,String robotId) { synchronized(lock) { if (grants.containsKey(user.id())) grants.get(user.id()).remove(robotId); } }
    @Override public boolean authorize(User user,Operation operation,Robot robot) {
        synchronized(lock) { return user!=null && robot!=null && Operation.ASSIGN_TASK.equals(operation) && grants.getOrDefault(user.id(),Set.of()).contains(robot.id()); }
    }
    @Override public boolean canAssignOverrideRole(User user,Role role) {
        synchronized(lock) { return user!=null && overrideGrants.getOrDefault(user.id(),Set.of()).contains(role); }
    }
}
