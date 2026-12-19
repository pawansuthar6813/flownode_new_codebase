package com.flownode.backend.core.execution.coordination;

import java.util.HashSet;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Set;

/**
 * Drives the iterative worklist loop for SKIPPED state propagation.
 *
 * <p>Wraps a FIFO queue of node IDs pending skip evaluation.
 * A node may be enqueued multiple times (once per parent that
 * transitions to a terminal state), so this class deduplicates
 * in-flight entries to avoid redundant evaluations within a
 * single propagation pass.
 *
 * <p>Responsibilities:
 * <ul>
 *     <li>Accept seed nodes from the condition router.</li>
 *     <li>Accept re-enqueued children whenever a node is marked SKIPPED.</li>
 *     <li>Expose a single drain loop to {@link SkipPropagator}.</li>
 *     <li>Prevent the same node from being evaluated twice in the same
 *         propagation wave (in-flight deduplication).</li>
 * </ul>
 *
 * <p>This class is intentionally stateless between workflow executions.
 * A new instance must be created for each call to
 * {@link SkipPropagator#propagateSkip}.
 *
 * @since 3.0
 */
public class SkipWorklist {

    /**
     * FIFO queue of node IDs awaiting skip evaluation.
     */
    private final Queue<String> queue = new LinkedList<>();

    /**
     * Guards against re-enqueuing a node that is already
     * waiting in the queue. A node that was already evaluated
     * and marked SKIPPED will be caught by the state check
     * inside {@link SkipPropagator}, so it does not need to
     * be tracked here.
     */
    private final Set<String> inFlight = new HashSet<>();

    /**
     * Seeds the worklist with an initial node to evaluate.
     *
     * <p>Called by the condition router once per non-taken branch
     * edge, immediately after a condition node resolves.
     *
     * @param nodeId the first node on the skipped branch
     */
    public void seed(String nodeId) {
        enqueue(nodeId);
    }

    /**
     * Enqueues a child node for re-evaluation after one of its
     * parents has just been marked SKIPPED.
     *
     * <p>If the node is already waiting in the queue, the call
     * is silently ignored — the existing entry will cover it.
     *
     * @param nodeId child node to re-evaluate
     */
    public void enqueue(String nodeId) {
        if (inFlight.add(nodeId)) {
            queue.offer(nodeId);
        }
    }

    /**
     * Removes and returns the next node to evaluate.
     *
     * <p>The node is removed from the in-flight set so that it
     * can be re-enqueued later if another parent subsequently
     * transitions to SKIPPED.
     *
     * @return the next node ID, or {@code null} if the worklist
     *         is empty
     */
    public String poll() {
        String nodeId = queue.poll();
        if (nodeId != null) {
            inFlight.remove(nodeId);
        }
        return nodeId;
    }

    /**
     * Returns {@code true} if there are no nodes pending evaluation.
     *
     * @return true if the worklist is empty
     */
    public boolean isEmpty() {
        return queue.isEmpty();
    }
}