<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">管理</p>
        <h1 class="page-title">考勤管理</h1>
      </div>
      <div class="actions">
        <input v-model="periodId" placeholder="周期ID" style="width:120px" />
        <button @click="load">加载</button>
      </div>
    </div>

    <div class="card">
      <div class="form-grid">
        <input v-model="form.studentId" placeholder="学生ID" />
        <input v-model="form.requiredCount" placeholder="应到次数" />
        <input v-model="form.presentCount" placeholder="出勤次数" />
        <input v-model="form.lateCount" placeholder="迟到次数" />
        <input v-model="form.leaveCount" placeholder="请假次数" />
        <input v-model="form.absentCount" placeholder="缺勤次数" />
        <input v-model="form.remark" placeholder="备注" />
      </div>
      <div class="actions" style="margin-top:12px">
        <button @click="save">保存</button>
      </div>
    </div>

    <div class="card" style="margin-top:16px">
      <table class="table">
        <thead>
          <tr>
            <th>学生ID</th><th>应到</th><th>出勤</th><th>迟到</th><th>请假</th><th>缺勤</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ item.studentId }}</td>
            <td>{{ item.requiredCount }}</td>
            <td>{{ item.presentCount }}</td>
            <td>{{ item.lateCount }}</td>
            <td>{{ item.leaveCount }}</td>
            <td>{{ item.absentCount }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { api } from '../api';

const periodId = ref('1');
const items = ref<any[]>([]);
const form = reactive<any>({
  studentId: '',
  requiredCount: 0,
  presentCount: 0,
  lateCount: 0,
  leaveCount: 0,
  absentCount: 0,
  remark: ''
});

async function load() {
  const { data } = await api.get(`/periods/${periodId.value}/attendance`, { params: { page: 0, size: 20 } });
  items.value = data.data.content;
}

async function save() {
  await api.post(`/periods/${periodId.value}/attendance`, {
    studentId: Number(form.studentId),
    requiredCount: Number(form.requiredCount),
    presentCount: Number(form.presentCount),
    lateCount: Number(form.lateCount),
    leaveCount: Number(form.leaveCount),
    absentCount: Number(form.absentCount),
    remark: form.remark
  });
  await load();
}
</script>
