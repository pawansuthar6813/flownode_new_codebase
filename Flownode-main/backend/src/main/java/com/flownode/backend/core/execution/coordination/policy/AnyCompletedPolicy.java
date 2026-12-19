package com.flownode.backend.core.execution.coordination.policy;

import com.flownode.backend.core.execution.coordination.snapshot.ResolutionSnapshot;

/**
 * Resolution policy allowing execution when any
 * parent node reaches COMPLETED state.
 *
 * @since 2.0
 */
public class AnyCompletedPolicy implements ResolutionPolicy {

    @Override
    public boolean isReady(ResolutionSnapshot snapshot) {

        return snapshot.getCompletedParents() > 0;

    }
}