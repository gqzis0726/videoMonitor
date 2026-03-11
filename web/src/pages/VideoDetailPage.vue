<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { analyzeVideo, getAnalysis, getVideo, videoFileUrl, type VideoAnalysisDto, type VideoDto } from '../api'
import { useRoute, useRouter } from 'vue-router'

const route = useRoute()
const router = useRouter()

const id = computed(() => String(route.params.id))

const loading = ref(false)
const analyzing = ref(false)
const video = ref<VideoDto | null>(null)
const analysis = ref<VideoAnalysisDto | null>(null)

const src = computed(() => videoFileUrl(id.value))

async function refresh() {
  loading.value = true
  try {
    video.value = await getVideo(id.value)
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.error ?? e?.message ?? '加载失败')
  } finally {
    loading.value = false
  }
}

async function refreshAnalysis() {
  try {
    analysis.value = await getAnalysis(id.value)
  } catch {
    analysis.value = null
  }
}

async function onAnalyze() {
  analyzing.value = true
  try {
    await analyzeVideo(id.value)
    ElMessage.success('已提交分析任务')
    await refresh()
    // optimistic polling
    for (let i = 0; i < 10; i++) {
      await new Promise((r) => setTimeout(r, 800))
      await refresh()
      await refreshAnalysis()
      if (video.value?.status === 'ANALYZED' || video.value?.status === 'FAILED') break
    }
  } catch (e: any) {
    ElMessage.error(e?.response?.data?.error ?? e?.message ?? '提交失败')
  } finally {
    analyzing.value = false
  }
}

onMounted(async () => {
  await refresh()
  await refreshAnalysis()
})
</script>

<template>
  <el-space direction="vertical" fill size="large">
    <el-card>
      <template #header>
        <div class="hdr">
          <el-button link @click="router.push('/videos')">← 返回</el-button>
          <div class="title">视频详情</div>
          <div class="spacer"></div>
          <el-tag v-if="video" :type="video.status === 'FAILED' ? 'danger' : video.status === 'ANALYZED' ? 'success' : 'info'">
            {{ video.status }}
          </el-tag>
        </div>
      </template>

      <el-descriptions v-if="video" :column="2" border>
        <el-descriptions-item label="ID">{{ video.id }}</el-descriptions-item>
        <el-descriptions-item label="文件名">{{ video.originalFilename }}</el-descriptions-item>
        <el-descriptions-item label="类型">{{ video.contentType }}</el-descriptions-item>
        <el-descriptions-item label="大小(Bytes)">{{ video.sizeBytes }}</el-descriptions-item>
        <el-descriptions-item label="上传时间">{{ video.createdAt }}</el-descriptions-item>
        <el-descriptions-item label="错误" v-if="video.errorMessage">{{ video.errorMessage }}</el-descriptions-item>
      </el-descriptions>

      <el-space class="actions" wrap>
        <el-button type="primary" @click="onAnalyze" :loading="analyzing" :disabled="!video">开始分析</el-button>
        <el-button @click="refresh" :loading="loading">刷新状态</el-button>
        <el-button @click="refreshAnalysis">刷新结果</el-button>
      </el-space>
    </el-card>

    <el-card>
      <template #header>在线播放</template>
      <video :src="src" controls style="width: 100%; max-height: 520px; background: #000" />
    </el-card>

    <el-card>
      <template #header>分析结果</template>
      <div v-if="analysis">
        <el-descriptions :column="2" border>
          <el-descriptions-item label="算法">{{ analysis.algorithm }}</el-descriptions-item>
          <el-descriptions-item label="时间">{{ analysis.analyzedAt }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <el-input type="textarea" :rows="18" :model-value="analysis.resultJson" readonly />
      </div>
      <el-empty v-else description="暂无结果（先点 开始分析）" />
    </el-card>
  </el-space>
</template>

<style scoped>
.hdr {
  display: flex;
  align-items: center;
  gap: 12px;
}
.title {
  font-weight: 700;
}
.spacer {
  flex: 1;
}
.actions {
  margin-top: 12px;
}
</style>

