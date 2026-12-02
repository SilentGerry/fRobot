package frobot.demo;

import frobot.integration.RobotConnection;
import frobot.types.*;
import java.time.Clock;
import java.util.*;

/** Device-side simulation: immutable receipt identity and one locally active task.
 * No network, robot commands, actual movement, durable history or safety certification.
 */
public final class SimulatedRobotConnection extends RobotConnection {
    public enum Delivery { CONFIRM_START, CONFIRM_NON_START, LOSE_START_ACK }
    private record Receipt(TaskPackage pkg,Telemetry evidence) {}
    private final Clock clock;
    private final Map<String,Receipt> history=new HashMap<>();
    private final Map<String,String> active=new HashMap<>();
    private final Map<String,Telemetry> deviceState=new HashMap<>();
    private final Set<String> unresolvedInterruptions=new HashSet<>();
    private final Map<String,Long> revisions=new HashMap<>();
    private Delivery next=Delivery.CONFIRM_START;
    private int sends;
    private int starts;
    public SimulatedRobotConnection(Clock clock) { this.clock=clock; }
    public synchronized void nextDelivery(Delivery delivery) { next=Objects.requireNonNull(delivery); }
    public synchronized int sends() { return sends; }
    public synchronized int starts() { return starts; }
    private long nextRevision(String robot) { return revisions.merge(robot,1L,Long::sum); }
    private Telemetry report(String robot,String task,String pkg,TaskStatus status,RobotMode mode,ConnectionStatus link,
                             HealthStatus health,boolean safe,boolean fenced,boolean manual,boolean safety) {
        return new Telemetry(robot,task,pkg,status,mode,health,new GeoPoint(33.8815,-117.8850),link,clock.instant(),nextRevision(robot),true,task!=null && !fenced,safe,fenced,manual,safety);
    }
    public synchronized Telemetry idleReport(String robot,RobotMode mode,ConnectionStatus link,HealthStatus health,boolean manual,boolean safety) {
        Telemetry evidence=report(robot,null,null,null,mode,link,health,false,false,manual,safety);
        // A fixture may emit uncorrelated evidence; it cannot overwrite active/unresolved local execution.
        if (!active.containsKey(robot) && !unresolvedInterruptions.contains(robot)) deviceState.put(robot,evidence);
        return evidence;
    }
    @Override public synchronized Result sendTask(String robotId,TaskPackage pkg) {
        sends++;
        if (pkg==null || !robotId.equals(pkg.robotId())) return Result.reject("Package robot mismatch");
        Receipt previous=history.get(pkg.taskId());
        if (previous!=null) {
            if (!previous.pkg.equals(pkg)) return Result.reject("Conflicting payload for existing task identity");
            if (previous.evidence.taskStatus()==TaskStatus.RUNNING) return Result.receipt(Result.Code.START_CONFIRMED,previous.evidence);
            if (previous.evidence.nonStartFenced()) return Result.receipt(Result.Code.NON_START_CONFIRMED,previous.evidence);
            return Result.of(Result.Code.PENDING,"Known terminal receipt; no second start");
        }
        Delivery delivery=next; next=Delivery.CONFIRM_START;
        Telemetry local=deviceState.get(robotId);
        if (active.containsKey(robotId) || unresolvedInterruptions.contains(robotId) || local==null || local.mode()!=RobotMode.IDLE ||
            local.connection()!=ConnectionStatus.ONLINE || !local.health().permitsDispatch() || local.manualBlocked() || local.safetyBlocked())
            return Result.of(Result.Code.PENDING,"Local admission blocked; no definitive receipt");
        if (delivery==Delivery.CONFIRM_NON_START || !pkg.bounds().contains(pkg.parameters()) || !pkg.bounds().validAt(clock.instant())) {
            Telemetry evidence=report(robotId,pkg.taskId(),pkg.packageId(),TaskStatus.FAILED,RobotMode.IDLE,ConnectionStatus.ONLINE,HealthStatus.HEALTHY,true,true,false,false);
            history.put(pkg.taskId(),new Receipt(pkg,evidence)); deviceState.put(robotId,evidence); return Result.receipt(Result.Code.NON_START_CONFIRMED,evidence);
        }
        starts++; active.put(robotId,pkg.taskId());
        Telemetry evidence=report(robotId,pkg.taskId(),pkg.packageId(),TaskStatus.RUNNING,RobotMode.EXECUTING,ConnectionStatus.ONLINE,HealthStatus.HEALTHY,false,false,false,false);
        history.put(pkg.taskId(),new Receipt(pkg,evidence)); deviceState.put(robotId,evidence);
        return delivery==Delivery.LOSE_START_ACK ? Result.of(Result.Code.PENDING,"Simulated lost start acknowledgement") : Result.receipt(Result.Code.START_CONFIRMED,evidence);
    }
    public synchronized Telemetry evidence(String taskId) { return Objects.requireNonNull(history.get(taskId)).evidence; }
    public synchronized TaskPackage packageFor(String taskId) { return Objects.requireNonNull(history.get(taskId)).pkg; }
    public synchronized Telemetry finish(String taskId,TaskStatus status) {
        Receipt previous=Objects.requireNonNull(history.get(taskId)); String robot=previous.pkg.robotId();
        if (!taskId.equals(active.get(robot)) || (status!=TaskStatus.COMPLETED && status!=TaskStatus.FAILED && status!=TaskStatus.INTERRUPTED)) throw new IllegalStateException("No matching active execution");
        active.remove(robot);
        Telemetry evidence=report(robot,taskId,previous.pkg.packageId(),status,status==TaskStatus.INTERRUPTED?RobotMode.SAFE_STOPPED:RobotMode.IDLE,
            ConnectionStatus.ONLINE,HealthStatus.HEALTHY,true,false,false,status==TaskStatus.INTERRUPTED);
        history.put(taskId,new Receipt(previous.pkg,evidence)); deviceState.put(robot,evidence);
        if (status==TaskStatus.INTERRUPTED) unresolvedInterruptions.add(robot);
        return evidence;
    }
}
