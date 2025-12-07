<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { onMounted, ref } from 'vue';
    import { useAuthStore } from '../stores/auth';

    const auth = useAuthStore();
    const user = ref();
    const name = ref('');
    const errorMessage = ref('');
    const currentDateTime = ref("");

    function updateDateTime() {
        const now = new Date();
        currentDateTime.value = now.toLocaleString("en-GB", {
            weekday: "short",   // Sat
            day: "2-digit",     // 29
            month: "short",     // Mar
            year: "numeric",    // 2025
            hour: "numeric",    // 3
            minute: "2-digit",  // 59
            hour12: true        // PM
        });
    }

    async function fetchUserName() {
        try {
            const response = await axios.get(`http://localhost:8080/profile/${auth.userId}`, {
                headers: { Authorization: `Bearer ${auth.token}` }
            })

            if (response.status === 200) {
                user.value = response.data.data;
                name.value = user.value.name;
            } 
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'Session Expired. Please login again.';
                }
            } else {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    onMounted(fetchUserName);
    onMounted(() => {
        updateDateTime();
        // optional: update every minute
        setInterval(updateDateTime, 60000);
    });
</script>

<template>
    <AdminNavigationSideBar/>
    <div class="main-content">
        <h1>Welcome to LimeScreen Admin, {{ name }}!</h1>
        <h2>{{ currentDateTime }}</h2>
    </div>
</template>

<style scoped>
    .main-content {
        margin-left: 250px;
        padding: 40px;
    }
</style>