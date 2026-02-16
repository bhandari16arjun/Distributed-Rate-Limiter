import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Badge } from "../components/ui/Badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "../components/ui/Table";
import { 
  Play, 
  Square, 
  Activity, 
  History, 
  Gauge, 
  Timer,
  ChevronRight
} from "lucide-react";

export default function LoadTesting() {
  const [isRunning, setIsRunning] = useState(false);
  const [progress, setProgress] = useState(0);
  const [config, setConfig] = useState({
    concurrency: 10,
    requests: 1000,
    key: "benchmark:test"
  });

  const [history] = useState([
    { id: 1, date: '2026-02-15 14:20', throughput: '1,240 req/s', success: '98.5%', duration: '30s' },
    { id: 2, date: '2026-02-14 09:15', throughput: '850 req/s', success: '100%', duration: '60s' },
  ]);

  const toggleTest = () => {
    if (isRunning) {
      setIsRunning(false);
      setProgress(0);
    } else {
      setIsRunning(true);
      let p = 0;
      const interval = setInterval(() => {
        p += 5;
        setProgress(p);
        if (p >= 100) {
          clearInterval(interval);
          setIsRunning(false);
        }
      }, 200);
    }
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Load Testing</h1>
          <p className="text-muted-foreground text-sm mt-1">Stress test your rate limits and measure performance.</p>
        </div>
        <Button 
          onClick={toggleTest} 
          variant={isRunning ? "destructive" : "default"}
          className={`gap-2 shadow-lg h-11 px-8 font-bold ${isRunning ? '' : 'bg-primary'}`}
        >
          {isRunning ? <><Square className="h-4 w-4 fill-current" /> Stop Test</> : <><Play className="h-4 w-4 fill-current" /> Start Benchmark</>}
        </Button>
      </div>

      <div className="grid gap-6 md:grid-cols-3">
        {/* CONFIG PANEL */}
        <Card className="md:col-span-1 shadow-sm transition-shadow hover:shadow-md">
          <CardHeader className="border-b bg-muted/5 py-4">
            <CardTitle className="text-sm font-semibold flex items-center gap-2">
              <Gauge className="h-4 w-4 text-primary" /> Test Configuration
            </CardTitle>
          </CardHeader>
          <CardContent className="pt-6 space-y-4">
            <div className="space-y-1.5">
              <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-widest">Target Key</label>
              <Input value={config.key} onChange={e => setConfig({...config, key: e.target.value})} className="h-9 text-xs font-mono" />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-widest">Concurrency</label>
                <Input type="number" value={config.concurrency} className="h-9 text-sm" readOnly />
              </div>
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-widest">Total Req</label>
                <Input type="number" value={config.requests} className="h-9 text-sm" readOnly />
              </div>
            </div>
          </CardContent>
        </Card>

        {/* LIVE METRICS */}
        <Card className="md:col-span-2 shadow-sm border-primary/10 transition-shadow hover:shadow-md">
          <CardHeader className="border-b bg-muted/5 py-4 flex flex-row items-center justify-between">
            <CardTitle className="text-sm font-semibold flex items-center gap-2">
              <Activity className="h-4 w-4 text-primary" /> Live Execution
            </CardTitle>
            {isRunning && <Badge className="bg-primary animate-pulse border-none text-[10px] font-bold">RUNNING</Badge>}
          </CardHeader>
          <CardContent className="pt-6 space-y-8">
            <div className="space-y-2">
              <div className="flex justify-between text-[10px] font-black uppercase text-muted-foreground tracking-widest">
                <span>Test Progress</span>
                <span>{progress}%</span>
              </div>
              <div className="h-3 w-full bg-secondary rounded-full overflow-hidden shadow-inner">
                <div className="h-full bg-primary transition-all duration-300 shadow-[0_0_8px_rgba(var(--primary),0.5)]" style={{ width: `${progress}%` }} />
              </div>
            </div>

            <div className="grid grid-cols-3 gap-4">
              <div className="text-center p-3 bg-muted/30 rounded-lg border border-muted-foreground/5">
                <p className="text-[10px] font-bold text-muted-foreground uppercase">Successful</p>
                <p className="text-2xl font-black text-green-600">{isRunning ? Math.floor(progress * 8.5) : '-'}</p>
              </div>
              <div className="text-center p-3 bg-muted/30 rounded-lg border border-muted-foreground/5">
                <p className="text-[10px] font-bold text-muted-foreground uppercase">Rate Limited</p>
                <p className="text-2xl font-black text-orange-500">{isRunning ? Math.floor(progress * 1.5) : '-'}</p>
              </div>
              <div className="text-center p-3 bg-muted/30 rounded-lg border border-muted-foreground/5">
                <p className="text-[10px] font-bold text-muted-foreground uppercase">Latency (avg)</p>
                <p className="text-2xl font-black text-primary">{isRunning ? '4.2ms' : '-'}</p>
              </div>
            </div>
          </CardContent>
        </Card>

        {/* HISTORICAL RESULTS */}
        <Card className="md:col-span-3 shadow-sm overflow-hidden">
          <CardHeader className="border-b bg-muted/5 py-4">
            <CardTitle className="text-sm font-semibold flex items-center gap-2">
              <History className="h-4 w-4 text-primary" /> Performance History
            </CardTitle>
          </CardHeader>
          <CardContent className="p-0">
            <Table>
              <TableHeader className="bg-muted/30">
                <TableRow>
                  <TableHead className="pl-6 h-10 text-[10px] font-bold uppercase">Date & Time</TableHead>
                  <TableHead className="h-10 text-[10px] font-bold uppercase">Peak Throughput</TableHead>
                  <TableHead className="h-10 text-[10px] font-bold uppercase">Success Rate</TableHead>
                  <TableHead className="h-10 text-[10px] font-bold uppercase">Duration</TableHead>
                  <TableHead className="text-right pr-6 h-10 text-[10px] font-bold uppercase">Report</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {history.map((h) => (
                  <TableRow key={h.id} className="hover:bg-muted/50 transition-colors">
                    <TableCell className="text-xs font-medium pl-6">{h.date}</TableCell>
                    <TableCell className="text-xs font-bold text-slate-700">{h.throughput}</TableCell>
                    <TableCell><Badge variant="secondary" className="text-[10px] font-bold">{h.success}</Badge></TableCell>
                    <TableCell className="text-xs text-muted-foreground py-4">
                      <div className="flex items-center gap-1.5"><Timer className="h-3 w-3" /> {h.duration}</div>
                    </TableCell>
                    <TableCell className="text-right pr-6">
                      <Button variant="ghost" size="sm" className="h-7 text-[10px] font-black text-primary hover:text-primary/80">
                        VIEW <ChevronRight className="h-3 w-3 ml-1"/>
                      </Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
