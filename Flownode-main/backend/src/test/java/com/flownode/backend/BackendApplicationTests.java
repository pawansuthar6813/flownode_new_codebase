package com.flownode.backend;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.engine.ConcurrentWorkflowExecutor;
import com.flownode.backend.core.execution.node.impl.condition.BooleanConditionNode;
import com.flownode.backend.core.execution.node.impl.lifecycle.EndNode;
import com.flownode.backend.core.execution.node.impl.lifecycle.StartNode;
import com.flownode.backend.core.execution.node.impl.task.ScriptTaskNode;
import com.flownode.backend.core.state.WorkflowState;
import com.flownode.backend.core.workflow.Workflow;
import com.flownode.backend.core.workflow.WorkflowRegistry;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class BackendApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void orchestratesBasicWorkflow() {
		ConcurrentWorkflowExecutor executor = ConcurrentWorkflowExecutor.create(2, 4, new WorkflowRegistry());
		try {
			Workflow wf = new Workflow("Sample-DAG", "wf-test-1");
			wf.addNode(new StartNode("start"));
			wf.setStartNodeId("start");
			wf.addNode(new ScriptTaskNode("check", ctx -> ctx.put("ok", true)));
			wf.addNode(new BooleanConditionNode("branch", "ok"));
			wf.addNode(new ScriptTaskNode("yes-task", ctx -> ctx.put("path", "yes")));
			wf.addNode(new ScriptTaskNode("no-task", ctx -> ctx.put("path", "no")));
			wf.addNode(new EndNode("end"));

			wf.addTransition("start", "check");
			wf.addTransition("check", "branch");
			wf.addConditionTransition("branch", "yes-task", "no-task");
			wf.addTransition("yes-task", "end");
			wf.addTransition("no-task", "end");

			WorkflowExecutionContext ctx = executor.submit(wf).join();
			assertEquals(WorkflowState.COMPLETED, wf.getWorkflowState());
			assertEquals("yes", ctx.get("path"));
			assertTrue(ctx.getExecutionOrder().contains("yes-task"));
		} finally {
			executor.shutdown();
		}
	}

}
