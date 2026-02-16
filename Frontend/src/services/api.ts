import axios from 'axios';

const API_BASE_URL = 'http://localhost:8080/api';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Admin Authentication (Basic Auth)
const getAdminHeaders = () => ({
  Authorization: 'Basic ' + btoa('admin:admin123'),
});

export const rateLimiterApi = {
  // Core Rate Limiting
  checkLimit: (key: string, tokens: number = 1, algorithm?: string) => 
    apiClient.post('/ratelimit/check', { key, tokens, algorithm }),
  
  getStatus: () => apiClient.get('/ratelimit/status'),

  // Configuration Management
  getConfig: () => apiClient.get('/ratelimit/config', { headers: getAdminHeaders() }),
  
  updateDefaultConfig: (config: any) => 
    apiClient.post('/ratelimit/config/default', config, { headers: getAdminHeaders() }),
  
  updateKeyConfig: (key: string, config: any) => 
    apiClient.post(`/ratelimit/config/keys/${key}`, config, { headers: getAdminHeaders() }),
  
  updatePatternConfig: (pattern: string, config: any) => 
    apiClient.post(`/ratelimit/config/patterns?pattern=${pattern}`, config, { headers: getAdminHeaders() }),
  
  reloadConfig: () => apiClient.post('/ratelimit/config/reload', {}, { headers: getAdminHeaders() }),

  // Admin Operations
  clearAll: () => apiClient.post('/admin/clear', {}, { headers: getAdminHeaders() }),
  
  getKeyLimits: (key: string) => apiClient.get(`/admin/limits/${key}`, { headers: getAdminHeaders() }),

  // Metrics
  getMetrics: () => apiClient.get('/metrics'),

  // Adaptive Scaling
  getAdaptiveStatus: (key: string) => apiClient.get(`/adaptive/status/${key}`),
  
  setAdaptiveOverride: (key: string, override: any) => 
    apiClient.post(`/adaptive/override/${key}`, override),
  
  removeAdaptiveOverride: (key: string) => 
    apiClient.delete(`/adaptive/override/${key}`),

  // Benchmarking
  runBenchmark: (request: any) => apiClient.post('/benchmark/run', request),
  
  // Performance History
  getPerformanceHistory: (testName: string) => apiClient.get(`/performance/history/${testName}`),
  
  analyzeRegression: (baseline: any) => apiClient.post('/performance/regression/analyze', baseline),

  // Scheduling
  getSchedules: () => apiClient.get('/ratelimit/schedule'),
  
  createSchedule: (schedule: any) => apiClient.post('/ratelimit/schedule', schedule),
  
  deleteSchedule: (name: string) => apiClient.delete(`/ratelimit/schedule/${name}`),
  
  createEmergencySchedule: (request: any) => apiClient.post('/ratelimit/schedule/emergency', request),
};
