import { useState } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Badge } from "../components/ui/Badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "../components/ui/Table";
import { Plus, Trash2, Save, Layers, Globe, Edit3, X } from "lucide-react";

export default function Configuration() {
  const [globalConfig, setGlobalConfig] = useState({ capacity: 10, refillRate: 1, algorithm: "TOKEN_BUCKET" });
  const [keys, setKeys] = useState([
    { id: '1', key: 'user:premium_vip', capacity: 1000, refillRate: 100, algorithm: 'TOKEN_BUCKET' },
    { id: '2', key: 'user:suspended_404', capacity: 1, refillRate: 1, algorithm: 'FIXED_WINDOW' },
  ]);
  const [patterns, setPatterns] = useState([
    { id: 'p1', pattern: '/api/v1/public/*', capacity: 500, algorithm: 'SLIDING_WINDOW' },
  ]);

  const [modal, setModal] = useState<{ open: boolean; type: 'key' | 'pattern'; editingId: string | null }>({
    open: false, type: 'key', editingId: null
  });
  const [formData, setFormData] = useState({ identifier: '', capacity: 10, refillRate: 1, algorithm: 'TOKEN_BUCKET' });

  const handleOpenModal = (type: 'key' | 'pattern', item?: any) => {
    setModal({ open: true, type, editingId: item?.id || null });
    setFormData({
      identifier: item ? (type === 'key' ? item.key : item.pattern) : '',
      capacity: item?.capacity || 10,
      refillRate: item?.refillRate || 1,
      algorithm: item?.algorithm || 'TOKEN_BUCKET'
    });
  };

  const handleSave = () => {
    if (!formData.identifier) return;
    
    const newItem = { id: modal.editingId || Math.random().toString(), ...formData };
    if (modal.type === 'key') {
      const entry = { id: newItem.id, key: formData.identifier, ...formData };
      setKeys(modal.editingId ? keys.map(k => k.id === modal.editingId ? entry : k) : [...keys, entry]);
    } else {
      const entry = { id: newItem.id, pattern: formData.identifier, ...formData };
      setPatterns(modal.editingId ? patterns.map(p => p.id === modal.editingId ? entry : p) : [...patterns, entry]);
    }
    setModal({ ...modal, open: false });
  };

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div>
        <h1 className="text-3xl font-bold tracking-tight">Configuration</h1>
        <p className="text-muted-foreground text-sm mt-1">Manage global defaults and fine-grained override rules.</p>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        {/* GLOBAL DEFAULTS */}
        <Card className="lg:col-span-1 shadow-sm border-primary/10 transition-shadow hover:shadow-md">
          <CardHeader className="flex flex-row items-center justify-between pb-2 border-b bg-muted/5">
            <CardTitle className="text-sm font-semibold flex items-center gap-2"><Globe className="h-4 w-4 text-primary" /> Global</CardTitle>
            <Badge variant="outline">Default</Badge>
          </CardHeader>
          <CardContent className="pt-6 space-y-4">
            <div className="space-y-1.5">
              <label className="text-[10px] font-bold text-muted-foreground uppercase tracking-widest">Algorithm Strategy</label>
              <select 
                className="w-full h-9 px-3 rounded-md border border-input bg-background text-sm outline-none focus:ring-2 focus:ring-primary" 
                value={globalConfig.algorithm} 
                onChange={e => setGlobalConfig({...globalConfig, algorithm: e.target.value})}
              >
                <option value="TOKEN_BUCKET">TOKEN BUCKET</option>
                <option value="FIXED_WINDOW">FIXED WINDOW</option>
                <option value="LEAKY_BUCKET">LEAKY BUCKET</option>
                <option value="SLIDING_WINDOW">SLIDING WINDOW</option>
              </select>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold text-muted-foreground uppercase">Capacity</label>
                <Input type="number" value={globalConfig.capacity} onChange={e => setGlobalConfig({...globalConfig, capacity: parseInt(e.target.value) || 0})}/>
              </div>
              <div className="space-y-1.5">
                <label className="text-[10px] font-bold text-muted-foreground uppercase">Refill Rate</label>
                <Input type="number" value={globalConfig.refillRate} onChange={e => setGlobalConfig({...globalConfig, refillRate: parseInt(e.target.value) || 0})}/>
              </div>
            </div>
            <Button className="w-full gap-2 font-bold" size="sm" onClick={() => alert("Global configuration saved locally!")}>
              <Save className="h-4 w-4" /> Save Global
            </Button>
          </CardContent>
        </Card>

        {/* KEY OVERRIDES */}
        <Card className="lg:col-span-2 shadow-sm transition-shadow hover:shadow-md">
          <CardHeader className="flex flex-row items-center justify-between pb-2 border-b bg-muted/5">
            <CardTitle className="text-sm font-semibold flex items-center gap-2"><Plus className="h-4 w-4 text-primary" /> Key Overrides</CardTitle>
            <Button variant="outline" size="sm" className="h-8 font-bold text-xs" onClick={() => handleOpenModal('key')}>Add Override</Button>
          </CardHeader>
          <CardContent className="p-0">
            <Table>
              <TableBody>
                {keys.map(k => (
                  <TableRow key={k.id}>
                    <TableCell className="font-mono text-[11px] pl-6 py-3">{k.key}</TableCell>
                    <TableCell className="py-3"><Badge variant="secondary" className="text-[10px] uppercase font-bold px-2 py-0.5">{k.algorithm}</Badge></TableCell>
                    <TableCell className="text-right font-bold text-xs py-3 pr-6">{k.capacity}</TableCell>
                    <TableCell className="pr-4 py-3 text-right">
                      <Button variant="ghost" size="icon" className="h-7 w-7 text-muted-foreground hover:text-primary" onClick={() => handleOpenModal('key', k)}><Edit3 className="h-3.5 w-3.5" /></Button>
                      <Button variant="ghost" size="icon" className="h-7 w-7 text-muted-foreground hover:text-red-500" onClick={() => setKeys(keys.filter(x => x.id !== k.id))}><Trash2 className="h-3.5 w-3.5" /></Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>

        {/* PATTERNS */}
        <Card className="lg:col-span-3 shadow-sm border-orange-100 transition-shadow hover:shadow-md">
          <CardHeader className="flex flex-row items-center justify-between pb-2 border-b bg-orange-50/50">
            <CardTitle className="text-sm font-semibold flex items-center gap-2 text-orange-800 uppercase tracking-widest"><Layers className="h-4 w-4" /> Pattern Rules</CardTitle>
            <Button size="sm" className="h-8 bg-orange-600 hover:bg-orange-700 font-bold text-xs" onClick={() => handleOpenModal('pattern')}>New Pattern</Button>
          </CardHeader>
          <CardContent className="p-0">
            <Table>
              <TableBody>
                {patterns.map(p => (
                  <TableRow key={p.id} className="hover:bg-orange-50/20 transition-colors">
                    <TableCell className="font-mono text-xs pl-6 py-3 font-semibold text-orange-950">{p.pattern}</TableCell>
                    <TableCell className="py-3"><Badge className="bg-orange-100 text-orange-800 border-none text-[10px] uppercase font-black px-2 py-0.5">{p.algorithm}</Badge></TableCell>
                    <TableCell className="text-right font-bold text-xs py-3 pr-6 text-orange-900">{p.capacity}</TableCell>
                    <TableCell className="pr-6 py-3 text-right">
                      <Button variant="ghost" size="icon" className="h-7 w-7 text-orange-400 hover:text-orange-600" onClick={() => handleOpenModal('pattern', p)}><Edit3 className="h-3.5 w-3.5" /></Button>
                      <Button variant="ghost" size="icon" className="h-7 w-7 text-red-400 hover:text-red-600" onClick={() => setPatterns(patterns.filter(x => x.id !== p.id))}><Trash2 className="h-3.5 w-3.5" /></Button>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </div>

      {/* --- FORM MODAL --- */}
      {modal.open && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-[2px] animate-in fade-in duration-200">
          <Card className="w-full max-w-sm shadow-2xl border-primary/20">
            <CardHeader className="flex flex-row items-center justify-between border-b pb-3 py-4 bg-muted/5">
              <CardTitle className="text-base font-bold uppercase tracking-tight">{modal.editingId ? 'Edit' : 'Add'} {modal.type === 'key' ? 'Key Override' : 'Pattern Rule'}</CardTitle>
              <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => setModal({...modal, open: false})}><X className="h-4 w-4"/></Button>
            </CardHeader>
            <CardContent className="pt-5 space-y-4">
              <div className="space-y-1.5">
                <label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">{modal.type === 'key' ? 'Identifier' : 'Pattern (e.g. /api/*)'}</label>
                <Input value={formData.identifier} onChange={e => setFormData({...formData, identifier: e.target.value})} placeholder={modal.type === 'key' ? "user:123" : "/api/*"} className="h-9 text-sm" />
              </div>
              <div className="space-y-1.5">
                <label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Algorithm Strategy</label>
                <select 
                  className="w-full h-9 px-3 rounded-md border border-input bg-background text-sm outline-none focus:ring-2 focus:ring-primary" 
                  value={formData.algorithm} 
                  onChange={e => setFormData({...formData, algorithm: e.target.value})}
                >
                  <option value="TOKEN_BUCKET">TOKEN BUCKET</option>
                  <option value="FIXED_WINDOW">FIXED WINDOW</option>
                  <option value="LEAKY_BUCKET">LEAKY BUCKET</option>
                  <option value="SLIDING_WINDOW">SLIDING WINDOW</option>
                </select>
              </div>
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Capacity</label>
                  <Input type="number" value={formData.capacity} onChange={e => setFormData({...formData, capacity: parseInt(e.target.value) || 0})} className="h-9 text-sm" />
                </div>
                <div className="space-y-1.5">
                  <label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Refill Rate</label>
                  <Input type="number" value={formData.refillRate} onChange={e => setFormData({...formData, refillRate: parseInt(e.target.value) || 0})} className="h-9 text-sm" />
                </div>
              </div>
              <Button className="w-full bg-primary font-bold shadow-md shadow-primary/20 h-10 mt-2" onClick={handleSave}>
                {modal.editingId ? 'Save Changes' : 'Create Rule'}
              </Button>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
}