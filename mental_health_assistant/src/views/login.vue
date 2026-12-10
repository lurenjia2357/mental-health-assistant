<template>
    <div class="main-container" >
        <div class="title">
            <h2>登录您的账户</h2>
            <p>请输入您的账户信息</p>
        </div>

        <div class="form-container">
            <el-form
                :model="formData"
                :rules="formInputRules"
                ref="formInstanceRef"
                label-width="auto"
            >
                <el-form-item label="账户" prop="username">
                    <el-input
                        v-model="formData.username"
                        size="large"
                        placeholder="请输入用户名或邮箱"
                    ></el-input>
                </el-form-item>

                <el-form-item label="密码" prop="password">
                    <el-input
                        v-model="formData.password"
                        size="large"
                        type="password"
                        placeholder="请输入密码"
                        show-password
                    ></el-input>
                </el-form-item>

                <el-button
                    class="login-button"
                    type="primary"
                    size="large"
                    @click="submitForm"
                >
                    登录
                </el-button>
            </el-form>

            <div class="footer-section">
                <span class="tip-text">还没有账户？</span>
                <router-link to="/auth/register" class="register-link">立即注册！</router-link>
            </div>
        </div>
    </div>
</template>

<script setup lang="ts">
import {reactive, ref} from "vue";
import {ElMessage, type FormInstance, type FormRules} from "element-plus";
import {useRouter} from "vue-router";
import {login} from "@/api/authentication.ts";
import {useUserStore} from "@/stores/user.ts";

const router = useRouter();
const userStore = useUserStore();

const formData = reactive({
    username: "",
    password: ""
})

const formInputRules = reactive<FormRules>({
    username: [
        { required: true, message: "请输入用户名或邮箱", trigger: "blur" }
    ],
    password: [
        { required: true, message: "请输入密码", trigger: "blur" }
    ]
})

const formInstanceRef = ref<FormInstance>();

const submitForm = async () => {
    if (!formInstanceRef.value) {
        return;
    }

    await formInstanceRef.value.validate(async (valid)=>{
        if (!valid) {
            console.log("表单校验失败！");
            return
        }

        try {
            const result = await login(formData);
            ElMessage.success("登录成功！");
            userStore.setLoginData(result.token, result.userInfo);
            await router.push(userStore.isAdministrator ? "/admin/dashboard" : "/home");
        } catch (error) {
            console.error(error);
        }
    })
}
</script>


<style scoped lang="scss">
// 1. 全屏居中包裹层
.main-container {
    width: 100%;
    min-height: 100vh;
    display: flex;
    flex-direction: column;
    justify-content: center;
    align-items: center;
    box-sizing: border-box;
    padding: 20px;
    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif;
    filter: drop-shadow(0 4px 12px rgba(0, 0, 0, 0.06));

    // 2. 将 title 与 form-container 合并呈现为居中白色卡片
    .title,
    .form-container {
        width: 100%;
        max-width: 420px;
        background: #ffffff;
        box-sizing: border-box;
        border-left: 1px solid #ebeef5;
        border-right: 1px solid #ebeef5;
    }

    // 卡片上半部分：标题与说明文案
    .title {
        border-top: 1px solid #ebeef5;
        border-top-left-radius: 12px;
        border-top-right-radius: 12px;
        padding: 36px 36px 12px 36px;
        text-align: center;

        h2 {
            font-size: 24px;
            font-weight: 600;
            color: #303133;
            margin: 0 0 8px 0;
        }

        p {
            font-size: 14px;
            color: #909399;
            margin: 0;
        }
    }

    // 卡片下半部分：表单与按钮
    .form-container {
        border-bottom: 1px solid #ebeef5;
        border-bottom-left-radius: 12px;
        border-bottom-right-radius: 12px;
        padding: 12px 36px 36px 36px;

        :deep(.el-form-item) {
            margin-bottom: 20px;
        }

        .login-button {
            width: 100%;
            height: 44px;
            font-size: 16px;
            margin-top: 10px;
            border-radius: 6px;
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
}
</style>