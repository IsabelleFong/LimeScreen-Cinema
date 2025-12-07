<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import Pagination from '../components/Pagination.vue';
    import { ref, onMounted } from 'vue';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';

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

    const bookings = ref<Booking[]>([]);
    const auth = useAuthStore();
    const errorMessage = ref('');
    const currentPage = ref(1);
    const totalPages = ref(1); 
    const totalRecords = ref(0);

    async function fetchBookings(page=1) {
        try {
            const response = await axios.get('http://localhost:8080/admin/bookings', {
                headers: { Authorization: `Bearer ${auth.token}` },
                params: {
                    page
                }
            });

            if (response.status === 200) {
                bookings.value = response.data.data.list;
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

    onMounted(fetchBookings);

    function formatPrice(value: number): string {
        try {
            return value.toFixed(2);
        } catch (error)
        {
            return String(value);
        }
    }
</script>

<template>
    <AdminNavigationSideBar/>
    <div class="main-content">
        <div v-if="errorMessage" class="alert alert-danger alert-top animate__animated animate__slideInDown text-center mb-4" role="alert">
            {{ errorMessage }}
        </div>
        <h1>Manage Bookings</h1>
        <div class="table-responsive table-section">
            <table class="table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>User ID</th>
                        <th>Username</th>
                        <th>Showtime ID</th>
                        <th>Show Date</th>
                        <th>Show Time</th>   
                        <th>Movie ID</th>
                        <th>Movie Title</th>
                        <th>Hall ID</th>
                        <th>Hall Name</th>
                        <th>Seat(s)</th>
                        <th>Total Price (RM)</th>
                        <th>View</th>
                    </tr>
                </thead>
                <tbody>
                    <tr v-if="bookings.length" v-for="booking in bookings" :key="booking.booking.id">
                        <td>{{ booking.booking.id }}</td>
                        <td>{{ booking.booking.userId }}</td>
                        <td>{{ booking.booking.username }}</td>
                        <td>{{ booking.showtime.id }}</td>
                        <td>{{ booking.showtime.showDate }}</td>
                        <td>{{ booking.showtime.showTime }}</td>
                        <td>{{ booking.showtime.movieId }}</td>
                        <td>{{ booking.showtime.movieTitle }}</td>
                        <td>{{ booking.showtime.hallId }}</td>
                        <td>{{ booking.showtime.hallName }}</td>
                        <td>
                            <ul class="list-group">
                                <li class="list-group-item" v-for="seat in booking.seats" :key="seat.id">{{ seat.seatRow }}{{ seat.seatNumber }}</li>
                            </ul>
                        </td>
                        <td>{{ formatPrice(booking.booking.totalPrice) }}</td>
                        <td>
                            <router-link
                                :to="`/admin/bookings/view/${booking.booking.id}`"
                                class="btn btn-success"
                            >
                                View
                            </router-link>
                        </td>
                    </tr>
                    <tr v-else class="text-center">
                        <td colspan="14">No bookings found</td>
                    </tr>
                </tbody>
            </table>
        </div>
        <div>
            <Pagination 
                :currentPage="currentPage"
                :totalPages="totalPages"
                :totalRecords="totalRecords"
                @update:page="(newPage: number) => fetchBookings(newPage)" 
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