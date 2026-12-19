import Editor from '@monaco-editor/react';

export const defaultWorkflow = `{
  "id": "workflow_1",
  "name": "Competitor Analysis Agent",
  "startNodeId": "node_1",
  "nodes": [
    {
      "id": "node_1",
      "type": "AI_TOOL",
      "promptTemplate": "Analyze the top 3 competitors for Flownode.",
      "outputKey": "competitors"
    }
  ],
  "transitions": []
}`;

export default function JsonEditor({ value, onChange }) {
  return (
    <div className="w-full h-full">
      <Editor
        height="100%"
        defaultLanguage="json"
        value={value}
        onChange={onChange}
        theme="vs-dark"
        options={{
          minimap: { enabled: false },
          fontSize: 14,
          formatOnPaste: true,
          padding: { top: 16 },
          scrollBeyondLastLine: false,
          fontFamily: "'JetBrains Mono', 'Fira Code', monospace"
        }}
      />
    </div>
  );
}
