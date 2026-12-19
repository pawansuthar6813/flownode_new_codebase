package com.flownode.backend.core.execution.coordination.policy;

import com.flownode.backend.core.execution.coordination.snapshot.ResolutionSnapshot;

/**
 * Resolution policy requiring every parent node to
 * reach COMPLETED state before execution.
 *
 * @since 2.0
 */
public class AllCompletedPolicy implements ResolutionPolicy {

    @Override
    public boolean isReady(ResolutionSnapshot snapshot) {

        return snapshot.getCompletedParents()
                == snapshot.getTotalParents();

    }
}