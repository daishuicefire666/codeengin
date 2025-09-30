<script setup lang="ts">
import { DataLine, Connection, Message, Timer, HomeFilled, Platform, Document } from '@element-plus/icons-vue'
import { ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import { ref, computed } from 'vue'

const isCollapse = ref(false)

// 计算侧边栏宽度
const sidebarWidth = computed(() => isCollapse.value ? '64px' : '200px')

// 切换侧边栏状态
const toggleSidebar = () => {
  isCollapse.value = !isCollapse.value
}
</script>

<template>
  <el-container class="layout-container">
    <el-aside :width="sidebarWidth" class="aside-container">
      <div class="logo-container">
        <h2 v-if="!isCollapse" class="logo-text">代码引擎</h2>
        <el-icon v-else class="logo-icon"><Platform /></el-icon>
      </div>
      <el-menu
        :router="true"
        class="el-menu-vertical"
        background-color="#545c64"
        text-color="#fff"
        active-text-color="#ffd04b"
        :collapse="isCollapse"
        :collapse-transition="true"
      >        
        <el-tooltip content="首页" placement="right" :disabled="!isCollapse">
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
        </el-tooltip>

        <el-tooltip content="数据平台" placement="right" :disabled="!isCollapse">
          <el-sub-menu index="/data-platform">
            <template #title>
              <el-icon><Platform /></el-icon>
              <span>数据平台</span>
            </template>
            <el-menu-item index="/data-platform/database">
              <el-icon><DataLine /></el-icon>
              <span>数据库配置</span>
            </el-menu-item>
            <el-menu-item index="/data-platform/kafka">
              <el-icon><Message /></el-icon>
              <span>Kafka配置</span>
            </el-menu-item>
            <el-menu-item index="/data-platform/tasks">
              <el-icon><Timer /></el-icon>
              <span>定时任务</span>
            </el-menu-item>
          </el-sub-menu>
        </el-tooltip>

        <el-tooltip content="调度日志" placement="right" :disabled="!isCollapse">
          <el-menu-item index="/schedule-logs">
            <el-icon><Document /></el-icon>
            <span>调度日志</span>
          </el-menu-item>
        </el-tooltip>

        <el-tooltip content="文档" placement="right" :disabled="!isCollapse">
          <el-sub-menu index="/docs">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>文档</span>
            </template>
            <el-menu-item index="/docs/usage">
              <el-icon><Document /></el-icon>
              <span>使用文档</span>
            </el-menu-item>
            <el-menu-item index="/docs/design">
              <el-icon><Document /></el-icon>
              <span>设计文档</span>
            </el-menu-item>
          </el-sub-menu>
        </el-tooltip>

        <el-tooltip content="DolphinScheduler" placement="right" :disabled="!isCollapse">
          <el-menu-item index="/dolphinscheduler">
            <el-icon><Connection /></el-icon>
            <span>DolphinScheduler</span>
          </el-menu-item>
        </el-tooltip>
      </el-menu>
      
      <div class="collapse-btn" @click="toggleSidebar" :title="isCollapse ? '展开菜单' : '收起菜单'">
        <el-icon class="collapse-icon">
          <ArrowLeft v-if="!isCollapse" />
          <ArrowRight v-else />
        </el-icon>
      </div>
    </el-aside>
    <el-main class="main-container">
      <router-view></router-view>
    </el-main>
  </el-container>
</template>

<style scoped>
.layout-container {
  height: 100vh;
  width: 100vw;
  margin: 0;
  padding: 0;
  display: flex;
  position: fixed;
  top: 0;
  left: 0;
}

.aside-container {
  height: 100vh;
  padding: 0;
  overflow: hidden;
  border-right: 1px solid #363d44;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  position: relative;
}

.logo-container {
  height: 60px;
  display: flex;
  justify-content: center;
  align-items: center;
  color: #fff;
  background-color: #4a5259;
  margin-bottom: 10px;
  transition: all 0.3s ease;
}

.logo-text {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  transition: opacity 0.3s ease;
}

.logo-icon {
  font-size: 24px;
  color: #ffd04b;
}

.el-menu-vertical {
  height: calc(100% - 110px);
  border-right: none;
}

.el-aside {
  background-color: #545c64;
}

.main-container {
  flex: 1;
  padding: 0;
  height: 100vh;
  overflow: auto;
  background-color: #f5f7fa;
}

.collapse-btn {
  position: absolute;
  bottom: 20px;
  left: 0;
  right: 0;
  display: flex;
  justify-content: center;
  align-items: center;
  height: 40px;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s ease;
  border-radius: 4px;
  margin: 0 10px;
}

.collapse-btn:hover {
  background-color: rgba(255, 255, 255, 0.1);
  transform: scale(1.05);
}

.collapse-icon {
  font-size: 16px;
  transition: transform 0.3s ease;
}

.collapse-btn:hover .collapse-icon {
  transform: scale(1.1);
}

:deep(.el-main) {
  padding: 0;
}

:deep(.el-menu-item) {
  border-left: 3px solid transparent;
  transition: all 0.3s ease;
  position: relative;
}

:deep(.el-menu-item.is-active) {
  border-left: 3px solid #ffd04b;
  background-color: #363d44 !important;
}

:deep(.el-menu-item:hover) {
  background-color: #363d44 !important;
  transform: translateX(2px);
}

:deep(.el-sub-menu__title) {
  transition: all 0.3s ease;
}

:deep(.el-sub-menu__title:hover) {
  background-color: #363d44 !important;
  transform: translateX(2px);
}

:deep(.el-sub-menu .el-menu-item) {
  transition: all 0.3s ease;
}

:deep(.el-sub-menu .el-menu-item:hover) {
  background-color: #2c3136 !important;
  transform: translateX(4px);
}

/* 收起状态下的特殊样式 */
:deep(.el-menu--collapse .el-menu-item) {
  padding: 0 20px;
}

:deep(.el-menu--collapse .el-sub-menu__title) {
  padding: 0 20px;
}

/* 工具提示样式优化 */
:deep(.el-tooltip__popper) {
  background-color: #303133;
  color: #fff;
  border: 1px solid #4c4d4f;
}

:deep(.el-tooltip__popper .el-popper__arrow::before) {
  background-color: #303133;
  border: 1px solid #4c4d4f;
}

/* 收起状态下的菜单项居中显示 */
:deep(.el-menu--collapse .el-menu-item .el-icon) {
  margin: 0 auto;
}

:deep(.el-menu--collapse .el-sub-menu__title .el-icon) {
  margin: 0 auto;
}
</style>
