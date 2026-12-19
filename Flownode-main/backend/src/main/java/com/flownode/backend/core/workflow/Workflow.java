package com.flownode.backend.core.workflow;

import com.flownode.backend.core.execution.engine.WorkflowFailurePolicy;
import com.flownode.backend.core.execution.node.Node;
import com.flownode.backend.core.state.WorkflowState;

import java.util.*;

public class Workflow {
    private String workflowName;
    private final String workflowId;
    private volatile WorkflowState workflowState;
    private String startNodeId;

    private WorkflowFailurePolicy failurePolicy = WorkflowFailurePolicy.FAIL_FAST;

    private final Map<String, Node> nodes = new HashMap<>();
    private final Map<String, List<Edge>> edges = new HashMap<>();
    private final Map<String, List<String>> parentMap = new HashMap<>();

    public Workflow(String workflowName, String workflowId) {
        this.workflowName = workflowName;
        this.workflowId = workflowId;
        this.workflowState = WorkflowState.CREATED;
    }

    public void addNode(Node node) { nodes.put(node.getNodeId(), node); }

    public void addTransition(String fromNodeId, String toNodeId) {
        Edge edge = new Edge(fromNodeId, toNodeId, TransitionType.NORMAL);
        edges.computeIfAbsent(fromNodeId, k -> new ArrayList<>()).add(edge);
        parentMap.computeIfAbsent(toNodeId, k -> new ArrayList<>()).add(fromNodeId);
    }

    public void addConditionTransition(String conditionNodeId, String trueNodeId, String falseNodeId) {
        edges.computeIfAbsent(conditionNodeId, k -> new ArrayList<>())
                .add(new Edge(conditionNodeId, trueNodeId, TransitionType.CONDITION_TRUE));
        edges.computeIfAbsent(conditionNodeId, k -> new ArrayList<>())
                .add(new Edge(conditionNodeId, falseNodeId, TransitionType.CONDITION_FALSE));

        parentMap.computeIfAbsent(trueNodeId, k -> new ArrayList<>()).add(conditionNodeId);
        parentMap.computeIfAbsent(falseNodeId, k -> new ArrayList<>()).add(conditionNodeId);
    }

    public Optional<Node> getNode(String nodeId) { return Optional.ofNullable(nodes.get(nodeId)); }
    public Map<String, Node> getAllNodes() { return Collections.unmodifiableMap(nodes); }
    public List<Edge> getOutgoingEdges(String nodeId) { return edges.getOrDefault(nodeId, Collections.emptyList()); }
    public List<String> getParentNodeIds(String nodeId) { return parentMap.getOrDefault(nodeId, Collections.emptyList()); }

    public WorkflowState getWorkflowState() { return workflowState; }
    public void setWorkflowState(WorkflowState workflowState) { this.workflowState = workflowState; }

    public String getWorkflowId() { return workflowId; }
    public String getWorkflowName() { return workflowName; }
    public void setWorkflowName(String workflowName) { this.workflowName = workflowName; }

    public String getStartNodeId() { return startNodeId; }
    public void setStartNodeId(String startNodeId) { this.startNodeId = startNodeId; }

    public WorkflowFailurePolicy getFailurePolicy() { return failurePolicy; }
    public void setFailurePolicy(WorkflowFailurePolicy failurePolicy) { this.failurePolicy = failurePolicy; }
}