import { useState, useEffect } from "react";
import { Card, CardContent, CardHeader, CardTitle } from "../components/ui/Card";
import { Button } from "../components/ui/Button";
import { Input } from "../components/ui/Input";
import { Badge } from "../components/ui/Badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "../components/ui/Table";
import { Plus, Trash2, Globe, Edit3, RefreshCw, X, ShieldCheck } from "lucide-react";
import { rateLimiterApi } from "../services/api";

export default function Configuration() {
  const [loading, setLoading] = useState(true);
  const [globalConfig, setGlobalConfig] = useState<any>({
    capacity: 10,
    refillRate: 1,
    windowMs: 60000,
    algorithm: "TOKEN_BUCKET",
    logic: 'ALL_MUST_PASS',
    layers: []
  });

  const [keys, setKeys] = useState<any[]>([]);
  const [patterns, setPatterns] = useState<any[]>([]);

  // Modal State
  const [modal, setModal] = useState<{ open: boolean; type: 'key' | 'pattern' | 'global'; editingId: string | null }>({
    open: false, type: 'key', editingId: null
  });
  
  const [formData, setFormData] = useState<any>({ 
    identifier: '', 
    capacity: 10, 
    refillRate: 1, 
    algorithm: 'TOKEN_BUCKET',
    combinationLogic: 'ALL_MUST_PASS',
    layers: []
  });

  const loadConfig = async () => {
    try {
      const res = await rateLimiterApi.getConfig();
      const data = res.data;
      if (data) {
        setGlobalConfig({
          capacity: data.defaultCapacity,
          refillRate: data.defaultRefillRate,
          windowMs: data.defaultWindowMs,
          algorithm: data.defaultAlgorithm,
          logic: data.defaultCombinationLogic || 'ALL_MUST_PASS',
          layers: data.defaultLayers || []
        });

        // Map keys from backend
        if (data.keys) {
          const mappedKeys = Object.entries(data.keys).map(([key, config]: [string, any], index) => ({
            id: `k-${index}`,
            key,
            capacity: config.capacity,
            refillRate: config.refillRate,
            algorithm: config.algorithm,
            logic: config.combinationLogic,
            layers: config.layers
          }));
          setKeys(mappedKeys);
        }

        // Map patterns from backend
        if (data.patterns) {
          const mappedPatterns = Object.entries(data.patterns).map(([pattern, config]: [string, any], index) => ({
            id: `p-${index}`,
            pattern,
            capacity: config.capacity,
            refillRate: config.refillRate,
            algorithm: config.algorithm,
            logic: config.combinationLogic,
            layers: config.layers
          }));
          setPatterns(mappedPatterns);
        }
      }
    } catch (e) { console.error("Syncing disabled, using local preview"); }
    finally { setLoading(false); }
  };

  useEffect(() => { loadConfig(); }, []);

  const handleOpenModal = (type: 'key' | 'pattern' | 'global', item?: any) => {
    setModal({ open: true, type, editingId: item?.id || null });
    const source = type === 'global' ? globalConfig : item;
    setFormData({
      identifier: type === 'global' ? 'SYSTEM_DEFAULT' : (type === 'key' ? item?.key : item?.pattern) || '',
      capacity: source?.capacity || 10,
      refillRate: source?.refillRate || 1,
      algorithm: source?.algorithm || 'TOKEN_BUCKET',
      combinationLogic: (type === 'global' ? globalConfig?.logic : item?.logic) || 'ALL_MUST_PASS',
      layers: source?.layers || []
    });
  };

  const addLayer = () => {
    setFormData((prev: any) => ({
      ...prev,
      layers: [...prev.layers, { id: Date.now(), algorithm: 'TOKEN_BUCKET', capacity: 10, refillRate: 1 }]
    }));
  };

  const handleSave = async () => {
    if (!formData.identifier && modal.type !== 'global') return;
    
    const backendPayload = {
      capacity: formData.capacity,
      refillRate: formData.refillRate,
      algorithm: formData.algorithm,
      combinationLogic: formData.algorithm === 'COMPOSITE' ? formData.combinationLogic : undefined,
      layers: formData.algorithm === 'COMPOSITE' ? formData.layers.map((l: any) => ({
        name: `layer-${l.id}`,
        algorithm: l.algorithm,
        capacity: l.capacity,
        refillRate: l.refillRate
      })) : []
    };

    try {
      if (modal.type === 'global') {
        await rateLimiterApi.updateDefaultConfig(backendPayload);
      } else if (modal.type === 'key') {
        await rateLimiterApi.updateKeyConfig(formData.identifier, backendPayload);
      } else if (modal.type === 'pattern') {
        await rateLimiterApi.updatePatternConfig(formData.identifier, backendPayload);
      }
      
      // Reload UI after successful save
      await loadConfig();
      setModal({ ...modal, open: false });
    } catch (e) {
      console.error("Save failed", e);
      alert("Failed to save to backend. Check console.");
    }
  };

  const deleteKey = (id: string) => setKeys(prev => prev.filter(k => k.id !== id));
  const deletePattern = (id: string) => setPatterns(prev => prev.filter(p => p.id !== id));

  return (
    <div className="space-y-8 animate-in fade-in duration-500 pb-20">
      <div className="flex items-center justify-between">
        <h1 className="text-3xl font-bold tracking-tight">Configuration</h1>
        <Button variant="outline" size="sm" onClick={loadConfig}><RefreshCw className="mr-2 h-4 w-4" /> Reload</Button>
      </div>

      <div className="grid gap-6 lg:grid-cols-3">
        {/* GLOBAL */}
        <Card className="lg:col-span-1 shadow-sm border-primary/10 transition-shadow hover:shadow-md">
          <CardHeader className="flex flex-row items-center justify-between pb-2 border-b bg-muted/5">
            <CardTitle className="text-sm font-semibold flex items-center gap-2"><Globe className="h-4 w-4 text-primary" /> Global</CardTitle>
            <Badge variant="outline">Default</Badge>
          </CardHeader>
          <CardContent className="pt-6 space-y-4 text-sm">
            <div className="flex justify-between"><span>Algorithm:</span><Badge variant="secondary" className="text-[10px] font-bold">{globalConfig.algorithm}</Badge></div>
            <div className="flex justify-between"><span>Capacity:</span><b>{globalConfig.capacity}</b></div>
            <div className="flex justify-between"><span>Refill Rate:</span><b>{globalConfig.refillRate}/s</b></div>
            {globalConfig.algorithm === 'COMPOSITE' && <Badge className="w-full bg-orange-50 text-orange-800 border-orange-200 text-[10px] py-1">LOGIC: {globalConfig.logic}</Badge>}
            <Button className="w-full mt-2 font-bold gap-2" size="sm" onClick={() => handleOpenModal('global')}><Edit3 className="h-3 w-3" /> Edit Global</Button>
          </CardContent>
        </Card>

        {/* KEYS */}
        <Card className="lg:col-span-2 shadow-sm transition-shadow hover:shadow-md">
          <CardHeader className="flex flex-row items-center justify-between pb-2 border-b bg-muted/5">
            <CardTitle className="text-sm font-semibold flex items-center gap-2"><Plus className="h-4 w-4 text-primary" /> Key Overrides</CardTitle>
            <Button variant="outline" size="sm" className="h-8 font-bold text-xs" onClick={() => handleOpenModal('key')}>Add Rule</Button>
          </CardHeader>
          <CardContent className="p-0">
            <Table>
              <TableBody>
                {keys.map(k => (
                  <TableRow key={k.id}>
                    <TableCell className="font-mono text-[11px] pl-6 py-3">{k.key}</TableCell>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <Badge variant="secondary" className="text-[10px] font-bold">{k.algorithm}</Badge>
                        {k.algorithm === 'COMPOSITE' && <span className="text-[9px] font-bold text-orange-600">({k.logic})</span>}
                      </div>
                    </TableCell>
                    <TableCell className="text-right pr-4">
                      <div className="flex justify-end gap-1">
                        <Button variant="ghost" size="icon" className="h-7 w-7 text-muted-foreground" onClick={() => handleOpenModal('key', k)}><Edit3 className="h-3.5 w-3.5" /></Button>
                        <Button variant="ghost" size="icon" className="h-7 w-7 text-red-400" onClick={() => deleteKey(k.id)}><Trash2 className="h-3.5 w-3.5" /></Button>
                      </div>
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
            <CardTitle className="text-sm font-semibold flex items-center gap-2 text-orange-800 uppercase tracking-widest">Pattern Rules</CardTitle>
            <Button size="sm" className="h-8 bg-orange-600 hover:bg-orange-700 font-bold text-xs" onClick={() => handleOpenModal('pattern')}>New Pattern</Button>
          </CardHeader>
          <CardContent className="p-0">
            <Table>
              <TableBody>
                {patterns.map(p => (
                  <TableRow key={p.id}>
                    <TableCell className="font-mono text-xs pl-6 py-3 font-semibold text-orange-950">{p.pattern}</TableCell>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <Badge className={`text-[10px] font-black border-none ${p.algorithm === 'COMPOSITE' ? 'bg-orange-600 text-white' : 'bg-orange-100 text-orange-800'}`}>{p.algorithm}</Badge>
                        {p.algorithm === 'COMPOSITE' && <span className="text-[9px] font-bold text-orange-700 italic">({p.logic})</span>}
                      </div>
                    </TableCell>
                    <TableCell className="text-right pr-6">
                      <div className="flex justify-end gap-1">
                        <Button variant="ghost" size="icon" className="h-7 w-7 text-orange-400" onClick={() => handleOpenModal('pattern', p)}><Edit3 className="h-3.5 w-3.5" /></Button>
                        <Button variant="ghost" size="icon" className="h-7 w-7 text-red-400" onClick={() => deletePattern(p.id)}><Trash2 className="h-3.5 w-3.5" /></Button>
                      </div>
                    </TableCell>
                  </TableRow>
                ))}
              </TableBody>
            </Table>
          </CardContent>
        </Card>
      </div>

      {modal.open && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/40 backdrop-blur-[2px] animate-in fade-in duration-200 p-4">
          <Card className={`w-full max-w-lg shadow-2xl ${formData.algorithm === 'COMPOSITE' ? 'border-orange-200' : 'border-primary/20'}`}>
            <CardHeader className="flex flex-row items-center justify-between border-b py-4 bg-muted/5">
              <CardTitle className="text-base font-bold uppercase tracking-tight">{modal.type === 'global' ? 'System Defaults' : (modal.editingId ? 'Edit' : 'Add') + ' ' + modal.type}</CardTitle>
              <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => setModal({...modal, open: false})}><X className="h-4 w-4"/></Button>
            </CardHeader>
            <CardContent className="pt-5 space-y-6 max-h-[80vh] overflow-y-auto text-sm">
              <div className="grid grid-cols-2 gap-4">
                <div className="space-y-1.5">
                  <label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Identifier</label>
                  <Input value={formData.identifier} disabled={modal.type === 'global'} onChange={e => setFormData({...formData, identifier: e.target.value})} className="h-9" />
                </div>
                <div className="space-y-1.5">
                  <label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Algorithm</label>
                  <select className="w-full h-9 px-3 rounded-md border text-sm" value={formData.algorithm} onChange={e => setFormData({...formData, algorithm: e.target.value})}>
                    {["TOKEN_BUCKET", "FIXED_WINDOW", "LEAKY_BUCKET", "SLIDING_WINDOW", "COMPOSITE"].map(a => <option key={a} value={a}>{a}</option>)}
                  </select>
                </div>
              </div>

              {formData.algorithm === 'COMPOSITE' ? (
                <div className="space-y-4 p-4 bg-orange-50 border border-orange-100 rounded-xl">
                  <div className="flex items-center justify-between">
                    <span className="text-[11px] font-bold text-orange-800 flex items-center gap-2 tracking-widest"><ShieldCheck className="h-4 w-4" /> Multi-Layer Config</span>
                    <select className="h-7 px-2 rounded border border-orange-200 text-[10px] font-bold" value={formData.combinationLogic} onChange={e => setFormData({...formData, combinationLogic: e.target.value})}>
                      {["ALL_MUST_PASS", "ANY_CAN_PASS", "WEIGHTED", "PRIORITY_BASED"].map(l => <option key={l} value={l}>{l.replace(/_/g, ' ')}</option>)}
                    </select>
                  </div>
                  <div className="space-y-3">
                    {formData.layers.map((layer: any, i: number) => (
                      <div key={layer.id} className="p-3 bg-white rounded-lg border border-orange-200 shadow-sm flex items-center gap-3">
                        <span className="text-[10px] font-black text-orange-600 uppercase">L{i+1}</span>
                        <select className="h-8 px-2 rounded border text-[10px] flex-1" value={layer.algorithm} onChange={e => setFormData({...formData, layers: formData.layers.map((l: any) => l.id === layer.id ? {...l, algorithm: e.target.value} : l)})}>
                          <option value="TOKEN_BUCKET">TOKEN</option>
                          <option value="FIXED_WINDOW">FIXED</option>
                          <option value="LEAKY_BUCKET">LEAKY</option>
                          <option value="SLIDING_WINDOW">SLIDING</option>
                        </select>
                        <Input type="number" placeholder="Cap" className="h-8 w-16 text-[10px]" value={layer.capacity} onChange={e => setFormData({...formData, layers: formData.layers.map((l: any) => l.id === layer.id ? {...l, capacity: parseInt(e.target.value)} : l)})}/>
                        <Button variant="ghost" size="icon" className="h-6 w-6 text-red-300 hover:text-red-500" onClick={() => setFormData({...formData, layers: formData.layers.filter((l: any) => l.id !== layer.id)})}><Trash2 className="h-3 w-3"/></Button>
                      </div>
                    ))}
                    <Button variant="outline" className="w-full border-dashed border-orange-300 text-orange-700 bg-white h-9 text-xs gap-2" onClick={addLayer}><Plus className="h-3.5 w-3.5" /> Add Layer</Button>
                  </div>
                </div>
              ) : (
                <div className="grid grid-cols-2 gap-4">
                  <div className="space-y-1.5"><label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Capacity</label><Input type="number" value={formData.capacity} onChange={e => setFormData({...formData, capacity: parseInt(e.target.value) || 0})}/></div>
                  <div className="space-y-1.5"><label className="text-[10px] font-black uppercase text-muted-foreground tracking-widest">Refill Rate</label><Input type="number" value={formData.refillRate} onChange={e => setFormData({...formData, refillRate: parseInt(e.target.value) || 0})}/></div>
                </div>
              )}
              <Button className={`w-full font-bold shadow-md h-11 ${formData.algorithm === 'COMPOSITE' ? 'bg-orange-600 hover:bg-orange-700' : 'bg-primary'}`} onClick={handleSave}>Save Changes</Button>
            </CardContent>
          </Card>
        </div>
      )}
    </div>
  );
}
