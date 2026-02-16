import { useQuery } from "@tanstack/react-query";
import { rateLimiterApi } from "../services/api";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Badge } from "../components/ui/Badge";
import { 
  Activity, 
  Database, 
  CheckCircle2, 
  BarChart3,
  RefreshCw
} from "lucide-react";
import { Button } from "../components/ui/Button";

// Mock data for UI/UX preview
const MOCK_DATA = {
  status: { status: "UP", redisConnected: true, activeBuckets: 42 },
  metrics: { totalAllowedRequests: 8500, totalDeniedRequests: 1500 }
};

export default function Dashboard() {
  const { data: status } = useQuery({
    queryKey: ['system-status'],
    queryFn: async () => (await rateLimiterApi.getStatus()).data,
    initialData: MOCK_DATA.status,
    retry: false
  });

  const { data: metrics } = useQuery({
    queryKey: ['system-metrics'],
    queryFn: async () => (await rateLimiterApi.getMetrics()).data,
    initialData: MOCK_DATA.metrics,
    retry: false
  });

  return (
    <div className="space-y-8">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Dashboard</h1>
          <p className="text-muted-foreground text-sm mt-1">Real-time overview of your distributed rate limiter.</p>
        </div>
        <Button variant="outline" size="sm">
          <RefreshCw className="mr-2 h-4 w-4" />
          Refresh
        </Button>
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">System Status</CardTitle>
            <Activity className="h-4 w-4 text-primary" />
          </CardHeader>
          <CardContent>
            <div className="mt-1">
              <Badge variant="success" className="px-3 py-1 text-white bg-green-500 border-none">Operational</Badge>
            </div>
          </CardContent>
        </Card>

        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Redis Connection</CardTitle>
            <Database className="h-4 w-4 text-primary" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold flex items-center text-green-600">
              <CheckCircle2 className="mr-2 h-5 w-5" /> Connected
            </div>
          </CardContent>
        </Card>

        <Card className="hover:shadow-md transition-shadow">
          <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
            <CardTitle className="text-sm font-medium">Active Buckets</CardTitle>
            <RefreshCw className="h-4 w-4 text-primary" />
          </CardHeader>
          <CardContent>
            <div className="text-3xl font-bold">{status?.activeBuckets}</div>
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
              {(metrics?.totalAllowedRequests || 0) + (metrics?.totalDeniedRequests || 0)}
            </div>
            <p className="text-xs text-muted-foreground mt-1">Total requests processed</p>
          </CardContent>
        </Card>
      </div>

      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-7">
        <Card className="col-span-4">
          <CardHeader>
            <CardTitle>Request Distribution</CardTitle>
          </CardHeader>
          <CardContent>
            <div className="space-y-6 pt-2">
              <div className="space-y-2">
                <div className="flex items-center justify-between text-sm">
                  <span className="font-medium">Allowed Requests</span>
                  <span className="font-bold text-green-600">{(metrics?.totalAllowedRequests || 0).toLocaleString()}</span>
                </div>
                <div className="h-3 w-full rounded-full bg-secondary">
                  <div 
                    className="h-full rounded-full bg-green-500" 
                    style={{ width: '85%' }}
                  />
                </div>
              </div>
              <div className="space-y-2">
                <div className="flex items-center justify-between text-sm">
                  <span className="font-medium">Rate Limited (Denied)</span>
                  <span className="font-bold text-red-600">{(metrics?.totalDeniedRequests || 0).toLocaleString()}</span>
                </div>
                <div className="h-3 w-full rounded-full bg-secondary">
                  <div 
                    className="h-full rounded-full bg-red-500" 
                    style={{ width: '15%' }}
                  />
                </div>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card className="col-span-3">
          <CardHeader>
            <CardTitle>Quick Insights</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="rounded-lg bg-muted/50 p-3">
              <p className="text-sm font-semibold text-muted-foreground">Success Rate</p>
              <p className="text-2xl font-bold text-primary">85.0%</p>
            </div>
            <div className="rounded-lg bg-muted/50 p-3">
              <p className="text-sm font-semibold text-muted-foreground">Peak Traffic</p>
              <p className="text-2xl font-bold text-primary">124 req/s</p>
            </div>
          </CardContent>
        </Card>
      </div>
    </div>
  );
}