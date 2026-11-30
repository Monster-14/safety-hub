import { createRouter, createWebHistory } from 'vue-router'
import { api } from '../api/http'
import type { UserView } from '../api/types'
import { useAuthStore } from '../stores/auth'

export const router = createRouter({
  history: createWebHistory(),
  scrollBehavior() {
    return { top: 0 }
  },
  routes: [
    {
      path: '/',
      component: () => import('../views/SiteShell.vue'),
      children: [
        { path: '', component: () => import('../views/HomeView.vue') },
        { path: 'research', component: () => import('../views/ResearchView.vue') },
        { path: 'research/:code', component: () => import('../views/ResearchView.vue') },
        { path: 'team', component: () => import('../views/TeamView.vue') },
        { path: 'blog', component: () => import('../views/BlogListView.vue') },
        { path: 'blog/:id', component: () => import('../views/BlogDetailView.vue') },
        { path: 'resources', component: () => import('../views/ResourceListView.vue') },
        { path: 'resources/:id', component: () => import('../views/ResourceDetailView.vue') },
        { path: 'login', component: () => import('../views/LoginView.vue') },
        { path: 'me', component: () => import('../views/MeView.vue'), meta: { auth: true } },
        { path: 'me/posts/new', component: () => import('../views/PostEditorView.vue'), meta: { auth: true } },
        { path: 'me/posts/:id', component: () => import('../views/PostEditorView.vue'), meta: { auth: true } },
        { path: 'me/resources/new', component: () => import('../views/ResourceEditorView.vue'), meta: { auth: true } },
        { path: 'me/resources/:id', component: () => import('../views/ResourceEditorView.vue'), meta: { auth: true } }
      ]
    },
    {
      path: '/admin',
      component: () => import('../views/admin/AdminLayout.vue'),
      meta: { auth: true, admin: true },
      children: [
        { path: '', component: () => import('../views/admin/DashboardPage.vue'), meta: { title: '工作台首页' } },
        { path: 'reviews', component: () => import('../views/admin/ReviewsPage.vue'), meta: { title: '审核' } },
        { path: 'users', component: () => import('../views/admin/UsersPage.vue'), meta: { title: '账号' } },
        { path: 'home', component: () => import('../views/admin/HomePage.vue'), meta: { title: '首页文案' } },
        { path: 'categories', component: () => import('../views/admin/CategoriesPage.vue'), meta: { title: '分类与标签' } },
        { path: 'directions', component: () => import('../views/admin/DirectionsPage.vue'), meta: { title: '研究方向' } },
        { path: 'projects', component: () => import('../views/admin/ProjectsPage.vue'), meta: { title: '课题项目' } },
        { path: 'members', component: () => import('../views/admin/MembersPage.vue'), meta: { title: '课题组成员' } },
        { path: 'publications', component: () => import('../views/admin/PublicationsPage.vue'), meta: { title: '论文' } },
        { path: 'audit', component: () => import('../views/admin/AuditPage.vue'), meta: { title: '操作日志' } },
        { path: 'site', redirect: '/admin/categories' }
      ]
    }
  ]
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (auth.token && !auth.user) {
    try {
      auth.user = await api<UserView>('/api/auth/me')
    } catch {
      auth.clear()
    }
  }
  const needsAuth = to.matched.some((record) => record.meta.auth || record.meta.admin)
  const needsAdmin = to.matched.some((record) => record.meta.admin)
  if (needsAuth && !auth.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (needsAdmin && auth.user?.role !== 'ADMIN') {
    return { path: '/me' }
  }
  return true
})
