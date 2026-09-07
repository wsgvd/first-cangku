import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Equipments from '../views/Equipments.vue'
import EquipmentDetail from '../views/EquipmentDetail.vue'
import MyReservations from '../views/MyReservations.vue'
import PendingReservations from '../views/PendingReservations.vue'
import Dashboard from '../views/Dashboard.vue'
import UserManagement from '../views/UserManagement.vue'
import OperationLogs from '../views/OperationLogs.vue'
import Notifications from '../views/Notifications.vue'
import Chat from '../views/Chat.vue'
import Home from '../views/Home.vue'
import Profile from '../views/Profile.vue'

const routes = [
  { path: '/', redirect: '/home' },
  { path: '/login', component: Login, meta: { guestOnly: true } },
  { path: '/home', component: Home, meta: { requiresAuth: true } },
  { path: '/profile', component: Profile, meta: { requiresAuth: true } },
  { path: '/equipments', component: Equipments, meta: { requiresAuth: true } },
  { path: '/equipment/:id', component: EquipmentDetail, meta: { requiresAuth: true } },
  { path: '/my-reservations', component: MyReservations, meta: { requiresAuth: true } },
  { path: '/notifications', component: Notifications, meta: { requiresAuth: true } },
  { path: '/chat', component: Chat, meta: { requiresAuth: true } },
  { path: '/pending-reservations', component: PendingReservations, meta: { requiresAuth: true, adminOnly: true } },
  { path: '/dashboard', component: Dashboard, meta: { requiresAuth: true, adminOnly: true } },
  { path: '/users', component: UserManagement, meta: { requiresAuth: true, adminOnly: true } },
  { path: '/operation-logs', component: OperationLogs, meta: { requiresAuth: true, adminOnly: true } }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  const token = localStorage.getItem('token')
  const role = localStorage.getItem('role')

  if (to.meta.guestOnly && token) return '/home'
  if (to.meta.requiresAuth && !token) return { path: '/login', query: { redirect: to.fullPath } }
  if (to.meta.adminOnly && role !== 'ADMIN') return '/equipments'

  return true
})

export default router