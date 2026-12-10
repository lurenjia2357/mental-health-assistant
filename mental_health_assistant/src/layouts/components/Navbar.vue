<template>
    <el-container class="navbar">
        <el-space class="navbar-group">
            <el-button text @click="handleCollapse()">
                <el-icon :size="24">
                    <Expand v-if="appStore.isCollapse"></Expand>
                    <Fold v-else></Fold>
                </el-icon>
            </el-button>

            <el-text class="navbar-title">{{ route.meta.title }}</el-text>
        </el-space>

        <el-space class="navbar-group">
            <el-dropdown>
                <el-space>
                    <el-avatar :src="avatarUrl"></el-avatar>

                    <el-text class="navbar-username">
                        {{ userStore.userInfo?.nickname || userStore.userInfo?.username || "user" }}
                    </el-text>

                    <el-icon :size="16" class="navbar-arrow">
                        <ArrowDown></ArrowDown>
                    </el-icon>
                </el-space>

                <template #dropdown>
                    <el-dropdown-menu>
                        <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
                    </el-dropdown-menu>
                </template>
            </el-dropdown>
        </el-space>
    </el-container>
</template>

<script setup lang="ts">
import {useAppStore} from "@/stores/app.ts";
import {ArrowDown, Expand, Fold} from "@element-plus/icons-vue";
import {useRoute, useRouter} from "vue-router";
import {useUserStore} from "@/stores/user.ts";

const route = useRoute();
const router = useRouter();

const appStore = useAppStore();
const handleCollapse = () => {
    return appStore.toggleCollapse();
}

const avatarUrl = new URL("@/assets/images/头像.png", import.meta.url).href;

const userStore = useUserStore();

const logout = async ()=>{
    userStore.removeLoginData();
    await router.push("/auth/login");
}
</script>

<style scoped lang="scss">
.navbar {
    height: 100%;
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding-inline: 2%;
}

.navbar-title {
    font-size: 24px;
    font-weight: bold;
    color: #303133;
}

.navbar-username {
    font-size: 16px;
    padding-left: 16px;
    cursor: pointer;
}

.navbar-group {
    height: 100%;
    display: flex;
    align-items: center;
    padding-right: 12px;
}

.navbar-arrow {
    cursor: pointer;
}
</style>