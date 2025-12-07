<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { onMounted, ref } from 'vue';
    import { useAuthStore } from '../stores/auth';
    import { useRoute } from 'vue-router';

    const route = useRoute();
    const userId = Number(route.params.id);

    const auth = useAuthStore();
    const username = ref('');
    const name = ref('');
    const email = ref('');
    const sex = ref('');
    const dateOfBirth = ref('');
    const role = ref('');
    const successMessage = ref('');
    const errorMessage = ref('');
    const user = ref();

    // fetch existing user
    async function fetchUser() {
      try {
          const response = await axios.get(`http://localhost:8080/admin/users/${userId}`, {
            headers: { Authorization: `Bearer ${auth.token}` }
          });
          if (response.status === 200) {
            user.value = response.data.data;
            username.value = user.value.username;
            name.value = user.value.name;
            email.value = user.value.email;
            sex.value = user.value.sex;
            dateOfBirth.value = user.value.dateOfBirth;
            role.value = user.value.role;
          }
      } catch (err) {
          errorMessage.value = 'Failed to load movie details.';
      }
    }

    const handleUpdateUser = async () => {
        try {
            const patchPayload: any[] = [];

            if (username.value != user.value.username) {
                patchPayload.push({ op: "replace", path: "/username", value: username.value })
            }
            if (name.value != user.value.name) {
                patchPayload.push({ op: "replace", path: "/name", value: name.value })
            }
            if (email.value != user.value.email) {
                patchPayload.push({ op: "replace", path: "/email", value: email.value })
            }
            if (sex.value != user.value.sex) {
                patchPayload.push({ op: "replace", path: "/sex", value: sex.value })
            }
            if (dateOfBirth.value != user.value.dateOfBirth) {
                patchPayload.push({ op: "replace", path: "/dateOfBirth", value: dateOfBirth.value })
            }
            if (role.value != user.value.role) {
                patchPayload.push({ op: "replace", path: "/role", value: role.value })
            }

            if (patchPayload.length === 0) {
                return;
            }

            const response = await axios.patch(`http://localhost:8080/admin/users/${user.value.id}`,
                patchPayload,
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'User Updated Successfully.';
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

    onMounted(fetchUser);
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
        <h1>Edit User</h1>
        <form action="" class="form" @submit.prevent="handleUpdateUser">
            <div class="form-group mb-3">
                <label for="username" class="form-label">Username</label>
                <input type="text" id="username" name="username" class="form-control" v-model="username" required>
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
            <button type="submit" class="btn btn-primary">Update User</button>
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