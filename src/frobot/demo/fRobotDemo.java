package frobot.demo;

import frobot.application.*;
import frobot.types.*;
import java.util.Map;

/** C02 executable demonstration. Formal inspection/test cases are deferred to T01. */
public final class fRobotDemo {
    private fRobotDemo() {}
    private static void show(DemoEnvironment env,String label,Result result) {
        System.out.println(label+": "+result);
        showState(env);
    }
    private static void showState(DemoEnvironment env) {
        Robot robot=env.robot();
        System.out.println("  Robot mode="+robot.mode()+" | current="+robot.currentTask().map(t->t.id()+" "+t.status()).orElse("none")+" | FIFO="+robot.queueIds()+" | sends="+env.connection.sends()+" | simulated starts="+env.connection.starts());
    }
    private static String id(Result result) { return result.task().orElseThrow().taskId(); }
    public static void main(String[] args) {
        DemoEnvironment env=new DemoEnvironment();
        System.out.println("Fullerton_Robot | C02 Runnable Subsystem | v0.2");
        System.out.println("SIMULATION ONLY - no physical robot, AI or network service");
        System.out.println("Robot 003 | Navigation v1 | campus fixture 33.8815, -117.8850");
        System.out.println("--- Immediate dispatch, FIFO and completion ---");
        Result first=env.submit(env.manager,DispatchMode.IMMEDIATE); show(env,"Immediate",first);
        Result second=env.submit(env.operator,DispatchMode.QUEUE); show(env,"Queue first",second);
        Result third=env.submit(env.manager,DispatchMode.QUEUE); show(env,"Queue second",third);
        show(env,"Busy immediate",env.submit(env.manager,DispatchMode.IMMEDIATE));
        env.tasks.handleExecutionReport(env.connection.finish(id(first),TaskStatus.COMPLETED));
        show(env,"Completion "+id(first)+" / FIFO advances",Result.ok(env.task(id(first)).status().name()));
        env.tasks.handleExecutionReport(env.connection.finish(id(second),TaskStatus.COMPLETED));
        show(env,"Completion "+id(second)+" / FIFO advances",Result.ok(env.task(id(second)).status().name()));
        env.tasks.handleExecutionReport(env.connection.finish(id(third),TaskStatus.COMPLETED));
        show(env,"Completion "+id(third),Result.ok(env.task(id(third)).status().name()));
        System.out.println("--- Rejected input and authorization ---");
        show(env,"Missing longitude",env.tasks.createTask(env.manager,env.robot(),env.template.id(),new Parameters(Map.of("latitude",new Value(33.8815))),DispatchMode.IMMEDIATE,env.bounds,Role.GROUP_MANAGER));
        show(env,"Unauthorized user",env.submit(env.outsider,DispatchMode.IMMEDIATE));
        show(env,"Denied threshold",env.tasks.createTask(env.operator,env.robot(),env.template.id(),env.destination(),DispatchMode.IMMEDIATE,env.bounds,Role.ADMINISTRATOR));
        System.out.println("--- Rollback and uncertain delivery ---");
        env.data.failNextReservationCommit(); show(env,"Reservation commit failure",env.submit(env.manager,DispatchMode.IMMEDIATE));
        env.connection.nextDelivery(SimulatedRobotConnection.Delivery.CONFIRM_NON_START);
        show(env,"Definitive non-start",env.submit(env.manager,DispatchMode.IMMEDIATE));
        env.connection.nextDelivery(SimulatedRobotConnection.Delivery.LOSE_START_ACK);
        Result pending=env.submit(env.manager,DispatchMode.IMMEDIATE); show(env,"Lost start acknowledgement",pending);
        show(env,"Repeated dispatch",env.tasks.dispatchTask(env.robot(),env.task(id(pending))));
        show(env,"Competing immediate",env.submit(env.manager,DispatchMode.IMMEDIATE));
        env.tasks.handleExecutionReport(env.connection.evidence(id(pending)));
        show(env,"Matching reconciliation",Result.ok(env.task(id(pending)).status().name()));
        env.tasks.handleExecutionReport(env.connection.finish(id(pending),TaskStatus.INTERRUPTED));
        show(env,"Confirmed interruption",Result.ok(env.task(id(pending)).status().name()));
        show(env,"Post-interruption immediate",env.submit(env.manager,DispatchMode.IMMEDIATE));
        System.out.println("--- Offline queue and revoked authority (fresh fixture) ---");
        DemoEnvironment other=new DemoEnvironment();
        other.tasks.handleExecutionReport(other.connection.idleReport("003",RobotMode.IDLE,ConnectionStatus.OFFLINE,HealthStatus.HEALTHY,false,false));
        Result waiting=other.submit(other.operator,DispatchMode.QUEUE); show(other,"Offline queue",waiting);
        other.access.revoke(other.operator,"003");
        other.tasks.handleExecutionReport(other.connection.idleReport("003",RobotMode.IDLE,ConnectionStatus.ONLINE,HealthStatus.HEALTHY,false,false));
        show(other,"Explicit FIFO evaluation after revocation",other.tasks.dispatchNext(other.robot()));
        System.out.println("  Recorded reason: "+other.task(id(waiting)).failureReason().orElse("none"));
        System.out.println("--- Post-send persistence failure and duplicate delivery (fresh fixture) ---");
        DemoEnvironment recovery=new DemoEnvironment();
        recovery.data.failNextOutcomeCommit();
        Result uncertain=recovery.submit(recovery.manager,DispatchMode.IMMEDIATE); show(recovery,"Outcome commit rollback",uncertain);
        recovery.tasks.handleExecutionReport(recovery.connection.idleReport("003",RobotMode.IDLE,ConnectionStatus.ONLINE,HealthStatus.HEALTHY,false,false));
        System.out.println("After uncorrelated idle report:"); showState(recovery);
        Result duplicate=recovery.connection.sendTask("003",recovery.connection.packageFor(id(uncertain)));
        show(recovery,"Simulated duplicate delivery",duplicate);
        recovery.tasks.handleExecutionReport(recovery.connection.evidence(id(uncertain)));
        System.out.println("After matching start report:"); showState(recovery);
        System.out.println("--- Demonstration complete; T01 formal testing pending ---");
    }
}
