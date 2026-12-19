package com.flownode.backend.core.workflow.validation;

import com.flownode.backend.core.workflow.Edge;
import com.flownode.backend.core.workflow.Workflow;

import java.util.HashSet;
import java.util.Set;

/**
 * Validates workflow definitions before execution.
 *
 * <p>This validator ensures that a workflow graph is structurally valid
 * and safe to execute.
 *
 * <p>Validation includes:
 * <ul>
 *     <li>Workflow existence.</li>
 *     <li>Start node existence.</li>
 *     <li>Target node existence.</li>
 *     <li>Cycle detection.</li>
 * </ul>
 *
 * @since 2.0
 */
public class WorkflowValidator {


    /**
     * Performs all workflow validations.
     *
     * @param workflow workflow to validate
     * @throws IllegalArgumentException if validation fails
     */

    public void validate(Workflow workflow) {

        validateWorkflowExists(workflow);

        validateStartNode(workflow);

        validateEdges(workflow);

        validateNoCycles(workflow);

        validateReachability(workflow);
    }


    /**
     * Ensures workflow is not null.
     */

    private void validateWorkflowExists(Workflow workflow) {

        if (workflow == null) {
            throw new IllegalArgumentException(
                    "Workflow cannot be null"
            );
        }
    }


    /**
     * Ensures start node exists and is registered.
     */

    private void validateStartNode(Workflow workflow) {

        String startNodeId = workflow.getStartNodeId();

        if (startNodeId == null) {
            throw new IllegalArgumentException(
                    "Start node is not defined"
            );
        }

        if (workflow.getNode(startNodeId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Start node does not exist : " + startNodeId
            );
        }
    }


    /**
     * Ensures every edge points to an existing node.
     */

    private void validateEdges(Workflow workflow) {

        for (String nodeId : workflow.getAllNodes().keySet()) {

            for (Edge edge : workflow.getOutgoingEdges(nodeId)) {

                String targetNodeId = edge.getTargetNodeId();

                if (workflow.getNode(targetNodeId).isEmpty()) {

                    throw new IllegalArgumentException(
                            "Edge points to non-existing node : "
                                    + targetNodeId
                    );
                }
            }
        }
    }



    /**
     * Ensures workflow graph is acyclic.
     */

    private void validateNoCycles(Workflow workflow) {

        Set<String> visited = new HashSet<>();

        Set<String> recursionStack = new HashSet<>();

        dfs(
                workflow.getStartNodeId(),
                workflow,
                visited,
                recursionStack
        );
    }


    /**
     * DFS-based cycle detection.
     */

    private void dfs(
            String currentNodeId,
            Workflow workflow,
            Set<String> visited,
            Set<String> recursionStack) {

        if (recursionStack.contains(currentNodeId)) {

            throw new IllegalArgumentException(
                    "Cycle detected involving node : "
                            + currentNodeId
            );
        }

        if (visited.contains(currentNodeId)) {
            return;
        }

        visited.add(currentNodeId);

        recursionStack.add(currentNodeId);

        for (Edge edge : workflow.getOutgoingEdges(currentNodeId)) {

            dfs(
                    edge.getTargetNodeId(),
                    workflow,
                    visited,
                    recursionStack
            );
        }

        recursionStack.remove(currentNodeId);
    }


    /**
     * Ensures every node is reachable from the start node.
     */

    private void validateReachability(Workflow workflow) {

        Set<String> reachableNodes = new HashSet<>();

        collectReachableNodes(
                workflow.getStartNodeId(),
                workflow,
                reachableNodes
        );

        for (String nodeId : workflow.getAllNodes().keySet()) {

            if (!reachableNodes.contains(nodeId)) {

                throw new IllegalArgumentException(
                        "Orphan node detected : " + nodeId
                );
            }
        }
    }



    /**
     * Collects all nodes reachable from the start node.
     */

    private void collectReachableNodes(
            String currentNodeId,
            Workflow workflow,
            Set<String> reachableNodes) {

        if (reachableNodes.contains(currentNodeId)) {
            return;
        }

        reachableNodes.add(currentNodeId);

        for (Edge edge : workflow.getOutgoingEdges(currentNodeId)) {

            collectReachableNodes(
                    edge.getTargetNodeId(),
                    workflow,
                    reachableNodes
            );
        }
    }

}

