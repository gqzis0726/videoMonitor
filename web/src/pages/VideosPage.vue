<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { listVideos, uploadVideo, type VideoDto } from '../api'

const loading = ref(false)
const uploading = ref(false)
const videos = ref<VideoDto[]>([])

const total = computed(() => videos.value.length)

async function refresh() {
  loading.value = true
  try {
    videos.value = await listVideos()
  } catch (e: any) {
    ElMessage.error(e?.message ?? '加载失败')
  } finally {
    loading.value = false
  }
}

async function onFileChange(file: any) {
  const raw: File | undefined = file?.raw
  if (!raw) return
  uploading.value = true
  try {
    const v = await uploadVideo(raw)
    ElMessage.success(`上传成功：${v.originalFilename}`)
    await refresh()
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.error ?? e?.message ?? '上传失败')
  } finally {
    uploading.value = false
  }
}

onMounted(refresh)
</script>

<template>
  <el-space direction="vertical" fill size="large">
    <el-card>
      <template #header>
        <div class="card-header">
          <div class="title">视频列表</div>
          <div class="meta">共 {{ total }} 个</div>
        </div>
      </template>

      <el-space wrap>
        <el-upload :show-file-list="false" :auto-upload="false" :on-change="onFileChange">
          <el-button type="primary" :loading="uploading">上传视频</el-button>
        </el-upload>
        <el-button @click="refresh" :loading="loading">刷新</el-button>
        <el-text type="info">后端：`http://localhost:8080`，前端通过 `/api` 代理访问</el-text>
      </el-space>
    </el-card>

    <el-card>
      <el-table :data="videos" v-loading="loading" style="width: 100%">
        <el-table-column prop="originalFilename" label="文件名" min-width="240" />
        <el-table-column prop="status" label="状态" width="120" />
        <el-table-column prop="sizeBytes" label="大小(Bytes)" width="140" />
        <el-table-column prop="createdAt" label="上传时间" min-width="200" />
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" link @click="$router.push(`/videos/${row.id}`)">打开</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </el-space>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: baseline;
  gap: 12px;
}
.title {
  font-weight: 700;
}
.meta {
  color: var(--el-text-color-secondary);
}
</style>

