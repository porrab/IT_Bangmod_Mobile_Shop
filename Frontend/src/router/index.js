import NotFound from '@/components/NotFound.vue'
import Home from '@/views/Home.vue'
import ProductDetail from '@/views/ItemDetail.vue'
import SaleItems from '@/views/SaleItems.vue'
import AddSaleItem from '@/views/AddSaleItem.vue'
import EditSaleItem from '@/views/EditSaleItem.vue'
import { createRouter, createWebHistory } from 'vue-router'
import Brands from '@/views/Brands.vue'
import BrandManager from '@/views/BrandManager.vue'
import GalleryItem from '@/components/itemList/GalleryItem.vue'
import ListItem from '@/components/itemList/ListItem.vue'
import RegisterForm from '@/views/RegisterForm.vue'
import Login from '@/views/Login.vue'
import VerifyEmail from '@/views/VerifyEmail.vue'
import { useAuthStore } from '@/stores/authStore'
import { useAlertStore } from '@/stores/alertStore'
import Profile from '@/views/Profile.vue'
import EditProfile from '@/views/EditProfile.vue'
import { useSaleItemStore } from '@/stores/saleItemStore'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/',
      name: 'home',
      component: Home,
    },
    {
      path: '/profile',
      name: 'Profile',
      component: Profile,
    },
    {
      path: '/profile/edit',
      name: 'editProfile',
      component: EditProfile,
    },
    {
      path: '/register',
      name: 'RegisterForm',
      component: RegisterForm,
    },
    {
      path: '/signin',
      name: 'Login',
      component: Login,
    },
    {
      path: '/verify-email/',
      name: 'VerifyEmail',
      component: VerifyEmail,
    },
    {
      path: '/sale-items',
      name: 'SaleItems',
      component: SaleItems,
      children: [
        {
          path: '',
          name: 'GalleryItem',
          component: GalleryItem,
        },
        {
          path: 'list',
          name: 'ListItem',
          component: ListItem,
          meta: { requiresAuth: true, roles: ['SELLER'] },
        },
      ],
    },
    {
      path: '/sale-item/:id',
      name: 'ItemDetail',
      component: ProductDetail,
    },
    {
      path: '/sale-item/add',
      name: 'AddSaleItem',
      meta: { requiresAuth: true, roles: ['SELLER'] },
      component: AddSaleItem,
    },
    {
      path: '/sale-item/:id/edit',
      name: 'EditSaleItem',
      meta: { requiresAuth: true, roles: ['SELLER'] },
      component: EditSaleItem,
    },
    {
      path: '/brands',
      name: 'Brands',
      meta: { requiresAuth: true, roles: ['SELLER'] },
      component: Brands,
    },
    {
      path: '/brand/add',
      name: 'AddBrand',
      meta: { requiresAuth: true, roles: ['SELLER'] },
      component: BrandManager,
    },
    {
      path: '/brand/:id/edit',
      name: 'EditBrand',
      meta: { requiresAuth: true, roles: ['SELLER'] },
      component: BrandManager,
      props: true,
    },
    {
      path: '/:pathMatch(.*)*',
      name: 'NotFound',
      component: NotFound,
    },
  ],
})

router.beforeEach((to, from, next) => {
  const alert = useAlertStore()
  const authStore = useAuthStore()
  const saleItemStore = useSaleItemStore() // <- add this
  const isAuthenticated = !!authStore.user
  const userRole = authStore.user?.userType
  const requiredRoles = to.meta.roles

  if (to.meta.requiresAuth && !isAuthenticated) {
    alert.error('Redirecting to Login: requires auth')
    return next({ name: 'Login' })
  }

  if (requiredRoles && !requiredRoles.includes(userRole)) {
    alert.error(`Access Denied: User role '${userRole}' not allowed`)
    console.log(
      `Access Denied: User role '${userRole}' not in required roles [${requiredRoles.join(', ')}]`,
    )

    if (to.name === 'ListItem') {
      saleItemStore.setListOrGalleryView('gallery')
      return next({ name: 'GalleryItem' })
    }

    return next({ name: 'Home' })
  }

  next()
})
export default router
