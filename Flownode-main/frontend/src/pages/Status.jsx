import { Activity, Server, Database, Cpu } from 'lucide-react';

export default function Status() {
  return (
    <div className="flex-1 flex flex-col p-6 max-w-5xl mx-auto w-full">
      <div className="mb-8">
        <h1 className="text-3xl font-bold tracking-tight">System Status</h1>
        <p className="text-gray-400 mt-2">Monitor the health of your Flownode runtime and attached services.</p>
      </div>

      <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
        <div className="glass-card p-5 border border-emerald-500/20">
          <div className="flex justify-between items-start">
            <Server className="w-5 h-5 text-gray-400" />
            <span className="flex h-3 w-3 relative">
              <span className="animate-ping absolute inline-flex h-full w-full rounded-full bg-emerald-400 opacity-75"></span>
              <span className="relative inline-flex rounded-full h-3 w-3 bg-emerald-500"></span>
            </span>
          </div>
          <h3 className="text-2xl font-bold mt-4">API Server</h3>
          <p className="text-sm text-emerald-400 mt-1">Operational</p>
        </div>

        <div className="glass-card p-5 border border-emerald-500/20">
          <div className="flex justify-between items-start">
            <Database className="w-5 h-5 text-gray-400" />
            <span className="flex h-3 w-3 relative">
              <span className="relative inline-flex rounded-full h-3 w-3 bg-emerald-500"></span>
            </span>
          </div>
          <h3 className="text-2xl font-bold mt-4">Database</h3>
          <p className="text-sm text-emerald-400 mt-1">Operational</p>
        </div>

        <div className="glass-card p-5 border border-yellow-500/20">
          <div className="flex justify-between items-start">
            <Cpu className="w-5 h-5 text-gray-400" />
            <span className="flex h-3 w-3 relative">
              <span className="relative inline-flex rounded-full h-3 w-3 bg-yellow-500"></span>
            </span>
          </div>
          <h3 className="text-2xl font-bold mt-4">Ollama LLM</h3>
          <p className="text-sm text-yellow-400 mt-1">Loading models...</p>
        </div>
        
        <div className="glass-card p-5 border border-emerald-500/20">
          <div className="flex justify-between items-start">
            <Activity className="w-5 h-5 text-gray-400" />
          </div>
          <h3 className="text-2xl font-bold mt-4">99.9%</h3>
          <p className="text-sm text-gray-400 mt-1">Uptime this week</p>
        </div>
      </div>
      
      <h2 className="text-xl font-bold mb-4">Recent Activity</h2>
      <div className="glass-card p-0 overflow-hidden">
        <div className="p-4 border-b border-surface-border text-sm flex items-center gap-3">
           <span className="text-emerald-400">●</span> Backend application booted up (2 minutes ago)
        </div>
        <div className="p-4 border-b border-surface-border text-sm flex items-center gap-3">
           <span className="text-emerald-400">●</span> Successfully connected to embedded H2 (2 minutes ago)
        </div>
        <div className="p-4 text-sm flex items-center gap-3">
           <span className="text-gray-500">●</span> Waiting for workflow executions...
        </div>
      </div>
    </div>
  );
}
