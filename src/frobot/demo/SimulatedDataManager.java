package frobot.demo;

import frobot.application.*;
import frobot.integration.DataManager;
import frobot.integration.TransactionBoundary;
import frobot.types.*;
import java.util.*;
import java.util.function.Supplier;

/** Process-local copy-on-write store. All writes require its single transaction lock.
 * Detached copies prevent rollback from leaking through mutable object references.
 */
public final class SimulatedDataManager extends DataManager implements TransactionBoundary {
    private record State(Map<String,Task> tasks, Map<String,Robot> robots) {
        State staged() { return new State(new HashMap<>(tasks),new HashMap<>(robots)); }
    }
    private State committed = new State(new HashMap<>(),new HashMap<>());
    private State staged;
    private final Map<String,User> users = new HashMap<>();
    private final Map<String,TaskTemplate> templates = new HashMap<>();
    private boolean failReservation;
    private boolean failOutcome;
    private State read() { return staged==null?committed:staged; }
    private void requireTransaction() { if (staged==null || !Thread.holdsLock(this)) throw new IllegalStateException("Write outside transaction"); }
    public synchronized void seed(User user) { if (staged!=null) throw new IllegalStateException(); users.put(user.id(),user); }
    public synchronized void seed(TaskTemplate template) { if (staged!=null) throw new IllegalStateException(); if (templates.putIfAbsent(template.id()+":"+template.version(),template)!=null) throw new IllegalArgumentException("Template version already exists"); }
    public synchronized void seed(Robot robot) { if (staged!=null) throw new IllegalStateException(); committed.robots.put(robot.id(),new Robot(robot)); }
    public synchronized void failNextReservationCommit() { failReservation=true; }
    public synchronized void failNextOutcomeCommit() { failOutcome=true; }
    @Override public synchronized Result transact(Supplier<Result> work) {
        if (staged!=null) throw new IllegalStateException("Nested transaction");
        staged=committed.staged();
        try {
            Result result=Objects.requireNonNull(work.get());
            boolean reserved=staged.tasks.values().stream().anyMatch(t -> t.status()==TaskStatus.DISPATCHED &&
                Optional.ofNullable(committed.tasks.get(t.id())).map(x->x.status()!=TaskStatus.DISPATCHED).orElse(true));
            boolean outcome=staged.tasks.values().stream().anyMatch(t -> Optional.ofNullable(committed.tasks.get(t.id()))
                .map(x->(x.status()==TaskStatus.DISPATCHED || x.status()==TaskStatus.RUNNING) && x.status()!=t.status()).orElse(false));
            if (reserved && failReservation) { failReservation=false; return Result.of(Result.Code.FAILED,"Simulated reservation commit rollback"); }
            if (outcome && failOutcome) { failOutcome=false; return Result.of(Result.Code.FAILED,"Simulated outcome commit rollback"); }
            committed=staged; return result;
        } catch (RuntimeException ex) {
            return Result.of(Result.Code.FAILED,"Transaction rolled back: "+ex.getMessage());
        } finally { staged=null; }
    }
    @Override public synchronized Optional<User> findUser(String id) { return Optional.ofNullable(users.get(id)); }
    @Override public synchronized Optional<Robot> findRobot(String id) { return Optional.ofNullable(read().robots.get(id)).map(Robot::new); }
    @Override public synchronized Optional<TaskTemplate> findTemplate(String id,int version) { return Optional.ofNullable(templates.get(id+":"+version)); }
    @Override public synchronized Optional<Task> findTask(String id) { return Optional.ofNullable(read().tasks.get(id)).map(Task::new); }
    @Override public synchronized Result saveTask(Task task) { requireTransaction(); staged.tasks.put(task.id(),new Task(task)); return Result.ok("Staged task"); }
    @Override public synchronized Result saveRobot(Robot robot) { requireTransaction(); staged.robots.put(robot.id(),new Robot(robot)); return Result.ok("Staged robot"); }
}
