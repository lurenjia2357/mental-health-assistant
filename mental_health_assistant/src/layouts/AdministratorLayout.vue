<template>
    <el-container class="administrator-layout">
        <el-aside class="administrator-layout-sidebar" :width="appStore.isCollapse ? '65px' : '250px'">
            <Sidebar></Sidebar>
        </el-aside>

        <el-container class="administrator-layout-body">
            <el-header class="administrator-layout-navbar">
                <Navbar></Navbar>
            </el-header>

            <el-main class="administrator-layout-main">
                <router-view></router-view>
            </el-main>
        </el-container>
    </el-container>
</template>

<script setup lang="ts">
import Navbar from "@/layouts/components/Navbar.vue";
import Sidebar from "@/layouts/components/Sidebar.vue";
import {useAppStore} from "@/stores/app.ts";

const appStore = useAppStore();
</script>

<style scoped lang="scss">
.administrator-layout {
    height: 100%;
    background-color: #f8f8f8;

    .administrator-layout-sidebar {
        background-color: white;
        border-right: 1px solid var(--el-border-color);
    }

    .administrator-layout-body {
        min-width: 0;
        min-height: 0;

        .administrator-layout-navbar {
            padding: 0;
            height: 8%;
            border-bottom: 1px solid var(--el-border-color);
            background-color: white;
        }
    }
}
</style>