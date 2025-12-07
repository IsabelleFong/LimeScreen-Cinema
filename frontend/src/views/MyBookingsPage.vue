<script setup lang="ts">
  import NavigationBar from '../components/CustomerNavigationBar.vue';
  import { onMounted, ref} from "vue";
  import { useAuthStore } from '../stores/auth';
  import axios from "axios";

  interface Booking {
    id: number;
    userId: number;
    username: string;
    showtimeId: number;
    totalPrice: number;
    status: string;
  }

  interface Showtime {
    id: number;
    movieId: number;
    movieTitle: string;
    hallId: number;
    hallName: string;
    showDate: string;
    showTime: string;
    posterURL: string;
  }

  interface Seat {
    id: number;
    hallId: number;
    seatRow: string;
    seatNumber: number;
  }

  interface BookingRecord {
    booking: Booking;
    showtime: Showtime;
    seats: Seat[];
  }

  const auth = useAuthStore();
  const errorMessage = ref('');
  const bookingRecords = ref<BookingRecord[]>([]);

  async function fetchBookings() {
      try {
        const response = await axios.get(`http://localhost:8080/bookings/user/${auth.userId}`,
          {
            headers: {
              'Content-Type': 'application/json',
              Authorization: `Bearer ${auth.token}`
            }
          }
        )

        if (response.status === 200) {
          bookingRecords.value = response.data.data.list;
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
    
    onMounted(fetchBookings);
</script>

<template>
  <NavigationBar />

  <div class="main-content">
    <div class="d-flex justify-content-center align-items-center">
        <h1>My Bookings</h1>
    </div>
    <div class="bookings-list" v-if="bookingRecords">
      <!-- Booking 1 -->
      <div class="booking-card" 
        :class="{
          success: bookingRecord.booking.status === 'completed',
          failed: bookingRecord.booking.status === 'failed',
          pending: bookingRecord.booking.status === 'pending' 
        }"
        v-for="bookingRecord in bookingRecords" :key="bookingRecord.booking.id">
        <img 
          :src="bookingRecord.showtime.posterURL" 
          class="poster"
        />
        <div class="booking-details">
          <h2>{{ bookingRecord.showtime.movieTitle }}</h2>
          <div
            v-if="bookingRecord.booking.status"
            class="status"
            :class="{
              success: bookingRecord.booking.status === 'completed',
              pending: bookingRecord.booking.status === 'pending',
              failed: bookingRecord.booking.status === 'failed'
            }"
          >
            <p>{{ bookingRecord.booking.status }}</p>
          </div>
          <p><strong>Movie Date: </strong>{{ bookingRecord.showtime.showDate }}</p>
          <p><strong>Movie Time: </strong>{{ bookingRecord.showtime.showTime.slice(0, 5) }}</p>
          <p><strong>Hall: </strong>{{ bookingRecord.showtime.hallName }}</p>
          <p><strong>Seats: </strong>{{ bookingRecord.seats.map(seat => seat.seatRow + seat.seatNumber).join(', ') }}</p>
          <p><strong>Total Price: </strong>RM {{ bookingRecord.booking.totalPrice.toFixed(2) }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
    .main-content {
      padding-bottom: 100px;
    }

    .bookings-list {
        display: flex;
        flex-direction: column;
        align-items: center;
        gap: 1.5rem;
        margin: 20px 0;
    }

    .booking-card {
        display: flex;
        flex-direction: row;
        border: 1.5px solid greenyellow;
        border-radius: 8px;
        box-shadow: 0 2px 5px rgba(0, 0, 0, 0.05);
        overflow: hidden;
        transition: transform 0.2s ease;
        width: 600px;
    }

    .booking-card.success {
      border: 1.5px solid greenyellow;
    }

    .booking-card.failed {
      border: 1.5px solid #e74c3c;
    }

    .booking-card.pending {
      border: 1.5px solid lightgray;
    }

    .booking-card:hover {
        transform: translateY(-3px);
    }

    .poster {
        height: 300px;
        margin: 10px;
        border-radius: 5px;
    }

    .booking-details {
        flex: 1;
        padding: 2rem;
    }

    .status {
        width: fit-content;
        padding: 1px 10px;
        border-radius: 8px;
        margin: 10px 0px;
        font-size: 14px;
        font-weight: 600;
    }

    .status.success {
        border: 1px solid yellowgreen;
        color: yellowgreen;
    }

    .status.failed {
        border: 1px solid #e74c3c;
        color: #e74c3c;
    }

    .status.pending {
        border: 1px solid lightgrey;
        color: lightgrey;
    }

    .booking-details p {
        margin: 0.3rem 0;
    }

    h1 {
      font-weight: 700;
    }
</style>