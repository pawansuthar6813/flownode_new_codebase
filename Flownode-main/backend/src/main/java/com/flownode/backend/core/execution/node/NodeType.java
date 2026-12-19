package com.flownode.backend.core.execution.node;

/**
 * Represents the logical type of a workflow node.
 *
 * <p>NodeType is used by the workflow engine to determine
 * execution behavior without relying on Java inheritance
 * checks such as {@code instanceof}.
 *
 * <p>Each concrete node declares exactly one NodeType.
 *
 * <p>Future versions may introduce additional node types
 * such as:
 * <ul>
 *     <li>SWITCH</li>
 *     <li>EVENT</li>
 *     <li>SUB_WORKFLOW</li>
 *     <li>PARALLEL_GATEWAY</li>
 *     <li>HUMAN_TASK</li>
 * </ul>
 *
 * @since 2.0
 */
public enum NodeType {

    /**
     * Entry point of a workflow.
     */
    START,

    /**
     * Terminal node of a workflow.
     */
    END,

    /**
     * Executes business logic.
     */
    TASK,

    /**
     * Evaluates a condition and routes execution.
     */
    CONDITION,

    /**
     * Suspends execution for a specified duration.
     */
    DELAY,

    FALLBACK,

    SIGNAL,
    
    AI_TOOL,
    
    AI_DECISION

}