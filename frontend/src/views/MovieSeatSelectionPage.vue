<script setup lang="ts">
    import NavigationBar from '../components/CustomerNavigationBar.vue';
    import { ref, onMounted, computed, watch } from 'vue';
    import { useRoute, useRouter } from 'vue-router';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';
    import Seat from '../components/Seat.vue';
    import { isEmpty } from 'lodash-es';

    interface ShowtimeSeats {
        id: number,
        seatRow: string,
        seatNumber: number,
        status: string
    }

    interface Hall {
        id: number,
        totalRows: number,
        seatsPerRow: number,
    }

    const route = useRoute();
    const router = useRouter();
    const showtimeId = Number(route.params.id);
    const showtimeSeats = ref<ShowtimeSeats[]>([]);
    const errorMessage = ref('');
    const totalRows = ref();          
    const seatsPerRow = ref();
    const selectedSeats = ref<{ id: number; name: string }[]>([]);
    const movieTicketPrice = ref();
    const hall = ref<Hall>();
    const hallId = ref();
    const auth = useAuthStore();
    const showtime = ref();
    const movieId = ref();
    const movie = ref();
    const user = ref();
    const email = ref('');
    const name = ref('');
    const username = ref('');
    const billplzURL = ref('');
    const bookingId = ref();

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
          }
      } catch (err) {
          errorMessage.value = 'Failed to load showtime details.';
      }
    }

    async function fetchShowtimeSeats() {
        try {
            const response = await axios.get(`http://localhost:8080/seats/${showtimeId}`);

            if (response.status === 200) {
                showtimeSeats.value = response.data.data;
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    async function fetchHall(hallId: number) {
        try {
            const response = await axios.get(`http://localhost:8080/halls/${hallId}`);

            if (response.status === 200) {
                hall.value = response.data.data;
                if (hall.value) {
                    totalRows.value = hall.value.totalRows;
                    seatsPerRow.value = hall.value.seatsPerRow;
                }
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    // fetch existing movie
    async function fetchMovie(movieId: number) {
      try {
          const response = await axios.get(`http://localhost:8080/movies/${movieId}`);
          if (response.status === 200) {
            movie.value = response.data.data;
            movieTicketPrice.value = movie.value.ticketPrice;
          }
      } catch (err) {
          errorMessage.value = 'Failed to load movie details.';
      }
    }

    async function fetchUserDetails() {
        try {
            const response = await axios.get(`http://localhost:8080/profile/${auth.userId}`, {
                headers: { Authorization: `Bearer ${auth.token}` }
            })

            if (response.status === 200) {
                user.value = response.data.data;
                email.value = user.value.email;
                name.value = user.value.name;
            } 
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = error.response.data.msg;
                }
            } else {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    // Combine handleCreateBill and handleLockSeat functionality
    async function handleSeatBooking() {
        if (!auth.token) {
            router.push('/login');
        }

        try {
            // Lock seats first
            const lockSuccess = await handleLockSeat();
            if (!lockSuccess) {
                errorMessage.value = 'Failed to lock seats. Please try again.';
                return;
            }

            // Create booking record
            await handleCreateBooking();
            if (isEmpty(bookingId)) {
                errorMessage.value = 'Failed to create booking record. Please try again.';
                return;
            }

            // Create bill after locking seats & creating booking record
            const response = await axios.post('http://localhost:8080/bills', 
            {
                "email": email.value,
                "name": name.value,
                "amount": totalPrice.value * 100,
                "userId": Number(auth.userId),
                "username": username.value
            },
            {
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${auth.token}`
                }
            });

            if (response.status === 201) {
                // TODO: update booking bill id
                const updatedBillId = await handleUpdateBillIdtoBooking(bookingId.value, response.data.id);
                if (!updatedBillId) {
                    errorMessage.value = 'Failed to create booking record. Please try again.';
                    return;
                }                

                // get ready for billplz url redirection
                billplzURL.value = response.data.url;
            } 
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 400) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'Please login to continue.';
                }
            } else {
                errorMessage.value = 'An error occurred.';
            }
        }
    }

    // lock seat for payment
    async function handleLockSeat() {
        const seatIds = selectedSeats.value.map(seat => seat.id);
        try {
            const response = await axios.post("http://localhost:8080/seats/lock", 
            {
                showtimeSeatIds: seatIds
            },
            {
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${auth.token}`
                }
            })

            if (response.status === 200) {
                return true;
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'Please login to continue.';
                }
            } else {
                errorMessage.value = 'An error occured.';
            }
        }
    }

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

    // Calculate total price
    const totalPrice = computed(() => {
        const price = Number(movieTicketPrice.value) || 0
        return (selectedSeats.value.length * price) || 0
    })

    watch(hallId, (hallId) => {
        if (hallId) {
            fetchHall(Number(hallId))
        }
    })

    watch(movieId, (movieId) => {
        if (movieId !== null) {
            fetchMovie(movieId);
        }
    })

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

    // TODO: Create booking record
    async function handleCreateBooking() {
        try {
            const seatIds = selectedSeats.value.map(seat => seat.id);
            const response = await axios.post('http://localhost:8080/bookings',
                {
                    "userId": Number(auth.userId),
                    "showtimeId": showtimeId,
                    "totalPrice": totalPrice.value,
                    "showtimeSeatIds": seatIds
                },
                {
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${auth.token}`
                    }
                }
            )

            if (response.status === 201) {
                bookingId.value = response.data.data.booking.id;
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'Please login to continue.';
                }
            } else {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    // TODO: Update Bill Id to Booking Record
    async function handleUpdateBillIdtoBooking(bookingId: Number, billplzId: string) {
        try {
            const response = await axios.patch('http://localhost:8080/bookings/billplzId',
                {
                    "bookingId": bookingId,
                    "billplzId": billplzId
                },
                {
                    headers: {
                        'Content-Type': 'application/json',
                        Authorization: `Bearer ${auth.token}`
                    }
                }
            )

            if (response.status === 200) {
                return true;
            }
        } catch (error) {
            if (axios.isAxiosError(error) && error.response) {
                if (error.response.status === 404) {
                    errorMessage.value = error.response.data.msg;
                } else {
                    errorMessage.value = 'Please login to continue.';
                }
            } else {
                errorMessage.value = 'An error occured.';
            }
        }
    }

    onMounted(fetchShowtime);
    onMounted(fetchShowtimeSeats);
    onMounted(fetchUserDetails);

    // Watch the variable
    watch(billplzURL, (billURL) => {
        if (typeof billURL === 'string' && billURL.length > 0) {
            window.location.replace(billURL);
        }
    });
</script>

<template>
    <NavigationBar/>
    <div class="main-content">
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
         <div class="mb-3">
            <div class="movie-info">
                <h1 class="movie-title" v-if="movie"> {{ movie.title }}</h1>
                <h3 v-if="showtime">{{ getDayName(showtime.showDate) }} - {{ formatDate(showtime.showDate) }}</h3>
                <h3 v-if="showtime">{{ showtime.showTime.slice(0, 5) }}</h3>
            </div>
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
                <div class="booking-summary">
                    <div>
                        <p>
                            Your Seat(s): 
                            <span v-if="selectedSeats.length">
                                {{ selectedSeats.map(s => s.name).join(', ') }}
                            </span>
                            <span v-else>
                                None
                            </span>
                        </p>
                        <p>Total Price: RM {{ totalPrice.toFixed(2) }}</p>
                    </div>
                    <button type="submit" class="book-btn" @click="handleSeatBooking">Book Now</button>
                </div>
            </div>
        </div>
    </div>
</template>

<style scoped>
    .main-content {
        padding: 40px 0;
    }

    .seats-mapping {
        max-width: 80%;
        margin: 0 auto;
        text-align: center;
    }

    .screen {
        background-color: #ddd;
        color: black;
        height: 60px;
        width: 60%;
        margin: 50px auto;
        line-height: 60px;
        font-weight: bold;
        border-radius: 6px;
        box-shadow: 0 2px 6px rgba(0, 0, 0, 0.3);
    }

    .seats-container {
        display: grid;
        grid-template-columns: repeat(var(--columns), 1fr);
        justify-content: center;
        width: 40%;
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
        background-color: transparent !important;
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
        background-color: orange !important;
        border: none !important;
        color: black;
        cursor: not-allowed;
    }

    .booking-summary {
        display: flex;
        flex-direction: column;
        align-items: center;
        justify-content: center;
        text-align: center; 
        margin-top: 40px;
    }

    .booking-summary p {
        margin: 5px 0; 
        font-weight: 700;
    }

    .booking-summary button {
        margin-top: 15px;
    }

    .book-btn {
        background-color: greenyellow;
        color: black;
        border: none;
        padding: 0.6rem 1.2rem;
        border-radius: 8px;
        cursor: pointer;
        transition: background 0.2s;
        font-weight: 700;
    }

    .book-btn:hover {
        background-color: rgba(172, 255, 47, 0.529);
    }

    .movie-info {
        text-align: center;
        margin-bottom: 50px;
    }
</style>