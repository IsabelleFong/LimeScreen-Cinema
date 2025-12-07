<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { onMounted, ref } from 'vue';
    import { useAuthStore } from '../stores/auth';
    import { useRoute } from 'vue-router';

    const route = useRoute();
    const hallId = Number(route.params.id);

    const name = ref('');
    const totalRows = ref('');
    const seatsPerRow = ref('');
    const auth = useAuthStore();
    const successMessage = ref('');
    const errorMessage = ref('');
    const hall = ref();

    // fetch existing hall
    async function fetchHall() {
      try {
          const response = await axios.get(`http://localhost:8080/halls/${hallId}`);
          if (response.status === 200) {
            hall.value = response.data.data;
            name.value = hall.value.name;
            totalRows.value = hall.value.totalRows;
            seatsPerRow.value = hall.value.seatsPerRow;
          }
      } catch (err) {
          errorMessage.value = 'Failed to load hall details.';
      }
    }
    
    const handleUpdateHall = async () => {
        try {
            const patchPayload: any[] = [];

            if (name.value != hall.value.name) {
                patchPayload.push({ op: "replace", path: "/name", value: name.value })
            }

            if (patchPayload.length === 0) {
                return;
            }

            const response = await axios.patch(`http://localhost:8080/admin/halls/${hall.value.id}`,
                patchPayload,
                {
                    headers: {
                        "Content-Type": "application/json-patch+json",
                        Authorization: `Bearer ${auth.token}`,
                    }
                }
            );

            if (response.status === 200) {
                successMessage.value = 'Hall Updated Successfully.';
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

    onMounted(fetchHall);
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
        <h1>Edit Hall</h1>
        <form action="" class="form" @submit.prevent="handleUpdateHall">
            <div class="form-group mb-3">
                <label for="hall-title" class="form-label">Name</label>
                <input type="text" id="hall-name" name="hall-name" class="form-control" v-model="name" required>
            </div>
            <div class="form-group mb-3">
                <label for="hall-total-rows" class="form-label">Total Rows</label>
                <input type="number" id="hall-total-rows" name="hall-total-rows" class="form-control" v-model="totalRows" required disabled>
            </div>
            <div class="form-group mb-3">
                <label for="hall-seats-per-row" class="form-label">Seats Per Row</label>
                <input type="number" id="hall-seats-per-row" name="hall-seats-per-row" class="form-control" v-model="seatsPerRow" required disabled>
            </div>
            <button type="submit" class="btn btn-primary">Update Hall</button>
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
    
    .form {
        padding: 30px;
        margin: 0 50px;
        background-color: white;
        border-radius: 5px;
    }
</style>