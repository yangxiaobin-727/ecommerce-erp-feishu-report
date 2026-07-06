import { createRouter, createWebHistory } from 'vue-router'
import MainLayout from '../layout/MainLayout.vue'

const routes = [
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'dashboard',
        component: () => import('../views/Dashboard.vue'),
        meta: { title: '首页经营看板' },
      },
      {
        path: 'sync-log',
        name: 'sync-log',
        component: () => import('../views/SyncLog.vue'),
        meta: { title: '数据同步' },
      },
      {
        path: 'orders',
        name: 'orders',
        component: () => import('../views/OrderList.vue'),
        meta: { title: '订单列表' },
      },
      {
        path: 'inventory',
        name: 'inventory',
        component: () => import('../views/ProductInventory.vue'),
        meta: { title: '商品库存' },
      },
      {
        path: 'alerts',
        name: 'alerts',
        component: () => import('../views/AlertCenter.vue'),
        meta: { title: '预警中心' },
      },
      {
        path: 'reports',
        name: 'reports',
        component: () => import('../views/DailyReport.vue'),
        meta: { title: '经营日报' },
      },
      {
        path: 'notifications',
        name: 'notifications',
        component: () => import('../views/NotifyRecord.vue'),
        meta: { title: '飞书通知' },
      },
      {
        path: 'ai-ask',
        name: 'ai-ask',
        component: () => import('../views/AiAsk.vue'),
        meta: { title: 'AI 经营问答' },
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.afterEach((to) => {
  document.title = `${to.meta.title || '系统首页'} - 电商 ERP 经营日报`
})

export default router
