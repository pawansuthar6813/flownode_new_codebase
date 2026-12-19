package com.flownode.backend.core.execution.coordination.policy;

import com.flownode.backend.core.execution.coordination.snapshot.ResolutionSnapshot;

/**
 * Defines how a workflow node determines whether its parent
 * nodes have reached a sufficient resolution state to allow
 * execution.
 *
 * <p>Implementations evaluate an immutable ResolutionSnapshot
 * rather than traversing the workflow graph directly.
 *
 * @since 2.0
 */
public interface ResolutionPolicy {

    /**
     * Determines whether execution may proceed.
     *
     * @param snapshot parent resolution snapshot
     * @return true if execution is allowed
     */
    boolean isReady(ResolutionSnapshot snapshot);

}
