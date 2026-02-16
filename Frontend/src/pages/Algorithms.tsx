import { useState, useEffect } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Badge } from "../components/ui/Badge";
import { Input } from "../components/ui/Input";
import { Zap, LayoutGrid, Info, Waves, Clock, Play, RotateCcw } from "lucide-react";

export default function Algorithms() {
  // Global Simulation Settings
  const [config, setConfig] = useState({ capacity: 10, refillRate: 1 });
  
  // Independent States for each algorithm
  const [tokenBucket, setTokenBucket] = useState(10);
  const [fixedWindow, setFixedWindow] = useState(0);
  const [leakyBucket, setLeakyBucket] = useState(0);
  const [slidingWindow, setSlidingWindow] = useState<number[]>([]);
  const [timeLeft, setTimeLeft] = useState(10);

  // Simulation refilling/cleanup loop
  useEffect(() => {
    const timer = setInterval(() => {
      // Token Bucket refill
      setTokenBucket(prev => Math.min(prev + config.refillRate, config.capacity));
      
      // Fixed Window countdown
      setTimeLeft(prev => {
        if (prev <= 1) {
          setFixedWindow(0);
          return 10;
        }
        return prev - 1;
      });

      // Leaky Bucket leak (-0.5 per sec)
      setLeakyBucket(prev => Math.max(prev - 0.5, 0));

      // Sliding Window expiry (10s window)
      const now = Date.now();
      setSlidingWindow(prev => prev.filter(ts => now - ts < 10000));
    }, 1000);
    return () => clearInterval(timer);
  }, [config]);

  const resetAll = () => {
    setTokenBucket(config.capacity);
    setFixedWindow(0);
    setLeakyBucket(0);
    setSlidingWindow([]);
    setTimeLeft(10);
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Algorithm Comparison</h1>
          <p className="text-muted-foreground mt-1">Test and compare all 4 core strategies with shared parameters.</p>
        </div>
        <Button variant="outline" size="sm" onClick={resetAll} className="gap-2">
          <RotateCcw className="h-4 w-4" /> Reset Simulation
        </Button>
      </div>

      {/* Shared Configuration Panel */}
      <Card className="bg-muted/30">
        <CardHeader className="py-4">
          <CardTitle className="text-sm font-medium">Shared Simulation Parameters</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="flex flex-wrap gap-6 items-end">
            <div className="space-y-2">
              <label className="text-xs font-bold uppercase text-muted-foreground">Capacity (Limit)</label>
              <Input 
                type="number" 
                value={config.capacity} 
                onChange={(e) => setConfig({...config, capacity: parseInt(e.target.value) || 1})}
                className="w-32 h-9 bg-white"
              />
            </div>
            <div className="space-y-2">
              <label className="text-xs font-bold uppercase text-muted-foreground">Refill Rate / Sec</label>
              <Input 
                type="number" 
                value={config.refillRate} 
                onChange={(e) => setConfig({...config, refillRate: parseInt(e.target.value) || 1})}
                className="w-32 h-9 bg-white"
              />
            </div>
            <p className="text-xs text-muted-foreground pb-2 max-w-sm italic">
              Note: These parameters affect all algorithms simultaneously for fair comparison.
            </p>
          </div>
        </CardContent>
      </Card>

      <div className="grid gap-6 md:grid-cols-2">
        {/* 1. TOKEN BUCKET */}
        <Card className="border-primary/20">
          <CardHeader className="py-3 border-b bg-primary/5 flex flex-row items-center justify-between">
            <CardTitle className="text-sm flex items-center gap-2">
              <Zap className="h-4 w-4 text-primary" /> Token Bucket
            </CardTitle>
            <Badge variant="outline" className="text-[10px]">Burst-Capable</Badge>
          </CardHeader>
          <CardContent className="pt-6 space-y-4">
            <div className="h-3 w-full bg-secondary rounded-full overflow-hidden">
              <div 
                className="h-full bg-primary transition-all duration-500 ease-out" 
                style={{ width: `${(tokenBucket/config.capacity)*100}%` }} 
              />
            </div>
            <div className="flex justify-between items-center">
              <div className="text-xs font-medium">Available: <span className="text-lg font-bold">{tokenBucket}</span> / {config.capacity}</div>
              <Button size="sm" className="gap-2" onClick={() => tokenBucket > 0 && setTokenBucket(tokenBucket-1)}>
                <Play className="h-3 w-3 fill-current" /> Execute
              </Button>
            </div>
          </CardContent>
        </Card>

        {/* 2. FIXED WINDOW */}
        <Card className="border-blue-200">
          <CardHeader className="py-3 border-b bg-blue-50 flex flex-row items-center justify-between">
            <CardTitle className="text-sm flex items-center gap-2 text-blue-700">
              <LayoutGrid className="h-4 w-4" /> Fixed Window
            </CardTitle>
            <Badge variant="outline" className="text-[10px] border-blue-200 text-blue-700">Clock-Aligned</Badge>
          </CardHeader>
          <CardContent className="pt-6 space-y-4">
            <div className="flex gap-1 h-3">
              {[...Array(Math.min(config.capacity, 20))].map((_, i) => (
                <div key={i} className={`flex-1 rounded-sm transition-colors ${i < fixedWindow ? 'bg-blue-500' : 'bg-muted'}`} />
              ))}
            </div>
            <div className="flex justify-between items-center">
              <div className="text-xs font-medium">Used: <span className="text-lg font-bold text-blue-600">{fixedWindow}</span> / {config.capacity}</div>
              <div className="flex items-center gap-3">
                <span className="text-[10px] font-mono bg-blue-100 text-blue-700 px-2 py-1 rounded">Reset: {timeLeft}s</span>
                <Button size="sm" variant="outline" className="gap-2 border-blue-200" onClick={() => fixedWindow < config.capacity && setFixedWindow(fixedWindow+1)}>
                  <Play className="h-3 w-3 fill-current" /> Execute
                </Button>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* 3. LEAKY BUCKET */}
        <Card className="border-cyan-200">
          <CardHeader className="py-3 border-b bg-cyan-50 flex flex-row items-center justify-between">
            <CardTitle className="text-sm flex items-center gap-2 text-cyan-700">
              <Waves className="h-4 w-4" /> Leaky Bucket
            </CardTitle>
            <Badge variant="outline" className="text-[10px] border-cyan-200 text-cyan-700">Traffic Smoother</Badge>
          </CardHeader>
          <CardContent className="pt-6 space-y-4">
            <div className="relative h-16 w-full border border-dashed border-cyan-300 rounded-lg overflow-hidden bg-muted/10">
               <div 
                className="absolute bottom-0 w-full bg-cyan-400 transition-all duration-500" 
                style={{ height: `${(leakyBucket/config.capacity)*100}%` }} 
               />
            </div>
            <div className="flex justify-between items-center">
              <div className="text-xs font-medium">Queue: <span className="text-lg font-bold text-cyan-600">{Math.ceil(leakyBucket)}</span> / {config.capacity}</div>
              <Button size="sm" variant="outline" className="gap-2 border-cyan-200" onClick={() => leakyBucket < config.capacity && setLeakyBucket(leakyBucket+1.5)}>
                <Play className="h-3 w-3 fill-current" /> Execute
              </Button>
            </div>
          </CardContent>
        </Card>

        {/* 4. SLIDING WINDOW */}
        <Card className="border-purple-200">
          <CardHeader className="py-3 border-b bg-purple-50 flex flex-row items-center justify-between">
            <CardTitle className="text-sm flex items-center gap-2 text-purple-700">
              <Clock className="h-4 w-4" /> Sliding Window
            </CardTitle>
            <Badge variant="outline" className="text-[10px] border-purple-200 text-purple-700">High Precision</Badge>
          </CardHeader>
          <CardContent className="pt-6 space-y-4">
            <div className="flex flex-wrap gap-1.5 min-h-[40px] p-2 bg-muted/20 rounded-md">
              {slidingWindow.map(ts => (
                <div key={ts} className="h-4 w-4 rounded-full bg-purple-500 animate-in zoom-in duration-300" />
              ))}
              {slidingWindow.length === 0 && <span className="text-[10px] text-muted-foreground italic">No active requests in window</span>}
            </div>
            <div className="flex justify-between items-center">
              <div className="text-xs font-medium">Current Load: <span className="text-lg font-bold text-purple-600">{slidingWindow.length}</span> / {config.capacity}</div>
              <Button size="sm" variant="outline" className="gap-2 border-purple-200" onClick={() => slidingWindow.length < config.capacity && setSlidingWindow([...slidingWindow, Date.now()])}>
                <Play className="h-3 w-3 fill-current" /> Execute
              </Button>
            </div>
          </CardContent>
        </Card>

        {/* INFO */}
        <Card className="md:col-span-2 bg-muted/20 border-dashed">
          <CardContent className="pt-6 flex gap-4 items-start text-xs text-muted-foreground">
            <Info className="h-4 w-4 shrink-0" />
            <p>
              This comparison uses <b>React State</b> to mimic the behavior of your <b>Redis Lua scripts</b>. 
              In production, the state is shared across all application instances using Redis hashes and sorted sets, 
              guaranteeing consistency regardless of which server processes the request.
            </p>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
