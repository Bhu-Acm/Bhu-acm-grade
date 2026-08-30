<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">业务</p>
        <h1 class="page-title">Codeforces 管理</h1>
      </div>
      <div class="actions">
        <input v-model="periodId" placeholder="周期ID" style="width:120px" />
        <button @click="load">加载</button>
        <button class="ghost" @click="syncPeriod">周期同步</button>
      </div>
    </div>

    <div class="card">
      <div class="form-grid">
        <input v-model="form.studentId" placeholder="学生ID" />
        <input v-model="form.totalSolved" placeholder="总解题数" />
        <input v-model="form.rating" placeholder="rating" />
        <input v-model="form.maxRating" placeholder="max rating" />
        <input v-model="form.contestCount" placeholder="比赛数" />
        <select v-model="form.source">
          <option value="MANUAL">MANUAL</option>
          <option value="API">API</option>
          <option value="IMPORT">IMPORT</option>
        </select>
      </div>
      <textarea v-model="form.difficultyStats" placeholder='难度统计 JSON {"800-1000":1}' style="margin-top:12px"></textarea>
      <div class="actions" style="margin-top:12px">
        <button @click="save">保存</button>
      </div>
    </div>

    <div class="card" style="margin-top:16px">
      <table class="table">
        <thead><tr><th>学生</th><th>总解题</th><th>rating</th><th>来源</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ item.studentId }}</td>
            <td>{{ item.totalSolved }}</td>
            <td>{{ item.rating }}</td>
            <td>{{ item.source }}</td>
            <td class="actions">
              <button class="ghost" @click="syncRecord(item.id)">同步</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { api } from '../api';

const periodId = ref('1');
const items = ref<any[]>([]);
const form = reactive<any>({
  studentId: '',
  totalSolved: '',
  difficultyStats: '{}',
  rating: '',
  maxRating: '',
  contestCount: '',
  source: 'MANUAL'
});

async function load() {
  const { data } = await api.get(`/periods/${periodId.value}/codeforces`, { params: { page: 0, size: 20 } });
  items.value = data.data.content;
}

async function save() {
  await api.post(`/periods/${periodId.value}/codeforces`, {
    studentId: Number(form.studentId),
    totalSolved: Number(form.totalSolved),
    difficultyStats: form.difficultyStats,
    rating: Number(form.rating),
    maxRating: Number(form.maxRating),
    contestCount: Number(form.contestCount),
    source: form.source,
    manualOverride: form.source === 'MANUAL',
    overrideReason: '',
    updatedBy: '',
    rawData: form.difficultyStats
  });
  await load();
}

async function syncRecord(id: number) {
  await api.post(`/codeforces/${id}/sync`);
  await load();
}

async function syncPeriod() {
  await api.post(`/periods/${periodId.value}/codeforces/sync`);
  await load();
}

onMounted(load);
</script>
