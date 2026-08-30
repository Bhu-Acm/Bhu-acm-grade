import { createRouter, createWebHistory } from 'vue-router';
import { canAccess, isAuthenticated } from './auth';
import LoginView from './pages/LoginView.vue';
import DashboardView from './pages/DashboardView.vue';
import StudentsView from './pages/StudentsView.vue';
import AttendanceView from './pages/AttendanceView.vue';
import NowcoderView from './pages/NowcoderView.vue';
import CodeforcesView from './pages/CodeforcesView.vue';
import RulesView from './pages/RulesView.vue';
import ScoresView from './pages/ScoresView.vue';
import ImportsView from './pages/ImportsView.vue';
import ReportsView from './pages/ReportsView.vue';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', component: LoginView },
    { path: '/', component: DashboardView },
    { path: '/students', component: StudentsView, meta: { permissions: ['student:read'] } },
    { path: '/attendance', component: AttendanceView, meta: { permissions: ['attendance:read'] } },
    { path: '/nowcoder', component: NowcoderView, meta: { permissions: ['nowcoder:read'] } },
    { path: '/codeforces', component: CodeforcesView, meta: { permissions: ['codeforces:read'] } },
    { path: '/rules', component: RulesView, meta: { permissions: ['rule:read'] } },
    { path: '/scores', component: ScoresView, meta: { permissions: ['score:read'] } },
    { path: '/imports', component: ImportsView, meta: { permissions: ['import:write'] } },
    { path: '/reports', component: ReportsView, meta: { permissions: ['report:read'] } }
  ]
});

router.beforeEach((to) => {
  if (to.path !== '/login' && !isAuthenticated.value) {
    return '/login';
  }
  if (to.path === '/login' && isAuthenticated.value) {
    return '/';
  }
  const permissions = ((to.meta as { permissions?: string[] }).permissions) || [];
  if (permissions.length > 0 && !canAccess(permissions)) {
    return '/';
  }
  return true;
});

export default router;
