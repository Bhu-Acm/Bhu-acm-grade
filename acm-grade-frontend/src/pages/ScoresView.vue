<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">结果</p>
        <h1 class="page-title">评分结果</h1>
      </div>
      <div class="actions">
        <input v-model="periodId" placeholder="周期ID" style="width:120px" />
        <button @click="calculate">计算</button>
        <button class="ghost" @click="load">刷新</button>
        <button class="ghost" @click="downloadExport">导出</button>
      </div>
    </div>
    <div class="card">
      <table class="table">
        <thead>
          <tr><th>学生</th><th>总分</th><th>等级</th><th>排名</th><th>状态</th></tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ item.studentId }}</td>
            <td>{{ item.totalScore }}</td>
            <td>{{ item.level }}</td>
            <td>{{ item.rank }}</td>
            <td>{{ item.status }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue';
import { api } from '../api';

const periodId = ref('1');
const items = ref<any[]>([]);

async function load() {
  const { data } = await api.get(`/periods/${periodId.value}/scores`);
  items.value = data.data.content;
}

async function calculate() {
  await api.post(`/periods/${periodId.value}/scores/calculate`);
  await load();
}

async function downloadExport() {
  const response = await api.get(`/periods/${periodId.value}/scores/export`, { responseType: 'blob' });
  const blob = new Blob([response.data]);
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = `scores-${periodId.value}.csv`;
  link.click();
  URL.revokeObjectURL(link.href);
}

onMounted(load);
</script>
