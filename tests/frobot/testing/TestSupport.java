package frobot.testing;

import frobot.application.*;
import frobot.demo.*;
import frobot.types.*;
import java.time.*;
import java.util.*;

final class TestSupport {
    private TestSupport() {}
    static final class MutableClock extends Clock {
        private Instant now=Instant.parse("2026-12-01T20:00:00Z");
        public Instant instant(){return now;}
        public ZoneId getZone(){return ZoneOffset.UTC;}
        public Clock withZone(ZoneId z){return Clock.fixed(now,z);}
        void advance(Duration d){now=now.plus(d);}
    }
    @FunctionalInterface interface Check { void run() throws Exception; }
    record Case(String id,String ref,String target,String input,String expected,Check check) {}
    static void eq(Object expected,Object actual,String label){
        if(!Objects.equals(expected,actual)) throw new AssertionError(label+": expected="+expected+", actual="+actual);
    }
    static void yes(boolean condition,String label){eq(true,condition,label);}
    static void no(boolean condition,String label){eq(false,condition,label);}
    static void rejects(Runnable action,String label){try{action.run();}catch(IllegalArgumentException|IllegalStateException ex){return;}throw new AssertionError(label+": expected exception");}
    static Parameters p(double lat,double lon){return new Parameters(Map.of("latitude",new Value(lat),"longitude",new Value(lon)));}
    static String id(Result r){return r.task().orElseThrow().taskId();}
    static Task task(DemoEnvironment e,String id){return new Task(id,e.template,e.destination(),e.manager.id(),"003",DispatchMode.QUEUE,Role.GROUP_MANAGER,e.bounds,e.clock.instant());}
    static Result submit(DemoEnvironment e,Parameters p,TaskBounds b){return e.tasks.createTask(e.manager,e.robot(),e.template.id(),p,DispatchMode.IMMEDIATE,b,Role.GROUP_MANAGER);}
    static void state(DemoEnvironment e,String id,TaskStatus status){eq(status,e.task(id).status(),"stored status "+id);}
    static void current(DemoEnvironment e,String id){eq(Optional.ofNullable(id),e.robot().currentTask().map(Task::id),"reservation");}
    static void counts(DemoEnvironment e,int sends,int starts){eq(sends,e.connection.sends(),"sends");eq(starts,e.connection.starts(),"starts");}
    static void queue(DemoEnvironment e,String... ids){eq(List.of(ids),e.robot().queueIds(),"FIFO");}
    static void idle(DemoEnvironment e,RobotMode mode,ConnectionStatus link,HealthStatus health,boolean manual,boolean safety){e.tasks.handleExecutionReport(e.connection.idleReport("003",mode,link,health,manual,safety));}
    static void offline(DemoEnvironment e){idle(e,RobotMode.IDLE,ConnectionStatus.OFFLINE,HealthStatus.HEALTHY,false,false);}
    static void online(DemoEnvironment e){idle(e,RobotMode.IDLE,ConnectionStatus.ONLINE,HealthStatus.HEALTHY,false,false);}
    static Telemetry report(Telemetry t,String robot,String task,String pkg,TaskStatus status,RobotMode mode,Instant time,long rev,boolean trusted,boolean observed,boolean safe,boolean fence){return new Telemetry(robot,task,pkg,status,mode,t.health(),t.location(),t.connection(),time,rev,trusted,observed,safe,fence,false,false);}
}
