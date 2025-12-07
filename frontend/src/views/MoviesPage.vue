<script setup lang="ts">
    import NavigationBar from '../components/CustomerNavigationBar.vue';
    import axios from 'axios';
    import { ref, onMounted, computed } from 'vue';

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
    const currentPage = ref(1);
    const totalPages = ref(1); 
    const totalRecords = ref(0);
    const searchQuery = ref("");     // user input for search

    async function fetchMovies(page=1, size=100) {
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
                if (error.response.status !== 404) {
                    errorMessage.value = 'Session Expired. Please login again.';
                }
            } else {
                errorMessage.value = 'An error occurred.';;
            }
        }
    }

    onMounted(fetchMovies);

    const filteredMovies = computed(() =>
        movies.value.filter((m) =>
            m.title.toLowerCase().includes(searchQuery.value.toLowerCase())
        )
    );
</script>

<template>
    <NavigationBar/>
    <!-- Search Bar & Filter -->
    <div class="main-content">
        <div class="d-flex justify-content-center align-items-center">
            <h1>Choose Your Movie</h1>
        </div>
        <div class="search-container">
            <input
                type="text"
                v-model="searchQuery"
                placeholder="Search movies..."
                class="search-input"
            />
        </div>
        <!-- Results in Cards with a Book Now Button -->
        <div class="movies-container">
            <div class="movie-card" v-for="movie in filteredMovies" :key="movie.id">
                <img :src="movie.posterURL" :alt="movie.title" class="poster">
                <h3 class="title">{{ movie.title }}</h3>
                <router-link :to="{ name: 'MovieDetails', params: { id: movie.id } }">
                    <button class="book-btn">Book Now</button>
                </router-link>
            </div>
        </div>
    </div>
</template>

<style scoped>
    .movies-container {
        display: grid;
        grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
        gap: 1.5rem;
        padding: 2rem;
    }

    .movie-card {
        /* background: #fff; */
        border-radius: 12px;
        border: 1px solid greenyellow;
        box-shadow: 0 4px 8px rgba(0,0,0,0.1);
        padding: 1rem;
        text-align: center;
        transition: transform 0.2s;
    }
    
    .poster {
        width: 100%;
        border-radius: 8px;
        margin-bottom: 1rem;
    }

    .title {
        font-size: 1.2rem;
        margin-bottom: 0.5rem;
    }

    .book-btn {
        background-color: greenyellow;
        color: black;
        border: none;
        padding: 0.6rem 1.2rem;
        border-radius: 8px;
        cursor: pointer;
        transition: background 0.2s;
    }

    .book-btn:hover {
        background-color: rgba(172, 255, 47, 0.529);
    }

    .search-container {
        display: flex;
        justify-content: center;
        margin: 20px 0;
    }

    .search-input {
        width: 60%;
        max-width: 400px;
        padding: 10px 15px;
        font-size: 16px;
        border: 2px solid #ddd;
        border-radius: 25px;
        outline: none;
        transition: 0.3s ease;
    }

    .search-input:focus {
        border-color: #4f46e5; /* indigo accent */
        box-shadow: 0 0 5px rgba(79, 70, 229, 0.5);
    }

    h1 {
        font-weight: 700;
    }
</style>