package com.flownode.backend.core.workflow;

public class Edge {

    private final String sourceNodeId;

    private final String targetNodeId;

    private final TransitionType transitionType;

    public Edge(String sourceNodeId,
                String targetNodeId,
                TransitionType transitionType) {

        this.sourceNodeId = sourceNodeId;
        this.targetNodeId = targetNodeId;
        this.transitionType = transitionType;
    }

    public String getSourceNodeId() {
        return sourceNodeId;
    }

    public String getTargetNodeId() {
        return targetNodeId;
    }

    public TransitionType getTransitionType() {
        return transitionType;
    }
}