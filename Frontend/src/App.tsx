import { BrowserRouter as Router, Routes, Route } from "react-router-dom";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { Sidebar } from "./components/Sidebar";
import Dashboard from "./pages/Dashboard";
import Analytics from "./pages/Analytics";
import Algorithms from "./pages/Algorithms";
import Configuration from "./pages/Configuration";
import Scheduling from "./pages/Scheduling";
import Adaptive from "./pages/Adaptive";
import ApiKeys from "./pages/ApiKeys";
import LoadTesting from "./pages/LoadTesting";

const queryClient = new QueryClient();

function App() {
  return (
    <QueryClientProvider client={queryClient}>
      <Router>
        <div className="flex h-screen bg-background text-foreground">
          <Sidebar />
          <main className="flex-1 overflow-y-auto p-8">
            <Routes>
              <Route path="/" element={<Dashboard />} />
              <Route path="/analytics" element={<Analytics />} />
              <Route path="/algorithms" element={<Algorithms />} />
              <Route path="/config" element={<Configuration />} />
              <Route path="/scheduling" element={<Scheduling />} />
              <Route path="/adaptive" element={<Adaptive />} />
              <Route path="/apikeys" element={<ApiKeys />} />
              <Route path="/loadtesting" element={<LoadTesting />} />
            </Routes>
          </main>
        </div>
      </Router>
    </QueryClientProvider>
  );
}

export default App;