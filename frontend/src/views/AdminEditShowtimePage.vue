<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { ref, onMounted } from 'vue';
    import { useAuthStore } from '../stores/auth';
    import { useRoute } from 'vue-router';

    const route = useRoute();
    const showtimeId = Number(route.params.id);

    interface Movie {
        id: number,
        title: string,
    }

    interface Hall {
        id: number,
        name: string,
    }

    const movies = ref<Movie[]>([]);
    const halls = ref<Hall[]>([]);
    const movieId = ref('');
    const hallId = ref('');
    const showDate = ref('');
    const showTime = ref('');
    const successMessage = ref('');
    const errorMessage = ref('');
    const auth = useAuthStore();
    const showtime = ref();

    // fetch existing showtime
    async function fetchShowtime() {
      try {
          const response = await axios.get(`http://localhost:8080/showtimes/${showtimeId}`, {
            headers: { Authorization: `Bearer ${auth.token}` }
          });
          if (response.status === 200) {
            showtime.value = response.data.data;
            movieId.value = showtime.value.movieId;
            hallId.value = showtime.value.hallId;
            showDate.value = showtime.value.showDate;
            showTime.value = showtime.value.showTime;
          }
      } catch (err) {
          errorMessage.value = 'Failed to load showtime details.';
      }
    }

    async function fetchMovies() {
        try {
            const response = await axios.get('http://localhost:8080/movies')

            if (response.status === 200) {
                movies.value = response.data.data.list;
            }

        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = 'No movies found. Please add movies before adding showtime.';
                } else {
                    errorMessage.value = error.response.data.msg;
                }
            } else {
                errorMessage.value = 'An error occurred.';
            }
        }
    }

    async function fetchHalls() {
        try {
            const response = await axios.get('http://localhost:8080/admin/halls',
                {headers: { Authorization: `Bearer ${auth.token}` }}
            )

            if (response.status === 200) {
                halls.value = response.data.data.list;
            }

        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = 'No halls found. Please add halls before adding showtime.';
                } else if (error.response.status === 403) {
                    errorMessage.value = 'Session Expired. Please login again.'
                } else {
                    errorMessage.value = error.response.data.msg;
                }
            } else {
                errorMessage.value = 'An error occurred.';
            }
        }
    }

    const handleUpdateShowtime = async () => {
        try {
            const patchPayload: any[] = [];

            if (movieId.value != showtime.value.movieId) {
                patchPayload.push({ op: "replace", path: "/movieId", value: movieId.value })
            }
            if (hallId.value != showtime.value.hallId) {
                patchPayload.push({ op: "replace", path: "/hallId", value: hallId.value })
            }
            if (showDate.value != showtime.value.showDate) {
                patchPayload.push({ op: "replace", path: "/showDate", value: showDate.value })
            }
            if (showTime.value != showtime.value.showTime) {
                patchPayload.push({ op: "replace", path: "/showTime", value: showTime.value })
            }

            if (patchPayload.length === 0) {
                return;
            }

            const response = await axios.patch(`http://localhost:8080/admin/showtimes/${showtime.value.id}`,
                patchPayload,
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'Showtime Updated Successfully.';
            }
        } catch (error)
        {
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

    onMounted(fetchShowtime);
    onMounted(fetchMovies);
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
        <h1>Edit Showtime</h1>
        <form action="" class="form" @submit.prevent="handleUpdateShowtime">
            <div class="form-group mb-3">
                <label for="showtime-movie" class="form-label">Movie</label>
                <select name="showtime-movie" id="showtime-movie" class="form-control" v-model="movieId" required>
                    <option v-for="movie in movies" :key="movie.id" :value="movie.id">
                        {{ movie.title }}
                    </option>
                </select>
            </div>
            <div class="form-group mb-3">
                <label for="showtime-hall" class="form-label">Hall</label>
                <select name="showtime-hall" id="showtime-hall" class="form-control" v-model="hallId" required>
                    <option v-for="hall in halls" :key="hall.id" :value="hall.id">
                        {{ hall.name }}
                    </option>
                </select>
            </div>
            <div class="form-group mb-3">
                <label for="showtime-date" class="form-label">Date</label>
                <input type="date" id="showtime-date" name="showtime-date" class="form-control" v-model="showDate" required>
            </div>
            <div class="form-group mb-4">
                <label for="showtime-time" class="form-label">Time</label>
                <input type="time" id="showtime-time" name="showtime-time" class="form-control" v-model="showTime" required>
            </div>
            <button type="submit" class="btn btn-primary">Update Showtime</button>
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