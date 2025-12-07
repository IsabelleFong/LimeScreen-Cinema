<script setup lang="ts">
    import NavigationBar from '../components/CustomerNavigationBar.vue';
    import { ref, onMounted, computed } from 'vue';
    import { useRoute } from 'vue-router';
    import axios from 'axios';

    interface Movie {
        id: number,
        title: string,
        genre: string,
        duration: number,
        releaseDate: string,
        description: string,
        posterURL: string,
        ticketPrice: number
    }

    interface Showtime {
        id: number,
        movieId: number,
        movieTitle: string,
        hallId: number,
        hallName: string,
        showDate: string,
        showTime: string,
    }

    const route = useRoute();
    const movieId = Number(route.params.id);
    const errorMessage = ref('');
    const movie = ref<Movie>();
    const showtimes = ref<Showtime[]>([]);
    const activeDate = ref<string | null>(null); // currently selected date tab

    async function fetchMovie() {
        try {
            const response = await axios.get(`http://localhost:8080/movies/${movieId}`);

            if (response.status === 200) {
                movie.value = response.data.data;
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

    async function fetchShowtimes() {
        try {
            const response = await axios.get('http://localhost:8080/showtimes', {
                params: {
                    movieId: movieId
                }
            })

            if (response.status === 200) {
                showtimes.value = response.data.data;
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

    onMounted(fetchMovie)
    onMounted(fetchShowtimes)

    // Group showtimes by date
    const groupedShowtimes = computed<Record<string, Showtime[]>>(() => {
        const groups: Record<string, Showtime[]> = {};
        
        showtimes.value.forEach(show => {
            const date = show.showDate; // string like "2025-08-08"
            if (!groups[date]) groups[date] = [];
            groups[date].push(show);
        });

        // Automatically set the first date as active
        const firstDate = Object.keys(groups)[0];
        if (firstDate && !activeDate.value) {
            activeDate.value = firstDate;
        }
        
        return groups;
    });

    function getDayName(dateString: string): string {
        const date = new Date(dateString);
        // "short" gives Mon, Tue, Wed etc.
        return date.toLocaleDateString("en-US", { weekday: "short" }).toUpperCase();
    }

    // Format date like "7 SEP"
    function formatDate(dateString: string) {
        const date = new Date(dateString);
        const day = date.getDate(); // numeric day
        const month = date.toLocaleDateString("en-US", { month: "short" }).toUpperCase();
        return `${day} ${month}`;
    }
</script>

<template>
    <NavigationBar/>
    <div class="main-content">
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
        <div class="movie-info mb-5" v-if="movie">
            <h1 class="movie-title"> {{ movie.title }}</h1>

            <div class="movie-content">
                <!-- Movie Poster on left  -->
                <div>
                    <img :src="movie.posterURL" alt="movie poster" class="movie-poster">
                </div>
                <!-- Movie Details on Right -->
                <div>
                    <h4>Genre</h4>
                    <p>{{ movie.genre }}</p>
                    <h4>Duration (min)</h4>
                    <p>{{ movie.duration }}</p>
                    <h4>Release Date</h4>
                    <p>{{ movie.releaseDate }}</p>
                    <h4>Description</h4>
                    <p>{{ movie.description }}</p>
                </div>
            </div>
        </div>
        <div>
            <h3 class="mb-4">Showtimes</h3>
            <div class="showtimes-tabs" v-if="Object.keys(groupedShowtimes).length">
                <!-- Date tabs -->
                <div class="tabs d-flex gap-2 mb-3">
                    <button
                    v-for="(shows, date) in groupedShowtimes"
                    :key="date"
                    @click="activeDate = date"
                    :class="['tab-btn', activeDate === date ? 'active' : '']"
                    >
                    <div>{{ getDayName(date) }}</div>
                    <small>{{ formatDate(date) }}</small>
                    </button>
                </div>

                <!-- Showtimes panel -->
                <div class="tab-panel d-flex flex-wrap gap-3">
                    <div
                    v-for="show in groupedShowtimes[activeDate || '']"
                    :key="show.id"
                    class="card showtime-card p-2 text-center"
                    >
                        <router-link
                        :to="`/showtimes/${show.id}`"
                        class="showtime-link"
                        >
                            <div class="showtime-container">
                                {{ show.showTime.slice(0, 5) }}
                            </div>
                        </router-link>
                    </div>
                </div>
            </div>
            <div v-else="Object.keys(groupedShowtimes).length">
                <h4><i>Coming Soon</i></h4>
            </div>
        </div>
    </div>
</template>

<style scoped>
    .main-content {
        margin: 0 100px;
        padding: 40px 0;
    }

    .movie-title {
        margin-bottom: 1.5rem;
        font-weight: bold;
        font-size: 3em;
    }

    .movie-content {
        display: flex;
        align-items: center;
        gap: 2em;
    }

    .movie-content > div:first-child { 
        flex: 0 0 20%;
    } 

    .movie-content > div:last-child { 
        flex: 1;
    }

    .movie-poster {
        max-height: 50vh;
        object-fit: cover;
        border-radius: 8px;
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
        border: 3px solid greenyellow;
    }

    .tab-btn {
        background: transparent;
        border: none;
        border-radius: 5px;
        padding: 0.5rem 1rem;
        cursor: pointer;
        text-align: center;
        transition: background 0.2s;
        color: white;
    }

    .tab-btn.active {
        background: #212529;
        color: greenyellow;
        font-weight: bold;
    }

    .tab-btn:hover {
        background: #2f353b;
    }

    .tab-panel {
        padding: 2rem;
        border: 2px solid #ddd;
        border-radius: 5px;
    }

    .showtime-card {
        background-color: greenyellow;
        border-radius: 5px;
        width: 200px;
    }

    .showtime-card:hover {
        background-color: rgba(172, 255, 47, 0.529);
    }

    .showtime-link {
        text-decoration: none;
        color: black;
        font-weight: bold;
    }
</style>