import { ArrowRight, Zap, Shield, Globe } from 'lucide-react';
import { Link } from 'react-router-dom';

export default function Landing() {
  return (
    <div className="flex-1 flex flex-col items-center justify-center p-8 text-center">
      <h1 className="text-5xl md:text-7xl font-bold tracking-tighter mb-6">
        The Execution Runtime for <br />
        <span className="text-gradient">AI Agents</span>
      </h1>
      <p className="text-xl text-gray-400 max-w-2xl mb-10">
        Build, execute, and monitor robust AI-driven workflows and state machines.
        Zero infrastructure required. Completely free and local.
      </p>
      
      <div className="flex gap-4 mb-20">
        <Link to="/playground" className="px-6 py-3 bg-primary hover:bg-primary-hover text-white rounded-lg font-medium transition-all shadow-[0_0_20px_rgba(59,130,246,0.3)] hover:shadow-[0_0_30px_rgba(59,130,246,0.5)] flex items-center gap-2">
          Open Playground <ArrowRight className="w-4 h-4" />
        </Link>
        <Link to="/docs" className="px-6 py-3 glass hover:bg-white/5 text-white rounded-lg font-medium transition-all border border-white/10 flex items-center gap-2">
          Read the Docs
        </Link>
      </div>
      
      <div className="grid grid-cols-1 md:grid-cols-3 gap-6 w-full max-w-5xl">
        <div className="glass-card p-6 text-left">
          <Zap className="w-8 h-8 text-yellow-400 mb-4" />
          <h3 className="text-lg font-semibold mb-2">Lightning Fast</h3>
          <p className="text-sm text-gray-400">Powered by a high-performance Java engine, executing DAGs with minimal overhead.</p>
        </div>
        <div className="glass-card p-6 text-left">
          <Shield className="w-8 h-8 text-emerald-400 mb-4" />
          <h3 className="text-lg font-semibold mb-2">Secure by Default</h3>
          <p className="text-sm text-gray-400">Stateless API Key verification protecting your execution environment.</p>
        </div>
        <div className="glass-card p-6 text-left">
          <Globe className="w-8 h-8 text-blue-400 mb-4" />
          <h3 className="text-lg font-semibold mb-2">Local LLM Native</h3>
          <p className="text-sm text-gray-400">Direct integration with Ollama for zero-cost, private AI inference.</p>
        </div>
      </div>
    </div>
  );
}
