package frobot.application;

import frobot.integration.DataManager;
import frobot.integration.TaskTransfer;
import frobot.integration.RobotConnection;
import frobot.integration.TransactionBoundary;
import frobot.types.Operation;
import frobot.types.TaskPackage;
import frobot.types.TaskStatus;
import frobot.types.RobotMode;
import frobot.types.DispatchMode;
import frobot.types.Media;
import frobot.types.Parameters;
import frobot.types.Result;
import frobot.types.Role;
import frobot.types.TaskBounds;
import frobot.types.Telemetry;
import java.time.Instant;
import java.util.Map;

/** C02 bounded implementation; unrelated operations remain skeletal. */
public class TaskManager {
    // Modeled attributes (A03).
    private Map<String, TaskTemplate> templates;
    private Map<String, Task> tasks;

    // Internal dependencies and transaction seam; no new modeled operations.
    private final DataManager data;
    private final AccessManager access;
    private final TaskTransfer transfer;
    private final RobotConnection connection;
    private final TransactionBoundary transactions;
    private final java.time.Clock clock;
    private final java.util.function.Supplier<String> ids;
    public TaskManager(DataManager data, AccessManager access, TaskTransfer transfer, RobotConnection connection,
                       TransactionBoundary transactions, java.time.Clock clock, java.util.function.Supplier<String> ids,
                       Map<String, TaskTemplate> templates) {
        this.data=java.util.Objects.requireNonNull(data); this.access=java.util.Objects.requireNonNull(access);
        this.transfer=java.util.Objects.requireNonNull(transfer); this.connection=java.util.Objects.requireNonNull(connection);
        this.transactions=java.util.Objects.requireNonNull(transactions); this.clock=java.util.Objects.requireNonNull(clock);
        this.ids=java.util.Objects.requireNonNull(ids); this.templates=Map.copyOf(templates); this.tasks=Map.of();
    }
    private static Result tagged(Result.Code code, String message, Task task) { return Result.of(code,message).withTask(task.id(),task.status()); }
    private static void require(Result result) { if (!result.successful()) throw new IllegalStateException(result.reason()); }
    private Result validateForDispatch(Robot robot, Task task) {
        User owner=data.findUser(task.originatorId()).orElse(null);
        if (owner == null || !access.authorize(owner,Operation.ASSIGN_TASK,robot) || !access.canAssignOverrideRole(owner,task.overrideRole()))
            return Result.reject("Originator access or override permission denied");
        TaskTemplate template=data.findTemplate(task.templateId(),task.templateVersion()).orElse(null);
        if (template == null || !template.getInstructionRef().equals(task.instructionRef()) || !template.type().equals("Navigation")
            || !template.validateParameters(task.parameters()).successful() || !task.bounds().within(template.defaultBounds())
            || !task.validate().successful() || !task.bounds().validAt(clock.instant())) return Result.reject("Invalid or expired pinned task snapshot");
        return Result.ok("Dispatch validation passed");
    }
    private Result existing(Robot robot, Task task) {
        boolean matches=robot.currentTask().filter(t -> t.id().equals(task.id())).isPresent();
        if (task.status()==TaskStatus.DISPATCHED && matches) return tagged(Result.Code.PENDING,"Existing reservation; no resend",task);
        if (task.status()==TaskStatus.RUNNING && matches) return tagged(Result.Code.START_CONFIRMED,"Already running; no resend",task);
        if (task.status()!=TaskStatus.CREATED && task.status()!=TaskStatus.QUEUED) return tagged(Result.Code.REJECTED,"Task cannot be redispatched",task);
        return null;
    }
    private Result preflight(Robot robot, Task task) {
        Result previous=existing(robot,task); if (previous!=null) return previous;
        if (task.status()==TaskStatus.QUEUED && robot.peekNextTask().filter(t -> t.id().equals(task.id())).isEmpty())
            return tagged(Result.Code.NOT_DISPATCHED,"Only the FIFO head may be evaluated",task);
        if (task.status()==TaskStatus.CREATED && task.dispatchMode()!=DispatchMode.IMMEDIATE)
            return tagged(Result.Code.REJECTED,"Explicit QUEUE task must be enqueued first",task);
        Result validation=validateForDispatch(robot,task);
        if (!validation.successful()) {
            if (task.status()==TaskStatus.QUEUED) {
                task.markFinished(TaskStatus.FAILED,clock.instant()); task.recordFailure(validation.reason()); require(robot.removeQueuedTask(task.id()));
                require(data.saveTask(task)); require(data.saveRobot(robot));
            }
            return tagged(Result.Code.REJECTED,validation.reason(),task);
        }
        boolean fifo=task.status()==TaskStatus.QUEUED ? robot.peekNextTask().filter(t -> t.id().equals(task.id())).isPresent() : robot.peekNextTask().isEmpty();
        if (!robot.isAvailable() || !fifo) return tagged(Result.Code.NOT_DISPATCHED,"Robot unavailable or FIFO head precedes task",task);
        return Result.ok("Eligible");
    }
    private Task reload(Robot robot, String id) {
        return data.findTask(id).filter(t -> robot.id().equals(t.robotId())).orElse(null);
    }
    private Result currentResult(String id, Result.Code code, String reason) {
        return data.findTask(id).map(t -> tagged(code,reason,t)).orElse(Result.of(code,reason));
    }
    /** Apply only ordered correlated execution evidence; called inside the transaction seam. */
    private Result applyReport(Telemetry report) {
        Robot robot=data.findRobot(report.robotId()).orElse(null);
        if (robot==null || !robot.acceptsReport(report)) return Result.reject("Stale, untrusted or unknown robot report");
        if (report.taskId()==null) {
            if (robot.currentTask().isPresent() || report.packageId()!=null || report.taskStatus()!=null || report.mode()==RobotMode.EXECUTING || report.nonStartFenced() || report.safelyTerminated() || report.executionObserved())
                return Result.reject("Uncorrelated report cannot resolve reservation");
            robot.updateTelemetry(report); require(data.saveRobot(robot)); return Result.ok("Robot state updated");
        }
        Task task=reload(robot,report.taskId());
        if (task==null || !task.packageId().equals(report.packageId()) || robot.currentTask().filter(t -> t.id().equals(task.id())).isEmpty()
            || report.taskStatus()==null || report.time().isBefore(task.createdAt()) || report.time().isBefore(task.startTime().orElse(task.createdAt())))
            return Result.reject("Mismatched report or reservation");
        TaskStatus old=task.status(), next=report.taskStatus();
        if (old!=TaskStatus.DISPATCHED && old!=TaskStatus.RUNNING) return Result.reject("Unresolved or terminal task cannot be advanced");
        switch (next) {
            case RUNNING -> {
                if (!report.executionObserved() || report.mode()!=RobotMode.EXECUTING || report.safelyTerminated() || report.nonStartFenced() || report.manualBlocked() || report.safetyBlocked()) return Result.reject("Contradictory start");
                if (old==TaskStatus.DISPATCHED) task.markStarted(report.time());
            }
            case COMPLETED, FAILED -> {
                if (!report.safelyTerminated() || report.mode()==RobotMode.EXECUTING || report.mode()==RobotMode.MANUAL ||
                    (report.nonStartFenced() && (old!=TaskStatus.DISPATCHED || next!=TaskStatus.FAILED || report.executionObserved())) ||
                    (!report.nonStartFenced() && !report.executionObserved())) return Result.reject("Termination not safely established");
                // A terminal report may arrive before the start acknowledgement. Completion itself proves execution;
                // failed while pending needs fenced non-start or authoritative safe termination evidence.
                task.markFinished(next,report.time());
                if (next==TaskStatus.FAILED) task.recordFailure(report.nonStartFenced()?"Definitive fenced non-start":"Confirmed execution failure");
                robot.clearCurrentTask(task.id());
            }
            case INTERRUPTED -> {
                if (!report.executionObserved() || report.nonStartFenced() || report.mode()==RobotMode.EXECUTING) return Result.reject("Contradictory interruption");
                task.markFinished(next,report.time());
            }
            default -> { return Result.reject("Unsupported execution report state"); }
        }
        robot.updateTelemetry(report);
        if (robot.currentTask().isPresent()) robot.refreshReservation(task);
        require(data.saveTask(task)); require(data.saveRobot(robot));
        return tagged(Result.Code.SUCCESS,"Execution evidence reconciled",task);
    }

    // Modeled operations (A03).
    public Result saveTemplate(User user, TaskTemplate template) {
        throw new UnsupportedOperationException("TaskManager.saveTemplate is not implemented");
    }

    public Result interpretCommand(User user, Robot robot, String text) {
        throw new UnsupportedOperationException("TaskManager.interpretCommand is not implemented");
    }

    public Result interpretVoice(User user, Robot robot, Media audio) {
        throw new UnsupportedOperationException("TaskManager.interpretVoice is not implemented");
    }

    public Result createTask(User user, Robot robot, String templateId, Parameters values, DispatchMode mode, TaskBounds bounds, Role overrideRole) {
        if (user==null || robot==null || user.id()==null || mode==null || bounds==null || overrideRole==null || templateId==null) return Result.reject("Missing task input");
        Result created=transactions.transact(() -> {
            Robot actual=data.findRobot(robot.id()).orElse(null); User owner=data.findUser(user.id()).orElse(null);
            TaskTemplate selected=templates.get(templateId);
            TaskTemplate template=selected==null?null:data.findTemplate(templateId,selected.version()).orElse(null);
            if (actual==null || owner==null || !access.authorize(owner,Operation.ASSIGN_TASK,actual) || !access.canAssignOverrideRole(owner,overrideRole)) return Result.reject("Authorization denied");
            if (template==null || !template.type().equals("Navigation") || !template.validateParameters(values).successful() || !bounds.within(template.defaultBounds()) || !bounds.validAt(clock.instant())) return Result.reject("Invalid template, parameters or bounds");
            Task task=new Task(ids.get(),template,values,owner.id(),actual.id(),mode,overrideRole,bounds,clock.instant());
            if (!task.validate().successful()) return Result.reject("Task validation failed");
            if (data.findTask(task.id()).isPresent()) return Result.of(Result.Code.FAILED,"Duplicate task identity");
            require(data.saveTask(task)); return tagged(Result.Code.SUCCESS,"Task created",task);
        });
        if (!created.successful()) return created;
        Task task=data.findTask(created.task().orElseThrow().taskId()).orElseThrow();
        return mode==DispatchMode.QUEUE ? enqueueTask(robot,task) : dispatchTask(robot,task);
    }

    public Result createScheduledTask(ScheduleEvent event, Instant occurrence) {
        throw new UnsupportedOperationException("TaskManager.createScheduledTask is not implemented");
    }

    public Result dispatchTask(Robot robot, Task task) {
        if (robot==null || task==null) return Result.reject("Missing robot or task");
        // A07 steps 1–5: authoritative preflight and immutable packaging; no send yet.
        Result checked=transactions.transact(() -> {
            Robot actual=data.findRobot(robot.id()).orElse(null); Task saved=actual==null?null:reload(actual,task.id());
            return saved==null?Result.reject("Unknown task/robot or assignment mismatch"):preflight(actual,saved);
        });
        if (!checked.successful()) return checked;
        Task saved=data.findTask(task.id()).orElseThrow();
        Result built;
        try { built=transfer.buildPackage(saved); }
        catch (RuntimeException ex) { return currentResult(task.id(),Result.Code.FAILED,"Package build failed; no transmission"); }
        if (built==null) return currentResult(task.id(),Result.Code.FAILED,"Missing package result");
        TaskPackage pkg=built.payload(TaskPackage.class).orElse(null);
        if (!built.successful() || pkg==null || !pkg.equals(new TaskPackage(saved.packageId(),saved.id(),saved.robotId(),saved.templateId(),saved.templateVersion(),saved.instructionRef(),saved.parameters(),saved.bounds(),saved.overrideRole())))
            return currentResult(task.id(),Result.Code.FAILED,"Package build failed or invalid snapshot");
        // A07 step 6: short atomic transaction; reload/recheck before mutation.
        Result reserved=transactions.transact(() -> {
            Robot actual=data.findRobot(robot.id()).orElse(null); Task current=actual==null?null:reload(actual,task.id());
            if (current==null) return Result.reject("Task or robot missing");
            Result eligible=preflight(actual,current); if (!eligible.successful()) return eligible;
            require(actual.setCurrentTask(current)); boolean queued=current.status()==TaskStatus.QUEUED;
            require(current.setStatus(TaskStatus.DISPATCHED)); if (queued) require(actual.removeQueuedTask(current.id()));
            actual.refreshReservation(current); require(data.saveTask(current)); require(data.saveRobot(actual));
            return tagged(Result.Code.SUCCESS,"Reservation committed",current);
        });
        if (!reserved.successful()) return reserved.task().isPresent()?reserved:currentResult(task.id(),reserved.code(),reserved.reason());
        // A07 steps 7–8: no persistence lock across simulated communication.
        Result receipt;
        try { receipt=connection.sendTask(robot.id(),pkg); }
        catch (RuntimeException ex) { return currentResult(task.id(),Result.Code.PENDING,"Transmission outcome unknown"); }
        if (receipt==null) return currentResult(task.id(),Result.Code.PENDING,"Missing receipt; reservation retained");
        Telemetry evidence=receipt.payload(Telemetry.class).orElse(null);
        boolean start=receipt.code()==Result.Code.START_CONFIRMED, nonStart=receipt.code()==Result.Code.NON_START_CONFIRMED;
        if (evidence==null || !robot.id().equals(evidence.robotId()) || !pkg.taskId().equals(evidence.taskId()) || !pkg.packageId().equals(evidence.packageId()) ||
            !(start && evidence.taskStatus()==TaskStatus.RUNNING || nonStart && evidence.taskStatus()==TaskStatus.FAILED && evidence.nonStartFenced()))
            return currentResult(task.id(),Result.Code.PENDING,"No definitive correlated receipt; reservation retained");
        Result reconciled=transactions.transact(() -> applyReport(evidence));
        if (!reconciled.successful()) {
            Task latest=data.findTask(task.id()).orElseThrow();
            if (latest.status()==TaskStatus.RUNNING) return tagged(Result.Code.START_CONFIRMED,"Newer start evidence retained",latest);
            if (latest.status()==TaskStatus.COMPLETED || latest.status()==TaskStatus.FAILED || latest.status()==TaskStatus.INTERRUPTED) return tagged(Result.Code.SUCCESS,"Newer outcome retained",latest);
            return tagged(Result.Code.PENDING,"Receipt not committed; reconciliation required",latest);
        }
        return currentResult(task.id(),start?Result.Code.START_CONFIRMED:Result.Code.NON_START_CONFIRMED,reconciled.reason());
    }

    public Result enqueueTask(Robot robot, Task task) {
        if (robot==null || task==null) return Result.reject("Missing robot or task");
        Result queued=transactions.transact(() -> {
            Robot actual=data.findRobot(robot.id()).orElse(null); Task saved=actual==null?null:reload(actual,task.id());
            if (saved==null || saved.status()!=TaskStatus.CREATED || saved.dispatchMode()!=DispatchMode.QUEUE) return Result.reject("Only new explicit QUEUE task may be appended");
            Result valid=validateForDispatch(actual,saved); if (!valid.successful()) return valid;
            require(saved.setStatus(TaskStatus.QUEUED)); require(actual.enqueue(saved)); require(data.saveTask(saved)); require(data.saveRobot(actual));
            return tagged(Result.Code.SUCCESS,"Queued",saved);
        });
        if (queued.successful()) {
            if (data.findRobot(robot.id()).filter(Robot::isAvailable).isPresent()) dispatchNext(robot);
            return currentResult(task.id(),Result.Code.SUCCESS,"QUEUE accepted; current status follows");
        }
        return queued;
    }

    public Result dispatchNext(Robot robot) {
        if (robot==null) return Result.reject("Missing robot");
        Robot actual=data.findRobot(robot.id()).orElse(null);
        if (actual==null) return Result.reject("Robot missing");
        Task head=actual.peekNextTask().orElse(null);
        return head==null?Result.ok("Queue empty"):dispatchTask(actual,head);
    }

    public void handleExecutionReport(Telemetry data) {
        if (data==null) return;
        Result applied=transactions.transact(() -> applyReport(data));
        if (applied.successful() && data.taskStatus()==TaskStatus.COMPLETED)
            this.data.findRobot(data.robotId()).ifPresent(this::dispatchNext);
    }

    public Result cancelTask(User user, Task task) {
        throw new UnsupportedOperationException("TaskManager.cancelTask is not implemented");
    }

    public Result exportTask(User user, Task task) {
        throw new UnsupportedOperationException("TaskManager.exportTask is not implemented");
    }

}
