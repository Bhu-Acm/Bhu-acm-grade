<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">配置</p>
        <h1 class="page-title">评分规则</h1>
      </div>
      <div class="actions">
        <button @click="load">刷新</button>
      </div>
    </div>

    <div class="grid cols-2">
      <div class="card">
        <h3>新建草稿</h3>
        <div class="form-grid" style="margin-top:12px">
          <input v-model="form.version" placeholder="版本号" />
          <input v-model="form.name" placeholder="名称" />
        </div>
        <textarea v-model="form.weightsJson" placeholder="weights JSON" style="margin-top:12px"></textarea>
        <textarea v-model="form.attendanceConfigJson" placeholder="attendance JSON" style="margin-top:12px"></textarea>
        <textarea v-model="form.nowcoderConfigJson" placeholder="nowcoder JSON" style="margin-top:12px"></textarea>
        <textarea v-model="form.codeforcesConfigJson" placeholder="codeforces JSON" style="margin-top:12px"></textarea>
        <textarea v-model="form.levelsJson" placeholder="levels JSON" style="margin-top:12px"></textarea>
        <select v-model="form.missingDataPolicy" style="margin-top:12px">
          <option value="ZERO">ZERO</option>
          <option value="BLOCK">BLOCK</option>
        </select>
        <div class="actions" style="margin-top:12px">
          <button @click="createDraft">保存草稿</button>
        </div>
      </div>

      <div class="card">
        <h3>规则列表</h3>
        <div class="actions" style="margin-top:12px">
          <input v-model="previewPeriodId" placeholder="预览周期ID" style="width:160px" />
        </div>
        <table class="table" style="margin-top:12px">
          <thead><tr><th>版本</th><th>名称</th><th>状态</th><th>操作</th></tr></thead>
          <tbody>
            <tr v-for="item in items" :key="item.id">
              <td>{{ item.version }}</td>
              <td>{{ item.name }}</td>
              <td>{{ item.status }}</td>
              <td class="actions">
                <button class="ghost" @click="publish(item.id)">发布</button>
                <button class="ghost" @click="archive(item.id)">归档</button>
                <button class="ghost" @click="preview(item.id)">预览</button>
              </td>
            </tr>
          </tbody>
        </table>
        <pre class="muted" style="white-space:pre-wrap">{{ previewResult }}</pre>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue';
import { api } from '../api';

const items = ref<any[]>([]);
const previewResult = ref('');
const previewPeriodId = ref('1');
const form = reactive<any>({
  version: 'v2',
  name: 'Custom Rule',
  weightsJson: '{"attendanceWeight":0.2,"nowcoderWeight":0.4,"codeforcesWeight":0.4}',
  attendanceConfigJson: '{"lateDeduction":2,"absentDeduction":10,"zeroRequiredScore":100}',
  nowcoderConfigJson: '{"aggregationStrategy":"AVERAGE","recentN":3}',
  codeforcesConfigJson: '{"targetProblems":100,"quantityWeight":0.6,"difficultyWeight":0.4,"difficultyBands":[{"label":"800-1000","minRating":800,"maxRating":1000,"coefficient":0.2},{"label":"1100-1300","minRating":1100,"maxRating":1300,"coefficient":0.4},{"label":"1400-1600","minRating":1400,"maxRating":1600,"coefficient":0.7},{"label":"1700+","minRating":1700,"maxRating":10000,"coefficient":1.0}]}',
  levelsJson: '[{"level":"S","minScore":90,"maxScore":100},{"level":"A","minScore":80,"maxScore":90},{"level":"B","minScore":70,"maxScore":80},{"level":"C","minScore":60,"maxScore":70},{"level":"D","minScore":0,"maxScore":60}]',
  missingDataPolicy: 'ZERO'
});

async function load() {
  const { data } = await api.get('/scoring-rules');
  items.value = data.data.content;
}

async function createDraft() {
  await api.post('/scoring-rules/draft', form);
  await load();
}

async function publish(id: number) {
  await api.post(`/scoring-rules/${id}/publish`);
  await load();
}

async function archive(id: number) {
  await api.post(`/scoring-rules/${id}/archive`);
  await load();
}

async function preview(id: number) {
  const { data } = await api.post(`/scoring-rules/${id}/preview`, { periodId: Number(previewPeriodId.value) });
  previewResult.value = JSON.stringify(data.data, null, 2);
}

onMounted(load);
</script>
