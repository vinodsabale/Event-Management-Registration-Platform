import axios from 'axios';

const api = axios.create({ baseURL: import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1' });
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('accessToken');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});
let refreshing = false;
let waiters = [];
api.interceptors.response.use(r => r, async error => {
  const original = error.config;
  if (error.response?.status === 401 && !original?._retry && localStorage.getItem('refreshToken') &&
      !original?.url?.includes('/auth/login') && !original?.url?.includes('/auth/refresh')) {
    original._retry = true;
    if (refreshing) {
      return new Promise((resolve, reject) => waiters.push({resolve,reject})).then(token => {
        original.headers.Authorization = `Bearer ${token}`; return api(original);
      });
    }
    refreshing = true;
    try {
      const {data} = await axios.post(`${api.defaults.baseURL}/auth/refresh`, {refreshToken:localStorage.getItem('refreshToken')});
      localStorage.setItem('accessToken',data.accessToken);
      localStorage.setItem('refreshToken',data.refreshToken);
      waiters.forEach(w=>w.resolve(data.accessToken)); waiters=[];
      original.headers.Authorization = `Bearer ${data.accessToken}`;
      return api(original);
    } catch (e) {
      waiters.forEach(w=>w.reject(e)); waiters=[];
      localStorage.removeItem('accessToken'); localStorage.removeItem('refreshToken'); localStorage.removeItem('organization');
      window.location.href='/login'; return Promise.reject(e);
    } finally { refreshing=false; }
  }
  return Promise.reject(error);
});
export default api;
