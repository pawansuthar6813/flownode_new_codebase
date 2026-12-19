package com.flownode.backend.core.execution.node.impl.task;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;

public class ManualApprovalTaskNode extends TaskNode{

    public ManualApprovalTaskNode(String nodeId) {
        super("MANAUAL_APPROVAL_TASK_NODE", nodeId);
    }

    @Override
    protected void process(WorkflowExecutionContext context) {

        System.out.println("Waiting for manual approval...");

        // Simulated approval
        context.put("approved", true);
    }
}
