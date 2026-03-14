<template>
  <el-container class="app-container">
    <!-- 侧边栏 -->
    <el-aside width="200px" class="sidebar">
      <div class="logo">
        <h2>FastShare</h2>
      </div>
      <el-menu
        :default-active="$route.path"
        class="menu"
        router
      >
        <el-menu-item index="/">
          <el-icon><House /></el-icon>
          <span>首页</span>
        </el-menu-item>
        <el-menu-item index="/files">
          <el-icon><Folder /></el-icon>
          <span>文件管理</span>
        </el-menu-item>
        <el-menu-item index="/devices">
          <el-icon><Monitor /></el-icon>
          <span>设备管理</span>
        </el-menu-item>
        <el-menu-item index="/logs">
          <el-icon><List /></el-icon>
          <span>操作日志</span>
        </el-menu-item>
        <el-menu-item index="/settings">
          <el-icon><Setting /></el-icon>
          <span>系统设置</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <!-- 主内容区 -->
    <el-container>
      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ $route.meta.title }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-tag v-if="isTrusted" type="success" class="trusted-tag">
            <el-icon><Check /></el-icon>
            可信设备
          </el-tag>
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              {{ deviceInfo?.deviceName || '我的设备' }}
              <el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="info">设备信息</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 页面内容 -->
      <el-main class="main-content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>

  <!-- 设备信息对话框 -->
  <el-dialog v-model="deviceDialogVisible" title="设备信息">
    <el-descriptions :column="1" border>
      <el-descriptions-item label="设备ID">
        {{ deviceInfo?.deviceId }}
      </el-descriptions-item>
      <el-descriptions-item label="设备名称">
        {{ deviceInfo?.deviceName }}
      </el-descriptions-item>
      <el-descriptions-item label="设备类型">
        {{ deviceInfo?.deviceType }}
      </el-descriptions-item>
      <el-descriptions-item label="IP地址">
        {{ deviceInfo?.ipAddress }}
      </el-descriptions-item>
      <el-descriptions-item label="位置">
        {{ deviceInfo?.location }}
      </el-descriptions-item>
      <el-descriptions-item label="最后活跃时间">
        {{ deviceInfo?.lastActiveTime }}
      </el-descriptions-item>
    </el-descriptions>
  </el-dialog>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  House, Folder, Monitor, List, Setting, ArrowDown, Check 
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const deviceDialogVisible = ref(false)
const deviceInfo = ref(null)
const isTrusted = ref(false)

// 设备注册
const registerDevice = async () => {
  try {
    // 检测设备信息
    const deviceInfo = {
      deviceName: `我的${getOS()}设备`,
      deviceType: getOS(),
      osVersion: navigator.userAgent,
      browser: getBrowser()
    }

    await userStore.registerDevice(deviceInfo)
    ElMessage.success('设备注册成功')
  } catch (error) {
    ElMessage.error('设备注册失败，请刷新重试')
  }
}

// 获取操作系统
const getOS = () => {
  const userAgent = navigator.userAgent
  if (userAgent.includes('Windows')) return 'Windows'
  if (userAgent.includes('Mac')) return 'Mac'
  if (userAgent.includes('Android')) return 'Android'
  if (userAgent.includes('iPhone') || userAgent.includes('iPad')) return 'iOS'
  if (userAgent.includes('Linux')) return 'Linux'
  return 'Other'
}

// 获取浏览器信息
const getBrowser = () => {
  const userAgent = navigator.userAgent
  if (userAgent.includes('Chrome')) return 'Chrome'
  if (userAgent.includes('Firefox')) return 'Firefox'
  if (userAgent.includes('Safari')) return 'Safari'
  if (userAgent.includes('Edge')) return 'Edge'
  return 'Other'
}

// 加载设备信息
const loadDeviceInfo = async () => {
  const info = await userStore.getDeviceInfo()
  if (info) {
    deviceInfo.value = info
    isTrusted.value = info.isTrusted === 1
  }
}

// 下拉菜单操作
const handleCommand = async (command) => {
  if (command === 'info') {
    deviceDialogVisible.value = true
  } else if (command === 'logout') {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/')
    registerDevice()
  }
}

onMounted(async () => {
  if (!userStore.token) {
    await registerDevice()
  }
  await loadDeviceInfo()
})
</script>

<style scoped>
.app-container {
  height: 100vh;
}

.sidebar {
  background-color: #2c3e50;
  color: #fff;
}

.logo {
  height: 60px;
  line-height: 60px;
  text-align: center;
  font-size: 20px;
  font-weight: bold;
  border-bottom: 1px solid #34495e;
}

.menu {
  border: none;
  background-color: #2c3e50;
}

:deep(.el-menu-item) {
  color: #bdc3c7;
}

:deep(.el-menu-item:hover) {
  background-color: #34495e;
  color: #fff;
}

:deep(.el-menu-item.is-active) {
  background-color: #3498db;
  color: #fff;
}

.header {
  background-color: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
}

.header-right {
  display: flex;
  align-items: center;
}

.trusted-tag {
  margin-right: 20px;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
}

.main-content {
  background-color: #f5f7fa;
  padding: 20px;
  overflow-y: auto;
}
</style>
