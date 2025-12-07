<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { ref } from 'vue';
    import { useAuthStore } from '../stores/auth';

    const auth = useAuthStore();
    const errorMessage = ref('');
    const successMessage = ref('');
    const oldPassword = ref('');
    const newPassword = ref('');
    const confirmPassword = ref('');

    const handleChangePassword = async () => {
        // Check if new password matches confirmation
        if (newPassword.value !== confirmPassword.value) {
            errorMessage.value = "New password and confirmation do not match.";
            successMessage.value = '';
            return;
        }

        try {
            const response = await axios.patch(`http://localhost:8080/profile/change-password/${auth.userId}`,
                {
                    oldPassword: oldPassword.value,
                    newPassword: newPassword.value
                },
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'Password Updated Successfully.';
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 400) {
                    errorMessage.value = error.response.data.msg;
                } else if (error.response.status === 403) {
                    errorMessage.value = 'Session Expired. Please login again.';
                } else {
                    errorMessage.value = 'An error has occured.';
                }
            } else {
                errorMessage.value = 'An error has occured.';
            }
        }
    }
</script>

<template>
    <AdminNavigationSideBar/>
    <div class="main-content">
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
         <div v-if="successMessage" class="alert alert-success alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ successMessage }}
        </div>
        <h1>Change Password</h1>
        <form action="" class="form" @submit.prevent="handleChangePassword">
            <div class="form-group mb-3">
                <label for="account-old-password" class="form-label">Old Password</label>
                <input type="password" id="account-old-password" class="form-control" v-model="oldPassword" required>
            </div>
            <div class="form-group mb-3">
                <label for="account-new-password">New Password</label>
                <input type="password" id="account-new-password" class="form-control" v-model="newPassword" required>
            </div>
            <div class="form-group mb-4">
                <label for="account-new-password-confirmation">Re-enter New Password</label>
                <input type="password" id="account-old-password-confirmation" class="form-control" v-model="confirmPassword" required>
            </div>
            <button type="submit" class="btn btn-primary">Change Password</button>
        </form>
    </div>
</template>

<style scoped>
    .main-content {
        margin-left: 250px;
        padding: 40px;
        background-color: whitesmoke;
        min-height: 100vh;
    }

    .main-content h1 {
        margin-left: 50px;
        margin-bottom: 20px;
    }
    
    .form {
        padding: 30px;
        margin: 0 50px;
        background-color: white;
        border-radius: 5px;
    }
</style>