import service from "@/utils/interceptors.ts";

export interface LoginCommandData {
    username: string;
    password: string;
}

export interface UserInfo {
    id: number;
    username: string;
    email: string;
    nickname?: string;
    avatar?: string;
    phone?: string;
    gender?: number;
    genderDisplayName?: string;
    birthday?: string;
    userType?: number;
    userTypeDisplayName?: string;
    status?: number;
    statusDisplayName?: string;
    displayName?: string;
    createdAt?: string;
    updatedAt?: string;
}

export interface AuthenticationResponseData {
    token: string;
    userInfo: UserInfo;
}

export function login(data: LoginCommandData) {
    return service.post<any, AuthenticationResponseData>("/user/login", data);
}

export interface RegisterCommandData {
    username: string;
    nickname?: string;
    email: string;
    password: string;
    confirmPassword: string;
    phone?: string;
    gender?: number;
    userType: number;
    birthday?: string;
}

export function register(data: RegisterCommandData) {
    return service.post<any, AuthenticationResponseData>("/user/register", data);
}