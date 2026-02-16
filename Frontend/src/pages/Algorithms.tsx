import { useState, useEffect } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Badge } from "../components/ui/Badge";
import { 
  Zap, 
  LayoutGrid, 
  Waves, 
  Clock, 
  ShieldCheck, 
  ChevronRight, 
  RotateCcw,
  Activity
} from "lucide-react";

export default function Algorithms() {
  const [config] = useState({ capacity: 10, refillRate: 1 });
  const [tokenBucket, setTokenBucket] = useState(10);
  const [fixedWindow, setFixedWindow] = useState(0);
  const [leakyBucket, setLeakyBucket] = useState(0);
  const [slidingWindow, setSlidingWindow] = useState<number[]>([]);
  const [timeLeft, setTimeLeft] = useState(10);
  const [compositeStatus, setCompositeStatus] = useState("Idle");

  useEffect(() => {
    const timer = setInterval(() => {
      setTokenBucket(prev => Math.min(prev + config.refillRate, config.capacity));
      setTimeLeft(prev => {
        if (prev <= 1) {
          setFixedWindow(0);
          return 10;
        }
        return prev - 1;
      });
      setLeakyBucket(prev => Math.max(prev - 0.5, 0));
      const now = Date.now();
      setSlidingWindow(prev => prev.filter(ts => now - ts < 10000));
    }, 1000);
    return () => clearInterval(timer);
  }, [config]);

  useEffect(() => { if (timeLeft === 10) setFixedWindow(0); }, [timeLeft]);

  const handleCompositeCheck = () => {
    const isAllowed = tokenBucket > 0 && fixedWindow < 5;
    setCompositeStatus(isAllowed ? "Allowed" : "Blocked");
    if (isAllowed) {
      setTokenBucket(tokenBucket - 1);
      setFixedWindow(fixedWindow + 1);
    }
    setTimeout(() => setCompositeStatus("Idle"), 2000);
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-10">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Algorithms Laboratory</h1>
          <p className="text-muted-foreground text-sm">Interactive comparison of core rate-limiting strategies.</p>
        </div>
        <Button variant="outline" size="sm" onClick={() => setTokenBucket(10)} className="gap-2 border-primary/20">
          <RotateCcw className="h-4 w-4" /> Reset Laboratory
        </Button>
      </div>

      <div className="grid gap-6 md:grid-cols-2">
        {/* 1. TOKEN BUCKET */}
        <Card className="border-primary/10 transition-all hover:shadow-md">
          <CardHeader className="p-4 border-b bg-primary/5 flex flex-row items-center justify-between space-y-0">
            <CardTitle className="text-[11px] font-black uppercase tracking-widest flex items-center gap-2 text-primary"><Zap className="h-4 w-4" /> Token Bucket</CardTitle>
            <Badge variant="outline" className="text-[9px] border-primary/20">BURST</Badge>
          </CardHeader>
          <CardContent className="p-5 space-y-4">
            <div className="flex justify-between items-baseline"><span className="text-2xl font-black">{tokenBucket}</span><span className="text-[10px] text-muted-foreground uppercase font-bold">Tokens Available</span></div>
            <div className="h-2 w-full bg-secondary rounded-full overflow-hidden shadow-inner"><div className="h-full bg-primary transition-all duration-1000" style={{ width: `${(tokenBucket/10)*100}%` }} /></div>
            <Button className="w-full font-bold h-9 shadow-sm" onClick={() => tokenBucket > 0 && setTokenBucket(tokenBucket-1)}>Execute Request</Button>
          </CardContent>
        </Card>

        {/* 2. FIXED WINDOW */}
        <Card className="border-blue-100 transition-all hover:shadow-md">
          <CardHeader className="p-4 border-b bg-blue-50/50 flex flex-row items-center justify-between space-y-0">
            <CardTitle className="text-[11px] font-black uppercase tracking-widest flex items-center gap-2 text-blue-700"><LayoutGrid className="h-4 w-4" /> Fixed Window</CardTitle>
            <Badge variant="outline" className="text-[9px] border-blue-200 text-blue-700">INTERVAL</Badge>
          </CardHeader>
          <CardContent className="p-5 space-y-4">
            <div className="flex justify-between items-baseline"><span className="text-2xl font-black text-blue-600">{fixedWindow}</span><span className="text-[10px] text-muted-foreground uppercase font-bold">Used / 5 Limit</span></div>
            <div className="flex gap-1.5 h-2">{[...Array(5)].map((_, i) => <div key={i} className={`flex-1 rounded-full transition-colors duration-300 ${i < fixedWindow ? 'bg-blue-500' : 'bg-muted'}`} />)}</div>
            <div className="flex justify-between items-center bg-blue-50/50 p-2 rounded-lg">
              <span className="text-[10px] font-bold text-blue-600 uppercase tracking-tighter">Reset: {timeLeft}s</span>
              <Button size="sm" variant="outline" className="h-8 font-bold border-blue-200 text-blue-700 hover:bg-blue-50" onClick={() => fixedWindow < 5 && setFixedWindow(fixedWindow+1)}>Execute</Button>
            </div>
          </CardContent>
        </Card>

        {/* 3. LEAKY BUCKET */}
        <Card className="border-cyan-100 transition-all hover:shadow-md">
          <CardHeader className="p-4 border-b bg-cyan-50/50 flex flex-row items-center justify-between space-y-0">
            <CardTitle className="text-[11px] font-black uppercase tracking-widest flex items-center gap-2 text-cyan-700"><Waves className="h-4 w-4" /> Leaky Bucket</CardTitle>
            <Badge variant="outline" className="text-[9px] border-cyan-200 text-cyan-700">SMOOTH</Badge>
          </CardHeader>
          <CardContent className="p-5 space-y-4">
            <div className="flex justify-between items-baseline"><span className="text-2xl font-black text-cyan-600">{Math.ceil(leakyBucket)}</span><span className="text-[10px] text-muted-foreground uppercase font-bold">Queue Level</span></div>
            <div className="h-2 w-full bg-secondary rounded-full overflow-hidden shadow-inner"><div className="h-full bg-cyan-400 transition-all duration-500" style={{ width: `${(leakyBucket/10)*100}%` }} /></div>
            <Button variant="outline" className="w-full font-bold h-9 border-cyan-200 text-cyan-700 hover:bg-cyan-50" onClick={() => leakyBucket < 10 && setLeakyBucket(leakyBucket+2)}>Execute</Button>
          </CardContent>
        </Card>

        {/* 4. SLIDING WINDOW */}
        <Card className="border-purple-100 transition-all hover:shadow-md">
          <CardHeader className="p-4 border-b bg-purple-50/50 flex flex-row items-center justify-between space-y-0">
            <CardTitle className="text-[11px] font-black uppercase tracking-widest flex items-center gap-2 text-purple-700"><Clock className="h-4 w-4" /> Sliding Window</CardTitle>
            <Badge variant="outline" className="text-[9px] border-purple-200 text-purple-700">ACCURATE</Badge>
          </CardHeader>
          <CardContent className="p-5 space-y-4">
            <div className="flex justify-between items-baseline"><span className="text-2xl font-black text-purple-600">{slidingWindow.length}</span><span className="text-[10px] text-muted-foreground uppercase font-bold">Requests (10s)</span></div>
            <div className="flex flex-wrap gap-1.5 min-h-[12px] p-2 bg-muted/20 rounded-md">
              {slidingWindow.map(ts => <div key={ts} className="h-2 w-2 rounded-full bg-purple-500 animate-in zoom-in" />)}
              {slidingWindow.length === 0 && <span className="text-[9px] text-muted-foreground italic">Idle</span>}
            </div>
            <Button variant="outline" className="w-full font-bold h-9 border-purple-200 text-purple-700 hover:bg-purple-50" onClick={() => slidingWindow.length < 10 && setSlidingWindow([...slidingWindow, Date.now()])}>Execute</Button>
          </CardContent>
        </Card>
      </div>

      {/* COMPOSITE ENGINE - MODERATE SIZE */}
      <Card className="border-orange-100 overflow-hidden shadow-lg">
        <CardHeader className="bg-orange-50/50 border-b py-4 flex flex-row items-center justify-between">
          <CardTitle className="text-sm font-black flex items-center gap-2 text-orange-800 uppercase tracking-widest">
            <ShieldCheck className="h-5 w-5" /> Composite Strategy Pipeline
          </CardTitle>
          <Badge className="bg-orange-600 text-white border-none px-3 font-black text-[9px]">MULTI-LAYER</Badge>
        </CardHeader>
        <CardContent className="p-8">
          <div className="grid md:grid-cols-12 gap-8 items-center text-sm">
            <div className="md:col-span-4 space-y-3">
              <div className="p-3 rounded-xl border border-slate-100 bg-white flex justify-between items-center shadow-sm">
                <div><p className="text-[9px] font-black text-muted-foreground uppercase">Layer 1: Security</p><p className="text-xs font-bold">Quota (Max 5)</p></div>
                <Badge className={`text-[9px] border-none px-2 h-4 ${fixedWindow < 5 ? 'bg-green-500' : 'bg-red-500'} text-white`}>{fixedWindow < 5 ? "PASS" : "FAIL"}</Badge>
              </div>
              <div className="p-3 rounded-xl border border-slate-100 bg-white flex justify-between items-center shadow-sm">
                <div><p className="text-[9px] font-black text-muted-foreground uppercase">Layer 2: Load</p><p className="text-xs font-bold">Tokens (Max 10)</p></div>
                <Badge className={`text-[9px] border-none px-2 h-4 ${tokenBucket > 0 ? 'bg-green-500' : 'bg-red-500'} text-white`}>{tokenBucket > 0 ? "PASS" : "FAIL"}</Badge>
              </div>
            </div>
            <div className="md:col-span-1 flex justify-center"><ChevronRight className="h-8 w-8 text-slate-200 hidden md:block" /></div>
            <div className="md:col-span-3 flex flex-col items-center justify-center space-y-3 border-x border-slate-100">
              <div className={`w-24 h-28 rounded-2xl border-4 flex flex-col items-center justify-center transition-all duration-500 ${compositeStatus === 'Allowed' ? 'border-green-500 bg-green-50 shadow-lg shadow-green-100' : compositeStatus === 'Blocked' ? 'border-red-500 bg-red-50 shadow-lg shadow-red-100' : 'border-slate-50'}`}>
                <Activity className={`h-6 w-6 mb-1 ${compositeStatus === 'Allowed' ? 'text-green-500' : compositeStatus === 'Blocked' ? 'text-red-500' : 'text-slate-300'}`} />
                <span className={`text-[12px] font-black uppercase ${compositeStatus === 'Allowed' ? 'text-green-600' : compositeStatus === 'Blocked' ? 'text-red-600' : 'text-slate-400'}`}>{compositeStatus}</span>
              </div>
            </div>
            <div className="md:col-span-4 pl-4 space-y-4">
              <Button onClick={handleCompositeCheck} className="w-full bg-orange-600 hover:bg-orange-700 h-11 text-[11px] font-black text-white rounded-xl shadow-lg shadow-orange-100">Execute Logic Check</Button>
              <p className="text-[10px] text-center text-muted-foreground uppercase font-bold opacity-60">Consumes from all layers simultaneously</p>
            </div>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}