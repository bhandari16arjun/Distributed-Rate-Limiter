import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { 
  CartesianGrid, 
  Tooltip, 
  ResponsiveContainer,
  XAxis,
  YAxis,
  AreaChart,
  Area
} from 'recharts';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "../components/ui/Table";
import { Badge } from "../components/ui/Badge";

// --- Rich Dummy Data for UX Preview ---
const trafficData = [
  { time: '12:00', allowed: 400, denied: 24 },
  { time: '12:05', allowed: 300, denied: 13 },
  { time: '12:10', allowed: 900, denied: 98 },
  { time: '12:15', allowed: 1200, denied: 240 },
  { time: '12:20', allowed: 1500, denied: 450 },
  { time: '12:25', allowed: 1100, denied: 180 },
  { time: '12:30', allowed: 800, denied: 45 },
];

const topKeys = [
  { key: 'user:admin_1', requests: 1240, blocked: 12, status: 'Active' },
  { key: 'api:v1:products', requests: 8500, blocked: 420, status: 'Active' },
  { key: 'ip:192.168.1.45', requests: 450, blocked: 380, status: 'Throttled' },
  { key: 'user:guest_99', requests: 50, blocked: 0, status: 'Active' },
  { key: 'bot:crawler_idx', requests: 2500, blocked: 2450, status: 'Blocked' },
];

export default function Analytics() {
  return (
    <div className="space-y-8 animate-in fade-in duration-500">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Analytics</h1>
        <p className="text-muted-foreground mt-1">Detailed traffic analysis and blocking patterns.</p>
      </div>

      <div className="grid gap-4 md:grid-cols-2">
        <Card className="md:col-span-2">
          <CardHeader>
            <CardTitle>Traffic Overview (Real-time)</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="h-[300px] w-full pt-4">
              <ResponsiveContainer width="100%" height="100%">
                <AreaChart data={trafficData}>
                  <defs>
                    <linearGradient id="colorAllowed" x1="0" y1="0" x2="0" y2="1">
                      <stop offset="5%" stopColor="#22c55e" stopOpacity={0.1}/>
                      <stop offset="95%" stopColor="#22c55e" stopOpacity={0}/>
                    </linearGradient>
                  </defs>
                  <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#e2e8f0" />
                  <XAxis dataKey="time" axisLine={false} tickLine={false} tick={{fill: '#64748b', fontSize: 12}} dy={10} />
                  <YAxis axisLine={false} tickLine={false} tick={{fill: '#64748b', fontSize: 12}} />
                  <Tooltip 
                    contentStyle={{ borderRadius: '8px', border: 'none', boxShadow: '0 4px 12px rgba(0,0,0,0.1)' }}
                  />
                  <Area 
                    type="monotone" 
                    dataKey="allowed" 
                    stroke="#22c55e" 
                    strokeWidth={2}
                    fillOpacity={1} 
                    fill="url(#colorAllowed)" 
                    name="Allowed"
                  />
                  <Area 
                    type="monotone" 
                    dataKey="denied" 
                    stroke="#ef4444" 
                    strokeWidth={2}
                    fillOpacity={0} 
                    name="Rate Limited"
                  />
                </AreaChart>
              </ResponsiveContainer>
            </div>
          </CardContent>
        </Card>

        <Card className="md:col-span-2">
          <CardHeader>
            <CardTitle>Top Rate-Limited Keys</CardTitle>
          </CardHeader>
          <CardContent>
            <Table>
              <TableHeader>
                <TableRow>
                  <TableHead>Key / Identifier</TableHead>
                  <TableHead className="text-right">Total Requests</TableHead>
                  <TableHead className="text-right">Blocked</TableHead>
                  <TableHead className="text-center">Status</TableHead>
                </TableRow>
              </TableHeader>
              <TableBody>
                {topKeys.map((item) => (
                  <TableRow key={item.key}>
                    <TableCell className="font-mono font-medium">{item.key}</TableCell>
                    <TableCell className="text-right">{item.requests.toLocaleString()}</TableCell>
                    <TableCell className="text-right text-red-500 font-bold">{item.blocked.toLocaleString()}</TableCell>
                    <TableCell className="text-center">
                      <Badge 
                        variant={item.status === 'Active' ? 'success' : item.status === 'Blocked' ? 'destructive' : 'secondary'}
                        className={item.status === 'Active' ? 'bg-green-500 text-white border-none' : ''}
                      >
                        {item.status}
                      </Badge>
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
