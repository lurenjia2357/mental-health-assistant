import axios, {AxiosError} from "axios";
import {ElMessage} from "element-plus";
import {useUserStore} from "@/stores/user.ts";

const service = axios.create({
    baseURL: "/api",
    timeout: 5000
})

service.interceptors.request.use(
    (config)=>{
        const userStore = useUserStore();
        const token = userStore.token;

        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }

        return config;
    },
    (error: AxiosError)=>{
        return Promise.reject(error);
    }
)

service.interceptors.response.use(
    (response)=>{
        const { data } = response

        if (String(data.code) === '200') {
            return data.data
        }

        ElMessage.error(data.message || "操作失败")
        return Promise.reject(new Error(data.message || "操作失败"))
    },
    (error: AxiosError)=>{
        ElMessage.error(error?.message || "网络请求异常");
        return Promise.reject(error)
    }
)

export default service