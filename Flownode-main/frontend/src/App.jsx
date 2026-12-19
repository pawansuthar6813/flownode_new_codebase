import { BrowserRouter as Router, Routes, Route, Link } from 'react-router-dom';
import Landing from './pages/Landing';
import Docs from './pages/Docs';
import Playground from './pages/Playground';
import Keys from './pages/Keys';
import Status from './pages/Status';
import { Network, FileText, Code, Key, Activity } from 'lucide-react';

function App() {
  return (
    <Router>
      <div className="min-h-screen flex flex-col relative overflow-hidden">
        {/* Navigation Bar */}
        <nav className="glass sticky top-0 z-50 flex items-center justify-between px-6 py-4">
          <div className="flex items-center gap-2">
            <Network className="text-primary w-6 h-6" />
            <Link to="/" className="text-xl font-bold tracking-wider hover:text-white transition-colors">
              FLOWNODE
            </Link>
          </div>
          
          <div className="flex items-center gap-6 text-sm font-medium text-gray-300">
            <Link to="/docs" className="flex items-center gap-2 hover:text-white transition-colors">
              <FileText className="w-4 h-4" /> Docs
            </Link>
            <Link to="/playground" className="flex items-center gap-2 hover:text-white transition-colors">
              <Code className="w-4 h-4" /> Playground
            </Link>
            <Link to="/keys" className="flex items-center gap-2 hover:text-white transition-colors">
              <Key className="w-4 h-4" /> API Keys
            </Link>
            <Link to="/status" className="flex items-center gap-2 hover:text-white transition-colors">
              <Activity className="w-4 h-4" /> Status
            </Link>
          </div>
        </nav>

        {/* Main Content Area */}
        <main className="flex-1 flex flex-col relative z-10">
          {/* Subtle Background Glows */}
          <div className="absolute top-0 left-1/4 w-96 h-96 bg-primary/10 rounded-full blur-3xl -z-10 pointer-events-none" />
          <div className="absolute bottom-0 right-1/4 w-[30rem] h-[30rem] bg-emerald-500/10 rounded-full blur-3xl -z-10 pointer-events-none" />
          
          <Routes>
            <Route path="/" element={<Landing />} />
            <Route path="/docs" element={<Docs />} />
            <Route path="/playground" element={<Playground />} />
            <Route path="/keys" element={<Keys />} />
            <Route path="/status" element={<Status />} />
          </Routes>
        </main>
      </div>
    </Router>
  );
}

export default App;
