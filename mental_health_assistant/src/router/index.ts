import {createRouter, createWebHistory, type RouteRecordRaw} from "vue-router";
import UserLayout from "@/layouts/UserLayout.vue";
import AdministratorLayout from "@/layouts/AdministratorLayout.vue";
import {useUserStore} from "@/stores/user.ts";

declare module "vue-router" {
    interface RouteMeta {
        title?: string;
        icon?: string;
        isRequireAuthenticated?: boolean;
    }
}

const routes: RouteRecordRaw[] = [
    {
        path: "/",
        component: UserLayout,
        children: [
            {
                path: "",
                redirect: "/home"
            },
            {
                path: "home",
                component: ()=> import("@/views/home.vue"),
                meta: { title: "首页" },
            },
            {
                path: "consultation",
                component: ()=> import("@/views/consultation.vue"),
                meta: { title: "AI咨询" }
            },
            {
                path: "emotion-diary",
                component: ()=>import("@/views/emotionDiary.vue"),
                meta: { title: "情绪日记", isRequireAuthenticated: true }
            },
            {
                path: "knowledge",
                component: () => import("@/views/userKnowledge.vue"),
                meta: { title: "知识库" }
            },
            {
                path: "knowledge/article/:id",
                component: ()=>import("@/views/articleDetail.vue"),
                props: true,
                meta: { title: "文章详情" }
            }
        ]
    },
    {
        path: "/admin",
        redirect: "/admin/dashboard",
        component: AdministratorLayout,
        children: [
            {
                path: "dashboard",
                component: ()=>import("@/views/dashboard.vue"),
                meta: { title: "数据面板", icon: "DataAnalysis" }
            },
            {
                path: "knowledge",
                component: ()=>import("@/views/knowledge.vue"),
                meta: { title: "知识文章", icon: "Document" }
            },
            {
                path: "sessions",
                component: ()=>import("@/views/sessions.vue"),
                meta: { title: "咨询记录", icon: "Message" }
            },
            {
                path: "emotion-diary",
                component: ()=>import("@/views/emotionDiaryAdmin.vue"),
                meta: { title: "情绪日记", icon: "Notebook" }
            }
        ]
    },
    {
        path: "/auth/login",
        component: () => import("@/views/login.vue"),
        meta: { title: "登录" },
    },
    {
        path: "/auth/register",
        component: () => import("@/views/register.vue"),
        meta: { title: "注册" },
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

router.beforeEach((to)=>{
    const userStore = useUserStore();

    if (!userStore.token) {
        const needLogin = to.meta.isRequireAuthenticated || to.path.startsWith("/admin");
        return needLogin ? "/auth/login" : true;
    }

    if (to.path.startsWith("/auth/login")) {
        return userStore.isAdministrator ? "/admin/dashboard" : "/home";
    }

    if (to.path.startsWith("/admin") && !userStore.isAdministrator) {
        return "/home";
    }

    return true;
})

router.afterEach((to)=>{
    const pageTitle = to.meta.title;
    document.title = pageTitle ? `${pageTitle} - 心理健康AI助手` : "心理健康AI助手";
})

export default router
