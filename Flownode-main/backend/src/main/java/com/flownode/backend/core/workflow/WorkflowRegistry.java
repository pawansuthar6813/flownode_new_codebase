package com.flownode.backend.core.workflow;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Holds workflow definitions in memory to allow async wake-up triggers to resolve the DAG structure.
 */
public class WorkflowRegistry {
    private final Map<String, Workflow> definitions = new ConcurrentHashMap<>();

    public void register(Workflow workflow) {
        definitions.put(workflow.getWorkflowId(), workflow);
    }

    public Workflow get(String workflowId) {
        return definitions.get(workflowId);
    }
}