<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { ref } from 'vue';
    import { useAuthStore } from '../stores/auth';

    const name = ref('');
    const totalRows = ref('');
    const seatsPerRow = ref('');
    const auth = useAuthStore();
    const successMessage = ref('');
    const errorMessage = ref('');

    async function handleAddHall() {
        try {
            const response = await axios.post('http://localhost:8080/admin/halls', 
            {
                name: name.value,
                totalRows: Number(totalRows.value),
                seatsPerRow: Number(seatsPerRow.value)
            },
            {
                headers: {
                    'Content-Type': 'application/json',
                    Authorization: `Bearer ${auth.token}`
                }
            })
 
            if (response.status === 201) {
                successMessage.value = 'Hall Added Successfully.';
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
        <h1>Add Hall</h1>
        <form action="" class="form" @submit.prevent="handleAddHall">
            <div class="form-group mb-3">
                <label for="hall-title" class="form-label">Name</label>
                <input type="text" id="hall-name" name="hall-name" class="form-control" v-model="name" required>
            </div>
            <div class="form-group mb-3">
                <label for="hall-total-rows" class="form-label">Total Rows</label>
                <input type="number" id="hall-total-rows" name="hall-total-rows" class="form-control" v-model="totalRows" required>
            </div>
            <div class="form-group mb-3">
                <label for="hall-seats-per-row" class="form-label">Seats Per Row</label>
                <input type="number" id="hall-seats-per-row" name="hall-seats-per-row" class="form-control" v-model="seatsPerRow" required>
            </div>
            <button type="submit" class="btn btn-primary">Add Hall</button>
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