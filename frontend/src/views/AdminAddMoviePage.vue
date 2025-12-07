<script setup lang="ts">
    import AdminNavigationSideBar from '../components/AdminNavigationSideBar.vue';
    import axios from 'axios';
    import { useAuthStore } from '../stores/auth';
    import { ref } from 'vue';

    const title = ref('');
    const genre = ref('');
    const duration = ref('');
    const releaseDate = ref('');
    const description = ref('');
    const ticketPrice = ref('');
    const auth = useAuthStore();
    const errorMessage = ref('');
    const successMessage = ref('');
    const previewUrl = ref<string | null>(null);
    const fileInput = ref<HTMLInputElement | null>(null);
    const selectedFile = ref<File | null>(null);

    const handleFileChange = (event: Event) => {
        const target = event.target as HTMLInputElement
        // const file = target.files?.[0]
        const file = target.files?.[0] ?? null;
    
        if (file) {
            // Validate file type
            if (!file.type.startsWith('image/')) {
                alert('Please select a valid image file');
                return;
            }
            
            // Optional: Validate file size (e.g., max 5MB)
            const maxSize = 5 * 1024 * 1024 // 5MB in bytes
                if (file.size > maxSize) {
                    alert('File size must be less than 5MB');
                return;
            }

            selectedFile.value = file;
            
            // Create preview URL
            const reader = new FileReader();
            reader.onload = (e) => {
                previewUrl.value = e.target?.result as string;
            }
            reader.readAsDataURL(file);
        }
    }

    const clearPreview = () => {
        previewUrl.value = null;
        if (fileInput.value) {
            fileInput.value.value = '';
        }
    }

    async function handleAddMovie() {
        errorMessage.value = '';
        if (!selectedFile.value) {
            errorMessage.value = 'Please pick a poster image.';
            return;
        }

        try {   
            const file = selectedFile.value;
            const cleanName = file.name
                .replace(/\s+/g, '-')
                .replace(/[^\w.-]/g, ''); // removes punctuation
            const safeName = encodeURIComponent(`poster-${Date.now()}-${cleanName}`);

            // ⚙️ Base URL when running locally with `wrangler dev`:
            const workerBase = 'http://localhost:8787'; 
            // const workerBase = 'https://YOUR-WORKER-NAME.YOUR_ACCOUNT.workers.dev';

            // Upload poster image via Worker → R2
            await fetch(`${workerBase}/api/upload?key=${safeName}`, {
                method: 'PUT',
                headers: { 'Content-Type': file.type },
                body: file
            });

            const posterURL = `${workerBase}/images/${safeName}`;

            const response = await axios.post('http://localhost:8080/admin/movies', 
            {
                title: title.value,
                genre: genre.value,
                duration: Number(duration.value),
                releaseDate: new Date(releaseDate.value).toISOString().slice(0, 10),    
                description: description.value,
                posterURL: posterURL,
                ticketPrice: ticketPrice.value
            },
            {
                headers: { 
                    'Content-Type': 'application/json',   
                    Authorization: `Bearer ${auth.token}`
                }
            })
            
            if (response.status === 201) {
                successMessage.value = 'Movie Added Successfully.';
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
        <h1>Add Movie</h1>
        <form action="" class="form" @submit.prevent="handleAddMovie">
            <div class="form-group mb-3">
                <label for="movie-title" class="form-label">Title</label>
                <input type="text" id="movie-title" name="movie-title" class="form-control" v-model="title" required>
            </div>
            <div class="form-group mb-3">
                <label for="movie-genre" class="form-label">Genre</label>
                 <select name="movie-genre" id="movie-genre" class="form-control" v-model="genre" required>
                    <option value="default" selected disabled>- Select a movie genre -</option>
                    <option value="Action">Action</option>
                    <option value="Comedy">Comedy</option>
                    <option value="Drama">Drama</option>
                    <option value="Sci-Fi">Sci-Fi</option>
                    <option value="Horror">Horror</option>
                    <option value="Romance">Romance</option>
                    <option value="Thriller">Thriller</option>
                    <option value="Animation">Animation</option>
                 </select>
            </div>
            <div class="form-group mb-3">
                <label for="movie-duration" class="form-label">Duration (min)</label>
                <input type="number" id="movie-duration" name="movie-duration" class="form-control" v-model="duration" required>
            </div>
            <div class="form-group mb-3">
                <label for="movie-release-date" class="form-label">Release Date</label>
                <input type="date" id="movie-release-date" name="movie-release-date" class="form-control" v-model="releaseDate" required>
            </div>
            <div class="form-group mb-3">
                <label for="movie-description" class="form-label">Description</label>
                 <textarea name="movie-description" id="movie-description" class="form-control" v-model="description" placeholder="Enter the movie description here..."></textarea>
            </div>
            <div class="form-group mb-3">
                <label for="movie-poster" class="form-label">Poster</label>
                <input type="file" id="movie-poster" name="movie-poster" class="form-control" accept="image/*" @change="handleFileChange" ref="fileInput">
                <!-- Preview Container -->
                <div v-if="previewUrl" class="mt-3">
                    <div class="preview-container">
                        <img :src="previewUrl" alt="Poster preview" class="poster-preview">
                        <button type="button" class="btn btn-sm btn-outline-danger mt-2" @click="clearPreview">Remove Image</button>
                    </div>
                </div>
            </div>
            <div class="form-group mb-4">
                <label for="movie-ticket-price" class="form-label">Ticket Price</label>
                <input type="number" id="movie-ticket-price" name="movie-ticket-price" class="form-control" v-model="ticketPrice" required>
            </div>
            <button type="submit" class="btn btn-primary">Add Movie</button>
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

    .preview-container {
        max-width: 300px;
    }

    .poster-preview {
        width: 100%;
        height: auto;
        max-height: 400px;
        object-fit: contain;
        border: 1px solid #dee2e6;
        border-radius: 0.375rem;
        box-shadow: 0 0.125rem 0.25rem rgba(0, 0, 0, 0.075);
    }

    .poster-preview:hover {
        box-shadow: 0 0.25rem 0.5rem rgba(0, 0, 0, 0.15);
        transition: box-shadow 0.15s ease-in-out;
    }
    
</style>