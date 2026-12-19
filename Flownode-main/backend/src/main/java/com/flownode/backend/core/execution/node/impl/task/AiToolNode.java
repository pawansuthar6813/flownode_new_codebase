package com.flownode.backend.core.execution.node.impl.task;

import com.flownode.backend.core.execution.context.WorkflowExecutionContext;
import com.flownode.backend.core.execution.node.BaseNode;
import com.flownode.backend.core.execution.node.NodeType;
import org.springframework.ai.chat.client.ChatClient;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class AiToolNode extends BaseNode {
    private final String promptTemplate;
    private final String outputKey;
    private final ChatClient chatClient;

    public AiToolNode(String nodeId, String promptTemplate, String outputKey, ChatClient chatClient) {
        super("AI_TOOL", nodeId, NodeType.AI_TOOL);
        this.promptTemplate = promptTemplate;
        this.outputKey = outputKey;
        this.chatClient = chatClient;
    }

    @Override
    public NodeType getNodeType() {
        return nodeType;
    }

    @Override
    protected void process(WorkflowExecutionContext context) {
        String prompt = resolveTemplate(promptTemplate, context);
        String result = chatClient.prompt().user(prompt).call().content();
        context.put(outputKey, result);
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
