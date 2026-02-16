import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Badge } from "../components/ui/Badge";
import { Button } from "../components/ui/Button";
import { 
  Brain, 
  Activity, 
  Zap, 
  RefreshCw, 
  CheckCircle,
  Info,
  TrendingUp
} from "lucide-react";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "../components/ui/Table";

// --- Rich Dummy Data for UX Preview ---
const mockAdaptiveStatuses = [
  { 
    key: "api:v1:products", 
    adaptiveStatus: { mode: "ADAPTIVE", confidence: 0.92, reasoning: { decision: "High system capacity", trafficTrend: "INCREASING" } },
    currentLimits: { capacity: 150, refillRate: 15 }
  },
  { 
    key: "user:12345", 
    adaptiveStatus: { mode: "LEARNING", confidence: 0.45, reasoning: { decision: "Collecting baseline traffic" } },
    currentLimits: { capacity: 100, refillRate: 10 }
  },
  { 
    key: "ip:192.168.1.45", 
    adaptiveStatus: { mode: "OVERRIDE", confidence: 1.0, reasoning: { decision: "Manual security throttling" } },
    currentLimits: { capacity: 5, refillRate: 1 }
  }
];

export default function Adaptive() {
  const [statuses] = useState(mockAdaptiveStatuses);

  const getModeColor = (mode: string) => {
    switch (mode) {
      case "ADAPTIVE": return "bg-green-500 text-white border-none";
      case "LEARNING": return "bg-blue-500 text-white border-none";
      case "OVERRIDE": return "bg-orange-500 text-white border-none";
      default: return "bg-gray-500";
    }
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight flex items-center gap-3">
            <Brain className="h-8 w-8 text-primary" /> Adaptive Scaling
          </h1>
          <p className="text-muted-foreground text-sm mt-1">ML-driven automatic limit optimization based on system health.</p>
        </div>
        <Button variant="outline" size="sm" className="gap-2">
          <RefreshCw className="h-4 w-4" /> Refresh
        </Button>
      </div>

      {/* Banner */}
      <div className="bg-green-500/10 border border-green-500/20 rounded-xl p-4 flex items-center gap-4">
        <CheckCircle className="h-5 w-5 text-green-600 shrink-0" />
        <p className="text-sm text-green-800 font-medium">
          <b>Adaptive Engine Active.</b> System is currently evaluating <b>{statuses.length}</b> keys every 5 minutes.
        </p>
      </div>

      {/* Stats Cards */}
      <div className="grid gap-4 md:grid-cols-4">
        {[
          { label: "Confidence", value: "92%", icon: TrendingUp, color: "text-green-500" },
          { label: "Auto-Scaled", value: "14", icon: Zap, color: "text-yellow-500" },
          { label: "ML Mode", value: "Active", icon: Brain, color: "text-primary" },
          { label: "Signals", value: "4/4", icon: Activity, color: "text-blue-500" }
        ].map(s => (
          <Card key={s.label} className="border-none shadow-sm bg-muted/30">
            <CardContent className="p-6 flex items-center justify-between">
              <div>
                <p className="text-xs font-bold text-muted-foreground uppercase tracking-widest">{s.label}</p>
                <p className="text-3xl font-black mt-1">{s.value}</p>
              </div>
              <s.icon className={`h-8 w-8 ${s.color} opacity-20`} />
            </CardContent>
          </Card>
        ))}
      </div>

      {/* Status Table */}
      <Card className="shadow-sm">
        <CardHeader className="border-b bg-muted/5">
          <CardTitle className="text-sm font-semibold flex items-center gap-2">
            <Activity className="h-4 w-4 text-primary" /> Live Adaptive Keys
          </CardTitle>
        </CardHeader>
        <CardContent className="p-0">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="pl-6">Identifier</TableHead>
                <TableHead>Mode</TableHead>
                <TableHead>Confidence</TableHead>
                <TableHead>Current Limits</TableHead>
                <TableHead className="text-right pr-6">Action</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {statuses.map((s) => (
                <TableRow key={s.key}>
                  <TableCell className="font-mono text-xs pl-6">{s.key}</TableCell>
                  <TableCell>
                    <Badge className={`${getModeColor(s.adaptiveStatus.mode)} text-[9px] font-bold px-2 py-0.5`}>
                      {s.adaptiveStatus.mode}
                    </Badge>
                  </TableCell>
                  <TableCell>
                    <div className="flex items-center gap-2">
                      <div className="h-1.5 w-16 bg-muted rounded-full overflow-hidden">
                        <div className="h-full bg-green-500" style={{ width: `${s.adaptiveStatus.confidence * 100}%` }} />
                      </div>
                      <span className="text-[10px] font-bold">{(s.adaptiveStatus.confidence * 100).toFixed(0)}%</span>
                    </div>
                  </TableCell>
                  <TableCell className="text-xs">
                    Cap: <b>{s.currentLimits.capacity}</b> • Rate: <b>{s.currentLimits.refillRate}</b>
                  </TableCell>
                  <TableCell className="text-right pr-6">
                    <Button variant="ghost" size="sm" className="text-[10px] font-bold h-7 text-muted-foreground hover:text-red-500 border border-muted-foreground/20 px-2">
                      {s.adaptiveStatus.mode === 'OVERRIDE' ? 'REMOVE OVERRIDE' : 'MANUAL OVERRIDE'}
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      {/* Info Box */}
      <Card className="bg-primary/5 border-dashed border-primary/20">
        <CardContent className="pt-6 flex gap-4 items-start text-xs">
          <Info className="h-5 w-5 text-primary shrink-0" />
          <div className="space-y-1">
            <p className="font-bold text-primary">System-Aware Scaling</p>
            <p className="text-muted-foreground leading-relaxed">
              The engine evaluates 4 parameters: <b>System Health</b>, <b>Traffic Trends</b>, <b>Anomaly Scores</b>, and <b>User Behavior</b>. 
              Limits are adjusted dynamically to maintain a P95 response time under 200ms while maximizing server utilization.
            </p>
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
