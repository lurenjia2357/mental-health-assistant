import {defineStore} from "pinia";
import {computed, ref} from "vue";
import type {UserInfo} from "@/api/authentication.ts";

export const useUserStore = defineStore("user", ()=>{
    const token = ref<string>(localStorage.getItem("token") || "");

    const userInfo = ref<UserInfo | null>();
    const storedUserInfo = localStorage.getItem("userInfo");
    if (storedUserInfo) {
        try {
            userInfo.value = JSON.parse(storedUserInfo);
        } catch {
            userInfo.value = null;
        }
    }

    const isLoggedIn = computed(()=>!!token.value);
    const isAdministrator = computed(()=>userInfo.value?.userType === 2)

    const setLoginData = (newToken: string, newUserInfo: UserInfo)=>{
        token.value = newToken;
        userInfo.value = newUserInfo;

        localStorage.setItem("token", token.value);
        localStorage.setItem("userInfo", JSON.stringify(newUserInfo));
    }

    const removeLoginData = ()=>{
        token.value = "";
        userInfo.value = null;

        localStorage.removeItem("token");
        localStorage.removeItem("userInfo");
    }

    return {
        token,
        userInfo,
        isLoggedIn,
        isAdministrator,
        setLoginData,
        removeLoginData,
    }
})