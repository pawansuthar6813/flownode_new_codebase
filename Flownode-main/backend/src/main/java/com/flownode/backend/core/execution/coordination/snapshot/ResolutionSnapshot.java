package com.flownode.backend.core.execution.coordination.snapshot;

/**
 * Immutable snapshot describing the current
 * resolution status of all parent nodes for a
 * particular workflow node.
 *
 * <p>This snapshot is constructed once by
 * ResolutionSnapshotBuilder and consumed by
 * ResolutionPolicy implementations.
 *
 * <p>Policies should not inspect the workflow
 * graph directly. Instead, they evaluate this
 * snapshot.
 *
 * <p>This class is immutable and therefore
 * thread-safe, making it suitable for future
 * parallel workflow execution.
 *
 * @since 2.0
 */
public final class ResolutionSnapshot {

    /**
     * Total number of parent nodes.
     */
    private final int totalParents;

    /**
     * Number of parents in COMPLETED state.
     */
    private final int completedParents;

    /**
     * Number of parents in FAILED state.
     */
    private final int failedParents;

    /**
     * Number of parents in SKIPPED state.
     */
    private final int skippedParents;

    /**
     * Number of parents still unresolved.
     */
    private final int pendingParents;

    /**
     * Creates an immutable resolution snapshot.
     *
     * @param totalParents total parent count
     * @param completedParents completed parent count
     * @param failedParents failed parent count
     * @param skippedParents skipped parent count
     * @param pendingParents unresolved parent count
     */
    public ResolutionSnapshot(
            int totalParents,
            int completedParents,
            int failedParents,
            int skippedParents,
            int pendingParents) {

        this.totalParents = totalParents;
        this.completedParents = completedParents;
        this.failedParents = failedParents;
        this.skippedParents = skippedParents;
        this.pendingParents = pendingParents;
    }

    /**
     * Returns the total number of parent nodes.
     */
    public int getTotalParents() {
        return totalParents;
    }

    /**
     * Returns the number of completed parents.
     */
    public int getCompletedParents() {
        return completedParents;
    }

    /**
     * Returns the number of failed parents.
     */
    public int getFailedParents() {
        return failedParents;
    }

    /**
     * Returns the number of skipped parents.
     */
    public int getSkippedParents() {
        return skippedParents;
    }

    /**
     * Returns the number of unresolved parents.
     */
    public int getPendingParents() {
        return pendingParents;
    }

    /**
     * Returns the number of resolved parents.
     *
     * <p>A resolved parent is one that has reached
     * a terminal state (COMPLETED, FAILED or SKIPPED).
     *
     * @return resolved parent count
     */
    public int getResolvedParents() {
        return completedParents + failedParents + skippedParents;
    }
}
