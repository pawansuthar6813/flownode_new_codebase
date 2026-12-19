package com.flownode.backend.core.execution.node.impl.condition;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;
import org.springframework.ai.chat.client.ChatClient;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiDecisionNode extends BaseNode {
    private final String promptTemplate;
    private final ChatClient chatClient;

    public AiDecisionNode(String nodeId, String promptTemplate, ChatClient chatClient) {
        super("AI_DECISION", nodeId, NodeType.AI_DECISION);
        this.promptTemplate = promptTemplate;
        this.chatClient = chatClient;
    }

    @Override
    public NodeType getNodeType() {
        return nodeType;
    }

    @Override
    protected void process(WorkflowExecutionContext context) {
        String prompt = resolveTemplate(promptTemplate, context) + "\nRespond with only YES or NO.";
        String answer = chatClient.prompt().user(prompt).call().content();
        boolean result = answer != null && answer.trim().toUpperCase().startsWith("Y");
        context.setConditionResult(nodeId, result);
    }

    private String resolveTemplate(String template, WorkflowExecutionContext context) {
        if (template == null) return "";
        String result = template;
        Pattern pattern = Pattern.compile("\\{\\{([^}]+)}}");
        Matcher matcher = pattern.matcher(template);
        while (matcher.find()) {
            String key = matcher.group(1).trim();
            Object value = context.get(key);
            result = result.replace("{{" + matcher.group(1) + "}}", value != null ? value.toString() : "");
        }
        return result;
    }
}
