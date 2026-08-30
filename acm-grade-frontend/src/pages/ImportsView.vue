<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">文件</p>
        <h1 class="page-title">导入导出</h1>
      </div>
    </div>

    <div class="card">
      <div class="form-grid">
        <select v-model="type">
          <option value="students">students</option>
          <option value="attendance">attendance</option>
          <option value="nowcoder">nowcoder</option>
          <option value="codeforces">codeforces</option>
        </select>
        <input type="file" @change="onFile" />
      </div>
      <div class="actions" style="margin-top:12px">
        <button @click="preview">预览</button>
        <button class="ghost" @click="confirm">确认导入</button>
        <button class="ghost" @click="downloadTemplate">下载模板</button>
      </div>
      <pre class="muted" style="white-space:pre-wrap">{{ result }}</pre>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../api';

const type = ref('students');
const file = ref<File | null>(null);
const previewToken = ref('');
const result = ref('');

function onFile(event: Event) {
  file.value = (event.target as HTMLInputElement).files?.[0] || null;
}

async function preview() {
  const form = new FormData();
  if (!file.value) return;
  form.append('file', file.value);
  const { data } = await api.post(`/imports/${type.value}/preview`, form, { headers: { 'Content-Type': 'multipart/form-data' } });
  previewToken.value = data.data.previewToken;
  result.value = JSON.stringify(data.data, null, 2);
}

async function confirm() {
  const { data } = await api.post(`/imports/${type.value}/confirm`, { previewToken: previewToken.value });
  result.value = JSON.stringify(data.data, null, 2);
}

async function downloadTemplate() {
  const response = await api.get(`/imports/templates/${type.value}`, { responseType: 'blob' });
  const blob = new Blob([response.data]);
  const link = document.createElement('a');
  link.href = URL.createObjectURL(blob);
  link.download = `${type.value}-template.xlsx`;
  link.click();
  URL.revokeObjectURL(link.href);
}
</script>
