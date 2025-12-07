<script setup lang="ts">
import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
import Pagination from '../components/Pagination.vue';
import { ref, onMounted } from 'vue';
import axios from 'axios';
import { useAuthStore } from '../stores/auth';

interface Showtime {
    id: number,
    movieId: number,
    movieTitle: string,
    hallId: number,
    hallName: string,
    showDate: Date,
    showTime: string,
}

const showtimes = ref<Showtime[]>([]);
const auth = useAuthStore();
const errorMessage = ref('');
const successMessage = ref('');
const currentPage = ref(1);
const totalPages = ref(1);
const totalRecords = ref(0);

async function fetchShowtimes(page = 1) {
    try {
        const response = await axios.get('http://localhost:8080/admin/showtimes', {
            headers: { Authorization: `Bearer ${auth.token}` },
            params: {
                page
            }
        })

        if (response.status === 200) {
            showtimes.value = response.data.data.list;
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

const handleDeleteShowtime = async (showtimeId: number) => {
    try {
        const response = await axios.delete(
            `http://localhost:8080/admin/showtimes/${showtimeId}`,
            {
                headers: {
                    Authorization: `Bearer ${auth.token}`,
                },
            }
        );

        if (response.status === 200 || response.status === 204) {
            successMessage.value = "Showtime deleted successfully.";
            errorMessage.value = "";
            await fetchShowtimes(currentPage.value); // refresh the list from backend
        }
    } catch (error) {
        successMessage.value = "";
        if (axios.isAxiosError(error) && error.response) {
            if (error.response.status === 403) {
                errorMessage.value = "Session expired. Please login again.";
            } else {
                errorMessage.value = error.response.data.msg || "Failed to delete showtime.";
            }
        } else {
            errorMessage.value = "An error has occurred.";
        }
    }
};

onMounted(fetchShowtimes);
</script>

<template>
    <AdminNavigationSideBar />
    <div class="main-content">
        <div v-if="errorMessage"
            class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
        <div v-if="successMessage"
            class="alert alert-success alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ successMessage }}
        </div>
        <h1>Manage Showtimes</h1>
        <div class="table-responsive table-section">
            <table class="table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Movie ID</th>
                        <th>Movie Title</th>
                        <th>Hall ID</th>
                        <th>Hall Name</th>
                        <th>Show Date</th>
                        <th>Show Time</th>
                        <th>Edit</th>
                        <th>Delete</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-if="showtimes.length" v-for="showtime in showtimes" :key="showtime.id">
                        <td>{{ showtime.id }}</td>
                        <td>{{ showtime.movieId }}</td>
                        <td>{{ showtime.movieTitle }}</td>
                        <td>{{ showtime.hallId }}</td>
                        <td>{{ showtime.hallName }}</td>
                        <td>{{ showtime.showDate }}</td>
                        <td>{{ showtime.showTime }}</td>
                        <td>
                            <router-link :to="`/admin/showtimes/edit/${showtime.id}`" class="btn btn-success">
                                Edit
                            </router-link>
                        </td>
                        <td><button class="btn btn-danger" @click="handleDeleteShowtime(showtime.id)">Delete</button>
                        </td>
                    </tr>
                    <tr v-else class="text-center">
                        <td colspan="9">No showtime found</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div>
            <Pagination :currentPage="currentPage" :totalPages="totalPages" :totalRecords="totalRecords"
                @update:page="(newPage: number) => fetchShowtimes(newPage)" />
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
