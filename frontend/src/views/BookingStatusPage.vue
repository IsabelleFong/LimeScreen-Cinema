<script setup lang="ts">
    import CustomerNavigationBar from "../components/CustomerNavigationBar.vue"
    import { useRoute } from "vue-router";
    import { ref, watch } from "vue";
    import { useAuthStore } from '../stores/auth';
    import axios from "axios";

    const route = useRoute();
    const bookingStatus = ref("Verifying Payment...");
    const auth = useAuthStore();
    const errorMessage = ref('');
    const billId = ref('');

    // check payment record in db
    async function checkPayment() {
        const id = String(route.query["billplz[id]"]);
        const paid = route.query["billplz[paid]"];

        if (!id || paid !== "true") return false; // short-circuit if not paid

        // Verify from backend
        try {
            const response = await axios.get(`http://localhost:8080/payments/billplzId/${id}`, {
                headers: {
                    Authorization: `Bearer ${auth.token}`,
                },
            });

            return response.status === 200;
        } catch (error) {
            return false;
        }
    }

    async function pollPaymentStatus() {
        const paid = route.query["billplz[paid]"];
        billId.value = String(route.query["billplz[id]"]);
        if (paid === "false") {
            // If payment not marked as paid, skip polling entirely
            const bookingUpdated = await handleUpdateBookingAndSeatStatus(billId.value, "failed");
            if (!bookingUpdated) {
                errorMessage.value = 'Failed to update booking and seat status.';
            }
            bookingStatus.value = "Unsuccessful";
            return;
        }

        let attempts = 0;
        const maxAttempts = 6; // retry for ~30 seconds
        const delay = 5000; // 5 seconds

        while (attempts < maxAttempts) {
            const paymentConfirmed = await checkPayment();

            if (paymentConfirmed) {
                const bookingUpdated = await handleUpdateBookingAndSeatStatus(billId.value, "completed");
                if (!bookingUpdated) {
                    errorMessage.value = 'Failed to update booking and seat status.';
                }

                bookingStatus.value = "Successful";
                return;
            }

            attempts++;
            await new Promise((r) => setTimeout(r, delay));
        }

        // After max attempts, mark as failed
        const bookingUpdated = await handleUpdateBookingAndSeatStatus(billId.value, "failed");
        if (!bookingUpdated) {
            errorMessage.value = 'Failed to update booking and seat status.';
        }

        bookingStatus.value = "Unsuccessful";
    }

  
    watch(
        () => [route.query["billplz[id]"], route.query["billplz[paid]"]],
        () => {
            pollPaymentStatus();
        },
        { immediate: true }
    );

    async function handleUpdateBookingAndSeatStatus(billplzId: String, bookingStatus: String) {
        try {
            const response = await axios.patch('http://localhost:8080/bookings',
                {
                    "billplzId": billplzId,
                    "bookingStatus": bookingStatus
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
</script>

<template>
  <CustomerNavigationBar />

<div class="main-content d-flex flex-column align-items-center justify-content-center text-center px-3">
    <h1 class="mb-3">Booking Status: 
        <span class="verifying-txt" v-if="bookingStatus === 'Verifying Payment...'">{{ bookingStatus }}</span>
        <span class="successful-txt" v-if="bookingStatus === 'Successful'">{{ bookingStatus }}</span>
        <span class="unsuccessful-txt" v-if="bookingStatus === 'Unsuccessful'">{{ bookingStatus }}</span>
    </h1>

    <p class="lead mb-4" v-if="bookingStatus === 'Verifying Payment...'">
        Please do not refresh, close, or go back. <br>
        Your payment is being processed — this may take a few moments.
    </p>

    <p class="lead mb-4" v-if="bookingStatus === 'Successful'">
        Payment successful — your booking has been confirmed. <br />
        Thank you for LimeScreen Cinema!
    </p>
    
    <p class="lead mb-4" v-if="bookingStatus === 'Unsuccessful'">
        Unfortunately, your booking was not successful. <br />
        Don't worry — you can retry your booking or contact +6012-3456789 for assistance.
    </p>
    

    <router-link
      v-if="bookingStatus === 'Successful'"
      :to="`/my-bookings`"
      class="btn btn-lg mt-3 view-booking-btn">
      View My Booking
    </router-link>

    <router-link
      v-else-if="bookingStatus === 'Unsuccessful'"
      :to="`/movies`"
      class="btn btn-lg mt-3 retry-booking-btn">
      Retry Booking
    </router-link>
  </div>
</template>


<style scoped>
    .main-content {
        padding: 40px;
        min-height: 50vh;
    }

    .view-booking-btn, .retry-booking-btn {
        background-color: yellowgreen;
        color: black;
    }

    .view-booking-btn:hover, .retry-booking-btn:hover {
        background-color: rgba(172, 255, 47, 0.529);
    }

    .verifying-txt {
        color: #0d6efd;
    }

    .successful-txt {
        color: yellowgreen;
    }

    .unsuccessful-txt {
        color: #dc3545;
    }
</style>