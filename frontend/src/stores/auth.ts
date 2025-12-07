import { defineStore } from 'pinia'

export type AuthState = {
    token: string | null
    userId: string | null
    role: string | null
}

export const useAuthStore = defineStore('auth', {
    state: (): AuthState => ({
        token: localStorage.getItem('token') || null,
        userId: localStorage.getItem('userId') || null,
        role: localStorage.getItem('role') || null
    }),

    actions: {
        setToken(newToken: string) {
            this.token = newToken
            localStorage.setItem('token', newToken)
        },

        setUserId(newUserId: string) {
            this.userId = newUserId
            localStorage.setItem('userId', newUserId)
        },

        setRole(newRole: string) {
            this.role = newRole
            localStorage.setItem('role', newRole)
        },

        clearToken() {
            this.token = null
            localStorage.removeItem('token')
        },

        clearUserId() {
            this.userId = null
            localStorage.removeItem('userId')
        },

        clearRole() {
            this.role = null
            localStorage.removeItem('role')
        },

        logout() {
            this.clearToken()
            this.clearUserId()
            this.clearRole()
        }
    }
})
