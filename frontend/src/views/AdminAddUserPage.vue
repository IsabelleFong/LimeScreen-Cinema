<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { ref } from 'vue';
    import { useAuthStore } from '../stores/auth';

    const auth = useAuthStore();
    const username = ref('');
    const password = ref('');
    const name = ref('');
    const email = ref('');
    const sex = ref('');
    const dateOfBirth = ref('');
    const role = ref('');
    const successMessage = ref('');
    const errorMessage = ref('');

    async function handleAddUser() {
        try {
            const response = await axios.post('http://localhost:8080/admin/users', 
            {
                username: username.value,
                password: password.value,
                name: name.value,
                email: email.value,
                sex: sex.value,
                dateOfBirth: new Date(dateOfBirth.value).toISOString().slice(0, 10),
                role: role.value
            },
            {
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${auth.token}`
                }
            })
 
            if (response.status === 201) {
                successMessage.value = 'User Added Successfully.';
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
        <h1>Add User</h1>
        <form action="" class="form" @submit.prevent="handleAddUser">
            <div class="form-group mb-3">
                <label for="username" class="form-label">Username</label>
                <input type="text" id="username" name="username" class="form-control" v-model="username" required>
            </div>
            <div class="form-group mb-3">
                <label for="user-password" class="form-label">Password</label>
                <input type="password" id="user-password" name="user-password" class="form-control" v-model="password" required>
            </div>
            <div class="form-group mb-3">
                <label for="user-name" class="form-label">Name</label>
                <input type="text" id="user-name" name="user-name" class="form-control" v-model="name" required>
            </div>
            <div class="form-group mb-3">
                <label for="user-email" class="form-label">Email</label>
                <input type="email" id="user-email" name="user-email" class="form-control" v-model="email" required>
            </div>
            <div class="form-group mb-3">
                <label for="user-gender" class="form-label">Gender</label>
                <select name="user-gender" id="user-gender"  class="form-control" v-model="sex" required>
                    <option value="M">M</option>
                    <option value="F">F</option>
                </select>
            </div>
            <div class="form-group mb-3">
                <label for="user-date-of-birth" class="form-label">Date of Birth</label>
                <input type="date" id="user-date-of-birth" name="user-date-of-birth" class="form-control" v-model="dateOfBirth" required>
            </div>
            <div class="form-group mb-4">
                <label for="user-role" class="form-label">Role</label>
                <select name="user-role" id="user-role"  class="form-control" v-model="role" required>
                    <option value="ADMIN">ADMIN</option>
                    <option value="CUSTOMER">CUSTOMER</option>
                </select>
            </div>
            <button type="submit" class="btn btn-primary">Add User</button>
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