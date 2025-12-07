<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import Pagination from '../components/Pagination.vue';
    import { ref, onMounted } from 'vue';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';

    interface Hall {
        id: number,
        name: string,
        totalRows: number,
        seatsPerRow: number,
    }

    const halls = ref<Hall[]>([]);
    const auth = useAuthStore();
    const errorMessage = ref('');
    const successMessage = ref('');
    const currentPage = ref(1);
    const totalPages = ref(1); 
    const totalRecords = ref(0);

    async function fetchHalls(page=1) {
        try {
            const response = await axios.get('http://localhost:8080/admin/halls', {
                headers: { Authorization: `Bearer ${auth.token}` },
                params: {
                    page
                }
            })

            if (response.status === 200) {
                halls.value = response.data.data.list;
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
                errorMessage.value = 'An error occured.';
            }
        }
    }

    onMounted(fetchHalls);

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
        <h1>Manage Halls</h1>
        <div class="table-responsive table-section">
            <table class="table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Name</th>
                        <th>Total Rows</th>
                        <th>Seats Per Row</th>
                        <th>Edit</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-if="halls.length" v-for="hall in halls" :key="hall.id">
                        <td>{{ hall.id }}</td>
                        <td>{{ hall.name }}</td>
                        <td>{{ hall.totalRows }}</td>
                        <td>{{ hall.seatsPerRow }}</td>
                        <td>
                            <router-link
                                :to="`/admin/halls/edit/${hall.id}`"
                                class="btn btn-success"
                            >
                                Edit
                            </router-link>
                        </td>
                    </tr>
                    <tr v-else class="text-center">
                        <td colspan="6">No halls found</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div>
            <Pagination 
                :currentPage="currentPage"
                :totalPages="totalPages"
                :totalRecords="totalRecords"
                @update:page="(newPage: number) => fetchHalls(newPage)" 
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