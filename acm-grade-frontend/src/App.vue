<template>
  <div class="app-shell">
    <aside v-if="authed" class="sidebar">
      <h1>ACM Grade</h1>
      <nav>
        <RouterLink to="/">仪表盘</RouterLink>
        <RouterLink v-if="can(['student:read'])" to="/students">学生</RouterLink>
        <RouterLink v-if="can(['attendance:read'])" to="/attendance">考勤</RouterLink>
        <RouterLink v-if="can(['nowcoder:read'])" to="/nowcoder">牛客</RouterLink>
        <RouterLink v-if="can(['codeforces:read'])" to="/codeforces">Codeforces</RouterLink>
        <RouterLink v-if="can(['rule:read'])" to="/rules">规则</RouterLink>
        <RouterLink v-if="can(['score:read'])" to="/scores">评分</RouterLink>
        <RouterLink v-if="can(['import:write'])" to="/imports">导入导出</RouterLink>
        <RouterLink v-if="can(['report:read'])" to="/reports">报表</RouterLink>
      </nav>
      <div class="sidebar-footer">
        <div>{{ user?.displayName || user?.username }}</div>
        <button class="ghost" @click="onLogout">退出</button>
      </div>
    </aside>

    <main class="main-panel">
      <RouterView />
    </main>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, watch } from 'vue';
import { RouterLink, RouterView, useRouter } from 'vue-router';
import { canAccess, isAuthenticated, useAuth } from './auth';

const router = useRouter();
const { user, logout, loadMe } = useAuth();
const authed = computed(() => isAuthenticated.value);
const can = (permissions: string[]) => canAccess(permissions);

async function onLogout() {
  logout();
  await router.push('/login');
}

onMounted(async () => {
  await loadMe();
});

watch(authed, async (value) => {
  if (!value) {
    await router.push('/login');
  }
});
</script>
