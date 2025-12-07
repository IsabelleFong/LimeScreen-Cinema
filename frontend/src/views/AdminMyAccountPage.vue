<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { ref, onMounted } from 'vue';
    import { useAuthStore } from '../stores/auth';
    
    const username = ref('');
    const name = ref('');
    const gender = ref('');
    const email = ref('');
    const dateOfBirth = ref('');
    const role = ref('');
    const auth = useAuthStore();
    const errorMessage = ref('');
    const successMessage = ref('');
    const account = ref();

    async function fetchAccount() {
        try {
            const response = await axios.get(`http://localhost:8080/profile/${auth.userId}`, {
                headers: { Authorization: `Bearer ${auth.token}` }
            })

            if (response.status === 200) {
                account.value = response.data.data;
                username.value = account.value.username;
                name.value = account.value.name;
                gender.value = account.value.sex;
                email.value = account.value.email;
                dateOfBirth.value = account.value.dateOfBirth;
                role.value = account.value.role;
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

    const handleUpdateAccount = async () => {
        try {
            const patchPayload: any[] = [];

            if (username.value != account.value.username) {
                patchPayload.push({ op: "replace", path: "/username", value: username.value })
            }
            if (name.value != account.value.name) {
                patchPayload.push({ op: "replace", path: "/name", value: name.value })
            }
            if (email.value != account.value.email) {
                patchPayload.push({ op: "replace", path: "/email", value: email.value })
            }
            if (gender.value != account.value.sex) {
                patchPayload.push({ op: "replace", path: "/sex", value: gender.value })
            }
            if (dateOfBirth.value != account.value.dateOfBirth) {
                patchPayload.push({ op: "replace", path: "/dateOfBirth", value: dateOfBirth.value })
            }

            if (patchPayload.length === 0) {
                return;
            }

            const response = await axios.patch(`http://localhost:8080/profile/${account.value.id}`,
                patchPayload,
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'Account Updated Successfully.';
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

    onMounted(fetchAccount);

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
        <h1>My Account</h1>
        <form action="" class="form" @submit.prevent="handleUpdateAccount">
            <div class="form-group mb-3">
                <label for="account-username" class="form-label">Username</label>
                <input type="text" id="account-username" class="form-control" v-model="username" required>
            </div>
            <div class="form-group mb-3">
                <label for="account-name">Name</label>
                <input type="text" id="account-name" class="form-control" v-model="name" required>
            </div>
            <div class="form-group mb-3">
                <label for="account-gender">Gender</label>
                <select name="account-gender" id="account-gender" class="form-control" v-model="gender" required>
                    <option value="M">M</option>
                    <option value="F">F</option>
                </select>
            </div>
            <div class="form-group mb-3">
                <label for="account-email" class="form-label">Email</label>
                <input type="email" id="account-email" class="form-control" v-model="email" required>
            </div>
            <div class="form-group mb-3">
                <label for="account-date-of-birth" class="form-label">Date of Birth</label>
                <input type="date" id="account-date-of-birth" class="form-control" v-model="dateOfBirth" required>
            </div>
            <div class="form-group mb-4">
                <label for="account-role" class="form-label">Role</label>
                <select name="account-role" id="account-role" class="form-control" required disabled>
                    <option value="ADMIN">ADMIN</option>
                    <option value="CUSTOMER">CUSTOMER</option>
                </select>
            </div>
            <button type="submit" class="btn btn-primary me-3">Update Account</button>
            <!-- <button type="submit" class="btn btn-danger">Abort Changes</button> -->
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