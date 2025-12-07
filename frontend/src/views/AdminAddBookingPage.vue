<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import { ref, computed, onMounted, watch } from 'vue';
    import Seat from '../components/Seat.vue';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';

    interface Movie {
        id: number,
        title: string,
        ticketPrice: number
    }

    interface Showtime {
        id: number,
        hallId: number,
        showDate: Date,
        showTime: string,
    }

    interface Hall {
        id: number,
        totalRows: number,
        seatsPerRow: number,
    }

    interface ShowtimeSeats {
        id: number,
        seatRow: string,
        seatNumber: number,
        status: string
    }

    const totalRows = ref();          
    const seatsPerRow = ref();
    const selectedSeats = ref<{ id: number; name: string }[]>([]);
    const movies = ref<Movie[]>([]);
    const showtimes = ref<Showtime[]>([]);
    const hall = ref<Hall>();
    const showtimeSeats = ref<ShowtimeSeats[]>([]);
    const hallId = ref();
    const movieId = ref('');
    const movieTicketPrice = ref();
    const showtimeId = ref('');
    const successMessage = ref('');
    const errorMessage = ref('');
    const auth = useAuthStore();

    const seatNumbers = computed(() => {
        if (!Array.isArray(showtimeSeats.value) || !showtimeSeats.value.length) return []

        return showtimeSeats.value.map(seat => ({
            label: `${seat.seatRow}${seat.seatNumber}`,
            id: seat.id,
            booked: seat.status === 'booked',
            locked: seat.status === 'locked'
        }))
    })

    function toggleSeatSelection(id: number, name: string) {
        const idx = selectedSeats.value.findIndex(s => s.id === id);

        if (idx === -1) {
            // Add new seat with id and name
            selectedSeats.value.push({ id, name });
        } else {
            // Remove seat by id
            selectedSeats.value.splice(idx, 1);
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

    async function fetchShowtimes(movieId: number) {
        try {
            const response = await axios.get(`http://localhost:8080/showtimes?movieId=${movieId}`, {
                headers: { Authorization: `Bearer ${auth.token}`}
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

    async function fetchHall(hallId: number) {
        try {
            const response = await axios.get(`http://localhost:8080/admin/halls/${hallId}`, {
                headers: { Authorization: `Bearer ${auth.token}` }
            })

            if (response.status === 200) {
                hall.value = response.data.data;
                if (hall.value) {
                    totalRows.value = hall.value.totalRows;
                    seatsPerRow.value = hall.value.seatsPerRow;
                }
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

    async function fetchShowtimeSeats(showtimeId: number) {
        try {
            const response = await axios.get(`http://localhost:8080/seats/${showtimeId}`);

            if (response.status === 200) {
                showtimeSeats.value = response.data.data;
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

    // Calculate total price
    const totalPrice = computed(() => {
        const price = Number(movieTicketPrice.value) || 0
        return (selectedSeats.value.length * price) || 0
    })

    watch(movieId, (movieId) => {
        if (movieId !== null) {
            const selected = movies.value.find(s => s.id === Number(movieId))
            movieTicketPrice.value = selected ? selected.ticketPrice : null
            fetchShowtimes(Number(movieId))
        }
    })

    watch(showtimeId, (showtimeId) => {
        if (showtimeId !== null) {
            const selected = showtimes.value.find(s => s.id === Number(showtimeId))
            hallId.value = selected ? selected.hallId : null
            fetchShowtimeSeats(Number(showtimeId))
        } else {
            hallId.value = null
        }
    })

    watch(hallId, (hallId) => {
        if (hallId) {
            fetchHall(Number(hallId))
        }
    })

    async function handleAddBooking() {
        try {
            const response = await axios.post('http://localhost:8080/bookings', 
            {
                userId: auth.userId,
                showtimeId: Number(showtimeId.value),
                totalPrice: Number(totalPrice.value),
                showtimeSeatIds: selectedSeats.value.map(s => s.id)
            },
            {
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${auth.token}`
                }
            })
 
            if (response.status === 201) {
                successMessage.value = 'Booking Made Successfully.';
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

    onMounted(fetchMovies);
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
        <h1>Add Booking</h1>
        <form action="" class="form" @submit.prevent="handleAddBooking">
            <div class="form-group mb-3">
                <label for="booking-movie" class="form-label">Movie</label>
                <select name="booking-movie" id="booking-movie" class="form-control" v-model="movieId" required>
                    <option v-for="movie in movies" :key="movie.id" :value="movie.id">
                        {{ movie.title }}
                    </option>
                </select>
            </div>
            <div class="form-group mb-3">
                <label for="booking-showtime" class="form-label">Showtime</label>
                <select name="booking-showtime" id="booking-showtime" class="form-control" v-model="showtimeId" required>
                    <option v-for="showtime in showtimes" :key="showtime.id" :value="showtime.id">
                        {{ `${showtime.showDate} ${showtime.showTime}` }}
                    </option>
                </select>
            </div>
            <div class="mb-3">
                <div class="seats-mapping" v-if="showtimeId">
                     <div class="seat-legend">
                        <div class="legend-item">
                            <span class="seat-color seat-available"></span>
                            <span>Available</span>
                        </div>
                        <div class="legend-item">
                            <span class="seat-color seat-selected"></span>
                            <span>Selected</span>
                        </div>
                        <div class="legend-item">
                            <span class="seat-color seat-locked"></span>
                            <span>Locked</span>
                        </div>
                        <div class="legend-item">
                            <span class="seat-color seat-booked"></span>
                            <span>Booked</span>
                        </div>
                    </div>
                    <div class="screen">SCREEN</div>
                    <div class="seats-container" :style="{ '--columns': seatsPerRow }">
                        <Seat
                            v-for="seat in seatNumbers"
                            :key="seat.label"
                            :seatNumber="seat.label"
                            :isSelected="selectedSeats.some(s => s.name === seat.label)"
                            :booked="seat.booked"
                            :locked="seat.locked"
                            @click="() => !seat.booked && !seat.locked && toggleSeatSelection(seat.id, seat.label)"
                        />
                    </div>
                </div>
            </div>
            <p>
                Selected Seats: 
                <span v-if="selectedSeats.length">
                    {{ selectedSeats.map(s => s.name).join(', ') }}
                </span>
                <span v-else>
                    None
                </span>
            </p>
            <p>Total Price: RM {{ totalPrice.toFixed(2) }}</p>
            <button type="submit" class="btn btn-primary">Add Booking</button>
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

    .seats-mapping {
        max-width: 80%;
        margin: 0 auto;
        text-align: center;
    }

    .screen {
        background-color: #ddd;
        height: 60px;
        width: 80%;
        margin: 20px auto;
        line-height: 60px;
        font-weight: bold;
        border-radius: 6px;
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
    }

    .seats-container {
        display: grid;
        grid-template-columns: repeat(var(--columns), 1fr);
        /* gap: 8px; */
        justify-content: center;
        width: 50%;
        margin: 0 auto;
    }

    .seat-legend {
        display: flex;
        gap: 20px;
        margin-bottom: 15px;
        font-size: 14px;
        align-items: center;
        flex-wrap: wrap;
        justify-content: center; /* horizontal centering */
    }

    .legend-item {
        display: flex;
        align-items: center;
        gap: 5px;
    }

    .seat-color {
        width: 20px;
        height: 20px;
        border: 1px solid #ccc;
        display: inline-block;
        border-radius: 4px;
    }

    .seat-available {
        background-color: white;
    }

    .seat-selected {
        background-color: greenyellow;
        color: #2f353b;
        border-color: greenyellow;
    }

    .seat-booked {
        background-color: #ccc;
        color: #666;
        cursor: not-allowed;
    }

    .seat-locked {
        background-color: #2f353b;
        color: white;
        cursor: not-allowed;
    }
</style>