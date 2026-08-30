import { computed, reactive } from 'vue';
import { api } from './api';

type User = {
  userId: string;
  username: string;
  displayName: string;
  roles: string[];
  permissions: string[];
  enabled: boolean;
};

const state = reactive({
  token: localStorage.getItem('accessToken') || '',
  user: JSON.parse(localStorage.getItem('user') || 'null') as User | null
});

export const isAuthenticated = computed(() => Boolean(state.token));

function syncFromStorage() {
  state.token = localStorage.getItem('accessToken') || '';
  state.user = JSON.parse(localStorage.getItem('user') || 'null') as User | null;
}

if (typeof window !== 'undefined') {
  window.addEventListener('auth-changed', syncFromStorage);
}

export function canAccess(requiredPermissions: string[] = []) {
  if (!requiredPermissions.length) {
    return true;
  }
  const permissions = state.user?.permissions || [];
  return requiredPermissions.some((permission) => permissions.includes(permission));
}

export function useAuth() {
  async function login(username: string, password: string) {
    const { data } = await api.post('/auth/login', { username, password });
    state.token = data.data.accessToken;
    state.user = data.data.user;
    localStorage.setItem('accessToken', state.token);
    localStorage.setItem('user', JSON.stringify(state.user));
  }

  function logout() {
    state.token = '';
    state.user = null;
    localStorage.removeItem('accessToken');
    localStorage.removeItem('user');
    window.dispatchEvent(new Event('auth-changed'));
  }

  async function loadMe() {
    if (!state.token) return;
    const { data } = await api.get('/auth/me');
    state.user = data.data;
    localStorage.setItem('user', JSON.stringify(state.user));
  }

  return {
    token: computed(() => state.token),
    user: computed(() => state.user),
    login,
    logout,
    loadMe
  };
}
