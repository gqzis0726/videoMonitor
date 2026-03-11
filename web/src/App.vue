<template>
  <el-container class="app-root">
    <el-header class="app-header">
      <div class="brand" @click="$router.push('/videos')">视频分析平台</div>
      <div class="spacer"></div>
      <el-link href="/api" target="_blank" type="primary" :underline="false">API</el-link>
    </el-header>
    <el-main class="app-main">
      <router-view />
    </el-main>
  </el-container>
</template>

<style scoped>
.app-root {
  min-height: 100vh;
}
.app-header {
  display: flex;
  align-items: center;
  gap: 12px;
  border-bottom: 1px solid var(--el-border-color);
}
.brand {
  font-weight: 700;
  cursor: pointer;
}
.spacer {
  flex: 1;
}
.app-main {
  padding: 20px;
  max-width: 1100px;
  margin: 0 auto;
  width: 100%;
}
</style>
