export default function Docs() {
  return (
    <div className="flex-1 flex flex-col p-6 h-[calc(100vh-80px)]">
      <div className="mb-6">
        <h1 className="text-3xl font-bold tracking-tight">API Documentation</h1>
        <p className="text-gray-400 mt-2">Interactive Swagger UI generated directly from the Flownode backend.</p>
      </div>
      
      <div className="flex-1 glass-card overflow-hidden min-h-[80vh] w-full rounded-xl border border-white/10 relative">
        <iframe 
          src="http://localhost:8080/swagger-ui/index.html" 
          className="absolute inset-0 w-full h-full border-0 bg-white"
          title="Swagger UI"
        />
      </div>
    </div>
  );
}
