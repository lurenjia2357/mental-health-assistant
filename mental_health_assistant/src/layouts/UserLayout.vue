<template>
    <el-container class="user-layout">
        <el-header class="container-header">
            <el-space class="left-space" :size="16">
                <el-image
                    :src="webpageLogoUrl"
                    class="webpage-logo"
                    style="width: 45px; height: 45px;"
                ></el-image>

                <el-text class="webpage-title" tag="h1" style="font-size: 24px">
                    心理健康AI助手
                </el-text>
            </el-space>

            <el-space class="right-space" :size="16">
                <router-link to="/home" class="page-link">首页</router-link>
                
                <template v-if="userStore.isLoggedIn">
                    <router-link to="/consultation" class="page-link">AI咨询</router-link>
                    <router-link to="/emotion-diary" class="page-link">情绪日记</router-link>
                </template>
                
                <router-link to="/knowledge" class="page-link">知识库</router-link>

                <el-button v-if="!userStore.isLoggedIn" class="auth-button" @click="login">登录</el-button>
                <el-button v-if="!userStore.isLoggedIn" class="auth-button" @click="register">注册</el-button>
                <el-button v-if="userStore.isLoggedIn" class="logout-button" @click="logout">退出登录</el-button>
            </el-space>
        </el-header>

        <el-main class="main-content">
            <router-view></router-view>
        </el-main>
    </el-container>
</template>

<script setup lang="ts">
import {useRouter} from "vue-router";
import {useUserStore} from "@/stores/user.ts";

const webpageLogoUrl = new URL("@/assets/images/robot.png", import.meta.url).href;
const router = useRouter();
const userStore = useUserStore();

const register = () => {
    router.push("/auth/register");
}

const login = ()=>{
    router.push("/auth/login");
}

const logout = ()=>{
    userStore.removeLoginData();
    router.push("/home");
}

</script>

<style scoped lang="scss">
.user-layout {
    height: 100%;
}

.container-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-inline: 10%;
    border-bottom: 1px solid #ebeef5;
    height: 8vh;
}

.webpage-title {
    margin: 0;
}

.page-link {
    font-size: 16px;
    color: #303133;
    text-decoration: none;
}

.page-link:hover {
    color: #409eff;
}

.auth-button {
    font-size: 16px;
}

.main-content {
    padding: 0;
}
</style>