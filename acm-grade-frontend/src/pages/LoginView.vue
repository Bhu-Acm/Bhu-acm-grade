<template>
  <div class="login-wrap">
    <form class="login-card grid" @submit.prevent="submit">
      <div>
        <p class="muted">ACM 综合评分系统</p>
        <h1>登录</h1>
      </div>
      <label>
        <div class="muted">用户名</div>
        <input v-model="username" autocomplete="username" />
      </label>
      <label>
        <div class="muted">密码</div>
        <input v-model="password" type="password" autocomplete="current-password" />
      </label>
      <button type="submit">登录</button>
      <p v-if="error" style="color:#ffb8b8">{{ error }}</p>
    </form>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuth } from '../auth';

const router = useRouter();
const { login } = useAuth();
const username = ref('admin');
const password = ref('Admin@12345');
const error = ref('');

async function submit() {
  error.value = '';
  try {
    await login(username.value, password.value);
    await router.push('/');
  } catch (err: any) {
    error.value = err?.response?.data?.message || '登录失败';
  }
}
</script>
