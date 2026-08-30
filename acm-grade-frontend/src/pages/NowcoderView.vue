<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">业务</p>
        <h1 class="page-title">牛客管理</h1>
      </div>
      <div class="actions">
        <input v-model="periodId" placeholder="周期ID" style="width:120px" />
        <button @click="loadContests">加载比赛</button>
        <button class="ghost" @click="syncPeriod">周期同步</button>
      </div>
    </div>

    <div class="grid cols-2">
      <div class="card">
        <h3>比赛</h3>
        <div class="form-grid" style="margin-top:12px">
          <input v-model="contestForm.name" placeholder="比赛名称" />
          <input v-model="contestForm.contestDate" placeholder="日期 YYYY-MM-DD" />
          <input v-model="contestForm.participantCount" placeholder="参赛人数" />
          <input v-model="contestForm.sourceUrl" placeholder="来源链接" />
        </div>
        <div class="actions" style="margin-top:12px">
          <button @click="saveContest">保存比赛</button>
        </div>
        <table class="table" style="margin-top:16px">
          <thead><tr><th>ID</th><th>名称</th><th>日期</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in contests" :key="item.id">
              <td>{{ item.id }}</td>
              <td>{{ item.name }}</td>
              <td>{{ item.contestDate }}</td>
              <td class="actions">
                <button class="ghost" @click="selectContest(item)">成绩</button>
                <button class="ghost" @click="deleteContest(item.id)">删</button>
              </td>
            </tr>
          </tbody>
        </table>
      </div>

      <div class="card">
        <h3>成绩{{ selectedContest ? ` - ${selectedContest.name}` : '' }}</h3>
        <div class="form-grid" style="margin-top:12px">
          <input v-model="scoreForm.studentId" placeholder="学生ID" />
          <input v-model="scoreForm.rank" placeholder="排名" />
          <input v-model="scoreForm.solvedCount" placeholder="解题数" />
          <input v-model="scoreForm.updatedBy" placeholder="更新人" />
          <input v-model="scoreForm.overrideReason" placeholder="覆盖原因" />
          <select v-model="scoreForm.source">
            <option value="MANUAL">MANUAL</option>
            <option value="API">API</option>
            <option value="IMPORT">IMPORT</option>
          </select>
        </div>
        <textarea v-model="scoreForm.rawData" placeholder="原始数据" style="margin-top:12px"></textarea>
        <div class="actions" style="margin-top:12px">
          <button @click="saveScore" :disabled="!selectedContest">保存成绩</button>
        </div>
        <table class="table" style="margin-top:16px">
          <thead><tr><th>学生</th><th>排名</th><th>解题</th><th>来源</th></tr></thead>
          <tbody>
            <tr v-for="item in scores" :key="item.id">
              <td>{{ item.studentId }}</td><td>{{ item.rank }}</td><td>{{ item.solvedCount }}</td><td>{{ item.source }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { api } from '../api';

const periodId = ref('1');
const contests = ref<any[]>([]);
const scores = ref<any[]>([]);
const selectedContest = ref<any>(null);
const contestForm = reactive<any>({ name: '', contestDate: '', participantCount: '', sourceUrl: '' });
const scoreForm = reactive<any>({ studentId: '', rank: '', solvedCount: '', source: 'MANUAL', rawData: '', overrideReason: '', updatedBy: '' });

async function loadContests() {
  const { data } = await api.get(`/periods/${periodId.value}/contests`, { params: { page: 0, size: 20 } });
  contests.value = data.data.content;
}

async function loadScores(contestId: number) {
  const { data } = await api.get(`/contests/${contestId}/scores`, { params: { page: 0, size: 20 } });
  scores.value = data.data.content;
}

function selectContest(item: any) {
  selectedContest.value = item;
  loadScores(item.id);
}

async function saveContest() {
  await api.post(`/periods/${periodId.value}/contests`, {
    name: contestForm.name,
    contestDate: contestForm.contestDate,
    participantCount: Number(contestForm.participantCount),
    sourceUrl: contestForm.sourceUrl
  });
  await loadContests();
}

async function deleteContest(id: number) {
  await api.delete(`/contests/${id}`);
  await loadContests();
}

async function saveScore() {
  await api.post(`/contests/${selectedContest.value.id}/scores`, {
    studentId: Number(scoreForm.studentId),
    rank: Number(scoreForm.rank),
    solvedCount: Number(scoreForm.solvedCount),
    source: scoreForm.source,
    manualOverride: scoreForm.source === 'MANUAL',
    rawData: scoreForm.rawData,
    overrideReason: scoreForm.overrideReason,
    updatedBy: scoreForm.updatedBy,
    remark: ''
  });
  await loadScores(selectedContest.value.id);
}

async function syncPeriod() {
  await api.post(`/periods/${periodId.value}/nowcoder/sync`);
}

onMounted(loadContests);
</script>
