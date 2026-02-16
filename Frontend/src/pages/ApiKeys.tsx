import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Badge } from "../components/ui/Badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "../components/ui/Table";
import { Key, Plus, Copy, Trash2, ShieldCheck, ShieldX, Search, X } from "lucide-react";

// --- Rich Dummy Data for UX Preview ---
const mockApiKeys = [
  { id: '1', name: 'Production Dashboard', key: 'rl_live_4f2a9b...8e3c', status: 'active', usage: 'High', created: '2026-01-15' },
  { id: '2', name: 'Mobile App Client', key: 'rl_live_7d1e2f...9a4b', status: 'active', usage: 'Medium', created: '2026-02-01' },
  { id: '3', name: 'Staging Environment', key: 'rl_test_3c5d7a...1f2e', status: 'inactive', usage: 'Low', created: '2026-02-10' },
];

export default function ApiKeys() {
  const [keys, setKeys] = useState(mockApiKeys);
  const [search, setSearch] = useState("");
  const [showModal, setShowModal] = useState(false);

  const filteredKeys = keys.filter(k => k.name.toLowerCase().includes(search.toLowerCase()));

  const deleteKey = (id: string) => {
    if (window.confirm("Revoke this API key? Access will be lost immediately.")) {
      setKeys(keys.filter(k => k.id !== id));
    }
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-3xl font-bold tracking-tight">API Keys</h1>
          <p className="text-muted-foreground text-sm mt-1">Manage secure access tokens for your rate limiter.</p>
        </div>
        <Button onClick={() => setShowModal(true)} className="gap-2 shadow-lg shadow-primary/20">
          <Plus className="h-4 w-4" /> Create New Key
        </Button>
      </div>

      <div className="grid gap-4 md:grid-cols-3">
        <Card className="border-none bg-muted/30 shadow-sm">
          <CardContent className="p-6 flex items-center justify-between">
            <div>
              <p className="text-xs font-bold text-muted-foreground uppercase tracking-widest">Active Keys</p>
              <p className="text-3xl font-black mt-1">2</p>
            </div>
            <ShieldCheck className="h-8 w-8 text-green-500 opacity-20" />
          </CardContent>
        </Card>
        <Card className="border-none bg-muted/30 shadow-sm">
          <CardContent className="p-6 flex items-center justify-between">
            <div>
              <p className="text-xs font-bold text-muted-foreground uppercase tracking-widest">Revoked</p>
              <p className="text-3xl font-black mt-1">1</p>
            </div>
            <ShieldX className="h-8 w-8 text-red-500 opacity-20" />
          </CardContent>
        </Card>
      </div>

      <Card className="shadow-sm">
        <CardHeader className="border-b bg-muted/5 py-4">
          <div className="flex flex-col md:flex-row md:items-center justify-between gap-4">
            <CardTitle className="text-sm font-semibold flex items-center gap-2">
              <Key className="h-4 w-4 text-primary" /> Key Management
            </CardTitle>
            <div className="relative w-full md:w-64">
              <Search className="absolute left-2.5 top-2.5 h-4 w-4 text-muted-foreground" />
              <Input 
                placeholder="Search keys..." 
                className="pl-9 h-9 text-xs" 
                value={search}
                onChange={(e) => setSearch(e.target.value)}
              />
            </div>
          </div>
        </CardHeader>
        <CardContent className="p-0">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="pl-6 h-10 text-xs uppercase font-bold">Name</TableHead>
                <TableHead className="h-10 text-xs uppercase font-bold">API Key</TableHead>
                <TableHead className="h-10 text-xs uppercase font-bold">Status</TableHead>
                <TableHead className="h-10 text-xs uppercase font-bold">Created</TableHead>
                <TableHead className="text-right pr-6 h-10 text-xs uppercase font-bold">Action</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {filteredKeys.map((k) => (
                <TableRow key={k.id} className="hover:bg-muted/50 transition-colors">
                  <TableCell className="font-semibold text-sm pl-6 py-4">{k.name}</TableCell>
                  <TableCell className="font-mono text-[11px] text-muted-foreground py-4">
                    <div className="flex items-center gap-2">
                      {k.key}
                      <Button variant="ghost" size="icon" className="h-6 w-6"><Copy className="h-3 w-3"/></Button>
                    </div>
                  </TableCell>
                  <TableCell className="py-4">
                    <Badge variant={k.status === 'active' ? 'success' : 'secondary'} className={`text-[9px] font-bold uppercase border-none ${k.status === 'active' ? 'bg-green-500 text-white' : ''}`}>
                      {k.status}
                    </Badge>
                  </TableCell>
                  <TableCell className="text-xs text-muted-foreground py-4">{k.created}</TableCell>
                  <TableCell className="text-right pr-6 py-4">
                    <Button variant="ghost" size="icon" className="h-8 w-8 text-red-400 hover:text-red-600" onClick={() => deleteKey(k.id)}>
                      <Trash2 className="h-4 w-4" />
                    </Button>
                  </TableCell>
                </TableRow>
              ))}
            </TableBody>
          </Table>
        </CardContent>
      </Card>

      {showModal && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-[2px] animate-in fade-in duration-200">
          <Card className="w-full max-w-sm shadow-2xl border-primary/20">
            <CardHeader className="flex flex-row items-center justify-between border-b pb-3 py-4 bg-muted/5">
              <CardTitle className="text-base font-bold">Generate New API Key</CardTitle>
              <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => setShowModal(false)}><X className="h-4 w-4"/></Button>
            </CardHeader>
            <CardContent className="pt-6 space-y-4">
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold uppercase text-muted-foreground tracking-widest">Key Description Name</label>
                <Input placeholder="e.g. Marketing Dashboard" className="h-9 text-sm" />
              </div>
              <div className="p-3 bg-blue-50 border border-blue-100 rounded-lg">
                <p className="text-[10px] text-blue-700 leading-snug italic font-medium">
                  New keys will inherit the global default rate limits unless overridden in the Configuration section.
                </p>
              </div>
              <Button className="w-full font-bold shadow-md shadow-primary/20 h-10 mt-2" onClick={() => setShowModal(false)}>
                CREATE API KEY
              </Button>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
}
