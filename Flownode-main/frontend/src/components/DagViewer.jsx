import { useCallback } from 'react';
import {
  ReactFlow,
  MiniMap,
  Controls,
  Background,
  useNodesState,
  useEdgesState,
  addEdge,
  Panel
} from '@xyflow/react';
import '@xyflow/react/dist/style.css';

const initialNodes = [
  { id: '1', position: { x: 50, y: 50 }, data: { label: 'Start Node' }, type: 'input' },
  { id: '2', position: { x: 50, y: 150 }, data: { label: 'AI Planner' } },
  { id: '3', position: { x: 50, y: 250 }, data: { label: 'Execute Task' }, type: 'output' },
];

const initialEdges = [
  { id: 'e1-2', source: '1', target: '2', animated: true },
  { id: 'e2-3', source: '2', target: '3', animated: true },
];

export default function DagViewer() {
  const [nodes, setNodes, onNodesChange] = useNodesState(initialNodes);
  const [edges, setEdges, onEdgesChange] = useEdgesState(initialEdges);

  const onConnect = useCallback((params) => setEdges((eds) => addEdge(params, eds)), [setEdges]);

  return (
    <div style={{ width: '100%', height: '100%' }}>
      <ReactFlow
        nodes={nodes}
        edges={edges}
        onNodesChange={onNodesChange}
        onEdgesChange={onEdgesChange}
        onConnect={onConnect}
        fitView
        className="dark-theme"
      >
        <Controls />
        <Background color="#333" gap={16} />
        <Panel position="top-right" className="bg-black/50 p-2 rounded-md border border-white/10 text-xs">
          Interactive View
        </Panel>
      </ReactFlow>
    </div>
  );
}
