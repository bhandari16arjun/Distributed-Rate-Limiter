import { Link, useLocation } from "react-router-dom";
import { 
  LayoutDashboard, 
  BarChart3, 
  Settings, 
  Calendar, 
  Zap, 
  Key, 
  Activity, 
  ShieldCheck 
} from "lucide-react";
import { cn } from "../lib/utils";

const navigation = [
  { name: "Dashboard", href: "/", icon: LayoutDashboard },
  { name: "Analytics", href: "/analytics", icon: BarChart3 },
  { name: "Algorithms", href: "/algorithms", icon: Zap },
  { name: "Configuration", href: "/config", icon: Settings },
  { name: "Scheduling", href: "/scheduling", icon: Calendar },
  { name: "Adaptive", href: "/adaptive", icon: Activity },
  { name: "API Keys", href: "/apikeys", icon: Key },
  { name: "Load Testing", href: "/loadtesting", icon: ShieldCheck },
];

export function Sidebar() {
  const location = useLocation();

  return (
    <div className="flex h-full w-64 flex-col border-r bg-card">
      <div className="flex h-16 items-center border-b px-6">
        <span className="text-lg font-bold text-primary">DRL Manager</span>
      </div>
      <nav className="flex-1 space-y-1 px-3 py-4">
        {navigation.map((item) => {
          const isActive = location.pathname === item.href;
          return (
            <Link
              key={item.name}
              to={item.href}
              className={cn(
                "group flex items-center rounded-md px-3 py-2 text-sm font-medium transition-colors",
                isActive 
                  ? "bg-primary text-primary-foreground" 
                  : "text-muted-foreground hover:bg-accent hover:text-accent-foreground"
              )}
            >
              <item.icon className={cn("mr-3 h-5 w-5", isActive ? "text-primary-foreground" : "text-muted-foreground")} />
              {item.name}
            </Link>
          );
        })}
      </nav>
    </div>
  );
}
