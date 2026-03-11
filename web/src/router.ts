import { createRouter, createWebHistory } from 'vue-router'
import VideosPage from './pages/VideosPage.vue'
import VideoDetailPage from './pages/VideoDetailPage.vue'

export const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/videos' },
    { path: '/videos', component: VideosPage },
    { path: '/videos/:id', component: VideoDetailPage, props: true },
  ],
})

