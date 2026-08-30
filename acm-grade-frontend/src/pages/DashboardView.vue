<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">首页</p>
        <h1 class="page-title">仪表盘</h1>
      </div>
    </div>

    <div class="grid cols-3">
      <div class="card stat">
        <span class="muted">当前周期</span>
        <strong>{{ dashboard?.currentPeriodName || '-' }}</strong>
      </div>
      <div class="card stat">
        <span class="muted">学生总数</span>
        <strong>{{ dashboard?.studentCount ?? 0 }}</strong>
      </div>
      <div class="card stat">
        <span class="muted">已评分人数</span>
        <strong>{{ dashboard?.scoredCount ?? 0 }}</strong>
      </div>
    </div>

    <div class="grid cols-2" style="margin-top:16px">
      <div class="card">
        <h3>等级分布</h3>
        <div class="bars">
          <div v-for="item in levelItems" :key="item.label" class="bar-row">
            <div>{{ item.label }} - {{ item.count }}</div>
            <div class="bar-track"><div class="bar-fill" :style="{ width: item.percent + '%' }"></div></div>
          </div>
        </div>
      </div>
      <div class="card">
        <h3>最近计算</h3>
        <div class="muted">{{ dashboard?.latestCalculatedAt || '-' }}</div>
        <pre class="muted" style="white-space:pre-wrap">{{ dashboard }}</pre>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { api } from '../api';

const dashboard = ref<any>(null);

onMounted(async () => {
  const { data } = await api.get('/reports/dashboard');
  dashboard.value = data.data;
});

const levelItems = computed(() => {
  const items = Object.entries(dashboard.value?.levelDistribution || {}).map(([label, count]) => ({ label, count: Number(count) }));
  const total = items.reduce((sum, item) => sum + item.count, 0) || 1;
  return items.map((item) => ({ ...item, percent: Math.round((item.count / total) * 100) }));
});
</script>
