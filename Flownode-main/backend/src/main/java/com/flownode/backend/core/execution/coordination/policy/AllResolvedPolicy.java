package com.flownode.backend.core.execution.coordination.policy;

import com.flownode.backend.core.execution.coordination.snapshot.ResolutionSnapshot;

/**
 * Resolution policy requiring every parent node
 * to reach a terminal state before execution.
 *
 * @since 2.0
 */
public class AllResolvedPolicy implements ResolutionPolicy {

    @Override
    public boolean isReady(ResolutionSnapshot snapshot) {

        return snapshot.getResolvedParents()
                == snapshot.getTotalParents();

    }
}