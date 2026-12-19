package com.flownode.backend.core.execution.engine;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.coordination.JoinReadinessEvaluator;
import com.flownode.backend.core.execution.routing.NodeRouter;
import com.flownode.backend.core.workflow.Workflow;
import com.flownode.backend.core.workflow.WorkflowRegistry;
import com.flownode.backend.core.workflow.validation.WorkflowValidator;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ConcurrentWorkflowExecutor {
    private final ExecutorService workflowThreadPool;
    private final ConcurrentNodeExecutor concurrentNodeExecutor;
    private final WorkflowValidator workflowValidator;
    private final WorkflowRegistry workflowRegistry;
    private EngineServices engineServices;

    public ConcurrentWorkflowExecutor(
            ExecutorService workflowThreadPool,
            ConcurrentNodeExecutor concurrentNodeExecutor,
            WorkflowValidator workflowValidator,
            WorkflowRegistry workflowRegistry) {
        this.workflowThreadPool = workflowThreadPool;
        this.concurrentNodeExecutor = concurrentNodeExecutor;
        this.workflowValidator = workflowValidator;
        this.workflowRegistry = workflowRegistry;
    }

    public static ConcurrentWorkflowExecutor create(int workflowParallelism, int nodeParallelism,
                                                    WorkflowRegistry registry) {
        return new ConcurrentWorkflowExecutor(
                Executors.newFixedThreadPool(workflowParallelism),
                new ConcurrentNodeExecutor(
                        new NodeExecutor(),
                        new NodeRouter(new JoinReadinessEvaluator()),
                        nodeParallelism
                ),
                new WorkflowValidator(),
                registry
        );
    }

    public void setEngineServices(EngineServices engineServices) {
        this.engineServices = engineServices;
    }

    public CompletableFuture<WorkflowExecutionContext> submit(Workflow workflow) {
        workflowValidator.validate(workflow);
        workflowRegistry.register(workflow);
        return CompletableFuture.supplyAsync(
                () -> concurrentNodeExecutor.execute(workflow, engineServices),
                workflowThreadPool
        );
    }

    public void executeAll(Workflow... workflows) {
        CompletableFuture<?>[] futures = new CompletableFuture[workflows.length];
        for (int i = 0; i < workflows.length; i++) {
            futures[i] = submit(workflows[i]);
        }
        CompletableFuture.allOf(futures).join();
    }

    public void shutdown() {
        workflowThreadPool.shutdown();
        concurrentNodeExecutor.shutdown();
        try {
            if (!workflowThreadPool.awaitTermination(60, TimeUnit.SECONDS)) {
                workflowThreadPool.shutdownNow();
            }
        } catch (InterruptedException e) {
            workflowThreadPool.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}