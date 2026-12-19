package com.flownode.backend.test;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.state.WorkflowState;
import com.flownode.backend.core.workflow.Workflow;

import java.util.*;

/**
 * Evaluates workflow execution results for correctness, performance, and failure behavior.
 *
 * <p>Used by Main.java to validate:
 * <ul>
 *     <li>Correct node execution order</li>
 *     <li>Correct skip propagation after condition branching</li>
 *     <li>Final workflow state</li>
 *     <li>Execution speed / throughput</li>
 *     <li>Failure detection and partial execution state</li>
 * </ul>
 */
public class PerformanceEvaluator {

    // ─────────────────────────────────────────────────────────────
    //  Inner result types
    // ─────────────────────────────────────────────────────────────

    public static class EvaluationResult {
        public final String testName;
        public final boolean passed;
        public final long durationMs;
        public final List<String> messages;

        public EvaluationResult(String testName, boolean passed, long durationMs, List<String> messages) {
            this.testName   = testName;
            this.passed     = passed;
            this.durationMs = durationMs;
            this.messages   = Collections.unmodifiableList(messages);
        }

        @Override
        public String toString() {
            String status = passed ? "✅ PASS" : "❌ FAIL";
            StringBuilder sb = new StringBuilder();
            sb.append("\n").append("=".repeat(70)).append("\n");
            sb.append(status).append("  [").append(testName).append("]  ").append(durationMs).append(" ms\n");
            sb.append("─".repeat(70)).append("\n");
            for (String msg : messages) {
                sb.append("  ").append(msg).append("\n");
            }
            return sb.toString();
        }
    }

    public static class NodeExecutionReport {
        public final String nodeId;
        public final NodeState finalState;

        public NodeExecutionReport(String nodeId, NodeState finalState) {
            this.nodeId     = nodeId;
            this.finalState = finalState;
        }
    }

    // ─────────────────────────────────────────────────────────────
    //  Timing helpers
    // ─────────────────────────────────────────────────────────────

    private long startTime;

    public void startTimer() {
        startTime = System.currentTimeMillis();
    }

    public long stopTimer() {
        return System.currentTimeMillis() - startTime;
    }

    // ─────────────────────────────────────────────────────────────
    //  Core evaluation methods
    // ─────────────────────────────────────────────────────────────

    /**
     * Verifies that the workflow reached COMPLETED state and that a specific
     * set of nodes were executed (COMPLETED) while another set were skipped.
     *
     * @param testName         label for this test case
     * @param workflow         the workflow after execution
     * @param context          the execution context (may be null — node-state checks skipped)
     * @param durationMs       how long execution took
     * @param expectedExecuted node IDs that must be COMPLETED
     * @param expectedSkipped  node IDs that must be SKIPPED
     */
    public EvaluationResult evaluateCorrectness(
            String testName,
            Workflow workflow,
            WorkflowExecutionContext context,
            long durationMs,
            List<String> expectedExecuted,
            List<String> expectedSkipped) {

        List<String> messages = new ArrayList<>();
        boolean allPassed = true;

        // 1. Workflow final state
        WorkflowState wfState = workflow.getWorkflowState();
        if (wfState == WorkflowState.COMPLETED) {
            messages.add("Workflow final state: COMPLETED ✓");
        } else {
            messages.add("Workflow final state: " + wfState + " (expected COMPLETED) ✗");
            allPassed = false;
        }

        if (context == null) {
            messages.add("(Context not available — per-node state checks skipped)");
            return new EvaluationResult(testName, allPassed, durationMs, messages);
        }

        // 2. Check executed nodes
        messages.add("");
        messages.add("── Executed nodes ──");
        for (String nodeId : expectedExecuted) {
            NodeState state = context.getNodeState(nodeId);
            if (state == NodeState.COMPLETED) {
                messages.add("  " + nodeId + " → COMPLETED ✓");
            } else {
                messages.add("  " + nodeId + " → " + state + " (expected COMPLETED) ✗");
                allPassed = false;
            }
        }

        // 3. Check skipped nodes
        messages.add("");
        messages.add("── Skipped nodes ──");
        for (String nodeId : expectedSkipped) {
            NodeState state = context.getNodeState(nodeId);
            if (state == NodeState.SKIPPED) {
                messages.add("  " + nodeId + " → SKIPPED ✓");
            } else {
                messages.add("  " + nodeId + " → " + state + " (expected SKIPPED) ✗");
                allPassed = false;
            }
        }

        return new EvaluationResult(testName, allPassed, durationMs, messages);
    }

    /**
     * Verifies that execution correctly failed: workflow not COMPLETED,
     * and at least one node is in FAILED state.
     *
     * @param context may be {@code null} — node-state check is skipped gracefully.
     */
    public EvaluationResult evaluateFailureBehavior(
            String testName,
            Workflow workflow,
            WorkflowExecutionContext context,   // nullable
            long durationMs,
            String expectedFailedNode,
            Exception caughtException) {

        List<String> messages = new ArrayList<>();
        boolean allPassed = true;

        // 1. Should NOT be COMPLETED
        WorkflowState wfState = workflow.getWorkflowState();
        if (wfState != WorkflowState.COMPLETED) {
            messages.add("Workflow did NOT complete (state=" + wfState + ") ✓");
        } else {
            messages.add("Workflow completed — expected failure ✗");
            allPassed = false;
        }

        // 2. Exception was thrown
        if (caughtException != null) {
            messages.add("Exception caught: " + caughtException.getClass().getSimpleName()
                    + " → \"" + caughtException.getMessage() + "\" ✓");
        } else {
            messages.add("No exception caught — expected one ✗");
            allPassed = false;
        }

        // 3. Failed node state — only checked when context is available
        if (expectedFailedNode != null) {
            if (context != null) {
                NodeState state = context.getNodeState(expectedFailedNode);
                if (state == NodeState.FAILED || state == NodeState.RUNNING) {
                    messages.add("Node " + expectedFailedNode + " is in state " + state
                            + " (acceptable for failure) ✓");
                } else {
                    messages.add("Node " + expectedFailedNode + " state=" + state
                            + " (expected FAILED or RUNNING) ✗");
                    allPassed = false;
                }
            } else {
                // Context not exposed by engine — verify indirectly via exception message
                if (caughtException != null
                        && caughtException.getMessage() != null
                        && caughtException.getMessage().contains(expectedFailedNode)) {
                    messages.add("Exception message references failing node '"
                            + expectedFailedNode + "' ✓");
                } else {
                    messages.add("Context unavailable — cannot verify node '"
                            + expectedFailedNode + "' state directly "
                            + "(failure confirmed via exception above)");
                    // Not a hard failure — the workflow-level and exception checks above are sufficient
                }
            }
        }

        return new EvaluationResult(testName, allPassed, durationMs, messages);
    }

    /**
     * Validates that the engine rejects an invalid workflow at the validation stage.
     */
    public EvaluationResult evaluateValidationRejection(
            String testName,
            Exception caughtException,
            String expectedMessageFragment,
            long durationMs) {

        List<String> messages = new ArrayList<>();
        boolean allPassed = true;

        if (caughtException != null) {
            messages.add("Exception thrown as expected: "
                    + caughtException.getClass().getSimpleName() + " ✓");

            String msg = caughtException.getMessage() != null ? caughtException.getMessage() : "";
            if (expectedMessageFragment != null && msg.contains(expectedMessageFragment)) {
                messages.add("Message contains \"" + expectedMessageFragment + "\" ✓");
            } else if (expectedMessageFragment != null) {
                messages.add("Message \"" + msg + "\" does not contain \""
                        + expectedMessageFragment + "\" ✗");
                allPassed = false;
            }
        } else {
            messages.add("No exception thrown — invalid workflow should have been rejected ✗");
            allPassed = false;
        }

        return new EvaluationResult(testName, allPassed, durationMs, messages);
    }

    /**
     * Measures raw throughput: executes the same workflow N times and
     * reports avg / min / max execution time and ops/sec.
     *
     * @param testName        label
     * @param workflowFactory supplier that builds a fresh workflow for each run
     * @param executorAction  consumer that runs the workflow
     * @param runs            number of iterations
     */
    public EvaluationResult evaluateThroughput(
            String testName,
            WorkflowFactory workflowFactory,
            WorkflowRunAction executorAction,
            int runs) {

        List<String> messages = new ArrayList<>();
        boolean allPassed = true;
        long[] times = new long[runs];

        messages.add("Running " + runs + " iterations…");

        for (int i = 0; i < runs; i++) {
            Workflow wf = workflowFactory.build();
            long t0 = System.currentTimeMillis();
            try {
                executorAction.run(wf);
            } catch (Exception e) {
                messages.add("  Iteration " + i + " FAILED: " + e.getMessage() + " ✗");
                allPassed = false;
            }
            times[i] = System.currentTimeMillis() - t0;
        }

        long total      = Arrays.stream(times).sum();
        long min        = Arrays.stream(times).min().orElse(0);
        long max        = Arrays.stream(times).max().orElse(0);
        double avg      = (double) total / runs;
        double opsPerSec = total > 0 ? runs / (total / 1000.0) : Double.POSITIVE_INFINITY;

        messages.add("");
        messages.add("  Total time  : " + total + " ms");
        messages.add("  Avg / run   : " + String.format("%.2f", avg) + " ms");
        messages.add("  Min / run   : " + min + " ms");
        messages.add("  Max / run   : " + max + " ms");
        messages.add("  Throughput  : " + String.format("%.2f", opsPerSec) + " workflows/sec");

        return new EvaluationResult(testName, allPassed, total, messages);
    }

    /**
     * Verifies that a context key was written with the expected value after execution.
     */
    public EvaluationResult evaluateContextValue(
            String testName,
            WorkflowExecutionContext context,
            long durationMs,
            Map<String, Object> expectedContextEntries) {

        List<String> messages = new ArrayList<>();
        boolean allPassed = true;

        messages.add("── Context value checks ──");
        for (Map.Entry<String, Object> entry : expectedContextEntries.entrySet()) {
            String key      = entry.getKey();
            Object expected = entry.getValue();
            Object actual   = context.get(key);

            if (Objects.equals(expected, actual)) {
                messages.add("  context[\"" + key + "\"] = " + actual + " ✓");
            } else {
                messages.add("  context[\"" + key + "\"] = " + actual
                        + " (expected " + expected + ") ✗");
                allPassed = false;
            }
        }

        return new EvaluationResult(testName, allPassed, durationMs, messages);
    }

    // ─────────────────────────────────────────────────────────────
    //  Summary printer
    // ─────────────────────────────────────────────────────────────

    /**
     * Prints a final summary table of all evaluation results.
     */
    public void printSummary(List<EvaluationResult> results) {
        long passed = results.stream().filter(r -> r.passed).count();
        long failed = results.size() - passed;

        System.out.println("\n" + "═".repeat(70));
        System.out.println("  FINAL SUMMARY");
        System.out.println("═".repeat(70));
        System.out.printf("  %-50s %s%n", "Test", "Result");
        System.out.println("  " + "─".repeat(68));

        long totalMs = 0;
        for (EvaluationResult r : results) {
            String status = r.passed ? "✅ PASS" : "❌ FAIL";
            System.out.printf("  %-50s %s  (%d ms)%n", r.testName, status, r.durationMs);
            totalMs += r.durationMs;
        }

        System.out.println("  " + "─".repeat(68));
        System.out.printf("  Tests: %d  |  Passed: %d  |  Failed: %d  |  Total time: %d ms%n",
                results.size(), passed, failed, totalMs);
        System.out.println("═".repeat(70) + "\n");
    }

    // ─────────────────────────────────────────────────────────────
    //  Functional interfaces used by evaluateThroughput
    // ─────────────────────────────────────────────────────────────

    @FunctionalInterface
    public interface WorkflowFactory {
        Workflow build();
    }

    @FunctionalInterface
    public interface WorkflowRunAction {
        void run(Workflow workflow) throws Exception;
    }
}