<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import { ref, computed, onMounted } from 'vue';
    import Seat from '../components/Seat.vue';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';
    import { useRoute } from 'vue-router';

    interface ShowtimeSeats {
        id: number,
        seatRow: string,
        seatNumber: number,
        status: string
    }

    interface BookingDetails {
        id: number,
        userId: number,
        username: string,
        totalPrice: number
    }

    interface ShowtimeDetails {
        id: number,
        movieId: number,
        movieTitle: string,
        hallId: number,
        hallName: string,
        showDate: Date,
        showTime: string
    }

    interface SeatDetails {
        id: number,
        seatRow: string,
        seatNumber: number
    }

    interface Booking {
        booking: BookingDetails,
        showtime: ShowtimeDetails,
        seats: SeatDetails[],
    }

    interface Hall {
        id: number,
        totalRows: number,
        seatsPerRow: number,
    }

    const route = useRoute();
    const auth = useAuthStore();

    const bookingId = route.params.id as string;
    const booking = ref<Booking>();
    const totalRows = ref();          
    const seatsPerRow = ref();
    const bookedSeats = ref<{ id: number; name: string }[]>([]);
    const showtimeSeats = ref<ShowtimeSeats[]>([]);
    const hall = ref<Hall>();
    const totalPrice = ref();
    const showtime = ref<ShowtimeDetails>();
    const successMessage = ref('');
    const errorMessage = ref('');

    // const seatNumbers = computed(() => {
    //     if (!Array.isArray(showtimeSeats.value) || !showtimeSeats.value.length) return []

    //     return showtimeSeats.value.map(seat => ({
    //         label: `${seat.seatRow}${seat.seatNumber}`,
    //         id: seat.id,
    //         booked: seat.status === 'booked',
    //         locked: seat.status === 'locked'
    //     }))
    // })

    const seatNumbers = computed(() => {
    if (!Array.isArray(showtimeSeats.value) || !showtimeSeats.value.length) return []

    return showtimeSeats.value.map(seat => {
        const isBookedByUser = bookedSeats.value.some(b => b.id === seat.id)

        return {
        label: `${seat.seatRow}${seat.seatNumber}`,
        id: seat.id,
        booked: seat.status === 'booked',
        locked: seat.status === 'locked',
        yourSeat: isBookedByUser // extra flag for matching bookedSeats
        }
    })
    })

    async function fetchBooking() {
        try {
            const response = await axios.get(`http://localhost:8080/admin/bookings/${bookingId}`, {
                headers: { Authorization: `Bearer ${auth.token}` }
            });
            if (response.status === 200) {
                booking.value = response.data.data;
                if (booking.value) {
                    showtime.value = booking.value.showtime;
                    totalPrice.value = booking.value.booking.totalPrice;
                    // map seats into bookedSeats
                    bookedSeats.value = booking.value.seats.map((seat: any) => ({
                        id: seat.id,
                        name: `${seat.seatRow}${seat.seatNumber}`
                    }));
                }
            }
        } catch {
            errorMessage.value = 'Could not load booking.';
        }
    }

    async function fetchShowtimeSeats(showtimeId: number) {
        try {
            const response = await axios.get(`http://localhost:8080/seats/${showtimeId}`);
            if (response.status === 200) {
                showtimeSeats.value = response.data.data;
            }
        } catch {
            errorMessage.value = 'Could not load seat data.';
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

    onMounted(async () => {
        await fetchBooking();
        if (showtime.value?.id !== undefined) {
            await fetchShowtimeSeats(showtime.value.id);
        }
        if (showtime.value?.hallId !== undefined) {
            await fetchHall(showtime.value.hallId);
        }
    });
</script>

<template>
    <AdminNavigationSideBar/>
    <div class="main-content">
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4">{{ errorMessage }}</div>
        <div v-if="successMessage" class="alert alert-success alert-top animate__animated animate__slideInDown text-center mb-4">{{ successMessage }}</div>
        <h1>Booking Details</h1>
        <form class="form">
            <div class="form-group mb-3">
                <label for="booking-movie" class="form-label">Movie</label>
                <select class="form-control" disabled>
                <option>
                    {{ showtime?.movieTitle }}
                </option>
                </select>
            </div>

            <div class="form-group mb-3">
                <label for="booking-showtime" class="form-label">Showtime</label>
                <select class="form-control" disabled>
                <option>
                    {{ `${showtime?.showDate ?? ''} ${showtime?.showTime ?? ''}` }}
                </option>
                </select>
            </div>

            <div class="form-group mb-3">
                <div class="seats-mapping" v-if="showtime">
                <div class="seat-legend">
                    <div class="legend-item"><span class="seat-color seat-available"></span><span>Available</span></div>
                    <div class="legend-item"><span class="seat-color seat-selected"></span><span>Selected</span></div>
                    <div class="legend-item"><span class="seat-color seat-locked"></span><span>Locked</span></div>
                    <div class="legend-item"><span class="seat-color seat-booked"></span><span>Booked</span></div>
                </div>
                <div class="screen">SCREEN</div>
                <div class="seats-container" :style="{ '--columns': seatsPerRow }">
                    <Seat
                    v-for="seat in seatNumbers"
                    :key="seat.label"
                    :seatNumber="seat.label"
                    :booked="seat.booked"
                    :locked="seat.locked"
                    displayOnly
                    :yourSeat="seat.yourSeat"
                    />
                </div>
                </div>
            </div>

            <p>Booked Seats: {{ bookedSeats.map(s => s.name).join(', ') || 'None' }}</p>
            <p>Total Price: RM {{ totalPrice?.toFixed(2) ?? '0.00' }}</p>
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
