<template>
    <el-container class="main-container">
        <el-page-header class="form-header" @back="goHome">
            <el-text tag="h1" class="form-title">注册您的账户</el-text>
            <el-text tag="p" class="form-tip">输入您的账户信息</el-text>
        </el-page-header>

        <el-form
            class="form-main"
            :model="formData"
            :rules="formInputRules"
            ref="formInstanceRef"
            label-width="auto"
        >
            <el-form-item label="用户名" prop="username">
                <el-input
                    v-model="formData.username"
                    size="large"
                    placeholder="请输入用户名"
                ></el-input>
            </el-form-item>

            <el-form-item label="昵称" prop="nickname">
                <el-input
                    v-model="formData.nickname"
                    size="large"
                    placeholder="请输入昵称"
                ></el-input>
            </el-form-item>

            <el-form-item label="邮箱" prop="email">
                <el-input
                    v-model="formData.email"
                    size="large"
                    placeholder="请输入邮箱"
                ></el-input>
            </el-form-item>

            <el-form-item label="密码" prop="password">
                <el-input
                    v-model="formData.password"
                    size="large"
                    placeholder="请输入密码"
                    type="password"
                    show-password
                ></el-input>
            </el-form-item>

            <el-form-item label="确认密码" prop="confirmPassword">
                <el-input
                    v-model="formData.confirmPassword"
                    size="large"
                    placeholder="请确认密码"
                    type="password"
                    show-password
                ></el-input>
            </el-form-item>

            <el-form-item label="手机号" prop="phone">
                <el-input
                    v-model="formData.phone"
                    size="large"
                    placeholder="请输入手机号"
                ></el-input>
            </el-form-item>
        </el-form>

        <el-button
            class="register-button"
            @click="submitForm"
        >注册</el-button>
        <el-button
            class="reset-button"
            @click="resetForm"
        >重置</el-button>

        <div class="footer-section">
            <span class="tip-text">已有账户？</span>
            <router-link to="/auth/login" class="register-link">立即登录！</router-link>
        </div>
    </el-container>
</template>

<script setup lang="ts">
import {reactive, ref} from "vue";
import {ElMessage, type FormInstance, type FormRules} from "element-plus";
import {register} from "@/api/authentication.ts";
import {useRouter} from "vue-router";
import {useUserStore} from "@/stores/user.ts";

const router = useRouter();
const userStore = useUserStore();

const goHome = () => {
    router.push("/home");
};

const formData = reactive({
    username: "",
    nickname: "",
    email: "",
    password: "",
    confirmPassword: "",
    phone: "",
    gender: 0,
    userType: 1
})

const formInputRules = reactive<FormRules>({
    username: [
        { required: true, message: "请输入用户名", trigger: "blur" },
    ],
    email: [
        { required: true, message: "请输入邮箱", trigger: "blur" },
    ],
    password: [
        { required: true, message: "请输入密码", trigger: "blur" },
    ],
    confirmPassword: [
        { required: true, message: "请确认密码", trigger: "blur" },
    ],
})

const formInstanceRef = ref<FormInstance>();

const submitForm = async () => {
    if (!formInstanceRef.value) {
        return;
    }

    await formInstanceRef.value.validate(async (valid) => {
        if (!valid) {
            console.log("表单校验失败")
            return;
        }

        if (formData.password !== formData.confirmPassword) {
            ElMessage.error("两次输入的密码不一致！")
            return;
        }

        try {
            const result = await register(formData);
            ElMessage.success("注册成功，已为您自动登录！");
            userStore.setLoginData(result.token, result.userInfo);
            router.push("/home")
        } catch (error) {
            console.error(error);
        }
    });
}

const resetForm = () => {
    formInstanceRef.value?.resetFields();
}
</script>

<style scoped lang="scss">
:deep(.el-page-header__left .el-divider--vertical) {
    display: none !important;
}

:deep(.el-page-header__main) {
    border-top: none !important;
    margin-top: 0 !important;
}
// 全屏居中背景
.main-container {
    height: 700px;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    position: absolute;
    top: 50%;
    left: 50%;
    transform: translate(-50%, -50%);
    box-sizing: border-box;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto,
    "Helvetica Neue", Arial, sans-serif;

    width: 100%;
    max-width: 460px;
    background: #ffffff;
    border-radius: 12px;
    border: 1px solid #ebeef5;
    box-shadow: 0 4px 20px rgba(0, 0, 0, 0.05);
    padding: 36px;

    // 标题区域
    .form-header {
        width: 100%;
        margin-bottom: 24px;
        padding-bottom: 16px;
        border-bottom: 1px solid #f2f3f5;

        .form-title {
            font-size: 26px;
            margin-bottom: 10px;
            margin-top: 10px;
        }

        .form-tip {
            font-size: 16px;
        }
    }

    // 表单主体
    .form-main {
        width: 100%;

        :deep(.el-form-item) {
            margin-bottom: 18px;
        }
    }

    // 注册按钮
    .register-button {
        width: 100%;
        height: 44px;
        font-size: 16px;
        margin-top: 10px;
        border-radius: 6px;
        background-color: #409eff;
        border-color: #409eff;
        color: #ffffff;
    }

    // 重置按钮
    .reset-button {
        width: 100%;
        height: 38px;
        font-size: 14px;
        margin-top: 10px;
        margin-left: 0; // 清除 Element 默认的左外边距
        border-radius: 6px;
        color: #606266;
    }

    // 底部提示跳转
    .footer-section {
        margin-top: 20px;
        font-size: 14px;
        text-align: center;

        .tip-text {
            color: #909399;
        }

        .register-link {
            color: #409eff;
            text-decoration: none;
            margin-left: 6px;

            &:hover {
                text-decoration: none;
                color: #66b1ff;
            }
        }
    }
}
</style>