import { useState } from 'react';
import { Play, Copy, RefreshCw, CheckCircle, XCircle } from 'lucide-react';
import DagViewer from '../components/DagViewer';
import JsonEditor, { defaultWorkflow } from '../components/JsonEditor';

export default function Playground() {
  const [activeTab, setActiveTab] = useState('editor');
  const [jsonValue, setJsonValue] = useState(defaultWorkflow);
  const [apiKey, setApiKey] = useState('');
  const [logs, setLogs] = useState([]);
  const [isExecuting, setIsExecuting] = useState(false);
  
  const handleCopy = () => {
    navigator.clipboard.writeText(jsonValue);
  };

  const handleExecute = async () => {
    setActiveTab('logs');
    setIsExecuting(true);
    setLogs(prev => [...prev, `[${new Date().toLocaleTimeString()}] Submitting workflow...`]);
    
    try {
      const parsedPayload = JSON.parse(jsonValue);
      
      const res = await fetch('http://localhost:8080/api/workflows', {
        method: 'POST',
        headers: {
          'Content-Type': 'application/json',
          'X-API-Key': apiKey || ''
        },
        body: JSON.stringify(parsedPayload)
      });
      
      const data = await res.json();
      
      if (res.ok) {
        setLogs(prev => [
          ...prev, 
          `[${new Date().toLocaleTimeString()}] HTTP 200 OK`,
          `Workflow Execution ID: ${data.data.workflowId}`,
          JSON.stringify(data.data, null, 2)
        ]);
      } else {
        setLogs(prev => [
          ...prev, 
          `[${new Date().toLocaleTimeString()}] HTTP ${res.status}`,
          `Error: ${data.error || 'Unknown error'}`
        ]);
      }
    } catch (e) {
      setLogs(prev => [...prev, `[${new Date().toLocaleTimeString()}] Execution Failed: ${e.message}`]);
    } finally {
      setIsExecuting(false);
    }
  };

  return (
    <div className="flex-1 flex flex-col p-6 h-[calc(100vh-80px)]">
      <div className="flex justify-between items-center mb-6">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Playground</h1>
          <p className="text-gray-400 mt-2">Build and test workflows interactively.</p>
        </div>
        <div className="flex gap-3 items-center">
          <input 
            type="password"
            placeholder="X-API-Key (Optional for local)"
            className="bg-[#121212] border border-surface-border rounded-md px-3 py-2 text-sm text-gray-200 outline-none focus:border-primary w-64"
            value={apiKey}
            onChange={e => setApiKey(e.target.value)}
          />
          <button onClick={handleCopy} className="glass hover:bg-white/5 px-4 py-2 rounded-md flex items-center gap-2 text-sm font-medium transition-colors">
            <Copy className="w-4 h-4" /> Copy JSON
          </button>
          <button 
            onClick={handleExecute}
            disabled={isExecuting}
            className="bg-primary disabled:opacity-50 hover:bg-primary-hover text-white shadow-lg shadow-primary/20 px-4 py-2 rounded-md flex items-center gap-2 text-sm font-medium transition-colors">
            {isExecuting ? <RefreshCw className="w-4 h-4 animate-spin" /> : <Play className="w-4 h-4" />}
            {isExecuting ? 'Executing...' : 'Execute'}
          </button>
        </div>
      </div>
      
      <div className="flex-1 grid grid-cols-1 lg:grid-cols-2 gap-6 h-full min-h-0">
        <div className="glass-card flex flex-col overflow-hidden">
          <div className="border-b border-surface-border p-3 flex gap-4">
            <button 
              className={`text-sm font-medium px-2 py-1 ${activeTab === 'editor' ? 'text-white border-b-2 border-primary' : 'text-gray-400 hover:text-gray-200'}`}
              onClick={() => setActiveTab('editor')}
            >
              JSON Definition
            </button>
            <button 
              className={`text-sm font-medium px-2 py-1 ${activeTab === 'logs' ? 'text-white border-b-2 border-primary' : 'text-gray-400 hover:text-gray-200'}`}
              onClick={() => setActiveTab('logs')}
            >
              Execution Logs
            </button>
          </div>
          <div className="flex-1 p-0 overflow-hidden relative">
            {activeTab === 'editor' ? (
              <JsonEditor value={jsonValue} onChange={setJsonValue} />
            ) : (
              <div className="p-4 font-mono text-xs text-gray-300 overflow-y-auto h-full flex flex-col gap-2 bg-[#1e1e1e]">
                {logs.length === 0 ? (
                  <div className="flex items-center gap-2 text-gray-500">
                    Waiting for execution...
                  </div>
                ) : (
                  logs.map((log, i) => (
                    <pre key={i} className="whitespace-pre-wrap">{log}</pre>
                  ))
                )}
              </div>
            )}
          </div>
        </div>
        
        <div className="glass-card overflow-hidden flex flex-col">
          <div className="border-b border-surface-border p-3">
            <span className="text-sm font-medium text-gray-300">DAG Visualization</span>
          </div>
          <div className="flex-1 bg-[#121212]">
            <DagViewer />
          </div>
        </div>
      </div>
    </div>
  );
}
