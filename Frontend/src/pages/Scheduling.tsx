import { useState } from "react";
import { 
  Calendar, 
  Clock, 
  Plus, 
  Trash2, 
  Edit, 
  AlertCircle,
  Activity,
  X,
  ShieldAlert
} from "lucide-react";
import { Button } from "../components/ui/Button";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Badge } from "../components/ui/Badge";
import { Input } from "../components/ui/Input";

export default function Scheduling() {
  const [schedules, setSchedules] = useState<any[]>([
    { name: "Weekend Sale", keyPattern: "api:v1:checkout/*", type: "RECURRING", active: true, enabled: true, priority: 10, timezone: "UTC", cronExpression: "0 0 * * 6,0" },
    { name: "Maintenance Window", keyPattern: "*", type: "ONE_TIME", active: false, enabled: false, priority: 100, timezone: "UTC", startTime: "2026-02-20T02:00:00Z", endTime: "2026-02-20T04:00:00Z" }
  ]);

  const [showModal, setShowModal] = useState(false);
  const [isEmergency, setIsEmergency] = useState(false);

  const stats = [
    { label: "Total", value: schedules.length, icon: Calendar, color: "text-blue-500" },
    { label: "Active Now", value: schedules.filter(s => s.active).length, icon: Activity, color: "text-green-500" },
    { label: "Recurring", value: schedules.filter(s => s.type === 'RECURRING').length, icon: Clock, color: "text-purple-500" }
  ];

  const deleteSchedule = (name: string) => {
    if (window.confirm(`Delete schedule "${name}"?`)) {
      setSchedules(schedules.filter(s => s.name !== name));
    }
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight text-foreground">Schedule Management</h1>
          <p className="text-muted-foreground text-sm mt-1">Time-based dynamic rate limiting and emergency controls.</p>
        </div>
        <div className="flex gap-3">
          <Button onClick={() => { setIsEmergency(true); setShowModal(true); }} variant="destructive" className="shadow-lg shadow-red-100">
            <AlertCircle className="mr-2 h-4 w-4" /> Emergency Limit
          </Button>
          <Button onClick={() => { setIsEmergency(false); setShowModal(true); }}>
            <Plus className="mr-2 h-4 w-4" /> Create Schedule
          </Button>
        </div>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        {stats.map((item) => (
          <Card key={item.label} className="border-none shadow-sm bg-muted/30">
            <CardContent className="p-6 flex items-center justify-between">
              <div>
                <p className="text-xs font-bold text-muted-foreground uppercase tracking-widest">{item.label}</p>
                <p className="text-3xl font-black mt-1">{item.value}</p>
              </div>
              <item.icon className={`h-10 w-10 ${item.color} opacity-20`} />
            </CardContent>
          </Card>
        ))}
      </div>

      <div className="space-y-4">
        {schedules.map((s) => (
          <Card key={s.name} className={`overflow-hidden transition-all hover:shadow-md ${s.active ? 'border-primary shadow-sm' : 'border-muted'}`}>
            <CardHeader className="py-4 border-b bg-muted/5 flex flex-row items-center justify-between">
              <div className="space-y-1">
                <div className="flex items-center gap-2">
                  <CardTitle className="text-lg font-bold">{s.name}</CardTitle>
                  {s.active && <Badge className="bg-green-500 text-white border-none text-[10px] font-bold px-2 py-0.5">ACTIVE</Badge>}
                  {!s.enabled && <Badge variant="secondary" className="text-[10px] font-bold px-2 py-0.5">DISABLED</Badge>}
                </div>
                <p className="text-xs text-muted-foreground font-mono italic">Pattern: {s.keyPattern}</p>
              </div>
              <div className="flex gap-1">
                <Button variant="ghost" size="icon" className="h-8 w-8 text-muted-foreground"><Edit className="h-4 w-4" /></Button>
                <Button variant="ghost" size="icon" className="h-8 w-8 text-red-400 hover:text-red-600" onClick={() => deleteSchedule(s.name)}><Trash2 className="h-4 w-4" /></Button>
              </div>
            </CardHeader>
            <CardContent className="py-4 grid md:grid-cols-4 gap-6">
               <div className="space-y-1">
                 <p className="text-[10px] font-bold text-muted-foreground uppercase tracking-widest">Type</p>
                 <Badge variant="outline" className="text-[10px] gap-1.5 py-0.5 font-bold border-muted-foreground/20">
                   {s.type === 'RECURRING' ? <Clock className="h-3 w-3" /> : <Calendar className="h-3 w-3" />}
                   {s.type}
                 </Badge>
               </div>
               <div className="space-y-1">
                 <p className="text-[10px] font-bold text-muted-foreground uppercase tracking-widest">Priority</p>
                 <p className="text-sm font-semibold">{s.priority}</p>
               </div>
               <div className="space-y-1 md:col-span-2">
                 <p className="text-[10px] font-bold text-muted-foreground uppercase tracking-widest">{s.type === 'RECURRING' ? 'Cron Schedule' : 'Active Window'}</p>
                 <p className="text-sm font-medium text-slate-700">{s.cronExpression || `${new Date(s.startTime).toLocaleString()} - ${new Date(s.endTime).toLocaleString()}`}</p>
               </div>
            </CardContent>
          </Card>
        ))}
      </div>

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-[2px] animate-in fade-in duration-200">
          <Card className={`w-full max-w-sm shadow-2xl ${isEmergency ? 'border-red-200' : 'border-primary/20'}`}>
            <CardHeader className={`flex flex-row items-center justify-between border-b py-4 ${isEmergency ? 'bg-red-50' : 'bg-muted/5'}`}>
              <CardTitle className="text-base font-bold flex items-center gap-2">
                {isEmergency ? <ShieldAlert className="h-5 w-5 text-red-600" /> : <Plus className="h-5 w-5 text-primary" />}
                {isEmergency ? 'Emergency Rate Limit' : 'New Schedule'}
              </CardTitle>
              <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => setShowModal(false)}><X className="h-4 w-4"/></Button>
            </CardHeader>
            <CardContent className="pt-6 space-y-4">
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-tight">Schedule Name</label>
                <Input placeholder={isEmergency ? "DDoS Throttling" : "Holiday Rule"} className="h-9 text-sm" />
              </div>
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-tight">Key Pattern</label>
                <Input placeholder="*" defaultValue="*" className="h-9 text-sm font-mono" />
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-tight">Capacity</label>
                  <Input type="number" placeholder="10" className="h-9 text-sm" />
                </div>
                <div className="space-y-1.5">
                  <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-tight">Refill Rate</label>
                  <Input type="number" placeholder="1" className="h-9 text-sm" />
                </div>
              </div>
              <Button className={`w-full font-bold mt-4 h-10 ${isEmergency ? 'bg-red-600 hover:bg-red-700 shadow-red-200 shadow-lg' : ''}`} onClick={() => setShowModal(false)}>
                {isEmergency ? 'ACTIVATE EMERGENCY LIMIT' : 'Create Schedule'}
              </Button>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
}
