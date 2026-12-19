import { useState, useEffect } from 'react';
import { Key, Plus, Trash2, ShieldAlert } from 'lucide-react';

export default function Keys() {
  const [keys, setKeys] = useState([]);
  const [newKeyData, setNewKeyData] = useState(null);
  
  // Dummy data for now. In real app, fetch from /api/keys
  useEffect(() => {
    setKeys([
      { id: '1', name: 'Production Key', createdAt: '2026-07-22', lastUsedAt: 'Just now', active: true },
      { id: '2', name: 'Development Key', createdAt: '2026-07-20', lastUsedAt: 'Yesterday', active: true },
    ]);
  }, []);

  const handleGenerate = () => {
    // In real app, call POST /api/keys
    setNewKeyData({
      name: 'New API Key',
      key: 'fn_abc123xyz456def789'
    });
  };

  return (
    <div className="flex-1 flex flex-col p-6 max-w-5xl mx-auto w-full">
      <div className="flex justify-between items-center mb-8">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">API Keys</h1>
          <p className="text-gray-400 mt-2">Manage access to your Flownode backend.</p>
        </div>
        <button 
          onClick={handleGenerate}
          className="bg-primary hover:bg-primary-hover text-white shadow-lg shadow-primary/20 px-4 py-2 rounded-md flex items-center gap-2 text-sm font-medium transition-colors"
        >
          <Plus className="w-4 h-4" /> Generate New Key
        </button>
      </div>

      {newKeyData && (
        <div className="glass-card p-6 mb-8 border border-emerald-500/30 relative overflow-hidden">
          <div className="absolute top-0 left-0 w-1 h-full bg-emerald-500"></div>
          <h3 className="text-lg font-semibold text-emerald-400 flex items-center gap-2">
            <ShieldAlert className="w-5 h-5" /> Keep this safe!
          </h3>
          <p className="text-sm text-gray-400 mt-1 mb-4">
            This key will not be shown again. Please copy it immediately.
          </p>
          <div className="bg-black/50 p-4 rounded-lg flex items-center justify-between font-mono text-emerald-300">
            <span>{newKeyData.key}</span>
            <button className="text-sm text-gray-400 hover:text-white" onClick={() => setNewKeyData(null)}>
              Dismiss
            </button>
          </div>
        </div>
      )}

      <div className="glass-card overflow-hidden">
        <table className="w-full text-left text-sm">
          <thead className="bg-white/5 text-gray-300 uppercase font-semibold text-xs">
            <tr>
              <th className="px-6 py-4">Name</th>
              <th className="px-6 py-4">Created</th>
              <th className="px-6 py-4">Last Used</th>
              <th className="px-6 py-4">Status</th>
              <th className="px-6 py-4 text-right">Actions</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-surface-border">
            {keys.map(k => (
              <tr key={k.id} className="hover:bg-white/[0.02] transition-colors">
                <td className="px-6 py-4 font-medium flex items-center gap-3">
                  <Key className="w-4 h-4 text-gray-400" /> {k.name}
                </td>
                <td className="px-6 py-4 text-gray-400">{k.createdAt}</td>
                <td className="px-6 py-4 text-gray-400">{k.lastUsedAt}</td>
                <td className="px-6 py-4">
                  <span className="px-2 py-1 bg-emerald-500/10 text-emerald-400 text-xs rounded-full border border-emerald-500/20">
                    Active
                  </span>
                </td>
                <td className="px-6 py-4 text-right">
                  <button className="text-red-400 hover:text-red-300 p-2 rounded-md hover:bg-red-400/10 transition-colors">
                    <Trash2 className="w-4 h-4" />
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
