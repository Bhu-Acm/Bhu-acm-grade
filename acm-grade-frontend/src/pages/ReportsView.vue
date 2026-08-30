<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">分析</p>
        <h1 class="page-title">报表</h1>
      </div>
      <div class="actions">
        <input v-model="periodId" placeholder="周期ID" style="width:120px" />
        <input v-model="studentId" placeholder="学生ID" style="width:120px" />
        <button @click="load">刷新</button>
      </div>
    </div>

    <div class="grid cols-2">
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
        <h3>排名分布</h3>
        <div class="bars">
          <div v-for="item in rankItems" :key="item.label" class="bar-row">
            <div>{{ item.label }} - {{ item.count }}</div>
            <div class="bar-track"><div class="bar-fill" :style="{ width: item.percent + '%' }"></div></div>
          </div>
        </div>
      </div>
    </div>

    <div class="card" style="margin-top:16px">
      <h3>趋势</h3>
      <pre class="muted" style="white-space:pre-wrap">{{ trend }}</pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue';
import { api } from '../api';

const periodId = ref('1');
const studentId = ref('1');
const dashboard = ref<any>({});
const levels = ref<any[]>([]);
const ranks = ref<any[]>([]);
const trend = ref('');

async function load() {
  const [dash, levelRes, rankRes, trendRes] = await Promise.all([
    api.get('/reports/dashboard'),
    api.get(`/reports/periods/${periodId.value}/levels`),
    api.get(`/reports/periods/${periodId.value}/ranks`),
    api.get(`/reports/periods/${periodId.value}/students/${studentId.value}/trend`)
  ]);
  dashboard.value = dash.data.data;
  levels.value = levelRes.data.data;
  ranks.value = rankRes.data.data;
  trend.value = JSON.stringify(trendRes.data.data, null, 2);
}

const levelItems = computed(() => {
  const total = levels.value.reduce((sum, item) => sum + item.count, 0) || 1;
  return levels.value.map((item) => ({ ...item, percent: Math.round((item.count / total) * 100) }));
});

const rankItems = computed(() => {
  const total = ranks.value.reduce((sum, item) => sum + item.count, 0) || 1;
  return ranks.value.map((item) => ({ ...item, percent: Math.round((item.count / total) * 100) }));
});

onMounted(load);
</script>
