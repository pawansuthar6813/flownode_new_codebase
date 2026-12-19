package com.flownode.backend.test;

import com.flownode.backend.core.execution.config.BackoffStrategy;
import com.flownode.backend.core.execution.config.RetryConfig;
import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.engine.ConcurrentWorkflowExecutor;
import com.flownode.backend.core.execution.engine.EngineServices;
import com.flownode.backend.core.execution.engine.WorkflowFailurePolicy;
import com.flownode.backend.core.execution.node.impl.FallbackNode;
import com.flownode.backend.core.execution.node.impl.condition.BooleanConditionNode;
import com.flownode.backend.core.execution.node.impl.lifecycle.DelayNode;
import com.flownode.backend.core.execution.node.impl.lifecycle.EndNode;
import com.flownode.backend.core.execution.node.impl.lifecycle.StartNode;
import com.flownode.backend.core.execution.node.impl.task.ScriptTaskNode;
import com.flownode.backend.core.execution.node.impl.task.SignalNode;
import com.flownode.backend.core.state.WorkflowState;
import com.flownode.backend.core.time.DefaultTimerService;
import com.flownode.backend.core.workflow.Workflow;
import com.flownode.backend.core.workflow.WorkflowRegistry;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.ConsoleHandler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {

    static final Logger LOG = Logger.getLogger("FlowNodeOrchestrator");

    static {
        LOG.setUseParentHandlers(false);
        ConsoleHandler handler = new ConsoleHandler();
        handler.setLevel(Level.ALL);
        handler.setFormatter(new SimpleFormatter());
        LOG.addHandler(handler);
        LOG.setLevel(Level.ALL);
    }

    static final List<TestResult> RESULTS = new ArrayList<>();

    public static void main(String[] args) {
        LOG.info("=======================================================");
        LOG.info("  FlowNode Orchestration Engine Test Suite");
        LOG.info("=======================================================\n");

        WorkflowRegistry registry = new WorkflowRegistry();
        DefaultTimerService timerService = new DefaultTimerService();
        EngineServices engineServices = new EngineServices(timerService);

        ConcurrentWorkflowExecutor executor = ConcurrentWorkflowExecutor.create(4, 8, registry);
        executor.setEngineServices(engineServices);

        try {
            runDagRoutingTest("TEST-01 : DAG + Delay + Condition + Signal + Fallback", executor);
            runRetryTest("TEST-02 : Node Retry with Backoff", executor);
            runFailFastTest("TEST-03 : Fail-Fast Policy on Terminal Error", executor);
        } finally {
            executor.shutdown();
        }

        printReport();
    }

    static void runDagRoutingTest(String name, ConcurrentWorkflowExecutor executor) {
        LOG.info("\n>>> START: " + name);
        long start = System.currentTimeMillis();

        Workflow wf = new Workflow("Kitchen-Sink", "wf-all-01");
        wf.addNode(new StartNode("start"));
        wf.setStartNodeId("start");

        wf.addNode(new DelayNode(100, "delay-node"));
        wf.addNode(new ScriptTaskNode("setup", ctx -> ctx.put("is-valid", true)));
        wf.addNode(new BooleanConditionNode("gate", "is-valid"));
        wf.addNode(new SignalNode("USER_APPROVAL", "wait-for-user"));

        ScriptTaskNode primary = new ScriptTaskNode("primary-sys", ctx -> { throw new RuntimeException("Primary Down"); });
        ScriptTaskNode fallback = new ScriptTaskNode("fallback-sys", ctx -> ctx.put("fallback-used", true));
        wf.addNode(new FallbackNode("resilient", "resilient", primary, fallback));

        wf.addNode(new EndNode("end"));

        wf.addTransition("start", "delay-node");
        wf.addTransition("delay-node", "setup");
        wf.addTransition("setup", "gate");
        wf.addConditionTransition("gate", "wait-for-user", "resilient");
        wf.addTransition("wait-for-user", "end");
        wf.addTransition("resilient", "end");

        try {
            WorkflowExecutionContext ctx = executor.submit(wf).join();
            PerformanceEvaluator evaluator = new PerformanceEvaluator();
            PerformanceEvaluator.EvaluationResult eval = evaluator.evaluateCorrectness(
                    name,
                    wf,
                    ctx,
                    System.currentTimeMillis() - start,
                    Arrays.asList("start", "delay-node", "setup", "gate", "wait-for-user", "end"),
                    Arrays.asList("resilient")
            );
            LOG.info(eval.toString());
            RESULTS.add(new TestResult(name, eval.passed, eval.passed ? null : "Evaluation failed", eval.durationMs));
        } catch (Exception e) {
            fail(name, "Failed: " + rootCause(e).getMessage(), System.currentTimeMillis() - start);
        }
    }

    static void runRetryTest(String name, ConcurrentWorkflowExecutor executor) {
        LOG.info("\n>>> START: " + name);
        long start = System.currentTimeMillis();
        AtomicInteger attempts = new AtomicInteger(0);

        Workflow wf = new Workflow("Retry-DAG", "wf-retry-02");
        wf.addNode(new StartNode("start"));
        wf.setStartNodeId("start");

        ScriptTaskNode flaky = new ScriptTaskNode("flaky-task", ctx -> {
            if (attempts.incrementAndGet() < 3) {
                throw new RuntimeException("Transient failure #" + attempts.get());
            }
            ctx.put("recovered", true);
        });
        flaky.setRetryConfig(new RetryConfig(3, BackoffStrategy.fixed(20, TimeUnit.MILLISECONDS)));
        wf.addNode(flaky);
        wf.addNode(new EndNode("end"));

        wf.addTransition("start", "flaky-task");
        wf.addTransition("flaky-task", "end");

        try {
            WorkflowExecutionContext ctx = executor.submit(wf).join();
            if (wf.getWorkflowState() != WorkflowState.COMPLETED || !Boolean.TRUE.equals(ctx.get("recovered"))) {
                fail(name, "Retry did not recover workflow.", System.currentTimeMillis() - start);
                return;
            }
            long elapsed = System.currentTimeMillis() - start;
            LOG.info("<<< PASS: " + name + "  (" + elapsed + " ms)\n");
            RESULTS.add(new TestResult(name, true, null, elapsed));
        } catch (Exception e) {
            fail(name, "Failed: " + rootCause(e).getMessage(), System.currentTimeMillis() - start);
        }
    }

    static void runFailFastTest(String name, ConcurrentWorkflowExecutor executor) {
        LOG.info("\n>>> START: " + name);
        long start = System.currentTimeMillis();

        Workflow wf = new Workflow("FailFast-DAG", "wf-fail-03");
        wf.setFailurePolicy(WorkflowFailurePolicy.FAIL_FAST);
        wf.addNode(new StartNode("start"));
        wf.setStartNodeId("start");

        wf.addNode(new ScriptTaskNode("ok-task", ctx -> ctx.put("step1", "done")));
        wf.addNode(new ScriptTaskNode("fatal-error", ctx -> { throw new RuntimeException("Card declined"); }));
        wf.addNode(new EndNode("end"));

        wf.addTransition("start", "ok-task");
        wf.addTransition("ok-task", "fatal-error");
        wf.addTransition("fatal-error", "end");

        try {
            executor.submit(wf).join();
            fail(name, "Expected workflow to fail.", System.currentTimeMillis() - start);
        } catch (Exception e) {
            if (wf.getWorkflowState() != WorkflowState.FAILED) {
                fail(name, "Expected FAILED state, got: " + wf.getWorkflowState(), System.currentTimeMillis() - start);
                return;
            }
            long elapsed = System.currentTimeMillis() - start;
            LOG.info("<<< PASS: " + name + "  (" + elapsed + " ms)\n");
            RESULTS.add(new TestResult(name, true, null, elapsed));
        }
    }

    static void fail(String name, String reason, long elapsed) {
        LOG.severe("<<< FAIL: " + name + "\n    Reason: " + reason + "  (" + elapsed + " ms)\n");
        RESULTS.add(new TestResult(name, false, reason, elapsed));
    }

    static Throwable rootCause(Throwable t) {
        Throwable current = t;
        while (current.getCause() != null && current.getCause() != current) current = current.getCause();
        return current;
    }

    static void printReport() {
        System.out.println("\n╔══════════════════════════════════════════════════════════════════╗");
        System.out.println("║            FlowNode Orchestration Engine — Test Report           ║");
        System.out.println("╠══════════════════════════════════════════════════════════════════╣");

        int passed = 0, failed = 0;
        for (TestResult r : RESULTS) {
            String status = r.passed ? "PASS" : "FAIL";
            System.out.printf("║  [%s]  %-45s  %4d ms  ║%n", status, r.name, r.elapsedMs);
            if (!r.passed) System.out.println("║         ↳ " + r.reason);
            if (r.passed) passed++; else failed++;
        }

        System.out.println("╠══════════════════════════════════════════════════════════════════╣");
        System.out.printf("║  Total: %d   Passed: %d   Failed: %d%n", RESULTS.size(), passed, failed);
        System.out.println("╚══════════════════════════════════════════════════════════════════╝");
        if (failed > 0) System.exit(1);
    }

    static class TestResult {
        final String name, reason;
        final boolean passed;
        final long elapsedMs;
        TestResult(String n, boolean p, String r, long e) { name = n; passed = p; reason = r; elapsedMs = e; }
    }
}
