import { createRouter, createWebHistory } from 'vue-router'
import Login from '../views/Login.vue'
import Equipments from '../views/Equipments.vue'
import EquipmentDetail from '../views/EquipmentDetail.vue'
import MyReservations from '../views/MyReservations.vue'
import PendingReservations from '../views/PendingReservations.vue'

const routes = [
  { path: '/', redirect: '/login' },
  { path: '/login', component: Login },
  { path: '/equipments', component: Equipments },
  { path: '/equipment/:id', component: EquipmentDetail },
  { path: '/my-reservations', component: MyReservations },
  { path: '/pending-reservations', component: PendingReservations }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from) => {
  const token = localStorage.getItem('token');
  const role = localStorage.getItem('role') || 'USER';

  if (to.path === '/login') {
    return true;
  }

  if (!token) {
    return '/login';
  }

  if (to.path === '/pending-reservations' && role !== 'ADMIN') {
    return '/equipments';
  }

  return true;
});

export default router