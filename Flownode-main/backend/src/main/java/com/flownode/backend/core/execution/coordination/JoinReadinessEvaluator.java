package com.flownode.backend.core.execution.coordination;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.coordination.policy.AllResolvedPolicy;
import com.flownode.backend.core.execution.coordination.policy.ResolutionPolicy;
import com.flownode.backend.core.execution.coordination.snapshot.ResolutionSnapshot;
import com.flownode.backend.core.execution.coordination.snapshot.ResolutionSnapshotBuilder;
import com.flownode.backend.core.workflow.Workflow;

/**
 * Determines whether a workflow node is ready for execution.
 *
 * <p>Builds a {@link ResolutionSnapshot} describing the current state
 * of all parent nodes and delegates the readiness decision to a
 * {@link ResolutionPolicy} implementation.
 *
 * <p>The default policy is {@link AllResolvedPolicy}, which requires
 * every parent to have reached a terminal state (COMPLETED, FAILED,
 * or SKIPPED) before the node is considered ready. This correctly
 * handles join nodes that sit downstream of both active and skipped
 * branches.
 *
 * @since 2.0
 */
public class JoinReadinessEvaluator {

    private final ResolutionPolicy resolutionPolicy;

    private final ResolutionSnapshotBuilder snapshotBuilder;

    /**
     * Constructs a JoinReadinessEvaluator with the default
     * {@link AllResolvedPolicy}.
     */
    public JoinReadinessEvaluator() {
        this(new AllResolvedPolicy());
    }

    /**
     * Constructs a JoinReadinessEvaluator with a custom resolution policy.
     *
     * @param resolutionPolicy policy that decides when a node is ready
     */
    public JoinReadinessEvaluator(ResolutionPolicy resolutionPolicy) {
        this.resolutionPolicy = resolutionPolicy;
        this.snapshotBuilder = new ResolutionSnapshotBuilder();
    }

    /**
     * Returns true if the node is ready for execution according to
     * the configured resolution policy.
     *
     * @param nodeId   node to evaluate
     * @param workflow workflow definition
     * @param context  execution context holding current parent states
     * @return true if the node may be scheduled
     */
    public boolean isReady(
            String nodeId,
            Workflow workflow,
            WorkflowExecutionContext context) {

        ResolutionSnapshot snapshot =
                snapshotBuilder.build(
                        nodeId,
                        workflow,
                        context
                );

        return resolutionPolicy.isReady(snapshot);
    }
}