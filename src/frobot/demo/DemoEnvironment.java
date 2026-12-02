package frobot.demo;

import frobot.application.*;
import frobot.types.*;
import java.time.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Reproducible fixtures, not real identities or authorization. Reusable at T01. */
public final class DemoEnvironment {
    public final Clock clock;
    public final SimulatedDataManager data=new SimulatedDataManager();
    public final SimulatedAccessManager access=new SimulatedAccessManager(data);
    public final SimulatedRobotConnection connection;
    public final SimulatedAccessManager.FixtureUser manager=new SimulatedAccessManager.FixtureUser("U001","Demo manager",Role.GROUP_MANAGER);
    public final SimulatedAccessManager.FixtureUser operator=new SimulatedAccessManager.FixtureUser("U002","Demo operator",Role.OPERATOR);
    public final SimulatedAccessManager.FixtureUser outsider=new SimulatedAccessManager.FixtureUser("U003","Demo outsider",Role.OPERATOR);
    public final TaskBounds bounds;
    public final TaskTemplate template;
    public final TaskManager tasks;
    public DemoEnvironment() { this(Clock.fixed(Instant.parse("2026-12-01T20:00:00Z"),ZoneOffset.UTC)); }
    public DemoEnvironment(Clock clock) {
        this.clock=clock; connection=new SimulatedRobotConnection(clock);
        bounds=new TaskBounds(Set.of("Navigation"),33.87,33.90,-117.90,-117.86,clock.instant().minusSeconds(3600),clock.instant().plusSeconds(3600));
        template=new TaskTemplate("NAVIGATION","Navigation",manager.id(),"Simulated campus destination",1,ParameterSchema.navigation(),"navigation/v1",bounds);
        data.seed(manager); data.seed(operator); data.seed(outsider); data.seed(template);
        data.seed(new Robot("003","Robot 003",clock));
        access.grant(manager,"003",Set.of(Role.GROUP_MANAGER,Role.ADMINISTRATOR));
        access.grant(operator,"003",Set.of(Role.GROUP_MANAGER));
        AtomicInteger counter=new AtomicInteger();
        tasks=new TaskManager(data,access,new SimulatedTaskTransfer(),connection,data,clock,()->String.format(Locale.ROOT,"T%03d",counter.incrementAndGet()),Map.of(template.id(),template));
        tasks.handleExecutionReport(connection.idleReport("003",RobotMode.IDLE,ConnectionStatus.ONLINE,HealthStatus.HEALTHY,false,false));
    }
    public Robot robot() { return data.findRobot("003").orElseThrow(); }
    public Task task(String id) { return data.findTask(id).orElseThrow(); }
    public Parameters destination() { return new Parameters(Map.of("latitude",new Value(33.8815),"longitude",new Value(-117.8850))); }
    public Result submit(User user,DispatchMode mode) { return tasks.createTask(user,robot(),template.id(),destination(),mode,bounds,Role.GROUP_MANAGER); }
}
