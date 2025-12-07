<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import Pagination from '../components/Pagination.vue';
    import axios from 'axios';
    import { ref, onMounted } from 'vue';
    import { useAuthStore } from '../stores/auth';

    interface User {
        id: number,
        username: string,
        name: string,
        email: string,
        sex: string,
        dateOfBirth: Date,
        role: string
    };

    const users = ref<User[]>([]);
    const errorMessage = ref('');
    const successMessage = ref('');
    const auth = useAuthStore();
    const currentPage = ref(1);
    const totalPages = ref(1); 
    const totalRecords = ref(0);

    async function fetchUsers(page=1) {
        try {
            const response = await axios.get(
                'http://localhost:8080/admin/users', {
                    headers: { Authorization: `Bearer ${auth.token}` },
                    params: {
                        page
                    }
                });

            if (response.status === 200) {
                users.value = response.data.data.list;
                currentPage.value = response.data.data.pageNum; 
                totalPages.value = response.data.data.pages;   
                totalRecords.value = response.data.data.total;  
            }

        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status !== 404) {
                    errorMessage.value = 'Session Expired. Please login again.';
                }
            } else {
                errorMessage.value = 'An error occurred.';
            }
        }
    }

    onMounted(fetchUsers)

        const handleDeleteUser = async (userId: number) => {
        try {
            const response = await axios.delete(
                `http://localhost:8080/admin/users/${userId}`,
                {
                    headers: {
                        Authorization: `Bearer ${auth.token}`,
                    },
                }
            );

            if (response.status === 200 || response.status === 204) {
                successMessage.value = "User deleted successfully.";
                errorMessage.value = "";
                await fetchUsers(currentPage.value); // refresh the list from backend
            }
        } catch (error) {
            successMessage.value = "";
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 403) {
                    errorMessage.value = "Session expired. Please login again.";
                } else {
                    errorMessage.value = error.response.data.msg || "Failed to delete user.";
                }
            } else {
                errorMessage.value = "An error has occurred.";
            }
        }
    };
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
        <h1>Manage Users</h1>
        <div class="table-responsive table-section">
            <table class="table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Name</th>
                        <th>Email</th>
                        <th>Gender</th>
                        <th>Date of Birth</th>
                        <th>Role</th>
                        <th>Edit</th>
                        <th>Delete</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-if="users.length" v-for="user in users" :key="user.id">
                        <td>{{ user.id }}</td>
                        <td>{{ user.username }}</td>
                        <td>{{ user.name }}</td>
                        <td>{{ user.email }}</td>
                        <td>{{ user.sex }}</td>
                        <td>{{ user.dateOfBirth }}</td>
                        <td>{{ user.role }}</td>
                        <td>
                            <router-link
                                :to="`/admin/users/edit/${user.id}`"
                                class="btn btn-success"
                            >
                                Edit
                            </router-link>
                        </td>
                        <td><button class="btn btn-danger" @click="handleDeleteUser(user.id)">Delete</button></td>
                    </tr>
                    <tr v-else>
                        <td colspan="9" class="text-center">No users found</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div>
            <Pagination 
                :currentPage="currentPage"
                :totalPages="totalPages"
                :totalRecords="totalRecords"
                @update:page="(newPage: number) => fetchUsers(newPage)" 
            />
        </div>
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
        margin-bottom: 20px;
    }
    
    .table-section {
        border-radius: 5px;
        padding: 20px;
        background-color: white;
    }

    .btn-success {
        background-color: #4ac667;
        border-color: #4ac667;
    }
</style>