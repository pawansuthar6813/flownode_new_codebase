package com.flownode.backend.core.execution.coordination.tracking;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ExecutionTracker {
    private final Set<String> executedNodes;

    public ExecutionTracker() {
        this.executedNodes = ConcurrentHashMap.newKeySet();
    }

    public ExecutionTracker(Set<String> initialNodes) {
        this.executedNodes = ConcurrentHashMap.newKeySet();
        this.executedNodes.addAll(initialNodes);
    }

    public boolean isExecuted(String nodeId) {
        return executedNodes.contains(nodeId);
    }

    public boolean markExecuted(String nodeId) {
        return executedNodes.add(nodeId);
    }

    public void unmarkExecuted(String nodeId) {
        executedNodes.remove(nodeId);
    }

    public Set<String> getTrackedNodes() {
        return new HashSet<>(executedNodes);
    }
}