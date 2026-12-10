<template>
    <el-container class="sidebar">
        <el-space class="sidebar-brand" :size="0">
            <el-image class="sidebar-logo" :src="logoUrl"></el-image>

            <el-space class="sidebar-brand-text" v-show="!appStore.isCollapse">
                <el-text class="sidebar-brand-title">心理健康AI助手</el-text>
                <el-text class="sidebar-brand-subtitle">管理后台</el-text>
            </el-space>
        </el-space>

        <el-menu
            class="sidebar-menu"
            :collapse="appStore.isCollapse"
            :collapse-transition="false"
            :default-active="activeMenu"
        >
            <el-menu-item
                v-for="item in menuItems"
                :index="item.path"
                :key="item.path"
                @click="selectMenu(item.path)"
            >
                <el-icon class="sidebar-menu-icon">
                    <component :is="item.meta?.icon"></component>
                </el-icon>
                <span class="sidebar-menu-text">{{ item.meta?.title }}</span>
            </el-menu-item>
        </el-menu>
    </el-container>
</template>

<script setup lang="ts">
import router from "@/router";
import {useAppStore} from "@/stores/app.ts";
import {computed} from "vue";
import {useRoute} from "vue-router";

const logoUrl = new URL("@/assets/images/robot.png", import.meta.url).href;

const appStore = useAppStore();

const ADMIN_ROOT_PATH = "/admin";
const menuItems = router.options.routes.find(route => route.path === ADMIN_ROOT_PATH)?.children ?? [];

const route = useRoute();
const activeMenu = computed(() => {
    const segment = route.path.split("/").filter(Boolean);
    return segment[segment.length - 1] ?? "dashboard";
})

const selectMenu = (path: string) => {
    router.push(`${ADMIN_ROOT_PATH}/${path}`);
}
</script>

<style scoped lang="scss">
.sidebar {
    width: 100%;
    height: 100%;
    background-color: white;
    flex-direction: column;
}

.sidebar-brand {
    display: flex;
    align-items: center;
    justify-content: center;
    height: 8%;
    width: 100%;
    border-bottom: 1px solid var(--el-border-color);
}

.sidebar-logo {
    width: 50px;
    height: 50px;
}


.sidebar-brand-text {
    display: flex;
    flex-direction: column;
    margin-left: 16px;
}

.sidebar-brand-title {
    font-size: 18px;
    font-weight: bold;
}

.sidebar-brand-subtitle {
    font-size: 14px;
    color: #888888;
}

.sidebar-menu {
    border-right: none;
}

.sidebar-menu-text {
    margin-left: 15px;
    font-size: 18px;
}

.sidebar-menu-icon {
    font-size: 24px;
}
</style>