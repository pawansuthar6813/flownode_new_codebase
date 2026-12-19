package com.flownode.backend.core.execution.coordination.tracking;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ScheduledNodeTracker {
    private final Set<String> scheduledNodes;

    public ScheduledNodeTracker() {
        this.scheduledNodes = ConcurrentHashMap.newKeySet();
    }

    public ScheduledNodeTracker(Set<String> initialNodes) {
        this.scheduledNodes = ConcurrentHashMap.newKeySet();
        this.scheduledNodes.addAll(initialNodes);
    }

    public boolean isScheduled(String nodeId) {
        return scheduledNodes.contains(nodeId);
    }

    public boolean markScheduled(String nodeId) {
        return scheduledNodes.add(nodeId);
    }

    public Set<String> getTrackedNodes() {
        return new HashSet<>(scheduledNodes);
    }
}