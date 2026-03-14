import { defineStore } from 'pinia'
import { v4 as uuidv4 } from 'uuid'
import request from '@/utils/request'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    deviceId: localStorage.getItem('deviceId') || '',
    deviceInfo: null,
    isTrusted: false
  }),

  actions: {
    // 初始化设备ID
    initDeviceId() {
      if (!this.deviceId) {
        this.deviceId = uuidv4()
        localStorage.setItem('deviceId', this.deviceId)
      }
    },

    // 注册设备
    async registerDevice(deviceInfo) {
      try {
        this.initDeviceId()
        const data = await request.post('/device/register', {
          deviceId: this.deviceId,
          ...deviceInfo
        })
        this.token = data
        localStorage.setItem('token', data)
        await this.getDeviceInfo()
        return true
      } catch (error) {
        console.error('设备注册失败：', error)
        ElMessage.error('设备注册失败')
        return false
      }
    },

    // 获取设备信息
    async getDeviceInfo() {
      try {
        const data = await request.get('/device/info')
        this.deviceInfo = data
        this.isTrusted = data.isTrusted === 1
        return data
      } catch (error) {
        console.error('获取设备信息失败：', error)
        return null
      }
    },

    // 登出
    logout() {
      this.token = ''
      this.deviceInfo = null
      this.isTrusted = false
      localStorage.removeItem('token')
    }
  }
})
