<template>
  <el-container class="layout">
    <el-aside :width="isCollapsed ? '64px' : '220px'" class="sidebar">
      <div class="sidebar-header">
        <span v-if="!isCollapsed" class="logo-text">商家后台</span>
        <span v-else class="logo-icon">📦</span>
      </div>

      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapsed"
        :collapse-transition="false"
        router
        background-color="#fafafa"
        text-color="#666"
        active-text-color="#1890ff"
      >
        <div class="menu-group-label">商品管理</div>
        <el-menu-item index="/products/list">
          <el-icon><Goods /></el-icon>
          <span>商品列表</span>
        </el-menu-item>
        <el-menu-item index="/categories">
          <el-icon><Folder /></el-icon>
          <span>分类管理</span>
        </el-menu-item>

        <div class="menu-group-label">营销工具</div>
        <el-menu-item index="/promotions/list">
          <el-icon><Present /></el-icon>
          <span>促销活动</span>
        </el-menu-item>
        <el-menu-item index="/coupons">
          <el-icon><Ticket /></el-icon>
          <span>优惠券</span>
        </el-menu-item>

        <div class="menu-group-label">商品组合</div>
        <el-menu-item index="/packages/list">
          <el-icon><Collection /></el-icon>
          <span>套餐管理</span>
        </el-menu-item>

        <div class="menu-group-label">财务报表</div>
        <el-menu-item index="/revenue/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>收入看板</span>
        </el-menu-item>
        <el-menu-item index="/revenue/records">
          <el-icon><List /></el-icon>
          <span>收入明细</span>
        </el-menu-item>
        <el-menu-item index="/revenue/summary">
          <el-icon><TrendCharts /></el-icon>
          <span>每日汇总</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="topbar">
        <div class="topbar-left">
          <el-button :icon="isCollapsed ? Expand : Fold" text @click="isCollapsed = !isCollapsed" />
        </div>
        <div class="topbar-right">
          <span class="merchant-name">{{ authStore.userInfo?.merchantName }}</span>
          <el-dropdown>
            <span class="user-name">{{ authStore.userInfo?.username }}</span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="handleLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="content">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import { Expand, Fold, Goods, Folder, Present, Ticket, Collection, DataAnalysis, List, TrendCharts } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()
const isCollapsed = ref(false)

const activeMenu = computed(() => route.path)

function handleLogout() {
  authStore.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.sidebar { background: #fafafa; border-right: 1px solid #f0f0f0; transition: width 0.2s; overflow: hidden; }
.sidebar-header { height: 56px; display: flex; align-items: center; justify-content: center; border-bottom: 1px solid #f0f0f0; }
.logo-text { font-size: 17px; font-weight: 700; color: #1a1a1a; }
.logo-icon { font-size: 22px; }
.menu-group-label { font-size: 11px; color: #999; text-transform: uppercase; letter-spacing: 1px; padding: 16px 20px 6px; white-space: nowrap; overflow: hidden; }
.el-menu { border-right: none; }
.el-menu-item.is-active { background: #e6f7ff !important; border-left: 3px solid #1890ff; }
.topbar { height: 56px; display: flex; align-items: center; justify-content: space-between; border-bottom: 1px solid #f0f0f0; background: #fff; padding: 0 20px; }
.topbar-right { display: flex; align-items: center; gap: 16px; }
.merchant-name { color: #999; font-size: 13px; }
.user-name { cursor: pointer; font-size: 14px; }
.content { background: #f5f5f5; min-height: calc(100vh - 56px); padding: 20px; }
</style>
