<template>
  <div class="page">
    <div class="page-header">
      <div>
        <p class="muted">管理</p>
        <h1 class="page-title">学生管理</h1>
      </div>
      <div class="actions">
        <input v-model="query" placeholder="姓名/学号" style="width:220px" @keyup.enter="load" />
        <button @click="load">搜索</button>
      </div>
    </div>

    <div class="card">
      <h3>{{ editingId ? '编辑学生' : '新增学生' }}</h3>
      <div class="form-grid" style="margin-top:12px">
        <input v-model="form.studentNo" placeholder="学号" />
        <input v-model="form.name" placeholder="姓名" />
        <input v-model="form.className" placeholder="班级" />
        <input v-model="form.grade" placeholder="年级" />
        <input v-model="form.phone" placeholder="手机号" />
        <input v-model="form.email" placeholder="邮箱" />
        <input v-model="form.codeforcesHandle" placeholder="Codeforces Handle" />
        <input v-model="form.codeforcesUserId" placeholder="Codeforces UserId" />
        <input v-model="form.nowcoderHandle" placeholder="Nowcoder Handle" />
        <input v-model="form.nowcoderUserId" placeholder="Nowcoder UserId" />
        <select v-model="form.status">
          <option value="ACTIVE">ACTIVE</option>
          <option value="DISABLED">DISABLED</option>
        </select>
      </div>
      <div class="actions" style="margin-top:12px">
        <button @click="save">保存</button>
        <button class="ghost" @click="reset">重置</button>
      </div>
    </div>

    <div class="card" style="margin-top:16px">
      <table class="table">
        <thead>
          <tr>
            <th>学号</th><th>姓名</th><th>班级</th><th>状态</th><th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="item in items" :key="item.id">
            <td>{{ item.studentNo }}</td>
            <td>{{ item.name }}</td>
            <td>{{ item.className }}</td>
            <td>{{ item.status }}</td>
            <td>
              <div class="actions">
                <button class="ghost" @click="edit(item)">编辑</button>
                <button class="ghost" @click="disable(item.id)">停用</button>
              </div>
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

const query = ref('');
const items = ref<any[]>([]);
const editingId = ref<number | null>(null);
const form = reactive<any>({
  studentNo: '',
  name: '',
  className: '',
  grade: '',
  phone: '',
  email: '',
  codeforcesHandle: '',
  codeforcesUserId: '',
  nowcoderHandle: '',
  nowcoderUserId: '',
  status: 'ACTIVE'
});

async function load() {
  const { data } = await api.get('/students', { params: { page: 0, size: 20, keyword: query.value } });
  items.value = data.data.content;
}

function edit(item: any) {
  editingId.value = item.id;
  Object.assign(form, item);
}

async function save() {
  const payload = { ...form };
  if (editingId.value) {
    await api.put(`/students/${editingId.value}`, payload);
  } else {
    await api.post('/students', payload);
  }
  reset();
  await load();
}

async function disable(id: number) {
  await api.delete(`/students/${id}`);
  await load();
}

function reset() {
  editingId.value = null;
  Object.assign(form, {
    studentNo: '',
    name: '',
    className: '',
    grade: '',
    phone: '',
    email: '',
    codeforcesHandle: '',
    codeforcesUserId: '',
    nowcoderHandle: '',
    nowcoderUserId: '',
    status: 'ACTIVE'
  });
}

onMounted(load);
</script>
