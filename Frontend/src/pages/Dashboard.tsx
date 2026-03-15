import { useQuery } from "@tanstack/react-query";
import { rateLimiterApi } from "../services/api";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Badge } from "../components/ui/Badge";
import { 
  Activity, 
  Database, 
  CheckCircle2, 
  XCircle,
  BarChart3,
  RefreshCw
} from "lucide-react";
import { Button } from "../components/ui/Button";

export default function Dashboard() {
  const { data: status, refetch: refetchStatus, isLoading: statusLoading } = useQuery({
    queryKey: ['system-status'],
    queryFn: async () => (await rateLimiterApi.getStatus()).data,
    refetchInterval: 5000
  });

  const { data: metrics, refetch: refetchMetrics, isLoading: metricsLoading } = useQuery({
    queryKey: ['system-metrics'],
    queryFn: async () => (await rateLimiterApi.getMetrics()).data,
    refetchInterval: 5000
  });

  const handleRefresh = () => {
    refetchStatus();
    refetchMetrics();
  };

  const totalAllowed = metrics?.totalAllowedRequests || 0;
  const totalDenied = metrics?.totalDeniedRequests || 0;
  const totalRequests = totalAllowed + totalDenied;
  
  const successRate = totalRequests > 0 
    ? ((totalAllowed / totalRequests) * 100).toFixed(1) 
    : "0.0";

  const allowedPercent = totalRequests > 0 ? (totalAllowed / totalRequests) * 100 : 0;
  const deniedPercent = totalRequests > 0 ? (totalDenied / totalRequests) * 100 : 0;

  const isOperational = status?.status === "UP";
  const isRedisConnected = status?.redisConnected || false;

  return (
    <div className="space-y-8 animate-in fade-in duration-500">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Dashboard</h1>
          <p className="text-muted-foreground text-sm mt-1">Real-time overview of your distributed rate limiter.</p>
        </div>
        <Button variant="outline" size="sm" onClick={handleRefresh} disabled={statusLoading || metricsLoading}>
          <RefreshCw className={`mr-2 h-4 w-4 ${(statusLoading || metricsLoading) ? 'animate-spin' : ''}`} />
          Refresh
        </Button>
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">System Status</CardTitle>
            <Activity className={`h-4 w-4 ${isOperational ? 'text-green-500' : 'text-red-500'}`} />
          </CardHeader>
          <CardContent>
            <div className="mt-1">
              <Badge 
                variant={isOperational ? "success" : "destructive"} 
                className={`px-3 py-1 text-white border-none ${isOperational ? 'bg-green-500' : 'bg-red-500'}`}
              >
                {isOperational ? 'Operational' : 'Degraded'}
              </Badge>
            </div>
          </CardContent>
        </Card>

        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Redis Connection</CardTitle>
            <Database className={`h-4 w-4 ${isRedisConnected ? 'text-green-500' : 'text-red-500'}`} />
          </CardHeader>
          <CardContent>
            <div className={`text-2xl font-bold flex items-center ${isRedisConnected ? 'text-green-600' : 'text-red-600'}`}>
              {isRedisConnected ? (
                <><CheckCircle2 className="mr-2 h-5 w-5" /> Connected</>
              ) : (
                <><XCircle className="mr-2 h-5 w-5" /> Disconnected</>
              )}
            </div>
          </CardContent>
        </Card>

        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Active Buckets</CardTitle>
            <RefreshCw className="h-4 w-4 text-primary" />
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-bold">{status?.activeBuckets || 0}</div>
            <p className="text-xs text-muted-foreground mt-1">Keys currently tracked</p>
          </CardContent>
        </Card>

        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Throughput</CardTitle>
            <BarChart3 className="h-4 w-4 text-primary" />
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-bold">
              {totalRequests.toLocaleString()}
            </div>
            <p className="text-xs text-muted-foreground mt-1">Total requests processed</p>
          </CardContent>
        </Card>
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-7">
        <Card className="col-span-4 shadow-sm">
          <CardHeader>
            <CardTitle className="text-lg">Request Distribution</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-6 pt-2">
              <div className="space-y-2">
                <div className="flex items-center justify-between text-sm">
                  <span className="font-medium">Allowed Requests</span>
                  <span className="font-bold text-green-600">{totalAllowed.toLocaleString()}</span>
                </div>
                <div className="h-3 w-full rounded-full bg-secondary overflow-hidden">
                  <div 
                    className="h-full bg-green-500 transition-all duration-1000" 
                    style={{ width: `${allowedPercent}%` }}
                  />
                </div>
              </div>
              <div className="space-y-2">
                <div className="flex items-center justify-between text-sm">
                  <span className="font-medium">Rate Limited (Denied)</span>
                  <span className="font-bold text-red-600">{totalDenied.toLocaleString()}</span>
                </div>
                <div className="h-3 w-full rounded-full bg-secondary overflow-hidden">
                  <div 
                    className="h-full bg-red-500 transition-all duration-1000" 
                    style={{ width: `${deniedPercent}%` }}
                  />
                </div>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="col-span-3 shadow-sm">
          <CardHeader>
            <CardTitle className="text-lg">Quick Insights</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="rounded-xl bg-muted/30 p-4 border border-border/50">
              <p className="text-xs font-black text-muted-foreground uppercase tracking-widest">Success Rate</p>
              <p className={`text-3xl font-black mt-1 ${parseFloat(successRate) > 90 ? 'text-green-600' : parseFloat(successRate) > 0 ? 'text-orange-500' : 'text-slate-400'}`}>
                {successRate}%
              </p>
            </div>
            <div className="rounded-xl bg-muted/30 p-4 border border-border/50">
              <p className="text-xs font-black text-muted-foreground uppercase tracking-widest">Peak Traffic</p>
              <p className="text-3xl font-black mt-1 text-primary">
                0 <span className="text-xs font-bold text-muted-foreground tracking-normal">req/s</span>
              </p>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}
