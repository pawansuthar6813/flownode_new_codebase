package com.flownode.backend.core.execution.coordination.snapshot;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.workflow.Workflow;

/**
 * Builds an immutable ResolutionSnapshot for a workflow node.
 *
 * <p>This component is responsible for inspecting the current
 * execution state of all parent nodes and aggregating their
 * resolution statistics into a ResolutionSnapshot.
 *
 * <p>All graph traversal logic is centralized here so that
 * ResolutionPolicy implementations remain simple and only
 * evaluate the snapshot.
 *
 * @since 2.0
 */
public class ResolutionSnapshotBuilder {

    /**
     * Builds a snapshot for the specified node.
     *
     * @param nodeId workflow node
     * @param workflow workflow definition
     * @param context execution context
     * @return immutable snapshot
     */
    public ResolutionSnapshot build(
            String nodeId,
            Workflow workflow,
            WorkflowExecutionContext context) {

        int total = 0;
        int completed = 0;
        int failed = 0;
        int skipped = 0;
        int pending = 0;

        for (String parentId : workflow.getParentNodeIds(nodeId)) {

            total++;

            NodeState state = context.getNodeState(parentId);

            switch (state) {

                case COMPLETED:
                    completed++;
                    break;

                case FAILED:
                    failed++;
                    break;

                case SKIPPED:
                    skipped++;
                    break;

                default:
                    pending++;
            }
        }

        return new ResolutionSnapshot(
                total,
                completed,
                failed,
                skipped,
                pending
        );
    }
}
