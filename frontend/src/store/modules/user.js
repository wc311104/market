import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login, logout, getUserInfo, loginByCode } from '../../api/user'

export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const userInfo = ref(null)

  const isLogin = computed(() => !!token.value)

  const isAdmin = computed(() => {
    if (!userInfo.value) return false
    return userInfo.value.role === 'admin' || userInfo.value.role === 1
  })

  const loginAction = async (loginData) => {
    try {
      const res = await login(loginData)
      token.value = res.token || res.data?.token
      userInfo.value = res.userInfo || res.data?.userInfo || res
      if (!userInfo.value && token.value) {
        await getUserInfoAction()
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const loginByCodeAction = async (loginData) => {
    try {
      const res = await loginByCode(loginData)
      token.value = res.token || res.data?.token
      userInfo.value = res.userInfo || res.data?.userInfo || res
      if (!userInfo.value && token.value) {
        await getUserInfoAction()
      }
      return res
    } catch (error) {
      throw error
    }
  }

  const logoutAction = async () => {
    try {
      if (token.value) {
        await logout()
      }
    } finally {
      token.value = ''
      userInfo.value = null
    }
  }

  const getUserInfoAction = async () => {
    try {
      const res = await getUserInfo()
      userInfo.value = res
      return res
    } catch (error) {
      throw error
    }
  }

  const updateUserInfoAction = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
  }

  return {
    token,
    userInfo,
    isLogin,
    isAdmin,
    loginAction,
    loginByCodeAction,
    logoutAction,
    getUserInfoAction,
    updateUserInfoAction
  }
}, {
  persist: {
    key: 'mall-user',
    storage: localStorage,
    paths: ['token', 'userInfo']
  }
})
