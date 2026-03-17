import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import MainLayout from '../layout/MainLayout.vue'
import Dashboard from '../views/Dashboard.vue'
import Detection from '../views/Detection.vue'
import Records from '../views/Records.vue'
import Alerts from '../views/Alerts.vue'
import Blacklist from '../views/Blacklist.vue'
import BatchDetect from '../views/BatchDetect.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', component: Login },
    {
      path: '/app',
      component: MainLayout,
      children: [
        { path: 'dashboard', component: Dashboard },
        { path: 'detection', component: Detection },
        { path: 'records', component: Records },
        { path: 'alerts', component: Alerts },
        { path: 'blacklist', component: Blacklist },
        { path: 'batch', component: BatchDetect }
      ]
    }
  ]
})

router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token')
  if (to.path.startsWith('/app') && !token) {
    next('/login')
  } else {
    next()
  }
})

export default router