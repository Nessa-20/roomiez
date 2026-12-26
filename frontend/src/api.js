import axios from 'axios';
export const api = axios.create({ baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api' });
api.interceptors.request.use(config => { const token = sessionStorage.getItem('roomiezToken'); if (token) config.headers.Authorization = `Bearer ${token}`; return config; });
export function errorText(e) { const d = e.response?.data; return d?.fields ? Object.entries(d.fields).map(([k, v]) => `${k}: ${v}`).join('; ') : d?.message || (e.response?.status === 401 ? 'Please sign in again.' : e.response?.status === 403 ? 'Access denied. Please sign in again.' : 'Request failed. Check that the backend is running.'); }
