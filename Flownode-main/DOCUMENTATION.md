# Flownode: End-User Documentation

Welcome to **Flownode**! This document is designed to help you understand what Flownode is, why it was built, and exactly how you can use it to supercharge your daily tasks with Artificial Intelligence.

---

## 👁️ The Vision

In today's fast-paced digital world, AI is incredibly powerful, but interacting with AI is often limited to simple back-and-forth chatbots (like ChatGPT). 

**The vision of Flownode is to move beyond the chatbox.** 

Flownode allows you to build **Autonomous AI Workflows**. Instead of asking an AI to do one thing, you can design a chain of events where the AI gathers data, makes a decision, branches into different paths based on that decision, and executes final actions—all completely autonomously. We believe AI should be a worker that follows your custom processes, not just an assistant that answers questions.

---

## 🎯 What is this Application For?

Flownode is an **Agentic Workflow Orchestrator**. You use it when you have a complex, multi-step process that you want to automate using AI. 

**Common Use Cases:**
1. **Automated Competitor Analysis:** An AI agent searches the web for your top 3 competitors, another agent reads their websites to summarize their pricing, and a final node compiles a competitive analysis report.
2. **Customer Support Routing:** A workflow reads an incoming customer email. An AI decision node determines if the email is a refund request or a technical issue, and automatically routes it to the correct department.
3. **Content Generation Pipelines:** Give the workflow a single topic. Node 1 generates an outline. Node 2 writes a blog post. Node 3 translates the blog post into Spanish.

---

## ✨ Key Features

- **Visual Workflow Execution:** See your logic visually represented as a DAG (Directed Acyclic Graph).
- **100% Local & Private AI:** Flownode natively hooks into local LLMs (Large Language Models) via Ollama. Your sensitive company data never leaves your computer.
- **Dynamic AI Decision Making:** Use `AI_DECISION` nodes to let the AI dynamically choose the next step in a workflow based on context.
- **Enterprise-Grade Security:** Generate your own secure API keys to protect your workflows from unauthorized execution.
- **Interactive Playground:** Build, execute, and debug your JSON workflows directly in your browser.

---

## 🛠️ Technologies Used

While you don't need to be a programmer to use the UI, here is the technology powering your workflows:
- **Java & Spring Boot:** The rock-solid, high-performance engine executing the workflow nodes.
- **Spring AI:** The bridge that connects the Java engine to state-of-the-art AI models.
- **React & TailwindCSS:** The beautiful, fast, glass-themed user interface you interact with.
- **Docker:** Containerization technology that ensures Flownode runs perfectly on any machine, every single time.

---

## 📖 How to Use Flownode

Follow these steps to build and execute your first AI Workflow!

### Step 1: Generate an API Key
To keep your workflows secure, the execution engine requires a secure key.
1. Open the Flownode UI in your browser and click on **API Keys** in the top navigation bar.
2. Enter a descriptive name (e.g., `My First Key`) and click **Generate Key**.
3. **Important:** Copy the generated `sk_live_...` key. This is the only time you will see it!

### Step 2: Navigate to the Playground
1. Click on **Playground** in the top navigation bar.
2. The Playground is divided into two sections: The **JSON Definition Editor** on the left, and the **DAG Visualization** on the right.
3. Paste your API Key into the `X-API-Key` input box located at the top right of the page.

### Step 3: Define a Workflow
Workflows are written in a simple JSON format. A workflow consists of "Nodes" (steps) and "Transitions" (arrows between steps).

Here is a simple example you can paste into the editor:

```json
{
  "name": "Simple Translation Flow",
  "startNodeId": "node_1",
  "nodes": [
    {
      "id": "node_1",
      "type": "AI_TOOL",
      "promptTemplate": "Translate the following word to French: Apple",
      "outputKey": "french_translation"
    }
  ],
  "transitions": []
}
```

### Step 4: Execute!
1. With your JSON defined and your API Key pasted in the input box, click the glowing **Execute** button.
2. The UI will automatically switch to the **Execution Logs** tab.
3. You will see a live stream of the system contacting the AI, processing your prompt, and returning the final result (e.g., "Pomme").

### Step 5: Advanced (Adding AI Decisions)
You can let the AI make choices that dictate the flow of the application. Change a node's type to `"AI_DECISION"` and define a `conditionKey`. Based on whether the AI evaluates the context as true or false, the workflow will traverse down a different path!

Explore the integrated **Docs** page in the UI to see the full list of Node Types and API capabilities. Happy automating!
