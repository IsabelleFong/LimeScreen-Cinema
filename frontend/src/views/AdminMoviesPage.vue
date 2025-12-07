<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import Pagination from '../components/Pagination.vue'
    import axios from 'axios';
    import { ref, onMounted } from 'vue';
    import { useAuthStore } from '../stores/auth';

    interface Movie {
        id: number,
        title: string,
        genre: string,
        duration: number,
        releaseDate: Date,
        description: string,
        posterURL: string,
        ticketPrice: number
    }

    const movies = ref<Movie[]>([]);
    const errorMessage = ref('');
    const successMessage = ref('');
    const currentPage = ref(1);
    const totalPages = ref(1); 
    const totalRecords = ref(0);
    const auth = useAuthStore();
    const searchQuery = ref("");     // user input for search

    async function fetchMovies(page=1, size=5) {
        try {
            const response = await axios.get('http://localhost:8080/movies', {
                params: {
                    page: page,
                    size: size,
                    search: searchQuery.value,
                }
            });

            if (response.status === 200) {
                movies.value = response.data.data.list;
                currentPage.value = response.data.data.pageNum; 
                totalPages.value = response.data.data.pages; 
                totalRecords.value = response.data.data.total;
            }

        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 400) {
                    errorMessage.value = error.response.data.msg;
                } else if (error.response.status === 403){
                    errorMessage.value = 'Session Expired. Please login again.';
                } else {
                    errorMessage.value = 'An error has occured.';
                }
            } else {
                errorMessage.value = 'An error occurred.';;
            }
        }
    }

    onMounted(fetchMovies);
    
    function formatPrice(value: number): string {
        return value.toFixed(2);
    }

    const extractPosterKey = (posterUrl: string) => {
        const url = new URL(posterUrl);
        return url.pathname.replace("/images/", "");
    };

    const handleDeleteMovie = async (movieId: number, posterURL: string) => {
        try {
            const response = await axios.delete(
                `http://localhost:8080/admin/movies/${movieId}`,
                {
                    headers: {
                        Authorization: `Bearer ${auth.token}`,
                    },
                }
            );

            if (response.status === 200 || response.status === 204) {
                // Extract key from poster URL
                const posterKey = extractPosterKey(posterURL);
                // Delete from Cloudflare Worker
                await axios.delete(`http://localhost:8787/images/${posterKey}`);
                successMessage.value = "Movie deleted successfully.";
                errorMessage.value = "";
                await fetchMovies(); // refresh the list from backend
            }
        } catch (error) {
            successMessage.value = "";
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 403) {
                    errorMessage.value = "Session expired. Please login again.";
                } else {
                    errorMessage.value = error.response.data.msg || "Failed to delete movie.";
                }
            } else {
                errorMessage.value = "An error has occurred.";
            }
        }
    };
    
    // Search handler (button click or Enter key)
    const handleSearch = () => {
        fetchMovies(1); // reset to page 1 when searching
    };

    function truncate(text: string, maxLength: number) {
        if (!text) return '';
        return text.length > maxLength ? text.substring(0, maxLength) + '...' : text;
    }
</script>

<template>
    <AdminNavigationSideBar/>
    <div class="main-content">
        <h1>Manage Movies</h1>
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
        <div v-if="successMessage" class="alert alert-success alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ successMessage }}
        </div>
        <div class="input-group mb-3">
            <input
            v-model="searchQuery"
            type="text"
            placeholder="Search movies..."
            class="form-control"
            @keyup.enter="handleSearch"
            />
            <button class="btn btn-primary" @click="handleSearch">
            Search
            </button>
        </div>
        <div class="table-responsive table-section">
            <table class="table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Title</th>
                        <th>Genre</th>
                        <th>Duration (min)</th>
                        <th>Release Date</th>
                        <th>Description</th>
                        <th>Poster</th>
                        <th>Ticket Price (RM)</th>
                        <th>Edit</th>
                        <th>Delete</th>
                    </tr>
                </thead>
                <tbody>
                    <!-- Movie list -->
                    <tr v-if="movies.length" v-for="movie in movies" :key="movie.id">
                        <td>{{ movie.id }}</td>
                        <td>{{ movie.title }}</td>
                        <td>{{ movie.genre }}</td>
                        <td>{{ movie.duration }}</td>
                        <td>{{ movie.releaseDate }}</td>
                        <td>{{ truncate(movie.description, 100) }}</td>
                        <td><img :src="movie.posterURL" alt="movie poster" class="movie-poster"></td>
                        <td>{{ formatPrice(movie.ticketPrice) }}</td>
                        <td>
                            <router-link
                                :to="`/admin/movies/edit/${movie.id}`"
                                class="btn btn-success"
                            >
                                Edit
                            </router-link>
                        </td>
                        <td><button class="btn btn-danger" @click="handleDeleteMovie(movie.id, movie.posterURL)">Delete</button></td>
                    </tr>
                    <tr v-else class="text-center">
                        <td colspan="10">No movies found</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div>
            <Pagination 
                :currentPage="currentPage"
                :totalPages="totalPages"
                :totalRecords="totalRecords"
                @update:page="(newPage: number) => fetchMovies(newPage)" 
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

    .movie-poster {
        max-width: 150px;
    }
</style>