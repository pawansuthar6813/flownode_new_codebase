package com.flownode.backend.core.execution.node.impl.task;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.NodeType;

import java.util.function.Consumer;

public class ScriptTaskNode extends TaskNode {

    private Consumer<WorkflowExecutionContext> script;

    public ScriptTaskNode(String nodeId, Consumer<WorkflowExecutionContext> script) {
        super("SCRIPT_TASK_NODE", nodeId);
        this.script = script;
    }

    @Override
    protected void process(WorkflowExecutionContext context) {
        script.accept(context);
    }
}
