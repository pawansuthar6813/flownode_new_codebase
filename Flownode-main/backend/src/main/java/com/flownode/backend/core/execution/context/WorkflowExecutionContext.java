package com.flownode.backend.core.execution.context;

import com.flownode.backend.core.state.NodeState;
import com.flownode.backend.core.execution.engine.EngineServices;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * The shared blackboard for a workflow execution, now including trace context
 * for distributed observability.
 */
public class WorkflowExecutionContext {
    private final String workflowId;
    private EngineServices engineServices;

    private final Map<String, Object> data = new ConcurrentHashMap<>();
    private final Map<String, NodeState> nodeStates = new ConcurrentHashMap<>();
    private final Map<String, Boolean> conditionResults = new ConcurrentHashMap<>();
    private final Map<String, String> traceContext = new ConcurrentHashMap<>();

    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private final Map<String, List<NodeFailureRecord>> failureRecords = new ConcurrentHashMap<>();
    private final List<String> executionOrder = new CopyOnWriteArrayList<>();

    public WorkflowExecutionContext(String workflowId) {
        this.workflowId = workflowId;
    }

    public void setEngineServices(EngineServices engineServices) { this.engineServices = engineServices; }
    public EngineServices getEngineServices() { return engineServices; }

    public void put(String key, Object val) { data.put(key, val); }
    public Object get(String key) { return data.get(key); }
    public boolean contains(String key) { return data.containsKey(key); }
    public Map<String, Object> getAll() { return Collections.unmodifiableMap(data); }

    public void setNodeState(String nodeId, NodeState state) { nodeStates.put(nodeId, state); }
    public NodeState getNodeState(String nodeId) { return nodeStates.getOrDefault(nodeId, NodeState.CREATED); }

    public void setConditionResult(String nodeId, boolean result) { conditionResults.put(nodeId, result); }
    public boolean getConditionResult(String nodeId) {
        Boolean result = conditionResults.get(nodeId);
        if (result == null) {
            throw new RuntimeException("Condition result not found for node : " + nodeId);
        }
        return result;
    }

    public void setTraceContext(Map<String, String> traceContext) { this.traceContext.putAll(traceContext); }
    public Map<String, String> getTraceContext() { return Collections.unmodifiableMap(traceContext); }

    public boolean isCancelled() { return cancelled.get(); }
    public void cancel() { cancelled.set(true); }
    public void resetCancellation() { cancelled.set(false); }

    public void addFailureRecord(String nodeId, NodeFailureRecord record) {
        failureRecords.computeIfAbsent(nodeId, k -> new CopyOnWriteArrayList<>()).add(record);
    }

    public List<NodeFailureRecord> getFailureRecords(String nodeId) {
        return failureRecords.getOrDefault(nodeId, Collections.emptyList());
    }

    public void recordExecution(String nodeId) { executionOrder.add(nodeId); }
    public List<String> getExecutionOrder() { return Collections.unmodifiableList(executionOrder); }
    public String getWorkflowId() { return workflowId; }

    // --- Persistence Exporters and Importers ---

    public Map<String, Object> exportData() { return new HashMap<>(data); }
    public Map<String, NodeState> exportNodeStates() { return new HashMap<>(nodeStates); }
    public Map<String, Boolean> exportConditionResults() { return new HashMap<>(conditionResults); }
    public Map<String, String> exportTraceContext() { return new HashMap<>(traceContext); }

    public void importData(Map<String, Object> state) { if (state != null) data.putAll(state); }
    public void importNodeStates(Map<String, NodeState> state) { if (state != null) nodeStates.putAll(state); }
    public void importConditionResults(Map<String, Boolean> state) { if (state != null) conditionResults.putAll(state); }
    public void importTraceContext(Map<String, String> context) { if (context != null) traceContext.putAll(context); }
}